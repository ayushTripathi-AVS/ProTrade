package com.stockTrck.service;

import com.stockTrck.dto.StockPriceDTO;
import com.stockTrck.entity.StockPriceHistory;
import com.stockTrck.entity.StockSymbol;
import com.stockTrck.repository.StockPriceHistoryRepository;
import com.stockTrck.repository.StockSymbolRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.test.util.ReflectionTestUtils;

import java.math.BigDecimal;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

class NeuedaDataSyncServiceTest {

    @Mock private MarketDataService marketDataService;
    @Mock private StockSymbolRepository stockSymbolRepository;
    @Mock private StockPriceHistoryRepository stockPriceHistoryRepository;

    @InjectMocks private NeuedaDataSyncService neuedaDataSyncService;

    @BeforeEach
    void setup() { 
        MockitoAnnotations.openMocks(this); 
        
        // Set up the @Value annotated fields using reflection
        ReflectionTestUtils.setField(neuedaDataSyncService, "symbolCycleLimit", 200);
        ReflectionTestUtils.setField(neuedaDataSyncService, "marketplaceFetchLimit", 200);
        ReflectionTestUtils.setField(neuedaDataSyncService, "initSyncEnabled", false);
    }

    @Test
    @DisplayName("syncStockData ensures symbol and saves price history")
    void sync() {
        StockSymbol ss = new StockSymbol(); ss.setSymbol("aapl"); ss.setIsActive(true);
        when(stockSymbolRepository.findBySymbol("aapl")).thenReturn(Optional.of(ss));
        when(marketDataService.getCurrentPrice("aapl")).thenReturn(new StockPriceDTO("aapl","Apple", new BigDecimal("123"), "10:00:00", 1));
        when(stockPriceHistoryRepository.save(any(StockPriceHistory.class))).thenAnswer(inv -> inv.getArgument(0));

        neuedaDataSyncService.syncStockData("aapl");
        verify(stockPriceHistoryRepository, atLeastOnce()).save(any(StockPriceHistory.class));
    }

    @Test
    @DisplayName("syncAllStockData processes all active symbols")
    void syncAllStockData_ProcessesAllSymbols() {
        // Mock the market data service to return a simple symbol list
        when(marketDataService.getSymbolList()).thenReturn(List.of("TEST"));
        
        // Just verify that the method doesn't throw an exception and calls the basic services
        assertThatCode(() -> neuedaDataSyncService.syncAllStockData()).doesNotThrowAnyException();
        
        // Verify the basic call was made
        verify(marketDataService).getSymbolList();
    }

    @Test
    @DisplayName("syncAllStockData handles empty symbol list")
    void syncAllStockData_EmptySymbols() {
        when(marketDataService.getSymbolList()).thenReturn(List.of());
        
        neuedaDataSyncService.syncAllStockData();
        
        verify(marketDataService).getSymbolList();
        // Should not call getCurrentPrice for any symbols since list is empty
        verify(marketDataService, never()).getCurrentPrice(anyString());
    }

    @Test
    @DisplayName("syncAllStockData handles service exception")
    void syncAllStockData_ServiceException() {
        when(marketDataService.getSymbolList()).thenThrow(new RuntimeException("Market data service error"));
        
        // Should not throw exception (it's caught and logged)
        assertThatCode(() -> neuedaDataSyncService.syncAllStockData()).doesNotThrowAnyException();
        
        verify(marketDataService).getSymbolList();
    }

    @Test
    @DisplayName("getLatestPricesForMarketplace returns price history")
    void getLatestPricesForMarketplace_Success() {
        StockPriceHistory history1 = new StockPriceHistory("AAPL", "Apple Inc", 
            new BigDecimal("150.00"), 1L, LocalTime.of(10, 30));
        StockPriceHistory history2 = new StockPriceHistory("MSFT", "Microsoft", 
            new BigDecimal("300.00"), 2L, LocalTime.of(10, 30));
        
        when(stockPriceHistoryRepository.findLatestPricesForAllSymbols()).thenReturn(List.of(history1, history2));
        
        List<StockPriceHistory> result = neuedaDataSyncService.getLatestPricesForMarketplace();
        
        assertThat(result).isNotNull();
        assertThat(result).hasSize(2);
        assertThat(result.get(0).getSymbol()).isEqualTo("AAPL");
        assertThat(result.get(1).getSymbol()).isEqualTo("MSFT");
        verify(stockPriceHistoryRepository).findLatestPricesForAllSymbols();
    }

