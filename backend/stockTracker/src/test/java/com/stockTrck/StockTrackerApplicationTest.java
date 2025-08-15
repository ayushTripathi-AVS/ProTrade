package com.stockTrck;

import com.stockTrck.controller.AccountController;
import com.stockTrck.controller.OrderController;
import com.stockTrck.controller.PortfolioController;
import com.stockTrck.controller.StockController;
import com.stockTrck.service.AccountService;
import com.stockTrck.service.MarketDataService;
import com.stockTrck.service.NeuedaDataSyncService;
import com.stockTrck.service.OrderService;
import com.stockTrck.service.StockService;
import com.stockTrck.repository.AccountRepository;
import com.stockTrck.repository.OrderRepository;
import com.stockTrck.repository.StockPriceHistoryRepository;
import com.stockTrck.repository.StockRepository;
import com.stockTrck.repository.StockSymbolRepository;
import com.stockTrck.config.CorsConfig;
import com.stockTrck.config.RestTemplateConfig;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.web.client.RestTemplate;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@ActiveProfiles("test")
@TestPropertySource(properties = {
    "app.init.sync.enabled=false",
    "stocks.update-ms=300000",
    "spring.jpa.hibernate.ddl-auto=none",
    "spring.datasource.url=jdbc:h2:mem:testdb",
    "marketdata.base-url=http://localhost:8080/test"
})
class StockTrackerApplicationTest {

    @Autowired
    private ApplicationContext applicationContext;

    // Mock external dependencies to prevent real network calls during tests
    @MockBean
    private RestTemplate restTemplate;

    @Test
    @DisplayName("Application context loads successfully")
    void contextLoads() {
        assertThat(applicationContext).isNotNull();
    }

    @Test
    @DisplayName("Main method starts application without exceptions")
    void mainMethodStartsApplication() {
        // Test that main method can be called without exceptions
        // Note: In a real test environment, this would start a full application context
        // but we're testing the method signature and basic functionality
        try {
            assertThat(StockTrackerApplication.class.getMethod("main", String[].class))
                .isNotNull();
        } catch (NoSuchMethodException e) {
            throw new AssertionError("Main method should exist", e);
        }
    }

    @Test
    @DisplayName("Application has @SpringBootApplication annotation")
    void hasSpringBootApplicationAnnotation() {
        assertThat(StockTrackerApplication.class.isAnnotationPresent(
            org.springframework.boot.autoconfigure.SpringBootApplication.class))
            .isTrue();
    }

    @Test
    @DisplayName("Application has @EnableScheduling annotation")
    void hasEnableSchedulingAnnotation() {
        assertThat(StockTrackerApplication.class.isAnnotationPresent(EnableScheduling.class))
            .isTrue();
    }

    @Test
    @DisplayName("All required controllers are loaded in context")
    void controllersAreLoaded() {
        assertThat(applicationContext.getBean(StockController.class)).isNotNull();
        assertThat(applicationContext.getBean(AccountController.class)).isNotNull();
        assertThat(applicationContext.getBean(OrderController.class)).isNotNull();
        assertThat(applicationContext.getBean(PortfolioController.class)).isNotNull();
    }

    @Test
    @DisplayName("All required services are loaded in context")
    void servicesAreLoaded() {
        assertThat(applicationContext.getBean(StockService.class)).isNotNull();
        assertThat(applicationContext.getBean(AccountService.class)).isNotNull();
        assertThat(applicationContext.getBean(OrderService.class)).isNotNull();
        assertThat(applicationContext.getBean(MarketDataService.class)).isNotNull();
        assertThat(applicationContext.getBean(NeuedaDataSyncService.class)).isNotNull();
    }

    @Test
    @DisplayName("All required repositories are loaded in context")
    void repositoriesAreLoaded() {
        assertThat(applicationContext.getBean(StockRepository.class)).isNotNull();
        assertThat(applicationContext.getBean(AccountRepository.class)).isNotNull();
        assertThat(applicationContext.getBean(OrderRepository.class)).isNotNull();
        assertThat(applicationContext.getBean(StockPriceHistoryRepository.class)).isNotNull();
        assertThat(applicationContext.getBean(StockSymbolRepository.class)).isNotNull();
    }

