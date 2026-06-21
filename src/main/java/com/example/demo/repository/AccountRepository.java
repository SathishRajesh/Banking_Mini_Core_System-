package com.example.demo.repository;

import com.example.demo.entity.Account;
import com.example.demo.entity.Account.AccountStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface AccountRepository extends JpaRepository<Account, Long> {

    Optional<Account> findByAccountNumber(String accountNumber);

    List<Account> findByCustomerId(Long customerId);

    boolean existsByAccountNumber(String accountNumber);

    List<Account> findByCustomerIdAndStatus(Long customerId, AccountStatus status);

    @Query("SELECT SUM(a.balance) FROM Account a WHERE a.customer.id = :customerId")
    Double getTotalBalanceByCustomerId(Long customerId);
}