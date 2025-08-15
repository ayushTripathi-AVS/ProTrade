package com.stockTrck.service;

import com.stockTrck.dto.StockPriceDTO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.ArrayList;
import java.util.List;

@Service
public class MarketDataService {

    private static final Logger log = LoggerFactory.getLogger(MarketDataService.class);

    @Value("${marketdata.base-url}")
    private String baseUrl;

    @Autowired
    private RestTemplate restTemplate;
    
    /**
     * Get current price for a symbol
     */
    public StockPriceDTO getCurrentPrice(String symbol) {
        try {
            String url = baseUrl + "/GetStockPricesForSymbol/" + symbol.toLowerCase();
            log.info("Calling external API: {}", url);
            StockPriceDTO[] response = restTemplate.getForObject(url, StockPriceDTO[].class);
            
            if (response != null && response.length > 0) {
                log.info("Successfully received data for {}: {}", symbol, response[0]);
                return response[0]; // Return the latest price
            } else {
                log.warn("No data received for symbol: {}", symbol);
            }
        } catch (org.springframework.web.client.HttpClientErrorException.NotFound e) {
            log.warn("Symbol '{}' does not exist in the Neueda API: {}", symbol, e.getMessage());
            return null;
        } catch (Exception e) {
            log.error("Failed to get current price for {}: {}", symbol, e.getMessage(), e);
        }
        return null;
    }
    
    /**
     * Get historical prices for a symbol
     */
    public List<StockPriceDTO> getHistoricalPrices(String symbol, int count) {
        try {
            String url = baseUrl + "/GetStockPricesForSymbol/" + symbol.toLowerCase() + "?HowManyValues=" + count;
            log.info("Calling external API for historical prices: {}", url);
            StockPriceDTO[] response = restTemplate.getForObject(url, StockPriceDTO[].class);
            
            if (response != null) {
                log.info("Received {} historical prices for {}", response.length, symbol);
                List<StockPriceDTO> prices = new ArrayList<>();
                for (StockPriceDTO price : response) {
                    prices.add(price);
                }
                return prices;
            } else {
                log.warn("No historical data received for symbol: {}", symbol);
            }
        } catch (org.springframework.web.client.HttpClientErrorException.NotFound e) {
            log.warn("Symbol '{}' does not exist in the Neueda API: {}", symbol, e.getMessage());
            return new ArrayList<>();
        } catch (Exception e) {
            log.error("Failed to get historical prices for {}: {}", symbol, e.getMessage(), e);
        }
        return new ArrayList<>();
    }
    
    /**
     * Get list of available symbols
     */
    public List<String> getSymbolList() {
        try {
            String url = baseUrl + "/GetSymbolList";
            log.info("Calling external API for symbols: {}", url);
            @SuppressWarnings("unchecked")
            List<java.util.Map<String, Object>> response = restTemplate.getForObject(url, List.class);
            if (response == null) {
                log.warn("Received null symbol list response");
                return List.of();
            }
            List<String> symbols = new ArrayList<>();
            for (java.util.Map<String, Object> m : response) {
                Object sym = m.get("symbol");
                if (sym instanceof String s) {
                    symbols.add(s.toLowerCase());
                }
            }
            log.info("Fetched {} symbols from Neueda", symbols.size());
            return symbols;
        } catch (Exception e) {
            log.error("Failed to get symbol list: {}", e.getMessage(), e);
            // Fallback minimal list to ensure UI shows something
            return List.of("AAPL", "MSFT", "GOOGL", "AMZN", "TSLA", "META");
        }
    }
    
    /**
     * Get symbol details
     */
    public java.util.Map<String, Object> getSymbolDetails(String symbol) {
        try {
            String url = baseUrl + "/GetSymbolDetails/" + symbol.toLowerCase();
            log.info("Calling external API for symbol details: {}", url);
            @SuppressWarnings("unchecked")
            java.util.List<java.util.Map<String, Object>> response = restTemplate.getForObject(url, java.util.List.class);
            if (response != null && !response.isEmpty()) {
                return response.get(0);
            }
        } catch (org.springframework.web.client.HttpClientErrorException.NotFound e) {
            log.warn("Symbol '{}' does not exist in the Neueda API: {}", symbol, e.getMessage());
            return null;
        } catch (Exception e) {
            log.error("Failed to get symbol details for {}: {}", symbol, e.getMessage(), e);
        }
        return null;
    }
    
    /**
     * Test external API connectivity
     */
    public boolean testExternalApiConnectivity() {
        try {
            String testUrl = baseUrl + "/GetSymbolList";
            log.info("Testing external API connectivity: {}", testUrl);
            Object response = restTemplate.getForObject(testUrl, Object.class);
            boolean isConnected = response != null;
            log.info("External API connectivity test result: {}", isConnected);
            return isConnected;
        } catch (Exception e) {
            log.error("External API connectivity test failed: {}", e.getMessage(), e);
            return false;
        }
    }
}
