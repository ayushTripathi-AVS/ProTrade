package com.stockTrck.service;

import com.stockTrck.dto.StockPriceDTO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.http.HttpStatus;
import org.springframework.web.client.RestTemplate;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class MarketDataServiceTest {

    @Mock
    private RestTemplate restTemplate;

    @InjectMocks
    private MarketDataService marketDataService;

    @BeforeEach
    void setUp() {
        ReflectionTestUtils.setField(marketDataService, "baseUrl", "https://api.example.com");
    }

    @Test
    @DisplayName("getCurrentPrice returns price data when API call succeeds")
    void getCurrentPrice_Success() {
        // Arrange
        StockPriceDTO mockPrice = new StockPriceDTO("AAPL", "Apple Inc", 
            new BigDecimal("150.00"), "10:00:00", 1);
        StockPriceDTO[] mockResponse = {mockPrice};
        
        when(restTemplate.getForObject(anyString(), eq(StockPriceDTO[].class)))
            .thenReturn(mockResponse);

        // Act
        StockPriceDTO result = marketDataService.getCurrentPrice("AAPL");

        // Assert
        assertThat(result).isNotNull();
        assertThat(result.getSymbol()).isEqualTo("AAPL");
        assertThat(result.getCompanyName()).isEqualTo("Apple Inc");
        assertThat(result.getPrice()).isEqualByComparingTo("150.00");
    }

    @Test
    @DisplayName("getCurrentPrice returns null when API returns empty array")
    void getCurrentPrice_EmptyResponse() {
        // Arrange
        when(restTemplate.getForObject(anyString(), eq(StockPriceDTO[].class)))
            .thenReturn(new StockPriceDTO[0]);

        // Act
        StockPriceDTO result = marketDataService.getCurrentPrice("INVALID");

        // Assert
        assertThat(result).isNull();
    }

    @Test
    @DisplayName("getCurrentPrice returns null when API returns null")
    void getCurrentPrice_NullResponse() {
        // Arrange
        when(restTemplate.getForObject(anyString(), eq(StockPriceDTO[].class)))
            .thenReturn(null);

        // Act
        StockPriceDTO result = marketDataService.getCurrentPrice("INVALID");

        // Assert
        assertThat(result).isNull();
    }

    @Test
    @DisplayName("getCurrentPrice handles NotFound exception")
    void getCurrentPrice_NotFound() {
        // Arrange
        when(restTemplate.getForObject(anyString(), eq(StockPriceDTO[].class)))
            .thenThrow(new HttpClientErrorException(HttpStatus.NOT_FOUND));

        // Act
        StockPriceDTO result = marketDataService.getCurrentPrice("INVALID");

        // Assert
        assertThat(result).isNull();
    }

    @Test
    @DisplayName("getCurrentPrice handles general exception")
    void getCurrentPrice_GeneralException() {
        // Arrange
        when(restTemplate.getForObject(anyString(), eq(StockPriceDTO[].class)))
            .thenThrow(new RuntimeException("Network error"));

        // Act
        StockPriceDTO result = marketDataService.getCurrentPrice("AAPL");

        // Assert
        assertThat(result).isNull();
    }

    @Test
    @DisplayName("getHistoricalPrices returns empty list when API call fails")
    void getHistoricalPrices_Failure() {
        // Arrange
        when(restTemplate.getForObject(anyString(), eq(StockPriceDTO[].class)))
            .thenThrow(new RuntimeException("API failure"));

        // Act
        List<StockPriceDTO> result = marketDataService.getHistoricalPrices("AAPL", 5);

        // Assert
        assertThat(result).isEmpty();
    }

    @Test
    @DisplayName("getHistoricalPrices returns data when API call succeeds")
    void getHistoricalPrices_Success() {
        // Arrange
        StockPriceDTO price1 = new StockPriceDTO("AAPL", "Apple Inc", 
            new BigDecimal("150.00"), "10:00:00", 1);
        StockPriceDTO price2 = new StockPriceDTO("AAPL", "Apple Inc", 
            new BigDecimal("149.50"), "09:30:00", 0);
        StockPriceDTO[] mockResponse = {price1, price2};
        
        when(restTemplate.getForObject(anyString(), eq(StockPriceDTO[].class)))
            .thenReturn(mockResponse);

        // Act
        List<StockPriceDTO> result = marketDataService.getHistoricalPrices("AAPL", 2);

        // Assert
        assertThat(result).hasSize(2);
        assertThat(result.get(0).getPrice()).isEqualByComparingTo("150.00");
        assertThat(result.get(1).getPrice()).isEqualByComparingTo("149.50");
    }

    @Test
    @DisplayName("getHistoricalPrices returns empty list when response is null")
    void getHistoricalPrices_NullResponse() {
        // Arrange
        when(restTemplate.getForObject(anyString(), eq(StockPriceDTO[].class)))
            .thenReturn(null);

        // Act
        List<StockPriceDTO> result = marketDataService.getHistoricalPrices("AAPL", 5);

        // Assert
        assertThat(result).isEmpty();
    }
}