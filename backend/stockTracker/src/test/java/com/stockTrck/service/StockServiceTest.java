package com.stockTrck.service;

import com.stockTrck.dto.StockPriceDTO;
import com.stockTrck.entity.Stock;
import com.stockTrck.entity.StockSymbol;
import com.stockTrck.entity.StockPriceHistory;
import com.stockTrck.repository.StockPriceHistoryRepository;
import com.stockTrck.repository.StockRepository;
import com.stockTrck.repository.StockSymbolRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.math.BigDecimal;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThatCode;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

class StockServiceTest {

    @Mock private StockRepository stockRepository;
    @Mock private MarketDataService marketDataService;
    @Mock private StockSymbolRepository stockSymbolRepository;
    @Mock private StockPriceHistoryRepository stockPriceHistoryRepository;

    @InjectMocks private StockService stockService;

    @BeforeEach
    void setup() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    @DisplayName("createOrUpdateStock creates new with symbol link")
    void createNewStock() {
        when(stockRepository.findByTickerSymbolIgnoreCase("aapl")).thenReturn(Optional.empty());
        when(marketDataService.getCurrentPrice("aapl")).thenReturn(new StockPriceDTO("aapl", "Apple", new BigDecimal("123"), "10:00:00", 1));
        StockSymbol ss = new StockSymbol(); ss.setSymbol("aapl"); ss.setCompanyName("Apple");
        when(stockSymbolRepository.findBySymbol("aapl")).thenReturn(Optional.of(ss));
        when(stockRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        Stock s = stockService.createOrUpdateStock("aapl");
        assertThat(s).isNotNull();
        assertThat(s.getTickerSymbol()).isEqualTo("aapl");
        assertThat(s.getCurrentPrice()).isEqualByComparingTo("123");
    }

    @Test
    @DisplayName("updateUserStockPrices updates prices for owned stocks")
    void updatePrices() {
        Stock s = new Stock(); s.setTickerSymbol("msft"); s.setCurrentPrice(new BigDecimal("100")); s.setPreviousClose(new BigDecimal("100"));
        when(stockRepository.findAll()).thenReturn(List.of(s));
        when(marketDataService.getCurrentPrice("msft")).thenReturn(new StockPriceDTO("msft", "MSFT", new BigDecimal("110"), "10:00:00", 1));
        when(stockRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        stockService.updateUserStockPrices();
        assertThat(s.getCurrentPrice()).isEqualByComparingTo("110");
    }

    @Test
    @DisplayName("getAvailableSymbolsFromDatabase maps active symbols uppercased")
    void symbolsFromDb() {
        StockSymbol a = new StockSymbol(); a.setSymbol("aapl"); a.setCompanyName("Apple"); a.setIsActive(true);
        when(stockSymbolRepository.findByIsActiveTrue()).thenReturn(List.of(a));
        List<String> symbols = stockService.getAvailableSymbolsFromDatabase();
        assertThat(symbols).contains("AAPL").hasSize(1);
    }

    @Test
    @DisplayName("createOrUpdateStock updates existing when price available")
    void updateExistingStock() {
        Stock existing = new Stock(); existing.setTickerSymbol("aapl"); existing.setCurrentPrice(new BigDecimal("100"));
        when(stockRepository.findByTickerSymbolIgnoreCase("aapl")).thenReturn(Optional.of(existing));
        when(marketDataService.getCurrentPrice("aapl")).thenReturn(new StockPriceDTO("aapl","Apple", new BigDecimal("110"), "10:00:00", 1));
        when(stockRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));
        Stock s = stockService.createOrUpdateStock("aapl");
        assertThat(s.getCurrentPrice()).isEqualByComparingTo("110");
    }

    @Test
    @DisplayName("getAvailableSymbols handles exception and returns empty list")
    void symbolsFallback() {
        when(marketDataService.getSymbolList()).thenThrow(new RuntimeException("boom"));
        assertThat(stockService.getAvailableSymbols()).isEmpty();
    }

    @Test
    @DisplayName("getLiveStockData handles exception and returns null")
    void liveDataFallback() {
        when(marketDataService.getCurrentPrice("aapl")).thenThrow(new RuntimeException("boom"));
        assertThat(stockService.getLiveStockData("aapl")).isNull();
    }

    @Test
    @DisplayName("updateStockVolume updates when present; no-op when missing")
    void updateVolume() {
        Stock s = new Stock(); s.setTickerSymbol("aapl"); s.setVolume(1L);
        when(stockRepository.findByTickerSymbolIgnoreCase("aapl")).thenReturn(Optional.of(s)).thenReturn(Optional.empty());
        when(stockRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));
        stockService.updateStockVolume("aapl", 2L);
        assertThat(s.getVolume()).isEqualTo(3L);
        stockService.updateStockVolume("aapl", 1L); // no NPE
    }