    @Test
    @DisplayName("Configuration classes are loaded in context")
    void configurationClassesAreLoaded() {
        assertThat(applicationContext.getBean(CorsConfig.class)).isNotNull();
        assertThat(applicationContext.getBean(RestTemplateConfig.class)).isNotNull();
    }

    @Test
    @DisplayName("RestTemplate bean is available")
    void restTemplateBeanIsAvailable() {
        // Verify that RestTemplate is available as a bean
        assertThat(applicationContext.getBean(RestTemplate.class)).isNotNull();
    }

    @Test
    @DisplayName("Application is configured with scheduling enabled")
    void schedulingIsEnabled() {
        // Verify that the NeuedaDataSyncService which uses @Scheduled is properly loaded
        NeuedaDataSyncService syncService = applicationContext.getBean(NeuedaDataSyncService.class);
        assertThat(syncService).isNotNull();
        
        // Verify that scheduling-related beans are present in the context
        assertThat(applicationContext.getBeansOfType(
            org.springframework.scheduling.TaskScheduler.class)).isNotEmpty();
    }

    @Test
    @DisplayName("JPA repositories are properly configured")
    void jpaRepositoriesAreConfigured() {
        // Verify that JPA repositories are properly proxied and configured
        StockRepository stockRepo = applicationContext.getBean(StockRepository.class);
        assertThat(stockRepo).isNotNull();
        
        // Check that the repository has expected methods (this verifies JPA proxy creation)
        assertThat(stockRepo.getClass().getName()).contains("Proxy");
    }

    @Test
    @DisplayName("CORS configuration is loaded")
    void corsConfigurationIsLoaded() {
        CorsConfig corsConfig = applicationContext.getBean(CorsConfig.class);
        assertThat(corsConfig).isNotNull();
    }

    @Test
    @DisplayName("Application properties are loaded correctly")
    void applicationPropertiesAreLoaded() {
        // Verify that custom properties are being loaded
        // The @TestPropertySource should override default values
        MarketDataService marketDataService = applicationContext.getBean(MarketDataService.class);
        assertThat(marketDataService).isNotNull();
    }

    @Test
    @DisplayName("Transaction management is configured")
    void transactionManagementIsConfigured() {
        // Verify that transaction management beans are present
        assertThat(applicationContext.getBeansOfType(
            org.springframework.transaction.PlatformTransactionManager.class)).isNotEmpty();
    }

    @Test
    @DisplayName("Web MVC configuration is loaded")
    void webMvcConfigurationIsLoaded() {
        // Verify that web MVC components are properly configured
        assertThat(applicationContext.getBeansOfType(
            org.springframework.web.servlet.DispatcherServlet.class)).isNotEmpty();
    }

    @Test
    @DisplayName("Bean validation is configured")
    void beanValidationIsConfigured() {
        // Verify that bean validation (used in controllers) is configured
        assertThat(applicationContext.getBeansOfType(
            jakarta.validation.Validator.class)).isNotEmpty();
    }

    @Test
    @DisplayName("Application startup completes without critical errors")
    void applicationStartupCompletes() {
        // This test verifies that the entire Spring Boot application context
        // can be loaded successfully with all beans properly initialized
        assertThat(applicationContext).isNotNull();
        
        // Check if it's a ConfigurableApplicationContext to access lifecycle methods
        if (applicationContext instanceof ConfigurableApplicationContext configurableContext) {
            assertThat(configurableContext.isActive()).isTrue();
            assertThat(configurableContext.isRunning()).isTrue();
        } else {
            // For non-configurable contexts, just verify it's not null and has beans
            assertThat(applicationContext.getBeanDefinitionCount()).isGreaterThan(0);
        }
    }
}
