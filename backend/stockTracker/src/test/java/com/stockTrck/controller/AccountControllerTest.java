package com.stockTrck.controller;

import com.stockTrck.entity.Account;
import com.stockTrck.service.AccountService;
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

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.mockito.Mockito.*;
import static org.mockito.ArgumentMatchers.any;

@WebMvcTest(AccountController.class)
@ActiveProfiles("test")
class AccountControllerTest {

    @Autowired private MockMvc mockMvc;
    @MockBean private AccountService accountService;

    @Test
    @DisplayName("GET /api/account returns balance")
    void getAccount() throws Exception {
        Account acc = new Account(new BigDecimal("1000"));
        acc.setAccountId(1L);
        Mockito.when(accountService.getOrCreateDefaultAccount()).thenReturn(acc);
        mockMvc.perform(get("/api/account")).andExpect(status().isOk()).andExpect(jsonPath("$.cashBalance").value(1000.0));
    }

    @Test
    @DisplayName("POST /api/account/credit credits amount")
    void credit() throws Exception {
        Mockito.when(accountService.getOrCreateDefaultAccount()).thenReturn(new Account(new BigDecimal("1025")));
        mockMvc.perform(post("/api/account/credit").contentType(MediaType.APPLICATION_JSON).content("{\"amount\":25}"))
                .andExpect(status().isOk()).
                andExpect(jsonPath("$.cashBalance").value(1025.0));
    }

    @Test
    @DisplayName("POST /api/account/credit with valid amount")
    void creditAccount_ValidAmount() throws Exception {
        Account mockAccount = new Account(new BigDecimal("15000.00"));
        mockAccount.setAccountId(1L);
        
        when(accountService.getOrCreateDefaultAccount()).thenReturn(mockAccount);
        
        mockMvc.perform(post("/api/account/credit")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"amount\": 1000.00}"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.cashBalance").value(15000.00));
        
        verify(accountService).credit(new BigDecimal("1000.00"));
        verify(accountService, times(1)).getOrCreateDefaultAccount();
    }

    @Test
    @DisplayName("POST /api/account/credit with invalid amount returns 400")
    void creditAccount_InvalidAmount() throws Exception {
        mockMvc.perform(post("/api/account/credit")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"amount\": -100.00}"))
            .andExpect(status().isBadRequest());
        
        verify(accountService, never()).credit(any());
    }

    @Test
    @DisplayName("POST /api/account/credit with null request returns 400")
    void creditAccount_NullRequest() throws Exception {
        mockMvc.perform(post("/api/account/credit")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{}"))
            .andExpect(status().isBadRequest());
        
        verify(accountService, never()).credit(any());
    }

    @Test
    @DisplayName("POST /api/account/debit with sufficient funds")
    void debitAccount_SufficientFunds() throws Exception {
        Account mockAccount = new Account(new BigDecimal("8000.00"));
        mockAccount.setAccountId(1L);
        
        when(accountService.debitIfSufficient(new BigDecimal("500.00"))).thenReturn(true);
        when(accountService.getOrCreateDefaultAccount()).thenReturn(mockAccount);
        
        mockMvc.perform(post("/api/account/debit")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"amount\": 500.00}"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.cashBalance").value(8000.00));
        
        verify(accountService).debitIfSufficient(new BigDecimal("500.00"));
    }

    @Test
    @DisplayName("POST /api/account/debit with insufficient funds returns 400")
    void debitAccount_InsufficientFunds() throws Exception {
        when(accountService.debitIfSufficient(new BigDecimal("10000.00"))).thenReturn(false);
        
        mockMvc.perform(post("/api/account/debit")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"amount\": 10000.00}"))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.error").value("INSUFFICIENT_FUNDS"));
        
        verify(accountService).debitIfSufficient(new BigDecimal("10000.00"));
        verify(accountService, never()).getOrCreateDefaultAccount();
    }

    @Test
    @DisplayName("POST /api/account/debit with invalid amount returns 400")
    void debitAccount_InvalidAmount() throws Exception {
        mockMvc.perform(post("/api/account/debit")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"amount\": 0}"))
            .andExpect(status().isBadRequest());
        
        verify(accountService, never()).debitIfSufficient(any());
    }
}
