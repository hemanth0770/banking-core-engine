package com.BankingApplication.databaseSequences.repository;

import com.BankingApplication.databaseSequences.entity.CustomerSequence;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface CustomerSequenceRepository extends JpaRepository<CustomerSequence, Long> {
}
