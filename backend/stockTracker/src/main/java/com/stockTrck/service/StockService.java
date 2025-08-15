package com.stockTrck.service;

import com.stockTrck.dto.StockPriceDTO;
import com.stockTrck.entity.Stock;
import com.stockTrck.repository.StockRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import com.stockTrck.entity.StockPriceHistory;
import com.stockTrck.repository.StockPriceHistoryRepository;

@Service
public class StockService {

    private static final Logger log = LoggerFactory.getLogger(StockService.class);

    private final StockRepository stockRepository;
    private final MarketDataService marketDataService;
    private final com.stockTrck.repository.StockSymbolRepository stockSymbolRepository;
    private final StockPriceHistoryRepository stockPriceHistoryRepository;

    public StockService(StockRepository stockRepository, MarketDataService marketDataService,
                        com.stockTrck.repository.StockSymbolRepository stockSymbolRepository,
                        StockPriceHistoryRepository stockPriceHistoryRepository) {
        this.stockRepository = stockRepository;
        this.marketDataService = marketDataService;
        this.stockSymbolRepository = stockSymbolRepository;
        this.stockPriceHistoryRepository = stockPriceHistoryRepository;
    }

    /**
     * Get all user-held stocks
     */
    public List<Stock> getAllStocks() {
        return stockRepository.findByVolumeGreaterThan(0L);
    }

    /**
     * Get all tracked stocks (including those with zero volume added to watchlist)
     */
    public List<Stock> getAllTrackedStocks() {
        return stockRepository.findAll();
    }

    /**
     * Get stock by ID
     */
    public Optional<Stock> getStockById(Long id) {
        return stockRepository.findById(id);
    }

    /**
     * Get stock by ticker symbol
     */
    public Optional<Stock> getStockByTicker(String ticker) {
        return stockRepository.findByTickerSymbolIgnoreCase(ticker);
    }

    /**
     * Create or update a stock (only when user actually holds it)
     */
    public Stock createOrUpdateStock(String tickerSymbol) {
        String normalized = tickerSymbol != null ? tickerSymbol.toLowerCase() : null;
        Optional<Stock> existingStock = stockRepository.findByTickerSymbolIgnoreCase(normalized);
        
        if (existingStock.isPresent()) {
            // Update existing stock with live data
            Stock stock = existingStock.get();
            try {
                StockPriceDTO marketData = marketDataService.getCurrentPrice(normalized);
                if (marketData != null) {
                    stock.setPreviousClose(stock.getCurrentPrice());
                    stock.setCurrentPrice(marketData.getPrice());
                    stock.setLastUpdated(LocalDateTime.now());
                    return stockRepository.save(stock);
                }
            } catch (Exception e) {
                log.warn("Failed to update price for {}: {}", tickerSymbol, e.getMessage());
            }
            return stock;
        } else {
            // Create new stock only if user is buying it
            try {
                StockPriceDTO marketData = marketDataService.getCurrentPrice(normalized);
                if (marketData != null) {
                    Stock newStock = new Stock();
                    newStock.setTickerSymbol(normalized);
                    newStock.setCompanyName(marketData.getCompanyName());
                    newStock.setCurrentPrice(marketData.getPrice());
                    newStock.setPreviousClose(marketData.getPrice()); // Same as current for new stock
                    newStock.setVolume(0L); // User hasn't bought any yet
                    newStock.setLastUpdated(LocalDateTime.now());

                    // Ensure StockSymbol exists and set relation (required FK)
                    var symbolOpt = stockSymbolRepository.findBySymbol(normalized);
                    com.stockTrck.entity.StockSymbol symbolEntity = symbolOpt.orElseGet(() -> {
                        com.stockTrck.entity.StockSymbol s = new com.stockTrck.entity.StockSymbol();
                        s.setSymbol(normalized);
                        s.setCompanyName(marketData.getCompanyName() != null ? marketData.getCompanyName() : normalized);
                        s.setIsActive(true);
                        return stockSymbolRepository.save(s);
                    });
                    newStock.setStockSymbol(symbolEntity);
                    return stockRepository.save(newStock);
                }
            } catch (Exception e) {
                log.warn("Failed to create stock for {}: {}", tickerSymbol, e.getMessage());
            }
        }
        return null;
    }

