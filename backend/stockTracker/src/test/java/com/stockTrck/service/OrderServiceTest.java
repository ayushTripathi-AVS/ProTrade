package com.stockTrck.service;

import com.stockTrck.dto.StockPriceDTO;
import com.stockTrck.entity.Order;
import com.stockTrck.entity.Stock;
import com.stockTrck.repository.OrderRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

class OrderServiceTest {

    @Mock private OrderRepository orderRepository;
    @Mock private StockService stockService;
    @Mock private AccountService accountService;
    @Mock private MarketDataService marketDataService;

    @InjectMocks private OrderService orderService;

    @BeforeEach
    void setup() {
        MockitoAnnotations.openMocks(this);
    }

    private Stock mockStock(String ticker, long volume, BigDecimal currentPrice) {
        Stock s = new Stock();
        s.setTickerSymbol(ticker);
        s.setVolume(volume);
        s.setCurrentPrice(currentPrice);
        return s;
    }

    @Test
    @DisplayName("createOrder throws on invalid params")
    void invalidParams() {
        assertThrows(RuntimeException.class, () -> orderService.createOrder(null, Order.OrderType.BUY, 1L, new BigDecimal("1")));
        assertThrows(RuntimeException.class, () -> orderService.createOrder("aapl", Order.OrderType.BUY, 0L, new BigDecimal("1")));
    }

    @Test
    @DisplayName("BUY succeeds: debits, saves order completed, updates volume")
    void buySuccess() {
        when(stockService.createOrUpdateStock("aapl")).thenReturn(mockStock("aapl", 0, new BigDecimal("100")));
        when(marketDataService.getCurrentPrice("aapl")).thenReturn(new StockPriceDTO("aapl", "Apple", new BigDecimal("150"), "10:00:00", 1));
        when(accountService.debitIfSufficient(new BigDecimal("300"))).thenReturn(true);
        when(orderRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        Order o = orderService.createOrder("aapl", Order.OrderType.BUY, 2L, new BigDecimal("999"));

        assertThat(o.getStatus()).isEqualTo(Order.OrderStatus.COMPLETED);
        verify(stockService).updateStockVolume("aapl", 2L);
    }

    @Test
    @DisplayName("BUY fails when insufficient funds: order FAILED and no volume update")
    void buyInsufficientFunds() {
        when(stockService.createOrUpdateStock("aapl")).thenReturn(mockStock("aapl", 0, new BigDecimal("100")));
        when(marketDataService.getCurrentPrice("aapl")).thenReturn(new StockPriceDTO("aapl", "Apple", new BigDecimal("150"), "10:00:00", 1));
        when(accountService.debitIfSufficient(any())).thenReturn(false);
        when(orderRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        Order o = orderService.createOrder("aapl", Order.OrderType.BUY, 1L, new BigDecimal("150"));
        assertThat(o.getStatus()).isEqualTo(Order.OrderStatus.FAILED);
        verify(stockService, never()).updateStockVolume(anyString(), anyLong());
    }

    @Test
    @DisplayName("SELL fails when not enough shares")
    void sellInsufficientShares() {
        when(stockService.createOrUpdateStock("msft")).thenReturn(mockStock("msft", 1, new BigDecimal("200")));
        when(marketDataService.getCurrentPrice("msft")).thenReturn(new StockPriceDTO("msft", "MSFT", new BigDecimal("200"), "10:00:00", 1));
        when(orderRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        Order o = orderService.createOrder("msft", Order.OrderType.SELL, 2L, new BigDecimal("200"));
        assertThat(o.getStatus()).isEqualTo(Order.OrderStatus.FAILED);
        verify(accountService, never()).credit(any());
    }

    @Test
    @DisplayName("SELL succeeds: credits proceeds and reduces volume")
    void sellSuccess() {
        when(stockService.createOrUpdateStock("msft")).thenReturn(mockStock("msft", 5, new BigDecimal("200")));
        when(marketDataService.getCurrentPrice("msft")).thenReturn(new StockPriceDTO("msft", "MSFT", new BigDecimal("210"), "10:00:00", 1));
        when(orderRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        Order o = orderService.createOrder("msft", Order.OrderType.SELL, 3L, new BigDecimal("1"));
        assertThat(o.getStatus()).isEqualTo(Order.OrderStatus.COMPLETED);
        verify(stockService).updateStockVolume("msft", -3L);
        verify(accountService).credit(new BigDecimal("630"));
    }

    @Test
    @DisplayName("Validation: rejects invalid quantity and ticker")
    void validationRejects() {
        assertThrows(RuntimeException.class, () -> orderService.createOrder("", Order.OrderType.BUY, 1L, new BigDecimal("1")));
        assertThrows(RuntimeException.class, () -> orderService.createOrder("aapl", Order.OrderType.BUY, 0L, new BigDecimal("1")));
    }

    @Test
    @DisplayName("updateOrderStatus only for PENDING and sets completedDate when COMPLETED")
    void updateStatus() {
        Order pending = new Order("aapl", Order.OrderType.BUY, 1L, new BigDecimal("1"));
        pending.setStatus(Order.OrderStatus.PENDING);
        when(orderRepository.findById(1L)).thenReturn(java.util.Optional.of(pending));
        when(orderRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        Order updated = orderService.updateOrderStatus(1L, Order.OrderStatus.COMPLETED);
        assertThat(updated.getStatus()).isEqualTo(Order.OrderStatus.COMPLETED);
        assertThat(updated.getCompletedDate()).isNotNull();

        pending.setStatus(Order.OrderStatus.FAILED);
        when(orderRepository.findById(1L)).thenReturn(java.util.Optional.of(pending));
        assertThrows(RuntimeException.class, () -> orderService.updateOrderStatus(1L, Order.OrderStatus.COMPLETED));
    }

    @Test
    @DisplayName("deleteOrder deletes only when PENDING; otherwise throws")
    void deleteOrder() {
        Order pending = new Order("aapl", Order.OrderType.BUY, 1L, new BigDecimal("1"));
        pending.setStatus(Order.OrderStatus.PENDING);
        when(orderRepository.findById(2L)).thenReturn(java.util.Optional.of(pending));
        orderService.deleteOrder(2L);
        verify(orderRepository).delete(pending);

        Order completed = new Order("aapl", Order.OrderType.BUY, 1L, new BigDecimal("1"));
        completed.setStatus(Order.OrderStatus.COMPLETED);
        when(orderRepository.findById(3L)).thenReturn(java.util.Optional.of(completed));
        assertThrows(RuntimeException.class, () -> orderService.deleteOrder(3L));

        when(orderRepository.findById(99L)).thenReturn(java.util.Optional.empty());
        assertThrows(RuntimeException.class, () -> orderService.deleteOrder(99L));
    }
}


