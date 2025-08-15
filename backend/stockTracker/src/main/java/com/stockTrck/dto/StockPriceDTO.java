package com.stockTrck.dto;

import java.math.BigDecimal;

public class StockPriceDTO {
    private String symbol;
    private String companyName;
    private BigDecimal price;
    private String timeStamp;
    private Integer periodNumber;
    
    public StockPriceDTO() {}
    
    public StockPriceDTO(String symbol, String companyName, BigDecimal price, String timeStamp, Integer periodNumber) {
        this.symbol = symbol;
        this.companyName = companyName;
        this.price = price;
        this.timeStamp = timeStamp;
        this.periodNumber = periodNumber;
    }
    
    // Getters and Setters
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
    
    public String getTimeStamp() {
        return timeStamp;
    }
    
    public void setTimeStamp(String timeStamp) {
        this.timeStamp = timeStamp;
    }
    
    public Integer getPeriodNumber() {
        return periodNumber;
    }
    
    public void setPeriodNumber(Integer periodNumber) {
        this.periodNumber = periodNumber;
    }
}
