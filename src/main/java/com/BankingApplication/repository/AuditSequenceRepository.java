package com.BankingApplication.repository;

import com.BankingApplication.databaseSequences.entity.AuditSequence;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface AuditSequenceRepository extends JpaRepository<AuditSequence, Long> {

}
