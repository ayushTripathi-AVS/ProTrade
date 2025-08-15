package com.stockTrck.service;

import com.stockTrck.dto.StockPriceDTO;
import com.stockTrck.entity.StockPriceHistory;
import com.stockTrck.entity.StockSymbol;
import com.stockTrck.repository.StockPriceHistoryRepository;
import com.stockTrck.repository.StockSymbolRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import jakarta.annotation.PostConstruct;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;

@Service
public class NeuedaDataSyncService {
    
    private static final Logger log = LoggerFactory.getLogger(NeuedaDataSyncService.class);
    private static final DateTimeFormatter TIME_FORMATTER = DateTimeFormatter.ofPattern("HH:mm:ss");
    
    @Autowired
    private MarketDataService marketDataService;
    
    @Autowired
    private StockSymbolRepository stockSymbolRepository;
    
    @Autowired
    private StockPriceHistoryRepository stockPriceHistoryRepository;
    
    // Removed unused StockPeriodStatsRepository

    // Concurrency controls for syncing to avoid exhausting DB connection pool
    private static final int SYNC_CONCURRENCY = Math.max(4, Runtime.getRuntime().availableProcessors());
    private static final int SYNC_BATCH_SIZE = 100;
    private final java.util.concurrent.ExecutorService syncExecutor = java.util.concurrent.Executors.newFixedThreadPool(SYNC_CONCURRENCY);

    // Limit symbols per cycle to reduce DB load; rotate through full set over time
    @Value("${marketplace.symbol.limit:200}")
    private int symbolCycleLimit;
    @Value("${marketplace.fetch.limit:200}")
    private int marketplaceFetchLimit;
    private final java.util.concurrent.atomic.AtomicInteger syncOffset = new java.util.concurrent.atomic.AtomicInteger(0);
    
    /**
     * Initialize data on startup
     */
    @Value("${app.init.sync.enabled:true}")
    private boolean initSyncEnabled;

    @PostConstruct
    public void initializeData() {
        log.info("Starting initial data sync from Neueda API...");
        try {
            if (initSyncEnabled) {
                // Run initial sync asynchronously to avoid blocking startup
                java.util.concurrent.CompletableFuture.runAsync(this::syncAllStockData, syncExecutor);
            } else {
                log.info("Initial sync disabled via configuration");
            }
            log.info("Initial data sync completed successfully");
        } catch (Exception e) {
            log.error("Failed to complete initial data sync", e);
        }
    }
    
    /**
     * Sync all stock data every 30 seconds
     */
    @Scheduled(fixedRateString = "${stocks.update-ms:40000}") // default 40 seconds
    public void syncStockDataPeriodically() {
        log.debug("Starting periodic stock data sync...");
        try {
            syncAllStockData();
            log.debug("Periodic stock data sync completed");
        } catch (Exception e) {
            log.error("Failed to complete periodic stock data sync", e);
        }
    }
    
    /**
     * Sync all stock data from Neueda API
     */
    public void syncAllStockData() {
        try {
            // Step 1: Sync stock symbols
            List<String> symbols = marketDataService.getSymbolList();
            if (symbols == null || symbols.isEmpty()) {
                log.warn("No symbols received from Neueda API");
                return;
            }
            
            log.info("Syncing data for {} symbols", symbols.size());
            
            // Step 2: choose a rotating window of symbols for this cycle
            int limit = Math.max(1, Math.min(symbolCycleLimit, symbols.size()));
            int offset = Math.floorMod(syncOffset.getAndAdd(limit), symbols.size());
            java.util.List<String> cycleSymbols = new java.util.ArrayList<>(limit);
            for (int i = 0; i < limit; i++) {
                cycleSymbols.add(symbols.get((offset + i) % symbols.size()));
            }
            log.debug("Cycle window: offset={} size={}", offset, limit);

            // Step 3: Process window in bounded parallel batches to avoid DB pool exhaustion
            for (int start = 0; start < cycleSymbols.size(); start += SYNC_BATCH_SIZE) {
                int end = Math.min(start + SYNC_BATCH_SIZE, symbols.size());
                List<String> batch = cycleSymbols.subList(start, end);

                List<CompletableFuture<Void>> futures = batch.stream()
                    .map(symbol -> CompletableFuture.runAsync(() -> syncStockData(symbol), syncExecutor))
                    .toList();

                // Wait for batch to complete with timeout per batch
                CompletableFuture.allOf(futures.toArray(new CompletableFuture[0]))
                    .get(60, TimeUnit.SECONDS);
            }

            log.info("Successfully synced data for all symbols");
            
        } catch (Exception e) {
            log.error("Error syncing stock data", e);
        }
    }
    
