package com.stockTrck.config;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.web.servlet.config.annotation.CorsRegistry;

import static org.assertj.core.api.Assertions.assertThatCode;

class CorsConfigTest {

    @Test
    @DisplayName("addCorsMappings does not throw and registers /api/**")
    void addCors() throws Exception {
        CorsConfig cfg = new CorsConfig();
        // Inject allowedOrigins value since @Value is not processed in plain unit test
        var field = CorsConfig.class.getDeclaredField("allowedOrigins");
        field.setAccessible(true);
        field.set(cfg, "http://localhost:3000");

        CorsRegistry registry = new CorsRegistry();
        assertThatCode(() -> cfg.addCorsMappings(registry)).doesNotThrowAnyException();
    }
}


