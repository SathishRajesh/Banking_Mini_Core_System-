package com.example.demo.service;

import com.example.demo.entity.Account;
import com.example.demo.entity.Account.AccountStatus;
import com.example.demo.entity.Account.AccountType;
import com.example.demo.entity.Transaction;
import com.example.demo.exception.InsufficientFundsException;
import com.example.demo.repository.TransactionRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.math.BigDecimal;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class TransactionServiceTest {

    @Mock
    private TransactionRepository transactionRepository;

    @Mock
    private AccountService accountService;

    @InjectMocks
    private TransactionService transactionService;

    private Account fromAccount;
    private Account toAccount;

    @BeforeEach
    void setUp() {
        fromAccount = Account.builder()
                .id(1L)
                .accountNumber("ACC111111111")
                .accountType(AccountType.SAVINGS)
                .balance(new BigDecimal("1000.00"))
                .status(AccountStatus.ACTIVE)
                .build();

        toAccount = Account.builder()
                .id(2L)
                .accountNumber("ACC222222222")
                .accountType(AccountType.SAVINGS)
                .balance(new BigDecimal("500.00"))
                .status(AccountStatus.ACTIVE)
                .build();
    }

    @Test
    void shouldDepositSuccessfully() {
        when(accountService.getAccountById(1L))
            .thenReturn(fromAccount);
        when(transactionRepository.save(any(Transaction.class)))
            .thenAnswer(i -> i.getArgument(0));

        Transaction result = transactionService.deposit(
            1L, new BigDecimal("500.00"), "Salary");

        assertNotNull(result);
        assertEquals(new BigDecimal("1500.00"), fromAccount.getBalance());
        assertEquals(Transaction.TransactionType.DEPOSIT, result.getType());
        verify(transactionRepository, times(1)).save(any(Transaction.class));
    }

    @Test
    void shouldWithdrawSuccessfully() {
        when(accountService.getAccountById(1L))
            .thenReturn(fromAccount);
        when(transactionRepository.save(any(Transaction.class)))
            .thenAnswer(i -> i.getArgument(0));

        Transaction result = transactionService.withdraw(
            1L, new BigDecimal("500.00"), "Rent");

        assertNotNull(result);
        assertEquals(new BigDecimal("500.00"), fromAccount.getBalance());
        assertEquals(Transaction.TransactionType.WITHDRAWAL, result.getType());
    }

    @Test
    void shouldThrowExceptionWhenInsufficientFunds() {
        when(accountService.getAccountById(1L))
            .thenReturn(fromAccount);

        assertThrows(InsufficientFundsException.class,
            () -> transactionService.withdraw(
                1L, new BigDecimal("2000.00"), "Too much"));
    }

    @Test
    void shouldTransferSuccessfully() {
        when(accountService.getAccountById(1L))
            .thenReturn(fromAccount);
        when(accountService.getAccountById(2L))
            .thenReturn(toAccount);
        when(transactionRepository.save(any(Transaction.class)))
            .thenAnswer(i -> i.getArgument(0));

        Transaction result = transactionService.transfer(
            1L, 2L, new BigDecimal("300.00"), "Transfer");

        assertNotNull(result);
        assertEquals(new BigDecimal("700.00"), fromAccount.getBalance());
        assertEquals(new BigDecimal("800.00"), toAccount.getBalance());
        assertEquals(Transaction.TransactionType.TRANSFER, result.getType());
    }

    @Test
    void shouldThrowExceptionWhenTransferToSameAccount() {
        assertThrows(RuntimeException.class,
            () -> transactionService.transfer(
                1L, 1L, new BigDecimal("100.00"), "Same"));
    }

    @Test
    void shouldThrowExceptionForZeroAmount() {
        assertThrows(RuntimeException.class,
            () -> transactionService.deposit(
                1L, BigDecimal.ZERO, "Zero"));
    }

    @Test
    void shouldThrowExceptionForNegativeAmount() {
        assertThrows(RuntimeException.class,
            () -> transactionService.withdraw(
                1L, new BigDecimal("-100.00"), "Negative"));
    }

    @Test
    void shouldThrowExceptionForInactiveAccount() {
        fromAccount.setStatus(AccountStatus.INACTIVE);
        when(accountService.getAccountById(1L))
            .thenReturn(fromAccount);

        assertThrows(RuntimeException.class,
            () -> transactionService.deposit(
                1L, new BigDecimal("100.00"), "Inactive test"));
    }
}