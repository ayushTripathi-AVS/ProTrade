package com.stockTrck.repository;

import com.stockTrck.entity.StockPeriodStats;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface StockPeriodStatsRepository extends JpaRepository<StockPeriodStats, Long> {
    
    /**
     * Find period stats by symbol and period number
     */
    Optional<StockPeriodStats> findBySymbolAndPeriodNumber(String symbol, Long periodNumber);
    
    /**
     * Find all period stats for a symbol
     */
    List<StockPeriodStats> findBySymbolOrderByPeriodNumberDesc(String symbol);
    
    /**
     * Find period stats for a specific period number
     */
    List<StockPeriodStats> findByPeriodNumber(Long periodNumber);
    
    /**
     * Find latest period stats for all symbols
     */
    @Query("SELECT s FROM StockPeriodStats s WHERE s.periodNumber = (SELECT MAX(s2.periodNumber) FROM StockPeriodStats s2 WHERE s2.symbol = s.symbol)")
    List<StockPeriodStats> findLatestPeriodStatsForAllSymbols();
    
    /**
     * Get count of period stats for a symbol
     */
    long countBySymbol(String symbol);
}