    @Test
    @DisplayName("getAllTrackedStocks delegates to repository")
    void getAllTrackedStocks() {
        List<Stock> expectedStocks = List.of(
            new Stock("AAPL", "Apple"),
            new Stock("MSFT", "Microsoft")
        );
        when(stockRepository.findAll()).thenReturn(expectedStocks);
        
        List<Stock> result = stockService.getAllTrackedStocks();
        
        assertThat(result).hasSize(2);
        assertThat(result.get(0).getTickerSymbol()).isEqualTo("AAPL");
        assertThat(result.get(1).getTickerSymbol()).isEqualTo("MSFT");
        verify(stockRepository).findAll();
    }

    @Test
    @DisplayName("findByTickerSymbol delegates to repository")
    void findByTickerSymbol() {
        Stock expectedStock = new Stock("AAPL", "Apple Inc");
        when(stockRepository.findByTickerSymbolIgnoreCase("AAPL")).thenReturn(Optional.of(expectedStock));
        
        Optional<Stock> result = stockService.getStockByTicker("AAPL");
        
        assertThat(result).isPresent();
        assertThat(result.get().getCompanyName()).isEqualTo("Apple Inc");
        verify(stockRepository).findByTickerSymbolIgnoreCase("AAPL");
    }

    @Test
    @DisplayName("createOrUpdateStock with existing stock updates it")
    void createOrUpdateStockExisting() {
        Stock existingStock = new Stock("GOOGL", "Alphabet Inc");
        existingStock.setStockId(1L);
        existingStock.setCurrentPrice(new BigDecimal("100.00"));
        
        StockPriceDTO marketData = new StockPriceDTO("googl", "Alphabet Inc", new BigDecimal("150.00"), "10:00:00", 1);
        
        when(stockRepository.findByTickerSymbolIgnoreCase("googl")).thenReturn(Optional.of(existingStock));
        when(marketDataService.getCurrentPrice("googl")).thenReturn(marketData);
        when(stockRepository.save(any(Stock.class))).thenReturn(existingStock);
        
        Stock result = stockService.createOrUpdateStock("GOOGL");
        
        assertThat(result.getStockId()).isEqualTo(1L);
        assertThat(result.getTickerSymbol()).isEqualTo("GOOGL");
        verify(stockRepository).save(existingStock);
        verify(marketDataService).getCurrentPrice("googl");
    }

    @Test
    @DisplayName("createOrUpdateStock handles null volume gracefully")
    void createOrUpdateStockNullVolume() {
        when(stockRepository.findByTickerSymbolIgnoreCase("test")).thenReturn(Optional.empty());
        when(marketDataService.getCurrentPrice("test")).thenReturn(null);
        
        Stock result = stockService.createOrUpdateStock("TEST");
        
        assertThat(result).isNull();
        verify(marketDataService).getCurrentPrice("test");
    }

    @Test
    @DisplayName("updateUserStockPrices processes all stocks")
    void updateUserStockPrices_ProcessesAllStocks() {
        Stock stock1 = new Stock("AAPL", "Apple Inc");
        stock1.setCurrentPrice(new BigDecimal("100.00"));
        Stock stock2 = new Stock("MSFT", "Microsoft");
        stock2.setCurrentPrice(new BigDecimal("200.00"));
        
        StockPriceDTO priceData1 = new StockPriceDTO("aapl", "Apple Inc", new BigDecimal("150.00"), "10:00:00", 1);
        StockPriceDTO priceData2 = new StockPriceDTO("msft", "Microsoft", new BigDecimal("250.00"), "10:00:00", 1);
        
        when(stockRepository.findAll()).thenReturn(List.of(stock1, stock2));
        when(marketDataService.getCurrentPrice("AAPL")).thenReturn(priceData1);
        when(marketDataService.getCurrentPrice("MSFT")).thenReturn(priceData2);
        when(stockRepository.save(any(Stock.class))).thenAnswer(inv -> inv.getArgument(0));
        
        stockService.updateUserStockPrices();
        
        verify(stockRepository).findAll();
        verify(marketDataService).getCurrentPrice("AAPL");
        verify(marketDataService).getCurrentPrice("MSFT");
        verify(stockRepository, times(2)).save(any(Stock.class));
        
        assertThat(stock1.getPreviousClose()).isEqualByComparingTo("100.00");
        assertThat(stock1.getCurrentPrice()).isEqualByComparingTo("150.00");
    }

