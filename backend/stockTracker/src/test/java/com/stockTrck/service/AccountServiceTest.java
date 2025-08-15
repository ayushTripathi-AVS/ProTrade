package com.stockTrck.service;

import com.stockTrck.entity.Account;
import com.stockTrck.repository.AccountRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.math.BigDecimal;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

class AccountServiceTest {

    @Mock private AccountRepository accountRepository;
    @InjectMocks private AccountService accountService;

    @BeforeEach
    void setup() { MockitoAnnotations.openMocks(this); }

    @Test
    @DisplayName("getOrCreateDefaultAccount returns existing or creates one")
    void getOrCreate() {
        when(accountRepository.findById(1L)).thenReturn(Optional.empty());
        when(accountRepository.findAll()).thenReturn(java.util.List.of());
        when(accountRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));
        Account a = accountService.getOrCreateDefaultAccount();
        assertThat(a).isNotNull();
    }

    @Test
    @DisplayName("debitIfSufficient debits only when enough funds")
    void debit() {
        Account a = new Account(new BigDecimal("100"));
        when(accountRepository.findById(1L)).thenReturn(Optional.of(a));
        boolean ok = accountService.debitIfSufficient(new BigDecimal("60"));
        assertThat(ok).isTrue();
        assertThat(a.getCashBalance()).isEqualByComparingTo("40");
    }

    @Test
    @DisplayName("credit adds funds")
    void credit() {
        Account a = new Account(new BigDecimal("100"));
        when(accountRepository.findById(1L)).thenReturn(Optional.of(a));
        accountService.credit(new BigDecimal("25"));
        assertThat(a.getCashBalance()).isEqualByComparingTo("125");
        verify(accountRepository, atLeastOnce()).save(a);
    }
}
