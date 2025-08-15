package com.stockTrck.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalTime;
import java.time.LocalDateTime;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@Entity
@Table(name = "stock_price_history")
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
public class StockPriceHistory {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "history_id")
    private Long historyId;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "symbol_id", nullable = false)
    @JsonIgnore
    private StockSymbol stockSymbol;
    
    @Column(name = "symbol", nullable = false, length = 20)
    private String symbol;
    
    @Column(name = "company_name", length = 255)
    private String companyName;
    
    @Column(name = "price", nullable = false, precision = 10, scale = 4)
    private BigDecimal price;
    
    @Column(name = "period_number")
    private Long periodNumber;
    
    @Column(name = "time_stamp")
    private LocalTime timeStamp;
    
    @Column(name = "recorded_at")
    private LocalDateTime recordedAt;
    
    // Default constructor
    public StockPriceHistory() {
        this.recordedAt = LocalDateTime.now();
    }
    
    // Constructor with required fields
    public StockPriceHistory(String symbol, String companyName, BigDecimal price, Long periodNumber, LocalTime timeStamp) {
        this();
        this.symbol = symbol;
        this.companyName = companyName;
        this.price = price;
        this.periodNumber = periodNumber;
        this.timeStamp = timeStamp;
    }
    
    // Getters and Setters
    public Long getHistoryId() {
        return historyId;
    }
    
    public void setHistoryId(Long historyId) {
        this.historyId = historyId;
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
    
    public String getCompanyName() {
        return companyName;
    }
    
    public void setCompanyName(String companyName) {
        this.companyName = companyName;
    }
    
    public BigDecimal getPrice() {
        return price;
    }
    
    public void setPrice(BigDecimal price) {
        this.price = price;
    }
    
    public Long getPeriodNumber() {
        return periodNumber;
    }
    
    public void setPeriodNumber(Long periodNumber) {
        this.periodNumber = periodNumber;
    }
    
    public LocalTime getTimeStamp() {
        return timeStamp;
    }
    
    public void setTimeStamp(LocalTime timeStamp) {
        this.timeStamp = timeStamp;
    }
    
    public LocalDateTime getRecordedAt() {
        return recordedAt;
    }
    
    public void setRecordedAt(LocalDateTime recordedAt) {
        this.recordedAt = recordedAt;
    }
}
