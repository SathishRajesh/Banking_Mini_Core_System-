package com.example.demo.service;

import com.example.demo.entity.Account;
import com.example.demo.entity.Transaction;
import com.example.demo.entity.Transaction.TransactionType;
import com.example.demo.exception.InsufficientFundsException;
import com.example.demo.exception.ResourceNotFoundException;
import com.example.demo.repository.TransactionRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class TransactionService {

    private final TransactionRepository transactionRepository;
    private final AccountService accountService;

    @Transactional
    public synchronized Transaction deposit(Long accountId, BigDecimal amount, String description) {
        log.info("Deposit ₹{} to account: {}", amount, accountId);

        validateAmount(amount);
        Account account = accountService.getAccountById(accountId);
        validateAccountActive(account);

        account.setBalance(account.getBalance().add(amount));
        Transaction transaction = Transaction.builder()
                .type(TransactionType.DEPOSIT)
                .amount(amount)
                .balanceAfter(account.getBalance())
                .description(description)
                .account(account)
                .build();

        Transaction saved = transactionRepository.save(transaction);
        log.info("Deposit successful. New balance: {}", account.getBalance());
        return saved;
    }


    @Transactional
    public synchronized Transaction withdraw(Long accountId, BigDecimal amount, String description) {
        log.info("Withdrawal ₹{} from account: {}", amount, accountId);

        validateAmount(amount);

        Account account = accountService.getAccountById(accountId);
        validateAccountActive(account);
        if (account.getBalance().compareTo(amount) < 0) {
            throw new InsufficientFundsException(
                "Insufficient funds! Available: ₹" + account.getBalance() +
                ", Requested: ₹" + amount);
        }

        account.setBalance(account.getBalance().subtract(amount));

        Transaction transaction = Transaction.builder()
                .type(TransactionType.WITHDRAWAL)
                .amount(amount)
                .balanceAfter(account.getBalance())
                .description(description)
                .account(account)
                .build();

        Transaction saved = transactionRepository.save(transaction);
        log.info("Withdrawal successful. New balance: {}", account.getBalance());
        return saved;
    }

    @Transactional
    public synchronized Transaction transfer(
            Long fromAccountId,
            Long toAccountId,
            BigDecimal amount,
            String description) {

        log.info("Transfer ₹{} from account {} to account {}", amount, fromAccountId, toAccountId);

        validateAmount(amount);

        if (fromAccountId.equals(toAccountId)) {
            throw new RuntimeException("Cannot transfer to same account!");
        }

        Account fromAccount = accountService.getAccountById(fromAccountId);
        Account toAccount = accountService.getAccountById(toAccountId);

        validateAccountActive(fromAccount);
        validateAccountActive(toAccount);

        if (fromAccount.getBalance().compareTo(amount) < 0) {
            throw new InsufficientFundsException(
                "Insufficient funds! Available: ₹" + fromAccount.getBalance());
        }

        fromAccount.setBalance(fromAccount.getBalance().subtract(amount));

        toAccount.setBalance(toAccount.getBalance().add(amount));
        Transaction transaction = Transaction.builder()
                .type(TransactionType.TRANSFER)
                .amount(amount)
                .balanceAfter(fromAccount.getBalance())
                .description(description)
                .toAccountId(toAccountId)
                .account(fromAccount)
                .build();

        Transaction saved = transactionRepository.save(transaction);
        log.info("Transfer successful!");
        return saved;
    }


    public List<Transaction> getTransactionHistory(Long accountId) {
        return transactionRepository.findByAccountIdOrderByCreatedAtDesc(accountId);
    }

    public List<Transaction> getStatement(Long accountId, LocalDateTime from, LocalDateTime to) {
        return transactionRepository.findByAccountIdAndCreatedAtBetween(accountId, from, to);
    }

    public List<Transaction> getTodayTransactions(Long accountId) {
        return transactionRepository.findTodayTransactions(accountId);
    }

    private void validateAmount(BigDecimal amount) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new RuntimeException("Amount must be greater than zero!");
        }
    }

    private void validateAccountActive(Account account) {
        if (account.getStatus() != Account.AccountStatus.ACTIVE) {
            throw new RuntimeException("Account is not active: " + account.getAccountNumber());
        }
    }
}