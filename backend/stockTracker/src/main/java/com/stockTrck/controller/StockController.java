package com.stockTrck.controller;

import com.stockTrck.entity.Stock;
import com.stockTrck.entity.StockPriceHistory;
import com.stockTrck.service.StockService;
import com.stockTrck.service.NeuedaDataSyncService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;
import java.util.Map;
import java.util.HashMap;
import java.util.stream.Collectors;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@RestController
@RequestMapping("/api")
public class StockController {

    private static final Logger log = LoggerFactory.getLogger(StockController.class);

    private final StockService stockService;
    private final NeuedaDataSyncService neuedaDataSyncService;

    public StockController(StockService stockService, NeuedaDataSyncService neuedaDataSyncService) {
        this.stockService = stockService;
        this.neuedaDataSyncService = neuedaDataSyncService;
    }

    /**
     * Get all user-held stocks
     */
    @GetMapping("/stock")
    public ResponseEntity<List<Stock>> getAllStocks() {
        List<Stock> stocks = stockService.getAllStocks();
        return ResponseEntity.ok(stocks);
    }

    /**
     * Get full watchlist (all tracked stocks, including zero volume)
     */
    @GetMapping("/stock/watchlist")
    public ResponseEntity<List<Stock>> getWatchlist() {
        List<Stock> stocks = stockService.getAllTrackedStocks();
        return ResponseEntity.ok(stocks);
    }

    /**
     * Get stock by ID
     */
    @GetMapping("/stock/{id}")
    public ResponseEntity<Stock> getStockById(@PathVariable Long id) {
        Optional<Stock> stock = stockService.getStockById(id);
        return stock.map(ResponseEntity::ok)
                   .orElse(ResponseEntity.notFound().build());
    }

    /**
     * Get stock by ticker symbol
     */
    @GetMapping("/stock/symbol/{ticker}")
    public ResponseEntity<Stock> getStockByTicker(@PathVariable String ticker) {
        Optional<Stock> stock = stockService.getStockByTicker(ticker);
        return stock.map(ResponseEntity::ok)
                   .orElse(ResponseEntity.notFound().build());
    }

    /**
     * Get live market data for any symbol (from database)
     */
    @GetMapping("/stock/live/{ticker}")
    public ResponseEntity<java.util.Map<String, Object>> getLiveStockData(@PathVariable String ticker) {
        StockPriceHistory liveData = stockService.getLiveStockDataFromDatabase(ticker);
        if (liveData == null) {
            return ResponseEntity.notFound().build();
        }
        java.util.Map<String, Object> body = new java.util.HashMap<>();
        body.put("historyId", liveData.getHistoryId());
        body.put("symbol", liveData.getSymbol());
        body.put("companyName", liveData.getCompanyName());
        body.put("price", liveData.getPrice() != null ? liveData.getPrice().doubleValue() : 0.0d);
        body.put("periodNumber", liveData.getPeriodNumber());
        body.put("timeStamp", liveData.getTimeStamp() != null ? liveData.getTimeStamp().toString() : null);
        body.put("recordedAt", liveData.getRecordedAt() != null ? liveData.getRecordedAt().toString() : null);
        return ResponseEntity.ok(body);
    }

    /**
     * Get list of available symbols from database
     */
    @GetMapping("/stock/symbols")
    public ResponseEntity<List<String>> getAvailableSymbols() {
        try {
            List<String> symbols = stockService.getAvailableSymbolsFromDatabase();
            if (symbols == null || symbols.isEmpty()) {
                // Fallback to external API if database is empty
                symbols = stockService.getAvailableSymbols();
            }
            return ResponseEntity.ok(symbols);
        } catch (Exception e) {
            return ResponseEntity.ok(List.of());
        }
    }

