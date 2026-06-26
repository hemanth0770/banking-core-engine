package com.BankingApplication.databaseSequences.repository;

import com.BankingApplication.databaseSequences.entity.AccountSequence;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AccountSequenceRepository extends JpaRepository<AccountSequence, Long> {
}
