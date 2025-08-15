package com.stockTrck.controller;

import com.stockTrck.entity.Stock;
import com.stockTrck.entity.StockPriceHistory;
import com.stockTrck.service.NeuedaDataSyncService;
import com.stockTrck.service.StockService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.context.ActiveProfiles;
import static org.hamcrest.Matchers.closeTo;

import java.math.BigDecimal;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.hamcrest.Matchers.hasSize;

@WebMvcTest(StockController.class)
@ActiveProfiles("test")
class StockControllerTest {

    @Autowired private MockMvc mockMvc;
    @MockBean private StockService stockService;
    @MockBean private NeuedaDataSyncService neuedaDataSyncService;

    @Test
    @DisplayName("GET /api/stock returns array")
    void getStocks() throws Exception {
        Stock s = new Stock(); s.setTickerSymbol("aapl"); s.setCurrentPrice(new BigDecimal("1")); s.setVolume(1L);
        Mockito.when(stockService.getAllStocks()).thenReturn(List.of(s));
        mockMvc.perform(get("/api/stock")).andExpect(status().isOk()).andExpect(jsonPath("$[0].tickerSymbol").value("aapl"));
    }

    @Test
    @DisplayName("GET /api/stock/{id} 404 when missing")
    void getMissing() throws Exception {
        Mockito.when(stockService.getStockById(1L)).thenReturn(Optional.empty());
        mockMvc.perform(get("/api/stock/1")).andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("GET /api/stock/live/{ticker} returns latest history or 404")
    void live() throws Exception {
        StockPriceHistory h = new StockPriceHistory();
        h.setSymbol("aapl");
        h.setPrice(new BigDecimal("10"));
        Mockito.when(stockService.getLiveStockDataFromDatabase(anyString())).thenReturn(h);
        mockMvc.perform(get("/api/stock/live/aapl")).andExpect(status().isOk()).andExpect(jsonPath("$.price", closeTo(10.0, 0.0001)));
    }

    @Test
    @DisplayName("POST /api/stock/{ticker} creates or updates")
    void upsert() throws Exception {
        Stock s = new Stock(); s.setTickerSymbol("aapl"); s.setCurrentPrice(new BigDecimal("1"));
        Mockito.when(stockService.createOrUpdateStock("aapl")).thenReturn(s);
        mockMvc.perform(post("/api/stock/aapl").contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                                  .andExpect(jsonPath("$.tickerSymbol").value("aapl"));
      }

      @Test
      @DisplayName("GET /stock/watchlist returns all tracked stocks")
      void getWatchlist() throws Exception {
          Stock stock1 = new Stock("AAPL", "Apple Inc");
          Stock stock2 = new Stock("MSFT", "Microsoft Corporation");
          
          Mockito.when(stockService.getAllTrackedStocks()).thenReturn(List.of(stock1, stock2));

          mockMvc.perform(get("/api/stock/watchlist"))
              .andExpect(status().isOk())
              .andExpect(jsonPath("$", hasSize(2)))
              .andExpect(jsonPath("$[0].tickerSymbol").value("AAPL"))
              .andExpect(jsonPath("$[1].tickerSymbol").value("MSFT"));
      }

      @Test
      @DisplayName("GET /stock/symbol/{symbol} returns 404 for non-existent symbol")
      void getStockBySymbol_NotFound() throws Exception {
          when(stockService.getStockByTicker("INVALID")).thenReturn(Optional.empty());
          
          mockMvc.perform(get("/api/stock/symbol/INVALID"))
              .andExpect(status().isNotFound());
      }

      @Test
      @DisplayName("GET /stock/symbol/{symbol} returns stock when found")
      void getStockBySymbol_Found() throws Exception {
          Stock stock = new Stock("AAPL", "Apple Inc");
          when(stockService.getStockByTicker("AAPL")).thenReturn(Optional.of(stock));
          
          mockMvc.perform(get("/api/stock/symbol/AAPL"))
              .andExpect(status().isOk())
              .andExpect(jsonPath("$.tickerSymbol").value("AAPL"));
      }

      @Test
      @DisplayName("POST /stock/{ticker} creates or updates stock")
      void createOrUpdateStock() throws Exception {
          Stock newStock = new Stock("GOOGL", "Alphabet Inc");
          newStock.setStockId(1L);
          
          when(stockService.createOrUpdateStock("GOOGL")).thenReturn(newStock);

          mockMvc.perform(post("/api/stock/GOOGL")
                  .contentType(MediaType.APPLICATION_JSON))
              .andExpect(status().isOk())
              .andExpect(jsonPath("$.tickerSymbol").value("GOOGL"))
              .andExpect(jsonPath("$.companyName").value("Alphabet Inc"));
      }

      @Test
      @DisplayName("GET /stock/live/{ticker} returns live data when found")
      void getLiveStockData_Found() throws Exception {
          StockPriceHistory mockHistory = new StockPriceHistory("AAPL", "Apple Inc", 
              new BigDecimal("150.00"), 1L, LocalTime.of(10, 30));
          mockHistory.setHistoryId(1L);
          
          when(stockService.getLiveStockDataFromDatabase("AAPL")).thenReturn(mockHistory);
          
          mockMvc.perform(get("/api/stock/live/AAPL"))
              .andExpect(status().isOk())
              .andExpect(jsonPath("$.historyId").value(1))
              .andExpect(jsonPath("$.symbol").value("AAPL"))
              .andExpect(jsonPath("$.companyName").value("Apple Inc"))
              .andExpect(jsonPath("$.price").value(150.0))
              .andExpect(jsonPath("$.periodNumber").value(1));
      }

      @Test
      @DisplayName("GET /stock/live/{ticker} returns 404 when not found")
      void getLiveStockData_NotFound() throws Exception {
          when(stockService.getLiveStockDataFromDatabase("INVALID")).thenReturn(null);
          
          mockMvc.perform(get("/api/stock/live/INVALID"))
              .andExpect(status().isNotFound());
      }

      @Test
      @DisplayName("GET /stock/symbols returns available symbols")
      void getAvailableSymbols_Success() throws Exception {
          when(stockService.getAvailableSymbolsFromDatabase()).thenReturn(List.of("AAPL", "MSFT", "GOOGL"));
          
          mockMvc.perform(get("/api/stock/symbols"))
              .andExpect(status().isOk())
              .andExpect(jsonPath("$", hasSize(3)))
              .andExpect(jsonPath("$[0]").value("AAPL"))
              .andExpect(jsonPath("$[1]").value("MSFT"))
              .andExpect(jsonPath("$[2]").value("GOOGL"));
      }

      @Test
      @DisplayName("GET /stock/symbols falls back to external API when database empty")
      void getAvailableSymbols_Fallback() throws Exception {
          when(stockService.getAvailableSymbolsFromDatabase()).thenReturn(List.of());
          when(stockService.getAvailableSymbols()).thenReturn(List.of("TSLA", "NVDA"));
          
          mockMvc.perform(get("/api/stock/symbols"))
              .andExpect(status().isOk())
              .andExpect(jsonPath("$", hasSize(2)))
              .andExpect(jsonPath("$[0]").value("TSLA"))
              .andExpect(jsonPath("$[1]").value("NVDA"));
      }

      @Test
      @DisplayName("GET /stock/symbols handles exception gracefully")
      void getAvailableSymbols_Exception() throws Exception {
          when(stockService.getAvailableSymbolsFromDatabase()).thenThrow(new RuntimeException("Database error"));
          
          mockMvc.perform(get("/api/stock/symbols"))
              .andExpect(status().isOk())
              .andExpect(jsonPath("$", hasSize(0)));
      }

      @Test
      @DisplayName("POST /stock/update-prices triggers price update")
      void updatePrices_Success() throws Exception {
          doNothing().when(stockService).updateUserStockPrices();
          
          mockMvc.perform(post("/api/stock/update-prices"))
              .andExpect(status().isOk())
              .andExpect(content().string("Stock prices updated successfully"));
          
          verify(stockService).updateUserStockPrices();
      }

      @Test
      @DisplayName("POST /stock/update-prices handles service exception")
      void updatePrices_Exception() throws Exception {
          doThrow(new RuntimeException("Update failed")).when(stockService).updateUserStockPrices();
          
          mockMvc.perform(post("/api/stock/update-prices"))
              .andExpect(status().isInternalServerError())
              .andExpect(content().string(containsString("Failed to update prices")));
      }
  }
  
  
 