    /**
     * Get marketplace data (latest prices for all symbols)
     */
    @GetMapping("/stock/marketplace")
    public ResponseEntity<List<Map<String, Object>>> getMarketplaceData() {
        try {
            List<StockPriceHistory> marketplaceData = neuedaDataSyncService.getLatestPricesForMarketplace();
            
            // If no marketplace data, try to get symbols and create basic marketplace entries
            if (marketplaceData == null || marketplaceData.isEmpty()) {
                List<String> availableSymbols = stockService.getAvailableSymbolsFromDatabase();
                if (availableSymbols == null || availableSymbols.isEmpty()) {
                    // Fallback to external API
                    availableSymbols = stockService.getAvailableSymbols();
                }
                
                // If still no symbols, use default popular symbols
                if (availableSymbols == null || availableSymbols.isEmpty()) {
                    availableSymbols = List.of("AAPL", "MSFT", "GOOGL", "AMZN", "TSLA", "NVDA", "META", "NFLX");
                }
                
                // Create basic marketplace entries with placeholder data
                List<Map<String, Object>> fallbackData = availableSymbols.stream()
                    .map(symbol -> {
                        Map<String, Object> entry = new HashMap<>();
                        entry.put("symbol", symbol);
                        entry.put("companyName", symbol);
                        entry.put("price", 0.0);
                        entry.put("periodNumber", 0L);
                        entry.put("timeStamp", "N/A");
                        entry.put("recordedAt", null);
                        return entry;
                    })
                    .collect(Collectors.toList());
                
                return ResponseEntity.ok(fallbackData);
            }
            
            // Convert StockPriceHistory to Map for consistent JSON structure
            List<Map<String, Object>> result = marketplaceData.stream()
                .map(history -> {
                    Map<String, Object> entry = new HashMap<>();
                    entry.put("symbol", history.getSymbol());
                    entry.put("companyName", history.getCompanyName());
                    entry.put("price", history.getPrice() != null ? history.getPrice().doubleValue() : 0.0);
                    entry.put("periodNumber", history.getPeriodNumber());
                    entry.put("timeStamp", history.getTimeStamp() != null ? history.getTimeStamp().toString() : "N/A");
                    entry.put("recordedAt", history.getRecordedAt() != null ? history.getRecordedAt().toString() : null);
                    return entry;
                })
                .collect(Collectors.toList());
            
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            // Return fallback data on any error
            List<String> fallbackSymbols = List.of("AAPL", "MSFT", "GOOGL", "AMZN", "TSLA", "NVDA", "META", "NFLX");
            List<Map<String, Object>> fallbackData = fallbackSymbols.stream()
                .map(symbol -> {
                    Map<String, Object> entry = new HashMap<>();
                    entry.put("symbol", symbol);
                    entry.put("companyName", symbol);
                    entry.put("price", 0.0);
                    entry.put("periodNumber", 0L);
                    entry.put("timeStamp", "N/A");
                    entry.put("recordedAt", null);
                    return entry;
                })
                .collect(Collectors.toList());
            
            return ResponseEntity.ok(fallbackData);
        }
    }

    /**
     * Create or update a stock (only when user actually holds it)
     */
    @PostMapping("/stock/{ticker}")
    public ResponseEntity<Stock> createOrUpdateStock(@PathVariable String ticker) {
        Stock stock = stockService.createOrUpdateStock(ticker);
        if (stock != null) {
            return ResponseEntity.ok(stock);
        } else {
            return ResponseEntity.badRequest().build();
        }
    }

    /**
     * Manually trigger price updates for user-held stocks
     */
    @PostMapping("/stock/update-prices")
    public ResponseEntity<String> updatePrices() {
        try {
            stockService.updateUserStockPrices();
            return ResponseEntity.ok("Stock prices updated successfully");
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body("Failed to update prices: " + e.getMessage());
        }
    }
    
    /**
     * Manually trigger marketplace data population
     */
    @PostMapping("/stock/populate-marketplace")
    public ResponseEntity<String> populateMarketplace() {
        try {
            // Trigger a sync of popular symbols to populate marketplace
            List<String> popularSymbols = List.of("AAPL", "MSFT", "GOOGL", "AMZN", "TSLA", "NVDA", "META", "NFLX");
            
            for (String symbol : popularSymbols) {
                try {
                    // This will create the symbol and fetch its price data
                    stockService.createOrUpdateStock(symbol);
                } catch (Exception e) {
                    // Continue with other symbols if one fails
                    log.warn("Failed to populate data for symbol {}: {}", symbol, e.getMessage());
                }
            }
            
            return ResponseEntity.ok("Marketplace data population triggered successfully");
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body("Failed to populate marketplace: " + e.getMessage());
        }
    }
    
    /**
     * Test external API connectivity
     */
    @GetMapping("/stock/test-external-api")
    public ResponseEntity<String> testExternalApi() {
        try {
            boolean isConnected = stockService.testExternalApiConnectivity();
            if (isConnected) {
                return ResponseEntity.ok("External API is accessible");
            } else {
                return ResponseEntity.status(503).body("External API is not accessible");
            }
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body("Error testing external API: " + e.getMessage());
        }
    }
}
