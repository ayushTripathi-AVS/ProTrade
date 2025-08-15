package com.stockTrck.controller;

import com.stockTrck.service.StockService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class HealthController {

    private static final Logger log = LoggerFactory.getLogger(HealthController.class);

    private final StockService stockService;

    public HealthController(StockService stockService) {
        this.stockService = stockService;
    }

    @GetMapping("/health")
    public ResponseEntity<Map<String, Object>> health() {
        log.debug("Health check requested");
        
        Map<String, Object> health = new HashMap<>();
        health.put("status", "UP");
        health.put("timestamp", LocalDateTime.now().toString());
        health.put("application", "Stock Tracker");
        health.put("version", "1.0.0");
        
        // Check external API connectivity
        try {
            boolean apiConnected = stockService.testExternalApiConnectivity();
            health.put("externalApi", apiConnected ? "UP" : "DOWN");
            if (!apiConnected) {
                log.warn("External market data API is not responding");
            }
        } catch (Exception e) {
            health.put("externalApi", "DOWN");
            log.error("Error checking external API connectivity", e);
        }
        
        // Check database connectivity
        try {
            stockService.getAllStocks(); // Simple DB query
            health.put("database", "UP");
        } catch (Exception e) {
            health.put("database", "DOWN");
            health.put("status", "DEGRADED");
            log.error("Database connectivity issue detected", e);
        }
        
        log.debug("Health check completed: {}", health.get("status"));
        return ResponseEntity.ok(health);
    }

    @GetMapping("/health/detailed")
    public ResponseEntity<Map<String, Object>> detailedHealth() {
        log.debug("Detailed health check requested");
        
        Map<String, Object> health = new HashMap<>();
        health.put("status", "UP");
        health.put("timestamp", LocalDateTime.now().toString());
        
        // Runtime information
        Runtime runtime = Runtime.getRuntime();
        Map<String, Object> runtime_info = new HashMap<>();
        runtime_info.put("processors", runtime.availableProcessors());
        runtime_info.put("totalMemory", runtime.totalMemory());
        runtime_info.put("freeMemory", runtime.freeMemory());
        runtime_info.put("usedMemory", runtime.totalMemory() - runtime.freeMemory());
        health.put("runtime", runtime_info);
        
        // Application stats
        try {
            Map<String, Object> appStats = new HashMap<>();
            appStats.put("totalStocks", stockService.getAllStocks().size());
            appStats.put("watchlistStocks", stockService.getAllTrackedStocks().size());
            appStats.put("availableSymbols", stockService.getAvailableSymbols().size());
            health.put("applicationStats", appStats);
        } catch (Exception e) {
            log.error("Error gathering application statistics", e);
            health.put("applicationStats", "ERROR");
        }
        
        log.info("Detailed health check completed");
        return ResponseEntity.ok(health);
    }
}
