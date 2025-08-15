package com.stockTrck.repository;

import com.stockTrck.entity.StockSymbol;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface StockSymbolRepository extends JpaRepository<StockSymbol, Long> {
    
    /**
     * Find stock symbol by symbol name
     */
    Optional<StockSymbol> findBySymbol(String symbol);
    
    /**
     * Find all active stock symbols
     */
    List<StockSymbol> findByIsActiveTrue();
    
    /**
     * Find stock symbol by Neueda symbol ID
     */
    Optional<StockSymbol> findByNeuedaSymbolId(Long neuedaSymbolId);
    
    /**
     * Check if symbol exists
     */
    boolean existsBySymbol(String symbol);
}
