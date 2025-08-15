package com.stockTrck.service;

import com.stockTrck.dto.StockPriceDTO;
import com.stockTrck.entity.Order;
import com.stockTrck.entity.Stock;
import com.stockTrck.repository.OrderRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class OrderService {

    private static final Logger log = LoggerFactory.getLogger(OrderService.class);

    private final OrderRepository orderRepository;
    private final StockService stockService;
    private final AccountService accountService;
    private final MarketDataService marketDataService;

    public OrderService(OrderRepository orderRepository, StockService stockService,
                        AccountService accountService, MarketDataService marketDataService) {
        this.orderRepository = orderRepository;
        this.stockService = stockService;
        this.accountService = accountService;
        this.marketDataService = marketDataService;
    }

    /**
     * Get all orders
     */
    public List<Order> getAllOrders() {
        return orderRepository.findAll();
    }

    /**
     * Get order by ID
     */
    public Optional<Order> getOrderById(Long id) {
        return orderRepository.findById(id);
    }

    /**
     * Get orders by ticker symbol
     */
    public List<Order> getOrdersByTicker(String tickerSymbol) {
        return orderRepository.findByTickerSymbolIgnoreCaseOrderByOrderDateDesc(tickerSymbol);
    }

    /**
     * Get orders by status
     */
    public List<Order> getOrdersByStatus(Order.OrderStatus status) {
        return orderRepository.findByStatusOrderByOrderDateDesc(status);
    }

    /**
     * Create a new order
     */
    @Transactional
    public Order createOrder(String tickerSymbol, Order.OrderType orderType, Long quantity, BigDecimal price) {
        if (tickerSymbol == null || tickerSymbol.isBlank()) {
            throw new RuntimeException("Ticker required");
        }
        if (quantity == null || quantity <= 0) {
            throw new RuntimeException("Quantity must be > 0");
        }
        // Create or update stock first
        Stock stock = stockService.createOrUpdateStock(tickerSymbol);
        if (stock == null) {
            throw new RuntimeException("Failed to create/update stock for " + tickerSymbol);
        }

        // Always use live market price to avoid client tampering
        BigDecimal effectivePrice = price;
        try {
            StockPriceDTO live = marketDataService.getCurrentPrice(tickerSymbol != null ? tickerSymbol.toLowerCase() : null);
            if (live != null && live.getPrice() != null) {
                effectivePrice = live.getPrice();
            }
        } catch (Exception ignore) {}

        // Create the order
        Order order = new Order(tickerSymbol, orderType, quantity, effectivePrice);
        
        // For market orders, immediately complete them
        if (orderType == Order.OrderType.BUY) {
            BigDecimal totalCost = effectivePrice.multiply(BigDecimal.valueOf(quantity));
            boolean debited = accountService.debitIfSufficient(totalCost);
            if (!debited) {
                order.setStatus(Order.OrderStatus.FAILED);
                Order savedFailed = orderRepository.save(order);
                log.info("BUY order failed due to insufficient funds: {} {} @ {}", quantity, tickerSymbol, effectivePrice);
                return savedFailed;
            }
            order.setStatus(Order.OrderStatus.COMPLETED);
            order.setCompletedDate(LocalDateTime.now());
            // Update stock volume
            stockService.updateStockVolume(tickerSymbol, quantity);
        } else if (orderType == Order.OrderType.SELL) {
            // Check if user has enough shares to sell
            if (stock.getVolume() < quantity) {
                order.setStatus(Order.OrderStatus.FAILED);
                Order savedFailed = orderRepository.save(order);
                log.info("SELL order failed due to insufficient shares: {} {}", quantity, tickerSymbol);
                return savedFailed;
            }
            
            order.setStatus(Order.OrderStatus.COMPLETED);
            order.setCompletedDate(LocalDateTime.now());
            
            // Update stock volume (negative for sell)
            stockService.updateStockVolume(tickerSymbol, -quantity);
            // Credit proceeds
            BigDecimal proceeds = effectivePrice.multiply(BigDecimal.valueOf(quantity));
            accountService.credit(proceeds);
        }

        Order saved = orderRepository.save(order);
        log.info("Order {} {} {} @ {} saved with status {}", orderType, quantity, tickerSymbol, price, saved.getStatus());
        return saved;
    }

    /**
     * Update order status
     */
    @Transactional
    public Order updateOrderStatus(Long orderId, Order.OrderStatus status) {
        Optional<Order> orderOpt = orderRepository.findById(orderId);
        if (orderOpt.isPresent()) {
            Order order = orderOpt.get();
            
            // Only allow updates for PENDING orders
            if (order.getStatus() == Order.OrderStatus.PENDING) {
                order.setStatus(status);
                if (status == Order.OrderStatus.COMPLETED) {
                    order.setCompletedDate(LocalDateTime.now());
                }
                return orderRepository.save(order);
            } else {
                throw new RuntimeException("Cannot update order with status: " + order.getStatus());
            }
        }
        throw new RuntimeException("Order not found with ID: " + orderId);
    }

    /**
     * Delete order (only if PENDING)
     */
    @Transactional
    public void deleteOrder(Long orderId) {
        Optional<Order> orderOpt = orderRepository.findById(orderId);
        if (orderOpt.isPresent()) {
            Order order = orderOpt.get();
            
            // Only allow deletion of PENDING orders
            if (order.getStatus() == Order.OrderStatus.PENDING) {
                orderRepository.delete(order);
            } else {
                throw new RuntimeException("Cannot delete order with status: " + order.getStatus());
            }
        } else {
            throw new RuntimeException("Order not found with ID: " + orderId);
        }
    }
}
