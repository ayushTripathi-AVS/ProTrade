package com.stockTrck.controller;

import com.stockTrck.entity.Order;
import com.stockTrck.service.OrderService;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api")
@Validated
public class OrderController {

    private static final Logger log = LoggerFactory.getLogger(OrderController.class);

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    /**
     * Get all orders
     */
    @GetMapping("/order")
    public ResponseEntity<List<Order>> getAllOrders() {
        log.debug("Fetching all orders");
        List<Order> orders = orderService.getAllOrders();
        log.info("Retrieved {} orders", orders.size());
        return ResponseEntity.ok(orders);
    }

    /**
     * Get order by ID
     */
    @GetMapping("/order/{id}")
    public ResponseEntity<Order> getOrderById(@PathVariable Long id) {
        log.debug("Fetching order with id: {}", id);
        Optional<Order> order = orderService.getOrderById(id);
        if (order.isPresent()) {
            log.debug("Order found: {}", id);
            return ResponseEntity.ok(order.get());
        } else {
            log.warn("Order not found with id: {}", id);
            return ResponseEntity.notFound().build();
        }
    }

    /**
     * Get orders by ticker symbol
     */
    @GetMapping("/order/ticker/{ticker}")
    public ResponseEntity<List<Order>> getOrdersByTicker(@PathVariable String ticker) {
        log.debug("Fetching orders for ticker: {}", ticker);
        List<Order> orders = orderService.getOrdersByTicker(ticker);
        log.info("Retrieved {} orders for ticker: {}", orders.size(), ticker);
        return ResponseEntity.ok(orders);
    }

    /**
     * Get orders by status
     */
    @GetMapping("/order/status/{status}")
    public ResponseEntity<List<Order>> getOrdersByStatus(@PathVariable String status) {
        log.debug("Fetching orders with status: {}", status);
        try {
            Order.OrderStatus orderStatus = Order.OrderStatus.valueOf(status.toUpperCase());
            List<Order> orders = orderService.getOrdersByStatus(orderStatus);
            log.info("Retrieved {} orders with status: {}", orders.size(), status);
            return ResponseEntity.ok(orders);
        } catch (IllegalArgumentException e) {
            log.warn("Invalid order status requested: {}", status);
            return ResponseEntity.badRequest().build();
        }
    }

    /**
     * Create a new order
     */
    @PostMapping("/order")
    public ResponseEntity<Order> createOrder(@RequestBody OrderRequest request) {
        log.info("Creating new order: {} {} shares of {} at ${}", 
                request.getOrderType(), request.getQuantity(), request.getTickerSymbol(), request.getPrice());
        try {
            Order.OrderType orderType = Order.OrderType.valueOf(request.getOrderType().toUpperCase());
            Order order = orderService.createOrder(
                request.getTickerSymbol(),
                orderType,
                request.getQuantity(),
                request.getPrice()
            );
            log.info("Order created successfully with ID: {} and status: {}", order.getOrderId(), order.getStatus());
            return ResponseEntity.ok(order);
        } catch (Exception e) {
            log.error("Failed to create order for {} {} shares of {}: {}", 
                     request.getOrderType(), request.getQuantity(), request.getTickerSymbol(), e.getMessage());
            return ResponseEntity.badRequest().build();
        }
    }

    /**
     * Update order status
     */
    @PutMapping("/order/{id}/status")
    public ResponseEntity<Order> updateOrderStatus(
            @PathVariable Long id,
            @RequestBody StatusUpdateRequest request) {
        try {
            Order.OrderStatus status = Order.OrderStatus.valueOf(request.getStatus().toUpperCase());
            Order order = orderService.updateOrderStatus(id, status);
            return ResponseEntity.ok(order);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }

    /**
     * Delete order
     */
    @DeleteMapping("/order/{id}")
    public ResponseEntity<Void> deleteOrder(@PathVariable Long id) {
        try {
            orderService.deleteOrder(id);
            return ResponseEntity.ok().build();
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }

    // Request DTOs
    public static class OrderRequest {
        @NotBlank
        private String tickerSymbol;
        @NotBlank
        private String orderType;
        @NotNull @Min(1)
        private Long quantity;
        @NotNull
        private BigDecimal price;

        // Getters and Setters
        public String getTickerSymbol() { return tickerSymbol; }
        public void setTickerSymbol(String tickerSymbol) { this.tickerSymbol = tickerSymbol; }
        
        public String getOrderType() { return orderType; }
        public void setOrderType(String orderType) { this.orderType = orderType; }
        
        public Long getQuantity() { return quantity; }
        public void setQuantity(Long quantity) { this.quantity = quantity; }
        
        public BigDecimal getPrice() { return price; }
        public void setPrice(BigDecimal price) { this.price = price; }
    }

    public static class StatusUpdateRequest {
        private String status;

        public String getStatus() { return status; }
        public void setStatus(String status) { this.status = status; }
    }
}