    @Test
    @DisplayName("updateUserStockPrices handles market data service exceptions")
    void updateUserStockPrices_HandlesExceptions() {
        Stock stock = new Stock("FAIL", "Fail Inc");
        stock.setCurrentPrice(new BigDecimal("100.00"));
        
        when(stockRepository.findAll()).thenReturn(List.of(stock));
        when(marketDataService.getCurrentPrice("FAIL")).thenThrow(new RuntimeException("API failure"));
        
        // Should not throw exception
        assertThatCode(() -> stockService.updateUserStockPrices()).doesNotThrowAnyException();
        
        verify(stockRepository).findAll();
        verify(marketDataService).getCurrentPrice("FAIL");
        verify(stockRepository, never()).save(any(Stock.class));
    }

    @Test
    @DisplayName("getLiveStockData returns data from service")
    void getLiveStockData_Success() {
        StockPriceDTO expectedData = new StockPriceDTO("aapl", "Apple Inc", new BigDecimal("150.00"), "10:00:00", 1);
        when(marketDataService.getCurrentPrice("AAPL")).thenReturn(expectedData);
        
        StockPriceDTO result = stockService.getLiveStockData("AAPL");
        
        assertThat(result).isNotNull();
        assertThat(result.getSymbol()).isEqualTo("aapl");
        assertThat(result.getPrice()).isEqualByComparingTo("150.00");
        verify(marketDataService).getCurrentPrice("AAPL");
    }

    @Test
    @DisplayName("getLiveStockData handles service exceptions")
    void getLiveStockData_HandlesException() {
        when(marketDataService.getCurrentPrice("FAIL")).thenThrow(new RuntimeException("API failure"));
        
        StockPriceDTO result = stockService.getLiveStockData("FAIL");
        
        assertThat(result).isNull();
        verify(marketDataService).getCurrentPrice("FAIL");
    }

    @Test
    @DisplayName("getAvailableSymbols returns data from service")
    void getAvailableSymbols_Success() {
        when(marketDataService.getSymbolList()).thenReturn(List.of("AAPL", "MSFT", "GOOGL"));
        
        List<String> result = stockService.getAvailableSymbols();
        
        assertThat(result).hasSize(3);
        assertThat(result).containsExactly("AAPL", "MSFT", "GOOGL");
        verify(marketDataService).getSymbolList();
    }

    @Test
    @DisplayName("getAvailableSymbolsFromDatabase returns data from repository")
    void getAvailableSymbolsFromDatabase_Success() {
        StockSymbol symbol1 = new StockSymbol("AAPL", "Apple Inc", 1L);
        StockSymbol symbol2 = new StockSymbol("MSFT", "Microsoft", 2L);
        
        when(stockSymbolRepository.findByIsActiveTrue()).thenReturn(List.of(symbol1, symbol2));
        
        List<String> result = stockService.getAvailableSymbolsFromDatabase();
        
        assertThat(result).hasSize(2);
        assertThat(result).containsExactly("AAPL", "MSFT");
        verify(stockSymbolRepository).findByIsActiveTrue();
    }

    @Test
    @DisplayName("getLiveStockDataFromDatabase returns latest history when available")
    void getLiveStockDataFromDatabase_HistoryAvailable() {
        StockPriceHistory history = new StockPriceHistory("aapl", "Apple Inc", 
            new BigDecimal("150.00"), 1L, LocalTime.of(10, 30));
        
        when(stockPriceHistoryRepository.findBySymbolOrderByRecordedAtDesc("aapl"))
            .thenReturn(List.of(history));
        
        StockPriceHistory result = stockService.getLiveStockDataFromDatabase("AAPL");
        
        assertThat(result).isNotNull();
        assertThat(result.getSymbol()).isEqualTo("aapl");
        assertThat(result.getPrice()).isEqualByComparingTo("150.00");
        verify(stockPriceHistoryRepository).findBySymbolOrderByRecordedAtDesc("aapl");
    }

    @Test
    @DisplayName("getLiveStockDataFromDatabase falls back to market data when no history")
    void getLiveStockDataFromDatabase_FallbackToMarketData() {
        StockPriceDTO marketData = new StockPriceDTO("aapl", "Apple Inc", new BigDecimal("150.00"), "10:00:00", 1);
        
        when(stockPriceHistoryRepository.findBySymbolOrderByRecordedAtDesc("aapl"))
            .thenReturn(List.of());
        when(marketDataService.getCurrentPrice("aapl")).thenReturn(marketData);
        
        StockPriceHistory result = stockService.getLiveStockDataFromDatabase("AAPL");
        
        assertThat(result).isNotNull();
        assertThat(result.getSymbol()).isEqualTo("aapl");
        assertThat(result.getPrice()).isEqualByComparingTo("150.00");
        verify(stockPriceHistoryRepository).findBySymbolOrderByRecordedAtDesc("aapl");
        verify(marketDataService).getCurrentPrice("aapl");
    }
}


