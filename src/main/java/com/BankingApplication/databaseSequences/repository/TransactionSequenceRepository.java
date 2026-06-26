package com.BankingApplication.databaseSequences.repository;

import com.BankingApplication.databaseSequences.entity.TransactionSequence;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TransactionSequenceRepository extends JpaRepository<TransactionSequence, Long> {
}
