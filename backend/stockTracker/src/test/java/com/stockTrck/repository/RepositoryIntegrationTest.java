package com.stockTrck.repository;

import com.stockTrck.entity.StockSymbol;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.test.context.ActiveProfiles;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@ActiveProfiles("test")
class RepositoryIntegrationTest {

    @Autowired private StockSymbolRepository stockSymbolRepository;

    @Test
    @DisplayName("StockSymbolRepository saves and queries by symbol")
    void saveAndFind() {
        StockSymbol s = new StockSymbol();
        s.setSymbol("aapl");
        s.setCompanyName("Apple");
        s.setIsActive(true);
        StockSymbol saved = stockSymbolRepository.save(s);
        assertThat(saved.getSymbol()).isEqualTo("aapl");
        assertThat(stockSymbolRepository.findBySymbol("aapl").isPresent()).isTrue();
        assertThat(stockSymbolRepository.findByIsActiveTrue()).extracting(StockSymbol::getSymbol).contains("aapl");
    }
}


