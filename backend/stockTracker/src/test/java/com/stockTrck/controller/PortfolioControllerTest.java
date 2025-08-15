package com.stockTrck.controller;

import com.stockTrck.entity.Stock;
import com.stockTrck.entity.Account;
import com.stockTrck.service.AccountService;
import com.stockTrck.service.StockService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.List;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.mockito.Mockito.*;
import static org.hamcrest.Matchers.hasSize;

@WebMvcTest(PortfolioController.class)
@ActiveProfiles("test")
class PortfolioControllerTest {

    @Autowired private MockMvc mockMvc;
    @MockBean private StockService stockService;
    @MockBean private AccountService accountService;

    @Test
    @DisplayName("GET /api/portfolio returns computed metrics")
    void portfolio() throws Exception {
        Stock s = new Stock();
        s.setTickerSymbol("aapl");
        s.setCurrentPrice(new BigDecimal("100"));
        s.setPreviousClose(new BigDecimal("90"));
        s.setVolume(2L);
        Mockito.when(stockService.getAllStocks()).thenReturn(List.of(s));
        var acc = new com.stockTrck.entity.Account(new BigDecimal("50000"));
        Mockito.when(accountService.getOrCreateDefaultAccount()).thenReturn(acc);

        mockMvc.perform(get("/api/portfolio"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalValue").value(200.0))
                .andExpect(jsonPath("$.cashBalance").value(50000.0));
    }

    @Test
    @DisplayName("GET /api/portfolio handles empty stock list")
    void getPortfolioData_EmptyStocks() throws Exception {
        Account mockAccount = new Account(new BigDecimal("10000.00"));
        mockAccount.setAccountId(1L);
        
        when(stockService.getAllStocks()).thenReturn(List.of());
        when(accountService.getOrCreateDefaultAccount()).thenReturn(mockAccount);
        
        mockMvc.perform(get("/api/portfolio"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.totalValue").value(0.0))
            .andExpect(jsonPath("$.totalInvested").value(0.0))
            .andExpect(jsonPath("$.totalGain").value(0.0))
            .andExpect(jsonPath("$.totalGainPercent").value(0.0))
            .andExpect(jsonPath("$.dailyGain").value(0.0))
            .andExpect(jsonPath("$.dailyGainPercent").value(0.0))
            .andExpect(jsonPath("$.totalStocks").value(0))
            .andExpect(jsonPath("$.cashBalance").value(10000.0));
    }

    @Test
    @DisplayName("GET /api/portfolio with multiple stocks calculates correctly")
    void getPortfolioData_MultipleStocks() throws Exception {
        Stock stock1 = new Stock("AAPL", "Apple Inc");
        stock1.setCurrentPrice(new BigDecimal("150.00"));
        stock1.setPreviousClose(new BigDecimal("145.00"));
        stock1.setVolume(10L);
        
        Stock stock2 = new Stock("MSFT", "Microsoft");
        stock2.setCurrentPrice(new BigDecimal("300.00"));
        stock2.setPreviousClose(new BigDecimal("290.00"));
        stock2.setVolume(5L);
        
        Account mockAccount = new Account(new BigDecimal("5000.00"));
        mockAccount.setAccountId(1L);
        
        when(stockService.getAllStocks()).thenReturn(List.of(stock1, stock2));
        when(accountService.getOrCreateDefaultAccount()).thenReturn(mockAccount);
        
        mockMvc.perform(get("/api/portfolio"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.totalValue").value(3000.0)) // 150*10 + 300*5
            .andExpect(jsonPath("$.totalInvested").value(2900.0)) // 145*10 + 290*5
            .andExpect(jsonPath("$.dailyGain").value(100.0)) // (150-145)*10 + (300-290)*5
            .andExpect(jsonPath("$.totalStocks").value(2))
            .andExpect(jsonPath("$.cashBalance").value(5000.0));
    }

    @Test
    @DisplayName("GET /api/portfolio handles service exception")
    void getPortfolioData_ServiceException() throws Exception {
        when(stockService.getAllStocks()).thenThrow(new RuntimeException("Database error"));
        
        mockMvc.perform(get("/api/portfolio"))
            .andExpect(status().isInternalServerError());
    }

    @Test
    @DisplayName("GET /api/portfolio/holdings returns holdings data")
    void getHoldings_Success() throws Exception {
        Stock stock = new Stock("AAPL", "Apple Inc");
        stock.setStockId(1L);
        stock.setCurrentPrice(new BigDecimal("150.00"));
        stock.setPreviousClose(new BigDecimal("145.00"));
        stock.setVolume(10L);
        
        when(stockService.getAllStocks()).thenReturn(List.of(stock));
        
        mockMvc.perform(get("/api/portfolio/holdings"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$", hasSize(1)))
            .andExpect(jsonPath("$[0].stockId").value(1))
            .andExpect(jsonPath("$[0].symbol").value("AAPL"))
            .andExpect(jsonPath("$[0].companyName").value("Apple Inc"))
            .andExpect(jsonPath("$[0].shares").value(10))
            .andExpect(jsonPath("$[0].currentPrice").value(150.0))
            .andExpect(jsonPath("$[0].marketValue").value(1500.0));
    }

    @Test
    @DisplayName("GET /api/portfolio/holdings handles null values gracefully")
    void getHoldings_NullValues() throws Exception {
        Stock stock = new Stock("TEST", "Test Company");
        stock.setStockId(2L);
        // Leave currentPrice, previousClose, and volume as null
        
        when(stockService.getAllStocks()).thenReturn(List.of(stock));
        
        mockMvc.perform(get("/api/portfolio/holdings"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$", hasSize(1)))
            .andExpect(jsonPath("$[0].stockId").value(2))
            .andExpect(jsonPath("$[0].symbol").value("TEST"))
            .andExpect(jsonPath("$[0].shares").value(0))
            .andExpect(jsonPath("$[0].marketValue").value(0.0))
            .andExpect(jsonPath("$[0].gainLoss").value(0.0))
            .andExpect(jsonPath("$[0].gainLossPercent").value(0.0));
    }

    @Test
    @DisplayName("GET /api/portfolio/holdings handles service exception")
    void getHoldings_ServiceException() throws Exception {
        when(stockService.getAllStocks()).thenThrow(new RuntimeException("Database error"));
        
        mockMvc.perform(get("/api/portfolio/holdings"))
            .andExpect(status().isInternalServerError());
    }
}
