package com.BankingApplication.repository;

import com.BankingApplication.entity.BankAccount;
import com.BankingApplication.entity.Transaction;
import com.BankingApplication.entity.User;
import io.lettuce.core.dynamic.annotation.Param;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface TransactionRepository extends JpaRepository<Transaction, Long> {
    List<Transaction> findByFromAccountOrToAccountOrderByCreatedAtDesc(
            BankAccount fromAccount,
            BankAccount toAccount
    );

    Optional<Transaction> findByTransactionId(String transactionId);

    @Query("""
       SELECT t
       FROM Transaction t
       WHERE t.fromAccount.user = :user
          OR t.toAccount.user = :user
       ORDER BY t.createdAt DESC
       """)
    Page<Transaction> findAllUserTransactions(@Param("user") User user, Pageable pageable);

    @Query("""
            SELECT t
            FROM Transaction t
            WHERE t.fromAccount = :account
               OR t.toAccount = :account
            """)
    Page<Transaction> findAccountTransactions(@Param("account") BankAccount account, Pageable pageable
    );

    Page<Transaction> findAllByOrderByCreatedAtDesc(Pageable pageable);
}
