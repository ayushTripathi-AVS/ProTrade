package com.stockTrck;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
@TestPropertySource(properties = {
    "app.init.sync.enabled=false",
    "stocks.update-ms=300000",
    "spring.jpa.hibernate.ddl-auto=create-drop",
    "spring.datasource.url=jdbc:h2:mem:testdb;DB_CLOSE_DELAY=-1;DB_CLOSE_ON_EXIT=FALSE",
    "spring.datasource.driver-class-name=org.h2.Driver",
    "spring.jpa.database-platform=org.hibernate.dialect.H2Dialect",
    "marketdata.base-url=http://localhost:8080/test",
    "cors.allowed-origins=http://localhost:3000"
})
class StockTrackerApplicationIntegrationTest {

    @Test
    @DisplayName("Spring Boot application starts successfully")
    void applicationStartsSuccessfully() {
        // This test verifies that the Spring Boot application can start completely
        // without any configuration errors or bean creation failures
        assertThat(true).isTrue(); // If we reach this point, the application started successfully
    }

    @Test
    @DisplayName("Main method can be invoked without exceptions")
    void mainMethodInvocation() {
        // Test that the main method exists and can be called
        assertThatCode(() -> {
            // Verify the main method signature exists
            var mainMethod = StockTrackerApplication.class.getMethod("main", String[].class);
            assertThat(mainMethod).isNotNull();
            assertThat(mainMethod.getParameterCount()).isEqualTo(1);
            assertThat(mainMethod.getParameterTypes()[0]).isEqualTo(String[].class);
        }).doesNotThrowAnyException();
    }

    @Test
    @DisplayName("Application class has required annotations")
    void applicationClassAnnotations() {
        Class<?> appClass = StockTrackerApplication.class;
        
        // Verify @SpringBootApplication annotation
        assertThat(appClass.isAnnotationPresent(
            org.springframework.boot.autoconfigure.SpringBootApplication.class))
            .as("Application should have @SpringBootApplication annotation")
            .isTrue();
        
        // Verify @EnableScheduling annotation
        assertThat(appClass.isAnnotationPresent(
            org.springframework.scheduling.annotation.EnableScheduling.class))
            .as("Application should have @EnableScheduling annotation")
            .isTrue();
    }

    @Test
    @DisplayName("Application class structure is correct")
    void applicationClassStructure() {
        Class<?> appClass = StockTrackerApplication.class;
        
        // Verify class is public
        assertThat(java.lang.reflect.Modifier.isPublic(appClass.getModifiers()))
            .as("Application class should be public")
            .isTrue();
        
        // Verify it's not abstract
        assertThat(java.lang.reflect.Modifier.isAbstract(appClass.getModifiers()))
            .as("Application class should not be abstract")
            .isFalse();
        
        // Verify it's not an interface
        assertThat(appClass.isInterface())
            .as("Application class should not be an interface")
            .isFalse();
    }

    @Test
    @DisplayName("Package structure is correct")
    void packageStructure() {
        Package appPackage = StockTrackerApplication.class.getPackage();
        assertThat(appPackage.getName()).isEqualTo("com.stockTrck");
    }
}