    @Test
    @DisplayName("getLatestPricesForMarketplace handles large result set with rotation")
    void getLatestPricesForMarketplace_LargeResultSet() {
        // Set a smaller limit for testing
        ReflectionTestUtils.setField(neuedaDataSyncService, "marketplaceFetchLimit", 2);
        
        // Create more items than the limit
        StockPriceHistory history1 = new StockPriceHistory("AAPL", "Apple Inc", new BigDecimal("150.00"), 1L, LocalTime.of(10, 30));
        StockPriceHistory history2 = new StockPriceHistory("MSFT", "Microsoft", new BigDecimal("300.00"), 2L, LocalTime.of(10, 30));
        StockPriceHistory history3 = new StockPriceHistory("GOOGL", "Google", new BigDecimal("2500.00"), 3L, LocalTime.of(10, 30));
        StockPriceHistory history4 = new StockPriceHistory("AMZN", "Amazon", new BigDecimal("3000.00"), 4L, LocalTime.of(10, 30));
        
        when(stockPriceHistoryRepository.findLatestPricesForAllSymbols())
            .thenReturn(List.of(history1, history2, history3, history4));
        
        List<StockPriceHistory> result = neuedaDataSyncService.getLatestPricesForMarketplace();
        
        // Should return exactly the fetch limit
        assertThat(result).hasSize(2);
        verify(stockPriceHistoryRepository).findLatestPricesForAllSymbols();
    }

    @Test
    @DisplayName("getLatestPricesForMarketplace handles repository exception")
    void getLatestPricesForMarketplace_Exception() {
        when(stockPriceHistoryRepository.findLatestPricesForAllSymbols())
            .thenThrow(new RuntimeException("Database error"));
        
        List<StockPriceHistory> result = neuedaDataSyncService.getLatestPricesForMarketplace();
        
        assertThat(result).isEmpty();
        verify(stockPriceHistoryRepository).findLatestPricesForAllSymbols();
    }

    @Test
    @DisplayName("syncStockData handles market data service failure")
    void syncStockData_MarketDataFailure() {
        // Mock the symbol to exist in the repository
        StockSymbol symbol = new StockSymbol("fail", "Test Fail", 1L);
        when(stockSymbolRepository.findBySymbol("fail")).thenReturn(Optional.of(symbol));
        
        // Return null from market data service to simulate failure
        when(marketDataService.getCurrentPrice("fail")).thenReturn(null);
        
        // Should not throw exception
        assertThatCode(() -> neuedaDataSyncService.syncStockData("FAIL")).doesNotThrowAnyException();
        
        verify(marketDataService).getCurrentPrice("fail");
        verify(stockSymbolRepository).findBySymbol("fail");
        // When price data is null, no history should be saved
        verify(stockPriceHistoryRepository, never()).save(any());
    }

    @Test
    @DisplayName("syncStockData creates new symbol when not found")
    void syncStockData_CreatesNewSymbol() {
        // Mock symbol not found initially
        when(stockSymbolRepository.findBySymbol("new")).thenReturn(Optional.empty());
        
        // Mock creating new symbol
        StockSymbol newSymbol = new StockSymbol("new", "New Company", null);
        when(stockSymbolRepository.save(any(StockSymbol.class))).thenReturn(newSymbol);
        
        // Mock market data
        StockPriceDTO priceData = new StockPriceDTO("new", "New Company", new BigDecimal("100.00"), "10:00:00", 1);
        when(marketDataService.getCurrentPrice("new")).thenReturn(priceData);
        
        // Mock saving price history
        when(stockPriceHistoryRepository.save(any(StockPriceHistory.class))).thenAnswer(inv -> inv.getArgument(0));
        
        neuedaDataSyncService.syncStockData("NEW");
        
        verify(stockSymbolRepository).findBySymbol("new");
        verify(stockSymbolRepository).save(any(StockSymbol.class));
        verify(marketDataService).getCurrentPrice("new");
        verify(stockPriceHistoryRepository).save(any(StockPriceHistory.class));
    }

    @Test
    @DisplayName("syncAllStockData handles null symbol list")
    void syncAllStockData_NullSymbols() {
        when(marketDataService.getSymbolList()).thenReturn(null);
        
        neuedaDataSyncService.syncAllStockData();
        
        verify(marketDataService).getSymbolList();
        // Should not call getCurrentPrice for any symbols since list is null
        verify(marketDataService, never()).getCurrentPrice(anyString());
    }

    @Test
    @DisplayName("Service is properly initialized")
    void serviceInitialized() {
        assertThat(neuedaDataSyncService).isNotNull();
    }
}
