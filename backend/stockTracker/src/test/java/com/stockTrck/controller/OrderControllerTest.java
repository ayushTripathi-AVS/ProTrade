package com.stockTrck.controller;

import com.stockTrck.entity.Order;
import com.stockTrck.service.OrderService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(OrderController.class)
@ActiveProfiles("test")
class OrderControllerTest {

    @Autowired private MockMvc mockMvc;
    @MockBean private OrderService orderService;

    private Order buildOrder(Long id, String ticker, Order.OrderType type, long qty, BigDecimal price, Order.OrderStatus status) {
        Order o = new Order(ticker, type, qty, price);
        o.setOrderId(id);
        o.setStatus(status);
        return o;
    }

    @Test
    @DisplayName("GET /api/order returns list")
    void listOrders() throws Exception {
        Mockito.when(orderService.getAllOrders()).thenReturn(List.of(buildOrder(1L, "aapl", Order.OrderType.BUY, 1, new BigDecimal("10"), Order.OrderStatus.COMPLETED)));
        mockMvc.perform(get("/api/order"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].tickerSymbol").value("aapl"));
    }

    @Test
    @DisplayName("GET /api/order/{id} returns 404 when missing")
    void getMissing() throws Exception {
        Mockito.when(orderService.getOrderById(1L)).thenReturn(Optional.empty());
        mockMvc.perform(get("/api/order/1")).andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("GET /api/order/ticker/{ticker} returns list")
    void byTicker() throws Exception {
        Mockito.when(orderService.getOrdersByTicker("aapl")).thenReturn(List.of(buildOrder(2L, "aapl", Order.OrderType.SELL, 2, new BigDecimal("11"), Order.OrderStatus.COMPLETED)));
        mockMvc.perform(get("/api/order/ticker/aapl")).andExpect(status().isOk()).andExpect(jsonPath("$[0].orderId").value(2));
    }

    @Test
    @DisplayName("GET /api/order/status/{status} bad status -> 400")
    void badStatus() throws Exception {
        mockMvc.perform(get("/api/order/status/unknown"))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("POST /api/order creates order")
    void createOrder() throws Exception {
        Mockito.when(orderService.createOrder(eq("aapl"), eq(Order.OrderType.BUY), eq(1L), any(BigDecimal.class)))
                .thenReturn(buildOrder(5L, "aapl", Order.OrderType.BUY, 1, new BigDecimal("10"), Order.OrderStatus.COMPLETED));

        String body = "{\n  \"tickerSymbol\": \"aapl\", \"orderType\": \"BUY\", \"quantity\": 1, \"price\": 10\n}";
        mockMvc.perform(post("/api/order").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.orderId").value(5))
                .andExpect(jsonPath("$.status").value("COMPLETED"));
    }

    @Test
    @DisplayName("PUT /api/order/{id}/status updates status")
    void updateStatus() throws Exception {
        Mockito.when(orderService.updateOrderStatus(eq(9L), eq(Order.OrderStatus.COMPLETED)))
                .thenReturn(buildOrder(9L, "aapl", Order.OrderType.BUY, 1, new BigDecimal("10"), Order.OrderStatus.COMPLETED));
        String body = "{\"status\":\"COMPLETED\"}";
        mockMvc.perform(put("/api/order/9/status").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("COMPLETED"));
    }

    @Test
    @DisplayName("DELETE /api/order/{id} ok")
    void deleteOrder() throws Exception {
        mockMvc.perform(delete("/api/order/7")).andExpect(status().isOk());
    }

    @Test
    @DisplayName("GET /api/order/{id} returns 404 when order not found")
    void getOrder_NotFound() throws Exception {
        Mockito.when(orderService.getOrderById(999L)).thenReturn(Optional.empty());
        
        mockMvc.perform(get("/api/order/999"))
            .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("PUT /api/order/{id}/status handles invalid status")
    void updateOrderStatus_InvalidStatus() throws Exception {
        mockMvc.perform(put("/api/order/1/status")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"status\":\"INVALID_STATUS\"}"))
            .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("POST /api/order handles invalid order data")
    void createOrder_InvalidData() throws Exception {
        mockMvc.perform(post("/api/order")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"tickerSymbol\":\"\",\"quantity\":-1}"))
            .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("GET /api/order/ticker/{ticker} returns empty list when no orders found")
    void getOrdersByTicker_Empty() throws Exception {
        Mockito.when(orderService.getOrdersByTicker("UNKNOWN")).thenReturn(List.of());
        
        mockMvc.perform(get("/api/order/ticker/UNKNOWN"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$").isArray())
            .andExpect(jsonPath("$.length()").value(0));
    }
}
