package com.example.demo.service;

import com.example.demo.entity.Account;
import com.example.demo.entity.Account.AccountStatus;
import com.example.demo.entity.Account.AccountType;
import com.example.demo.entity.Customer;
import com.example.demo.exception.ResourceNotFoundException;
import com.example.demo.repository.AccountRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.Random;

@Service
@RequiredArgsConstructor
@Slf4j
public class AccountService {

    private final AccountRepository accountRepository;
    private final CustomerService customerService;

    // Account Create
    @Transactional
    public Account createAccount(Long customerId, AccountType accountType) {
        log.info("Creating {} account for customer: {}", accountType, customerId);

        Customer customer = customerService.getCustomerById(customerId);

        Account account = Account.builder()
                .accountNumber(generateAccountNumber())
                .accountType(accountType)
                .customer(customer)
                .build();

        Account saved = accountRepository.save(account);
        log.info("Account created: {}", saved.getAccountNumber());
        return saved;
    }

    // Account Number Generate பண்றது
    private String generateAccountNumber() {
        String accNumber;
        do {
            accNumber = "ACC" + (100000000 + new Random().nextInt(900000000));
        } while (accountRepository.existsByAccountNumber(accNumber));
        return accNumber;
    }

    // Account Get by ID
    public Account getAccountById(Long id) {
        return accountRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                    "Account not found with id: " + id));
    }

    // Account Get by Account Number
    public Account getAccountByNumber(String accountNumber) {
        return accountRepository.findByAccountNumber(accountNumber)
                .orElseThrow(() -> new ResourceNotFoundException(
                    "Account not found: " + accountNumber));
    }

    // Customer-ோட எல்லா Accounts
    public List<Account> getAccountsByCustomerId(Long customerId) {
        customerService.getCustomerById(customerId); // customer exists-ஆ check
        return accountRepository.findByCustomerId(customerId);
    }

    // Account Close பண்றது
    @Transactional
    public Account closeAccount(Long accountId) {
        Account account = getAccountById(accountId);
        account.setStatus(AccountStatus.INACTIVE);
        log.info("Account closed: {}", accountId);
        return accountRepository.save(account);
    }

    // Total Balance
    public Double getTotalBalance(Long customerId) {
        return accountRepository.getTotalBalanceByCustomerId(customerId);
    }
}