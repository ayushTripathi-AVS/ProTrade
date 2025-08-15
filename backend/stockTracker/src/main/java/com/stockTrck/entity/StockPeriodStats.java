package com.stockTrck.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalTime;
import java.time.LocalDateTime;

@Entity
@Table(name = "stock_period_stats")
public class StockPeriodStats {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "stats_id")
    private Long statsId;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "symbol_id", nullable = false)
    private StockSymbol stockSymbol;
    
    @Column(name = "symbol", nullable = false, length = 20)
    private String symbol;
    
    @Column(name = "period_number", nullable = false)
    private Long periodNumber;
    
    @Column(name = "opening_price", precision = 10, scale = 4)
    private BigDecimal openingPrice;
    
    @Column(name = "closing_price", precision = 10, scale = 4)
    private BigDecimal closingPrice;
    
    @Column(name = "max_price", precision = 10, scale = 4)
    private BigDecimal maxPrice;
    
    @Column(name = "min_price", precision = 10, scale = 4)
    private BigDecimal minPrice;
    
    @Column(name = "period_start_time")
    private LocalTime periodStartTime;
    
    @Column(name = "period_end_time")
    private LocalTime periodEndTime;
    
    @Column(name = "recorded_at")
    private LocalDateTime recordedAt;
    
    // Default constructor
    public StockPeriodStats() {
        this.recordedAt = LocalDateTime.now();
    }
    
    // Constructor with required fields
    public StockPeriodStats(String symbol, Long periodNumber) {
        this();
        this.symbol = symbol;
        this.periodNumber = periodNumber;
    }
    
    // Getters and Setters
    public Long getStatsId() {
        return statsId;
    }
    
    public void setStatsId(Long statsId) {
        this.statsId = statsId;
    }
    
    public StockSymbol getStockSymbol() {
        return stockSymbol;
    }
    
    public void setStockSymbol(StockSymbol stockSymbol) {
        this.stockSymbol = stockSymbol;
    }
    
    public String getSymbol() {
        return symbol;
    }
    
    public void setSymbol(String symbol) {
        this.symbol = symbol;
    }
    
    public Long getPeriodNumber() {
        return periodNumber;
    }
    
    public void setPeriodNumber(Long periodNumber) {
        this.periodNumber = periodNumber;
    }
    
    public BigDecimal getOpeningPrice() {
        return openingPrice;
    }
    
    public void setOpeningPrice(BigDecimal openingPrice) {
        this.openingPrice = openingPrice;
    }
    
    public BigDecimal getClosingPrice() {
        return closingPrice;
    }
    
    public void setClosingPrice(BigDecimal closingPrice) {
        this.closingPrice = closingPrice;
    }
    
    public BigDecimal getMaxPrice() {
        return maxPrice;
    }
    
    public void setMaxPrice(BigDecimal maxPrice) {
        this.maxPrice = maxPrice;
    }
    
    public BigDecimal getMinPrice() {
        return minPrice;
    }
    
    public void setMinPrice(BigDecimal minPrice) {
        this.minPrice = minPrice;
    }
    
    public LocalTime getPeriodStartTime() {
        return periodStartTime;
    }
    
    public void setPeriodStartTime(LocalTime periodStartTime) {
        this.periodStartTime = periodStartTime;
    }
    
    public LocalTime getPeriodEndTime() {
        return periodEndTime;
    }
    
    public void setPeriodEndTime(LocalTime periodEndTime) {
        this.periodEndTime = periodEndTime;
    }
    
    public LocalDateTime getRecordedAt() {
        return recordedAt;
    }
    
    public void setRecordedAt(LocalDateTime recordedAt) {
        this.recordedAt = recordedAt;
    }
}
