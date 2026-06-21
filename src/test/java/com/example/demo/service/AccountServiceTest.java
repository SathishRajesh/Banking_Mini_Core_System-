package com.example.demo.service;

import com.example.demo.entity.Account;
import com.example.demo.entity.Account.AccountType;
import com.example.demo.entity.Account.AccountStatus;
import com.example.demo.entity.Customer;
import com.example.demo.exception.ResourceNotFoundException;
import com.example.demo.repository.AccountRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.math.BigDecimal;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class AccountServiceTest {

    @Mock
    private AccountRepository accountRepository;

    @Mock
    private CustomerService customerService;

    @InjectMocks
    private AccountService accountService;

    private Customer customer;
    private Account account;

    @BeforeEach
    void setUp() {
        customer = Customer.builder()
                .id(1L)
                .name("Sathish")
                .email("sathish@gmail.com")
                .build();

        account = Account.builder()
                .id(1L)
                .accountNumber("ACC123456789")
                .accountType(AccountType.SAVINGS)
                .balance(new BigDecimal("1000.00"))
                .status(AccountStatus.ACTIVE)
                .customer(customer)
                .build();
    }

    @Test
    void shouldCreateAccountSuccessfully() {
        when(customerService.getCustomerById(1L))
            .thenReturn(customer);
        when(accountRepository.existsByAccountNumber(anyString()))
            .thenReturn(false);
        when(accountRepository.save(any(Account.class)))
            .thenReturn(account);

        Account result = accountService.createAccount(1L, AccountType.SAVINGS);

        assertNotNull(result);
        assertEquals(AccountType.SAVINGS, result.getAccountType());
        verify(accountRepository, times(1)).save(any(Account.class));
    }

    @Test
    void shouldGetAccountById() {
        when(accountRepository.findById(1L))
            .thenReturn(Optional.of(account));

        Account result = accountService.getAccountById(1L);

        assertNotNull(result);
        assertEquals("ACC123456789", result.getAccountNumber());
        assertEquals(new BigDecimal("1000.00"), result.getBalance());
    }

    @Test
    void shouldThrowExceptionWhenAccountNotFound() {
        when(accountRepository.findById(99L))
            .thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
            () -> accountService.getAccountById(99L));
    }

    @Test
    void shouldCloseAccountSuccessfully() {
        when(accountRepository.findById(1L))
            .thenReturn(Optional.of(account));
        when(accountRepository.save(any(Account.class)))
            .thenReturn(account);

        Account result = accountService.closeAccount(1L);

        assertEquals(AccountStatus.INACTIVE, result.getStatus());
        verify(accountRepository, times(1)).save(any(Account.class));
    }

    @Test
    void shouldThrowExceptionWhenCustomerNotFoundForAccount() {
        when(customerService.getCustomerById(99L))
            .thenThrow(new ResourceNotFoundException(
                "Customer not found with id: 99"));

        assertThrows(ResourceNotFoundException.class,
            () -> accountService.createAccount(99L, AccountType.SAVINGS));
    }
}