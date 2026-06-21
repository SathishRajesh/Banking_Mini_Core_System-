package com.example.demo.controller;

import com.example.demo.dto.TransactionDTO;
import com.example.demo.entity.Transaction;
import com.example.demo.service.TransactionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/transactions")
@RequiredArgsConstructor
@Slf4j
public class TransactionController {

    private final TransactionService transactionService;

    @PostMapping("/deposit")
    public ResponseEntity<TransactionDTO.Response> deposit(
            @Valid @RequestBody TransactionDTO.Request request) {

        log.info("Deposit request - Account: {}, Amount: {}",
            request.getAccountId(), request.getAmount());

        Transaction transaction = transactionService.deposit(
                request.getAccountId(),
                request.getAmount(),
                request.getDescription());

        return ResponseEntity.ok(toResponse(transaction));
    }

    @PostMapping("/withdraw")
    public ResponseEntity<TransactionDTO.Response> withdraw(
            @Valid @RequestBody TransactionDTO.Request request) {

        log.info("Withdrawal request - Account: {}, Amount: {}",
            request.getAccountId(), request.getAmount());

        Transaction transaction = transactionService.withdraw(
                request.getAccountId(),
                request.getAmount(),
                request.getDescription());

        return ResponseEntity.ok(toResponse(transaction));
    }

    @PostMapping("/transfer")
    public ResponseEntity<TransactionDTO.Response> transfer(
            @Valid @RequestBody TransactionDTO.TransferRequest request) {

        log.info("Transfer request - From: {}, To: {}, Amount: {}",
            request.getFromAccountId(),
            request.getToAccountId(),
            request.getAmount());

        Transaction transaction = transactionService.transfer(
                request.getFromAccountId(),
                request.getToAccountId(),
                request.getAmount(),
                request.getDescription());

        return ResponseEntity.ok(toTransferResponse(transaction));
    }

    @GetMapping("/history/{accountId}")
    public ResponseEntity<List<TransactionDTO.Response>> getHistory(
            @PathVariable Long accountId) {

        log.info("History request for account: {}", accountId);

        List<TransactionDTO.Response> response = transactionService
                .getTransactionHistory(accountId)
                .stream()
                .map(this::toResponse)
                .collect(Collectors.toList());

        return ResponseEntity.ok(response);
    }

    @GetMapping("/statement/{accountId}")
    public ResponseEntity<List<TransactionDTO.Response>> getStatement(
            @PathVariable Long accountId,
            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
            LocalDateTime from,
            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
            LocalDateTime to) {

        log.info("Statement request for account: {}", accountId);

        List<TransactionDTO.Response> response = transactionService
                .getStatement(accountId, from, to)
                .stream()
                .map(this::toResponse)
                .collect(Collectors.toList());

        return ResponseEntity.ok(response);
    }

    @GetMapping("/today/{accountId}")
    public ResponseEntity<List<TransactionDTO.Response>> getTodayTransactions(
            @PathVariable Long accountId) {

        log.info("Today transactions request for account: {}", accountId);

        List<TransactionDTO.Response> response = transactionService
                .getTodayTransactions(accountId)
                .stream()
                .map(this::toResponse)
                .collect(Collectors.toList());

        return ResponseEntity.ok(response);
    }

    private TransactionDTO.Response toResponse(Transaction transaction) {
        return TransactionDTO.Response.builder()
                .id(transaction.getId())
                .type(transaction.getType())
                .amount(transaction.getAmount())
                .balanceAfter(transaction.getBalanceAfter())
                .description(transaction.getDescription())
                .createdAt(transaction.getCreatedAt().toString())
                .accountId(transaction.getAccount().getId())
                .build();
    }

    private TransactionDTO.Response toTransferResponse(Transaction transaction) {
        return TransactionDTO.Response.builder()
                .id(transaction.getId())
                .type(transaction.getType())
                .amount(transaction.getAmount())
                .balanceAfter(transaction.getBalanceAfter())
                .description(transaction.getDescription())
                .toAccountId(transaction.getToAccountId())
                .createdAt(transaction.getCreatedAt().toString())
                .accountId(transaction.getAccount().getId())
                .build();
    }
}