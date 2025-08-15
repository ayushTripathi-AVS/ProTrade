package com.stockTrck;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import org.springframework.boot.SpringApplication;
import org.springframework.context.ConfigurableApplicationContext;

import java.lang.reflect.Method;
import java.lang.reflect.Modifier;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;

class StockTrackerApplicationUnitTest {

    @Test
    @DisplayName("Main method exists with correct signature")
    void mainMethodSignature() throws NoSuchMethodException {
        Method mainMethod = StockTrackerApplication.class.getMethod("main", String[].class);
        
        assertThat(mainMethod).isNotNull();
        assertThat(Modifier.isPublic(mainMethod.getModifiers())).isTrue();
        assertThat(Modifier.isStatic(mainMethod.getModifiers())).isTrue();
        assertThat(mainMethod.getReturnType()).isEqualTo(void.class);
        assertThat(mainMethod.getParameterCount()).isEqualTo(1);
        assertThat(mainMethod.getParameterTypes()[0]).isEqualTo(String[].class);
    }

    @Test
    @DisplayName("Main method calls SpringApplication.run")
    void mainMethodCallsSpringApplicationRun() {
        // Mock SpringApplication.run to prevent actual application startup
        try (MockedStatic<SpringApplication> springAppMock = Mockito.mockStatic(SpringApplication.class)) {
            ConfigurableApplicationContext mockContext = Mockito.mock(ConfigurableApplicationContext.class);
            springAppMock.when(() -> SpringApplication.run(eq(StockTrackerApplication.class), any(String[].class)))
                         .thenReturn(mockContext);
            
            // Call the main method
            assertThatCode(() -> StockTrackerApplication.main(new String[]{}))
                .doesNotThrowAnyException();
            
            // Verify SpringApplication.run was called with correct parameters
            springAppMock.verify(() -> SpringApplication.run(StockTrackerApplication.class, new String[]{}));
        }
    }

    @Test
    @DisplayName("Main method handles command line arguments")
    void mainMethodHandlesArguments() {
        // Mock SpringApplication.run to prevent actual application startup
        try (MockedStatic<SpringApplication> springAppMock = Mockito.mockStatic(SpringApplication.class)) {
            ConfigurableApplicationContext mockContext = Mockito.mock(ConfigurableApplicationContext.class);
            String[] testArgs = {"--spring.profiles.active=test", "--server.port=8081"};
            
            springAppMock.when(() -> SpringApplication.run(eq(StockTrackerApplication.class), any(String[].class)))
                         .thenReturn(mockContext);
            
            // Call the main method with arguments
            assertThatCode(() -> StockTrackerApplication.main(testArgs))
                .doesNotThrowAnyException();
            
            // Verify SpringApplication.run was called with the provided arguments
            springAppMock.verify(() -> SpringApplication.run(StockTrackerApplication.class, testArgs));
        }
    }

    @Test
    @DisplayName("Application class has @SpringBootApplication annotation")
    void hasSpringBootApplicationAnnotation() {
        assertThat(StockTrackerApplication.class.isAnnotationPresent(
            org.springframework.boot.autoconfigure.SpringBootApplication.class))
            .isTrue();
    }

    @Test
    @DisplayName("Application class has @EnableScheduling annotation")
    void hasEnableSchedulingAnnotation() {
        assertThat(StockTrackerApplication.class.isAnnotationPresent(
            org.springframework.scheduling.annotation.EnableScheduling.class))
            .isTrue();
    }

    @Test
    @DisplayName("SpringBootApplication annotation has correct configuration")
    void springBootApplicationAnnotationConfiguration() {
        org.springframework.boot.autoconfigure.SpringBootApplication annotation = 
            StockTrackerApplication.class.getAnnotation(
                org.springframework.boot.autoconfigure.SpringBootApplication.class);
        
        assertThat(annotation).isNotNull();
        // Verify default scan base packages (should scan current package and sub-packages)
        assertThat(annotation.scanBasePackages()).isEmpty(); // Default behavior
    }

    @Test
    @DisplayName("Application class is in correct package")
    void correctPackage() {
        assertThat(StockTrackerApplication.class.getPackage().getName())
            .isEqualTo("com.stockTrck");
    }

    @Test
    @DisplayName("Application class is properly structured")
    void classStructure() {
        Class<?> clazz = StockTrackerApplication.class;
        
        // Should be public
        assertThat(Modifier.isPublic(clazz.getModifiers())).isTrue();
        
        // Should not be abstract
        assertThat(Modifier.isAbstract(clazz.getModifiers())).isFalse();
        
        // Should not be final (Spring Boot applications typically aren't final)
        assertThat(Modifier.isFinal(clazz.getModifiers())).isFalse();
        
        // Should not be an interface
        assertThat(clazz.isInterface()).isFalse();
        
        // Should extend Object (default)
        assertThat(clazz.getSuperclass()).isEqualTo(Object.class);
    }

    @Test
    @DisplayName("Application class has no-arg constructor")
    void hasDefaultConstructor() {
        assertThatCode(() -> {
            StockTrackerApplication app = new StockTrackerApplication();
            assertThat(app).isNotNull();
        }).doesNotThrowAnyException();
    }
}
