package com.stockTrck.repository;

import com.stockTrck.entity.StockPriceHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface StockPriceHistoryRepository extends JpaRepository<StockPriceHistory, Long> {
    
    /**
     * Find latest price history for a specific symbol
     */
    @Query("SELECT h FROM StockPriceHistory h WHERE h.symbol = :symbol ORDER BY h.recordedAt DESC")
    List<StockPriceHistory> findBySymbolOrderByRecordedAtDesc(@Param("symbol") String symbol);
    
    /**
     * Find latest price history for all symbols
     */
    @Query("SELECT h FROM StockPriceHistory h WHERE h.recordedAt = (SELECT MAX(h2.recordedAt) FROM StockPriceHistory h2 WHERE h2.symbol = h.symbol)")
    List<StockPriceHistory> findLatestPricesForAllSymbols();
    
    /**
     * Find price history for a symbol within a time range
     */
    @Query("SELECT h FROM StockPriceHistory h WHERE h.symbol = :symbol AND h.recordedAt BETWEEN :startTime AND :endTime ORDER BY h.recordedAt DESC")
    List<StockPriceHistory> findBySymbolAndTimeRange(@Param("symbol") String symbol, 
                                                    @Param("startTime") LocalDateTime startTime, 
                                                    @Param("endTime") LocalDateTime endTime);
    
    /**
     * Find price history for a specific period
     */
    List<StockPriceHistory> findBySymbolAndPeriodNumberOrderByRecordedAtDesc(String symbol, Long periodNumber);
    
    /**
     * Get count of price records for a symbol
     */
    long countBySymbol(String symbol);
}
