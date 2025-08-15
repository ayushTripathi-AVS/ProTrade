package com.stockTrck.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@Entity
@Table(name = "stock_symbol")
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
public class StockSymbol {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "symbol_id")
    private Long symbolId;
    
    @Column(name = "symbol", nullable = false, unique = true, length = 20)
    private String symbol;
    
    @Column(name = "company_name", nullable = false, length = 255)
    private String companyName;
    
    @Column(name = "neueda_symbol_id")
    private Long neuedaSymbolId;
    
    @Column(name = "is_active")
    private Boolean isActive = true;
    
    @Column(name = "created_at")
    private LocalDateTime createdAt;
    
    @Column(name = "last_updated")
    private LocalDateTime lastUpdated;
    
    // Default constructor
    public StockSymbol() {
        this.createdAt = LocalDateTime.now();
        this.lastUpdated = LocalDateTime.now();
    }
    
    // Constructor with required fields
    public StockSymbol(String symbol, String companyName, Long neuedaSymbolId) {
        this();
        this.symbol = symbol;
        this.companyName = companyName;
        this.neuedaSymbolId = neuedaSymbolId;
    }
    
    // Getters and Setters
    public Long getSymbolId() {
        return symbolId;
    }
    
    public void setSymbolId(Long symbolId) {
        this.symbolId = symbolId;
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
    
    public Long getNeuedaSymbolId() {
        return neuedaSymbolId;
    }
    
    public void setNeuedaSymbolId(Long neuedaSymbolId) {
        this.neuedaSymbolId = neuedaSymbolId;
    }
    
    public Boolean getIsActive() {
        return isActive;
    }
    
    public void setIsActive(Boolean isActive) {
        this.isActive = isActive;
    }
    
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
    
    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
    
    public LocalDateTime getLastUpdated() {
        return lastUpdated;
    }
    
    public void setLastUpdated(LocalDateTime lastUpdated) {
        this.lastUpdated = lastUpdated;
    }
    
    @PreUpdate
    public void preUpdate() {
        this.lastUpdated = LocalDateTime.now();
    }
}