    /**
     * Sync data for a specific stock symbol
     */
    @Transactional
    public void syncStockData(String symbol) {
        try {
            // Normalize to uppercase for consistency in DB
            String normalized = symbol != null ? symbol.toLowerCase() : null;

            // Step 1: Ensure stock symbol exists in database
            StockSymbol stockSymbol = ensureStockSymbolExists(normalized);
            if (stockSymbol == null) {
                log.warn("Failed to ensure stock symbol exists for: {}", normalized);
                return;
            }
            
            // Step 2: Get current price data
            StockPriceDTO priceData = marketDataService.getCurrentPrice(normalized);
            if (priceData != null) {
                saveStockPriceHistory(stockSymbol, priceData);
            }
            
            // Step 3: Get period statistics if available
            if (priceData != null && priceData.getPeriodNumber() != null) {
                try {
                    syncPeriodStats(stockSymbol, priceData.getPeriodNumber());
                } catch (Exception e) {
                    log.debug("Failed to sync period stats for {}: {}", normalized, e.getMessage());
                }
            }
            
        } catch (Exception e) {
            log.error("Error syncing data for symbol {}: {}", symbol, e.getMessage());
        }
    }
    
    /**
     * Ensure stock symbol exists in database, create if not
     */
    private StockSymbol ensureStockSymbolExists(String symbol) {
        try {
            java.util.Optional<StockSymbol> existingSymbol = stockSymbolRepository.findBySymbol(symbol);
            if (existingSymbol.isPresent()) {
                return existingSymbol.get();
            }
            
            // Get symbol details from Neueda API
            java.util.Map<String, Object> symbolDetails = marketDataService.getSymbolDetails(symbol);
            if (symbolDetails != null) {
                // Parse symbol details and create new StockSymbol
                StockSymbol newSymbol = new StockSymbol();
                newSymbol.setSymbol(symbol);
                newSymbol.setCompanyName(symbol); // Default to symbol if company name not available
                newSymbol.setIsActive(true);
                
                // Try to extract company name from API response
                Object companyName = symbolDetails.get("companyName");
                if (companyName instanceof String) {
                    newSymbol.setCompanyName((String) companyName);
                }
                Object neuedaId = symbolDetails.get("symbolID");
                if (neuedaId instanceof Number) {
                    newSymbol.setNeuedaSymbolId(((Number) neuedaId).longValue());
                }
                
                return stockSymbolRepository.save(newSymbol);
            }
            
        } catch (Exception e) {
            log.error("Error ensuring stock symbol exists for {}: {}", symbol, e.getMessage());
        }
        return null;
    }
    
    /**
     * Save stock price history
     */
    private void saveStockPriceHistory(StockSymbol stockSymbol, StockPriceDTO priceData) {
        try {
            StockPriceHistory history = new StockPriceHistory();
            history.setStockSymbol(stockSymbol);
            history.setSymbol(stockSymbol.getSymbol());
            history.setCompanyName(stockSymbol.getCompanyName());
            history.setPrice(priceData.getPrice());
            history.setPeriodNumber(priceData.getPeriodNumber() != null ? priceData.getPeriodNumber().longValue() : null);
            
            if (priceData.getTimeStamp() != null) {
                try {
                    history.setTimeStamp(LocalTime.parse(priceData.getTimeStamp(), TIME_FORMATTER));
                } catch (Exception e) {
                    log.debug("Failed to parse timestamp: {}", priceData.getTimeStamp());
                }
            }
            
            stockPriceHistoryRepository.save(history);
            
        } catch (Exception e) {
            log.error("Error saving stock price history for {}: {}", stockSymbol.getSymbol(), e.getMessage());
        }
    }
    
    /**
     * Sync period statistics for a symbol
     */
    private void syncPeriodStats(StockSymbol stockSymbol, Integer periodNumber) {
        try {
            // This would call the GetOpenCloseMinMaxForSymbolAndPeriodNumber endpoint
            // For now, we'll skip this as it requires additional API endpoint implementation
            log.debug("Period stats sync not yet implemented for symbol: {}", stockSymbol.getSymbol());
            
        } catch (Exception e) {
            log.error("Error syncing period stats for {}: {}", stockSymbol.getSymbol(), e.getMessage());
        }
    }
    
    /**
     * Get latest price data for marketplace display
     */
    @Transactional(readOnly = true)
    public List<StockPriceHistory> getLatestPricesForMarketplace() {
        try {
            List<StockPriceHistory> all = stockPriceHistoryRepository.findLatestPricesForAllSymbols();
            if (all == null || all.isEmpty()) {
                return java.util.List.of();
            }
            if (all.size() <= marketplaceFetchLimit) {
                return all;
            }
            // Return a rotating window to balance load
            int offset = Math.floorMod(syncOffset.get(), all.size());
            java.util.List<StockPriceHistory> result = new java.util.ArrayList<>(marketplaceFetchLimit);
            for (int i = 0; i < marketplaceFetchLimit; i++) {
                result.add(all.get((offset + i) % all.size()));
            }
            return result;
        } catch (Exception e) {
            log.error("Error getting latest prices for marketplace", e);
            return List.of();
        }
    }
}
