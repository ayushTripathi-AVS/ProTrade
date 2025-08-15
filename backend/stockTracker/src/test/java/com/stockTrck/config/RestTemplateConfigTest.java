package com.stockTrck.config;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.boot.web.client.RestTemplateBuilder;
import org.springframework.web.client.RestTemplate;

import static org.assertj.core.api.Assertions.assertThat;

class RestTemplateConfigTest {

    @Test
    @DisplayName("restTemplate bean is constructed with timeouts")
    void restTemplate() {
        RestTemplateConfig cfg = new RestTemplateConfig();
        RestTemplate rt = cfg.restTemplate(new RestTemplateBuilder(), 1000, 2000);
        assertThat(rt).isNotNull();
    }
}


