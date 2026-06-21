package com.example.demo.controller;

import com.example.demo.dto.AccountDTO;
import com.example.demo.entity.Account;
import com.example.demo.entity.Account.AccountType;
import com.example.demo.service.AccountService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/accounts")
@RequiredArgsConstructor
@Slf4j
public class AccountController {

    private final AccountService accountService;

    @PostMapping
    public ResponseEntity<AccountDTO.Response> createAccount(
            @Valid @RequestBody AccountDTO.Request request) {

        log.info("Request to create {} account for customer: {}",
            request.getAccountType(), request.getCustomerId());

        Account created = accountService.createAccount(
                request.getCustomerId(),
                request.getAccountType());

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(toResponse(created));
    }

    @GetMapping("/{id}")
    public ResponseEntity<AccountDTO.Response> getAccount(
            @PathVariable Long id) {

        log.info("Request to get account by id: {}", id);
        Account account = accountService.getAccountById(id);
        return ResponseEntity.ok(toResponse(account));
    }

    @GetMapping("/customer/{customerId}")
    public ResponseEntity<List<AccountDTO.Response>> getCustomerAccounts(
            @PathVariable Long customerId) {

        log.info("Request to get accounts for customer: {}", customerId);

        List<AccountDTO.Response> response = accountService
                .getAccountsByCustomerId(customerId)
                .stream()
                .map(this::toResponse)
                .collect(Collectors.toList());

        return ResponseEntity.ok(response);
    }

    @GetMapping("/number/{accountNumber}")
    public ResponseEntity<AccountDTO.Response> getAccountByNumber(
            @PathVariable String accountNumber) {

        log.info("Request to get account by number: {}", accountNumber);
        Account account = accountService.getAccountByNumber(accountNumber);
        return ResponseEntity.ok(toResponse(account));
    }

    @PutMapping("/{id}/close")
    public ResponseEntity<AccountDTO.Response> closeAccount(
            @PathVariable Long id) {

        log.info("Request to close account: {}", id);
        Account account = accountService.closeAccount(id);
        return ResponseEntity.ok(toResponse(account));
    }

    @GetMapping("/customer/{customerId}/balance")
    public ResponseEntity<Double> getTotalBalance(
            @PathVariable Long customerId) {

        log.info("Request to get total balance for customer: {}", customerId);
        return ResponseEntity.ok(accountService.getTotalBalance(customerId));
    }

    private AccountDTO.Response toResponse(Account account) {
        return AccountDTO.Response.builder()
                .id(account.getId())
                .accountNumber(account.getAccountNumber())
                .accountType(account.getAccountType())
                .balance(account.getBalance())
                .status(account.getStatus().toString())
                .createdAt(account.getCreatedAt().toString())
                .customerId(account.getCustomer().getId())
                .customerName(account.getCustomer().getName())
                .build();
    }
}