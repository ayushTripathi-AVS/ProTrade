package com.stockTrck.service;

import com.stockTrck.entity.Account;
import com.stockTrck.repository.AccountRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Optional;

@Service
public class AccountService {

    private final AccountRepository accountRepository;

    private final BigDecimal initialBalance;

    public AccountService(AccountRepository accountRepository,
                          @Value("${account.initial-balance:100000.00}") BigDecimal initialBalance) {
        this.accountRepository = accountRepository;
        this.initialBalance = initialBalance;
    }

    public Account getOrCreateDefaultAccount() {
        Optional<Account> existing = accountRepository.findById(1L);
        if (existing.isPresent()) {
            return existing.get();
        }
        // Fallback: first or create
        return accountRepository.findAll().stream().findFirst()
                .orElseGet(() -> accountRepository.save(new Account(initialBalance)));
    }

    @Transactional
    public boolean debitIfSufficient(BigDecimal amount) {
        Account account = getOrCreateDefaultAccount();
        if (account.getCashBalance().compareTo(amount) < 0) {
            return false;
        }
        account.setCashBalance(account.getCashBalance().subtract(amount));
        accountRepository.save(account);
        return true;
    }

    @Transactional
    public void credit(BigDecimal amount) {
        Account account = getOrCreateDefaultAccount();
        account.setCashBalance(account.getCashBalance().add(amount));
        accountRepository.save(account);
    }
}


