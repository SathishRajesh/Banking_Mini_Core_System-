package com.example.demo.service;

import com.example.demo.entity.Account;
import com.example.demo.entity.Transaction;
import com.example.demo.repository.AccountRepository;
import com.example.demo.repository.TransactionRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j
public class ReportService {

    private final TransactionRepository transactionRepository;
    private final AccountRepository accountRepository;
    private final CustomerService customerService;

    public Map<String, Object> getDailyStatement(Long accountId, int page, int size) {

        log.info("Generating daily statement - Account: {}, Page: {}, Size: {}",accountId, page, size);

        Account account = accountRepository.findById(accountId) .orElseThrow(() -> new RuntimeException
        		("Account not found with id: " + accountId));

        Pageable pageable = PageRequest.of(page, size,Sort.by("createdAt").descending());

        Page<Transaction> transactionPage =transactionRepository.findTodayTransactions(accountId, pageable);

        Map<String, Object> statement = new HashMap<>();
        statement.put("accountNumber", account.getAccountNumber());
        statement.put("accountType", account.getAccountType());
        statement.put("currentBalance", account.getBalance());
        statement.put("date", LocalDate.now().toString());
        statement.put("transactions", transactionPage.getContent());
        statement.put("currentPage", transactionPage.getNumber());
        statement.put("pageSize", transactionPage.getSize());
        statement.put("totalItems", transactionPage.getTotalElements());
        statement.put("totalPages", transactionPage.getTotalPages());
        statement.put("isLastPage", transactionPage.isLast());

        log.info("Daily statement generated - {} of {} transactions",
            transactionPage.getNumberOfElements(),
            transactionPage.getTotalElements());

        return statement;
    }

    public Map<String, Object> getBalanceSummary(Long customerId) {
        log.info("Generating balance summary for customer: {}", customerId);

        customerService.getCustomerById(customerId);

        List<Account> accounts = accountRepository.findByCustomerId(customerId);

        BigDecimal totalBalance = accounts.stream()
                .map(Account::getBalance)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        Map<String, Object> summary = new HashMap<>();
        summary.put("customerId", customerId);
        summary.put("totalAccounts", accounts.size());
        summary.put("totalBalance", totalBalance);
        summary.put("accounts", accounts);

        return summary;
    }

    public Map<String, Object> getStatementByDateRange(
            Long accountId,
            LocalDateTime from,
            LocalDateTime to,
            int page,
            int size) {

        log.info("Generating statement - Account: {}, from {} to {}, Page: {}", accountId, from, to, page);

        Account account = accountRepository.findById(accountId)
                .orElseThrow(() -> new RuntimeException(
                    "Account not found with id: " + accountId));

        Pageable pageable = PageRequest.of(page, size,
            Sort.by("createdAt").descending());

        Page<Transaction> transactionPage = transactionRepository.findByAccountIdAndCreatedAtBetween(accountId, from, to, pageable);
        List<Transaction> allTransactions =transactionRepository.findByAccountIdAndCreatedAtBetween(accountId, from, to);

        BigDecimal totalCredit = allTransactions.stream()
                .filter(t -> t.getType() ==
                    Transaction.TransactionType.DEPOSIT)
                .map(Transaction::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal totalDebit = allTransactions.stream()
                .filter(t -> t.getType() ==
                    Transaction.TransactionType.WITHDRAWAL ||
                    t.getType() == Transaction.TransactionType.TRANSFER)
                .map(Transaction::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        Map<String, Object> statement = new HashMap<>();
        statement.put("accountNumber", account.getAccountNumber());
        statement.put("fromDate", from.toString());
        statement.put("toDate", to.toString());
        statement.put("currentBalance", account.getBalance());
        statement.put("totalCredit", totalCredit);
        statement.put("totalDebit", totalDebit);
        statement.put("transactions", transactionPage.getContent());
        statement.put("currentPage", transactionPage.getNumber());
        statement.put("pageSize", transactionPage.getSize());
        statement.put("totalItems", transactionPage.getTotalElements());
        statement.put("totalPages", transactionPage.getTotalPages());
        statement.put("isLastPage", transactionPage.isLast());

        return statement;
    }
}