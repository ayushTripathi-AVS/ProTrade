package com.stockTrck.repository;

import com.stockTrck.entity.Stock;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface StockRepository extends JpaRepository<Stock, Long> {
    
    Optional<Stock> findByTickerSymbolIgnoreCase(String tickerSymbol);
    
    boolean existsByTickerSymbolIgnoreCase(String tickerSymbol);

    java.util.List<Stock> findByVolumeGreaterThan(Long volume);
}
