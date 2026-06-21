package com.example.demo.repository;

import com.example.demo.entity.Transaction;
import com.example.demo.entity.Transaction.TransactionType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface TransactionRepository extends JpaRepository<Transaction, Long> {

    List<Transaction> findByAccountId(Long accountId);

    List<Transaction> findByAccountIdOrderByCreatedAtDesc(Long accountId);

    List<Transaction> findByAccountIdAndCreatedAtBetween(
        Long accountId, LocalDateTime from, LocalDateTime to);

    Page<Transaction> findByAccountIdAndCreatedAtBetween(
        Long accountId, LocalDateTime from, LocalDateTime to, Pageable pageable);

    List<Transaction> findByAccountIdAndType(Long accountId, TransactionType type);

    @Query("SELECT t FROM Transaction t WHERE t.account.id = :accountId " +
           "AND DATE(t.createdAt) = CURRENT_DATE ORDER BY t.createdAt DESC")
    List<Transaction> findTodayTransactions(Long accountId);

    @Query("SELECT t FROM Transaction t WHERE t.account.id = :accountId " +
           "AND DATE(t.createdAt) = CURRENT_DATE ORDER BY t.createdAt DESC")
    Page<Transaction> findTodayTransactions(Long accountId, Pageable pageable);
}