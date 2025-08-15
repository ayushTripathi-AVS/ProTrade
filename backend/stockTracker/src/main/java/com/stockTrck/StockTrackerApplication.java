package com.stockTrck;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.core.env.Environment;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.beans.factory.annotation.Autowired;

@SpringBootApplication
@EnableScheduling
public class StockTrackerApplication {

    private static final Logger log = LoggerFactory.getLogger(StockTrackerApplication.class);

    @Autowired
    private Environment environment;

    public static void main(String[] args) {
        log.info("Starting Stock Tracker Application...");
        SpringApplication.run(StockTrackerApplication.class, args);
    }

    @EventListener(ApplicationReadyEvent.class)
    public void logApplicationStartup() {
        String port = environment.getProperty("server.port", "8080");
        String profiles = String.join(", ", environment.getActiveProfiles());
        if (profiles.isEmpty()) {
            profiles = "default";
        }
        
        log.info("===========================================");
        log.info("  Stock Tracker Application Started!");
        log.info("  Port: {}", port);
        log.info("  Active Profiles: {}", profiles);
        log.info("  API Base URL: http://localhost:{}/api", port);
        log.info("===========================================");
        
        // Log important configuration
        String dbUrl = environment.getProperty("spring.datasource.url");
        String marketDataUrl = environment.getProperty("marketdata.base-url");
        String updateInterval = environment.getProperty("stocks.update-ms", "40000");
        
        log.info("Database URL: {}", dbUrl != null ? dbUrl.replaceAll("password=[^&]*", "password=***") : "Not configured");
        log.info("Market Data URL: {}", marketDataUrl);
        log.info("Stock Update Interval: {}ms", updateInterval);
    }

}
