package com.stockTrck.dto;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;

class StockPriceDTOTest {

    @Test
    @DisplayName("Default constructor initializes empty DTO")
    void defaultConstructor() {
        StockPriceDTO dto = new StockPriceDTO();
        
        assertThat(dto.getSymbol()).isNull();
        assertThat(dto.getCompanyName()).isNull();
        assertThat(dto.getPrice()).isNull();
        assertThat(dto.getTimeStamp()).isNull();
        assertThat(dto.getPeriodNumber()).isNull();
    }

    @Test
    @DisplayName("Parameterized constructor sets all fields correctly")
    void parameterizedConstructor() {
        BigDecimal price = new BigDecimal("150.75");
        StockPriceDTO dto = new StockPriceDTO("AAPL", "Apple Inc", price, "14:30:00", 5);
        
        assertThat(dto.getSymbol()).isEqualTo("AAPL");
        assertThat(dto.getCompanyName()).isEqualTo("Apple Inc");
        assertThat(dto.getPrice()).isEqualByComparingTo("150.75");
        assertThat(dto.getTimeStamp()).isEqualTo("14:30:00");
        assertThat(dto.getPeriodNumber()).isEqualTo(5);
    }

    @Test
    @DisplayName("All getters and setters work correctly")
    void gettersAndSetters() {
        StockPriceDTO dto = new StockPriceDTO();
        
        // Test symbol
        dto.setSymbol("MSFT");
        assertThat(dto.getSymbol()).isEqualTo("MSFT");
        
        // Test company name
        dto.setCompanyName("Microsoft Corporation");
        assertThat(dto.getCompanyName()).isEqualTo("Microsoft Corporation");
        
        // Test price
        BigDecimal price = new BigDecimal("200.50");
        dto.setPrice(price);
        assertThat(dto.getPrice()).isEqualByComparingTo("200.50");
        
        // Test timestamp
        dto.setTimeStamp("09:45:30");
        assertThat(dto.getTimeStamp()).isEqualTo("09:45:30");
        
        // Test period number
        dto.setPeriodNumber(3);
        assertThat(dto.getPeriodNumber()).isEqualTo(3);
    }

    @Test
    @DisplayName("Handles null values gracefully")
    void handlesNullValues() {
        StockPriceDTO dto = new StockPriceDTO();
        
        dto.setSymbol(null);
        dto.setCompanyName(null);
        dto.setPrice(null);
        dto.setTimeStamp(null);
        dto.setPeriodNumber(null);
        
        assertThat(dto.getSymbol()).isNull();
        assertThat(dto.getCompanyName()).isNull();
        assertThat(dto.getPrice()).isNull();
        assertThat(dto.getTimeStamp()).isNull();
        assertThat(dto.getPeriodNumber()).isNull();
    }
}


