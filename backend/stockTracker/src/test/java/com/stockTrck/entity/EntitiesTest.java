package com.stockTrck.entity;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.LocalTime;

import static org.assertj.core.api.Assertions.assertThat;

class EntitiesTest {

    @Test
    @DisplayName("Stock entity comprehensive coverage")
    void stockEntity() {
        // Test default constructor
        Stock s = new Stock();
        assertThat(s.getCreatedAt()).isNotNull();
        assertThat(s.getLastUpdated()).isNotNull();
        
        // Test all setters and getters
        StockSymbol symbol = new StockSymbol("AAPL", "Apple Inc", 123L);
        s.setStockId(1L);
        s.setStockSymbol(symbol);
        s.setTickerSymbol("AAPL");
        s.setCompanyName("Apple Inc");
        s.setSector("Technology");
        s.setIndustry("Consumer Electronics");
        s.setCountry("US");
        s.setCurrentPrice(new BigDecimal("150.25"));
        s.setPreviousClose(new BigDecimal("148.50"));
        s.setVolume(1000L);
        LocalDateTime now = LocalDateTime.now();
        s.setLastUpdated(now);
        s.setCreatedAt(now);
        
        assertThat(s.getStockId()).isEqualTo(1L);
        assertThat(s.getStockSymbol()).isEqualTo(symbol);
        assertThat(s.getTickerSymbol()).isEqualTo("AAPL");
        assertThat(s.getCompanyName()).isEqualTo("Apple Inc");
        assertThat(s.getSector()).isEqualTo("Technology");
        assertThat(s.getIndustry()).isEqualTo("Consumer Electronics");
        assertThat(s.getCountry()).isEqualTo("US");
        assertThat(s.getCurrentPrice()).isEqualByComparingTo("150.25");
        assertThat(s.getPreviousClose()).isEqualByComparingTo("148.50");
        assertThat(s.getVolume()).isEqualTo(1000L);
        assertThat(s.getLastUpdated()).isEqualTo(now);
        assertThat(s.getCreatedAt()).isEqualTo(now);

        // Test parameterized constructor
        Stock s2 = new Stock("MSFT", "Microsoft Corporation");
        assertThat(s2.getTickerSymbol()).isEqualTo("MSFT");
        assertThat(s2.getCompanyName()).isEqualTo("Microsoft Corporation");
        assertThat(s2.getCreatedAt()).isNotNull();
        assertThat(s2.getLastUpdated()).isNotNull();
    }

    @Test
    @DisplayName("Order entity comprehensive coverage")
    void orderEntity() {
        // Test default constructor
        Order o = new Order();
        assertThat(o.getOrderDate()).isNotNull();
        assertThat(o.getStatus()).isEqualTo(Order.OrderStatus.PENDING);
        
        // Test parameterized constructor
        Order o2 = new Order("AAPL", Order.OrderType.BUY, 100L, new BigDecimal("150.00"));
        assertThat(o2.getTickerSymbol()).isEqualTo("AAPL");
        assertThat(o2.getOrderType()).isEqualTo(Order.OrderType.BUY);
        assertThat(o2.getQuantity()).isEqualTo(100L);
        assertThat(o2.getPrice()).isEqualByComparingTo("150.00");
        assertThat(o2.getOrderDate()).isNotNull();
        
        // Test all setters and getters
        LocalDateTime completedDate = LocalDateTime.now();
        o2.setOrderId(1L);
        o2.setTickerSymbol("MSFT");
        o2.setOrderType(Order.OrderType.SELL);
        o2.setQuantity(50L);
        o2.setPrice(new BigDecimal("200.00"));
        o2.setStatus(Order.OrderStatus.COMPLETED);
        o2.setOrderDate(completedDate);
        o2.setCompletedDate(completedDate);
        o2.setTotalAmount(new BigDecimal("10000.00"));
        
        assertThat(o2.getOrderId()).isEqualTo(1L);
        assertThat(o2.getTickerSymbol()).isEqualTo("MSFT");
        assertThat(o2.getOrderType()).isEqualTo(Order.OrderType.SELL);
        assertThat(o2.getQuantity()).isEqualTo(50L);
        assertThat(o2.getPrice()).isEqualByComparingTo("200.00");
        assertThat(o2.getStatus()).isEqualTo(Order.OrderStatus.COMPLETED);
        assertThat(o2.getOrderDate()).isEqualTo(completedDate);
        assertThat(o2.getCompletedDate()).isEqualTo(completedDate);
        assertThat(o2.getTotalAmount()).isEqualByComparingTo("10000.00");
    }

