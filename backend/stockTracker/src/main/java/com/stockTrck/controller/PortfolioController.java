package com.stockTrck.controller;

import com.stockTrck.entity.Stock;
import com.stockTrck.service.AccountService;
import com.stockTrck.service.StockService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api")
public class PortfolioController {

    private static final Logger log = LoggerFactory.getLogger(PortfolioController.class);

    private final StockService stockService;
    private final AccountService accountService;

    public PortfolioController(StockService stockService, AccountService accountService) {
        this.stockService = stockService;
        this.accountService = accountService;
    }

    @GetMapping("/portfolio")
    public ResponseEntity<Map<String, Object>> getPortfolioData() {
        log.debug("Fetching portfolio data");
        try {
            List<Stock> stocks = stockService.getAllStocks(); // already owned only (volume>0)
            
            // Calculate portfolio metrics
            BigDecimal totalValue = BigDecimal.ZERO;
            BigDecimal totalInvested = BigDecimal.ZERO;
            BigDecimal dailyGain = BigDecimal.ZERO;
            
            for (Stock stock : stocks) {
                BigDecimal currentPrice = stock.getCurrentPrice() != null ? stock.getCurrentPrice() : BigDecimal.ZERO;
                BigDecimal previousClose = stock.getPreviousClose() != null ? stock.getPreviousClose() : currentPrice;
                BigDecimal volume = stock.getVolume() != null ? BigDecimal.valueOf(stock.getVolume()) : BigDecimal.ZERO;
                
                BigDecimal stockValue = currentPrice.multiply(volume);
                BigDecimal stockInvested = previousClose.multiply(volume);
                BigDecimal stockDailyGain = currentPrice.subtract(previousClose).multiply(volume);
                
                totalValue = totalValue.add(stockValue);
                totalInvested = totalInvested.add(stockInvested);
                dailyGain = dailyGain.add(stockDailyGain);
            }
            
            BigDecimal totalGain = totalValue.subtract(totalInvested);
            BigDecimal totalGainPercent = totalInvested.compareTo(BigDecimal.ZERO) > 0 
                ? totalGain.divide(totalInvested, 4, RoundingMode.HALF_UP).multiply(BigDecimal.valueOf(100))
                : BigDecimal.ZERO;
            BigDecimal dailyGainPercent = totalInvested.compareTo(BigDecimal.ZERO) > 0 
                ? dailyGain.divide(totalInvested, 4, RoundingMode.HALF_UP).multiply(BigDecimal.valueOf(100))
                : BigDecimal.ZERO;
            
            Map<String, Object> portfolioData = new HashMap<>();
            portfolioData.put("totalValue", totalValue.doubleValue());
            portfolioData.put("totalInvested", totalInvested.doubleValue());
            portfolioData.put("totalGain", totalGain.doubleValue());
            portfolioData.put("totalGainPercent", totalGainPercent.doubleValue());
            portfolioData.put("dailyGain", dailyGain.doubleValue());
            portfolioData.put("dailyGainPercent", dailyGainPercent.doubleValue());
            portfolioData.put("totalStocks", stocks.size());
            var cb = accountService.getOrCreateDefaultAccount().getCashBalance();
            portfolioData.put("cashBalance", cb != null ? cb.doubleValue() : 0.0d);
            // Add cash balance if account feature present
            // portfolioData.put("cashBalance", accountService.getOrCreateDefaultAccount().getCashBalance());
            
            log.info("Portfolio data retrieved successfully with {} stocks", stocks.size());
            return ResponseEntity.ok(portfolioData);
        } catch (Exception e) {
            log.error("Error retrieving portfolio data", e);
            return ResponseEntity.internalServerError().build();
        }
    }

    @GetMapping("/portfolio/holdings")
    public ResponseEntity<List<Map<String, Object>>> getHoldings() {
        log.debug("Fetching portfolio holdings");
        try {
            List<Stock> stocks = stockService.getAllStocks();
            
            List<Map<String, Object>> holdings = stocks.stream()
                .map(stock -> {
                    Map<String, Object> holding = new HashMap<>();
                    holding.put("stockId", stock.getStockId());
                    holding.put("symbol", stock.getTickerSymbol());
                    holding.put("companyName", stock.getCompanyName());
                    holding.put("shares", stock.getVolume() != null ? stock.getVolume() : 0);
                    holding.put("avgPrice", stock.getPreviousClose() != null ? stock.getPreviousClose() : stock.getCurrentPrice());
                    holding.put("currentPrice", stock.getCurrentPrice());
                    
                    BigDecimal currentPrice = stock.getCurrentPrice() != null ? stock.getCurrentPrice() : BigDecimal.ZERO;
                    BigDecimal avgPrice = stock.getPreviousClose() != null ? stock.getPreviousClose() : currentPrice;
                    BigDecimal volume = stock.getVolume() != null ? BigDecimal.valueOf(stock.getVolume()) : BigDecimal.ZERO;
                    
                    BigDecimal marketValue = currentPrice.multiply(volume);
                    BigDecimal gainLoss = currentPrice.subtract(avgPrice).multiply(volume);
                    BigDecimal gainLossPercent = avgPrice.compareTo(BigDecimal.ZERO) > 0 
                        ? currentPrice.subtract(avgPrice).divide(avgPrice, 4, RoundingMode.HALF_UP).multiply(BigDecimal.valueOf(100))
                        : BigDecimal.ZERO;
                    
                    holding.put("marketValue", marketValue);
                    holding.put("gainLoss", gainLoss);
                    holding.put("gainLossPercent", gainLossPercent);
                    
                    return holding;
                })
                .collect(Collectors.toList());
            
            log.info("Retrieved {} portfolio holdings", holdings.size());
            return ResponseEntity.ok(holdings);
        } catch (Exception e) {
            log.error("Error retrieving portfolio holdings", e);
            return ResponseEntity.internalServerError().build();
        }
    }
}
