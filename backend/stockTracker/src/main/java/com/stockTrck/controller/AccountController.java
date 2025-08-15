package com.stockTrck.controller;

import com.stockTrck.entity.Account;
import com.stockTrck.service.AccountService;
import jakarta.validation.constraints.Min;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.Map;

@RestController
@RequestMapping("/api")
@Validated
public class AccountController {

    private static final Logger log = LoggerFactory.getLogger(AccountController.class);

    private final AccountService accountService;

    public AccountController(AccountService accountService) {
        this.accountService = accountService;
    }

    @GetMapping("/account")
    public ResponseEntity<Map<String, Object>> getAccount() {
        log.debug("Fetching account information");
        Account acc = accountService.getOrCreateDefaultAccount();
        log.debug("Retrieved account {} with balance: ${}", acc.getAccountId(), acc.getCashBalance());
        return ResponseEntity.ok(Map.of(
                "accountId", acc.getAccountId(),
                "cashBalance", acc.getCashBalance() != null ? acc.getCashBalance().doubleValue() : 0.0d
        ));
    }

    @PostMapping("/account/credit")
    public ResponseEntity<Map<String, Object>> credit(@RequestBody CreditRequest request) {
        if (request == null || request.amount == null || request.amount.compareTo(BigDecimal.ZERO) <= 0) {
            log.warn("Invalid credit request: amount is null or <= 0");
            return ResponseEntity.badRequest().build();
        }
        log.info("Processing credit of ${}", request.amount);
        accountService.credit(request.amount);
        Account acc = accountService.getOrCreateDefaultAccount();
        log.info("Credit successful. New balance: ${}", acc.getCashBalance());
        return ResponseEntity.ok(Map.of("cashBalance", acc.getCashBalance() != null ? acc.getCashBalance().doubleValue() : 0.0d));
    }

    @PostMapping("/account/debit")
    public ResponseEntity<Map<String, Object>> debit(@RequestBody CreditRequest request) {
        if (request == null || request.amount == null || request.amount.compareTo(BigDecimal.ZERO) <= 0) {
            log.warn("Invalid debit request: amount is null or <= 0");
            return ResponseEntity.badRequest().build();
        }
        log.info("Processing debit of ${}", request.amount);
        boolean ok = accountService.debitIfSufficient(request.amount);
        if (!ok) {
            log.warn("Debit failed: insufficient funds for amount ${}", request.amount);
            return ResponseEntity.status(400).body(Map.of("error", "INSUFFICIENT_FUNDS"));
        }
        Account acc = accountService.getOrCreateDefaultAccount();
        log.info("Debit successful. New balance: ${}", acc.getCashBalance());
        return ResponseEntity.ok(Map.of("cashBalance", acc.getCashBalance() != null ? acc.getCashBalance().doubleValue() : 0.0d));
    }

    public static class CreditRequest {
        @Min(0)
        public BigDecimal amount;
    }
}