    @Test
    @DisplayName("StockSymbol entity comprehensive coverage")
    void stockSymbolEntity() {
        // Test default constructor
        StockSymbol ss = new StockSymbol();
        assertThat(ss.getCreatedAt()).isNotNull();
        assertThat(ss.getLastUpdated()).isNotNull();
        assertThat(ss.getIsActive()).isTrue();
        
        // Test parameterized constructor
        StockSymbol ss2 = new StockSymbol("AAPL", "Apple Inc", 123L);
        assertThat(ss2.getSymbol()).isEqualTo("AAPL");
        assertThat(ss2.getCompanyName()).isEqualTo("Apple Inc");
        assertThat(ss2.getNeuedaSymbolId()).isEqualTo(123L);
        assertThat(ss2.getCreatedAt()).isNotNull();
        assertThat(ss2.getLastUpdated()).isNotNull();
        
        // Test all setters and getters
        LocalDateTime now = LocalDateTime.now();
        ss2.setSymbolId(1L);
        ss2.setSymbol("MSFT");
        ss2.setCompanyName("Microsoft Corporation");
        ss2.setNeuedaSymbolId(456L);
        ss2.setIsActive(false);
        ss2.setCreatedAt(now);
        ss2.setLastUpdated(now);
        
        assertThat(ss2.getSymbolId()).isEqualTo(1L);
        assertThat(ss2.getSymbol()).isEqualTo("MSFT");
        assertThat(ss2.getCompanyName()).isEqualTo("Microsoft Corporation");
        assertThat(ss2.getNeuedaSymbolId()).isEqualTo(456L);
        assertThat(ss2.getIsActive()).isFalse();
        assertThat(ss2.getCreatedAt()).isEqualTo(now);
        assertThat(ss2.getLastUpdated()).isEqualTo(now);
    }

    @Test
    @DisplayName("Account entity comprehensive coverage")
    void accountEntity() {
        // Test default constructor
        Account a = new Account();
        assertThat(a.getAccountId()).isNull();
        assertThat(a.getCashBalance()).isNull();
        
        // Test parameterized constructor
        Account a2 = new Account(new BigDecimal("10000.00"));
        assertThat(a2.getCashBalance()).isEqualByComparingTo("10000.00");
        
        // Test all setters and getters
        a2.setAccountId(1L);
        a2.setCashBalance(new BigDecimal("15000.50"));
        
        assertThat(a2.getAccountId()).isEqualTo(1L);
        assertThat(a2.getCashBalance()).isEqualByComparingTo("15000.50");
    }

    @Test
    @DisplayName("StockPriceHistory entity comprehensive coverage")
    void stockPriceHistoryEntity() {
        // Test default constructor
        StockPriceHistory sph = new StockPriceHistory();
        assertThat(sph.getRecordedAt()).isNotNull();
        
        // Test parameterized constructor
        LocalTime timeStamp = LocalTime.of(10, 30);
        StockPriceHistory sph2 = new StockPriceHistory("AAPL", "Apple Inc", 
            new BigDecimal("150.25"), 1L, timeStamp);
        assertThat(sph2.getSymbol()).isEqualTo("AAPL");
        assertThat(sph2.getCompanyName()).isEqualTo("Apple Inc");
        assertThat(sph2.getPrice()).isEqualByComparingTo("150.25");
        assertThat(sph2.getPeriodNumber()).isEqualTo(1L);
        assertThat(sph2.getTimeStamp()).isEqualTo(timeStamp);
        assertThat(sph2.getRecordedAt()).isNotNull();
        
        // Test all setters and getters
        StockSymbol symbol = new StockSymbol("MSFT", "Microsoft", 456L);
        LocalDateTime recorded = LocalDateTime.now();
        
        sph2.setHistoryId(1L);
        sph2.setStockSymbol(symbol);
        sph2.setSymbol("MSFT");
        sph2.setCompanyName("Microsoft Corporation");
        sph2.setPrice(new BigDecimal("200.50"));
        sph2.setPeriodNumber(2L);
        sph2.setTimeStamp(LocalTime.of(14, 15));
        sph2.setRecordedAt(recorded);
        
        assertThat(sph2.getHistoryId()).isEqualTo(1L);
        assertThat(sph2.getStockSymbol()).isEqualTo(symbol);
        assertThat(sph2.getSymbol()).isEqualTo("MSFT");
        assertThat(sph2.getCompanyName()).isEqualTo("Microsoft Corporation");
        assertThat(sph2.getPrice()).isEqualByComparingTo("200.50");
        assertThat(sph2.getPeriodNumber()).isEqualTo(2L);
        assertThat(sph2.getTimeStamp()).isEqualTo(LocalTime.of(14, 15));
        assertThat(sph2.getRecordedAt()).isEqualTo(recorded);
    }
}