    /**
     * Update stock prices for user-held stocks only
     */
    @Scheduled(fixedRateString = "${stocks.update-ms:30000}")
    public void updateUserStockPrices() {
        log.debug("Updating prices for user-held stocks...");
        List<Stock> userStocks = stockRepository.findAll();
        int updatedCount = 0;
        
        for (Stock stock : userStocks) {
            try {
                StockPriceDTO marketData = marketDataService.getCurrentPrice(stock.getTickerSymbol());
                if (marketData != null) {
                    stock.setPreviousClose(stock.getCurrentPrice());
                    stock.setCurrentPrice(marketData.getPrice());
                    stock.setLastUpdated(LocalDateTime.now());
                    stockRepository.save(stock);
                    updatedCount++;
                }
            } catch (Exception e) {
                log.warn("Failed to update price for {}: {}", stock.getTickerSymbol(), e.getMessage());
            }
        }
        log.info("Updated {} user stock prices from live market data", updatedCount);
    }

    /**
     * Get live market data for any symbol (without storing in database)
     */
    public StockPriceDTO getLiveStockData(String tickerSymbol) {
        try {
            return marketDataService.getCurrentPrice(tickerSymbol);
        } catch (Exception e) {
            log.warn("Failed to get live data for {}: {}", tickerSymbol, e.getMessage());
            return null;
        }
    }

    /**
     * Get list of available symbols from market data service
     */
    public List<String> getAvailableSymbols() {
        try {
            return marketDataService.getSymbolList();
        } catch (Exception e) {
            log.warn("Failed to get available symbols: {}", e.getMessage());
            return List.of();
        }
    }

    /**
     * Update stock volume when user buys/sells
     */
    @Transactional
    public void updateStockVolume(String tickerSymbol, Long volumeChange) {
        Optional<Stock> stockOpt = stockRepository.findByTickerSymbolIgnoreCase(tickerSymbol);
        if (stockOpt.isPresent()) {
            Stock stock = stockOpt.get();
            stock.setVolume(stock.getVolume() + volumeChange);
            stockRepository.save(stock);
        }
    }
    
    /**
     * Test external API connectivity
     */
    public boolean testExternalApiConnectivity() {
        try {
            return marketDataService.testExternalApiConnectivity();
        } catch (Exception e) {
            log.warn("Failed to test external API connectivity: {}", e.getMessage());
            return false;
        }
    }
    
    /**
     * Get live stock data from database
     */
    public StockPriceHistory getLiveStockDataFromDatabase(String tickerSymbol) {
        try {
            String normalized = tickerSymbol != null ? tickerSymbol.toLowerCase() : null;
            // Latest price from DB history
            var list = stockPriceHistoryRepository.findBySymbolOrderByRecordedAtDesc(normalized);
            if (list != null && !list.isEmpty()) {
                return list.get(0);
            }
            // Fallback: call external API and adapt to history model (without saving)
            StockPriceDTO liveData = marketDataService.getCurrentPrice(normalized);
            if (liveData != null) {
                StockPriceHistory h = new StockPriceHistory();
                h.setSymbol(normalized);
                h.setCompanyName(liveData.getCompanyName());
                h.setPrice(liveData.getPrice());
                if (liveData.getPeriodNumber() != null) {
                    h.setPeriodNumber(liveData.getPeriodNumber().longValue());
                }
                return h;
            }
        } catch (Exception e) {
            log.warn("Failed to get live data from database for {}: {}", tickerSymbol, e.getMessage());
        }
        return null;
    }
    
    /**
     * Get available symbols from database
     */
    public List<String> getAvailableSymbolsFromDatabase() {
        try {
            return stockSymbolRepository.findByIsActiveTrue().stream()
                    .map(com.stockTrck.entity.StockSymbol::getSymbol)
                    .map(String::toUpperCase)
                    .toList();
        } catch (Exception e) {
            log.warn("Failed to get available symbols from database: {}", e.getMessage());
            return List.of();
        }
    }
}
