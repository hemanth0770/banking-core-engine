package com.BankingApplication.ServiceImpl;

import com.BankingApplication.databaseSequences.entity.AuditSequence;
import com.BankingApplication.entity.AuditLog;
import com.BankingApplication.enums.AuditAction;
import com.BankingApplication.repository.AuditLogRepository;
import com.BankingApplication.repository.AuditSequenceRepository;
import com.BankingApplication.service.AuditService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuditServiceImpl implements AuditService {

    private final AuditLogRepository auditLogRepository;

    private final AuditSequenceRepository auditSequenceRepository;

    @Override
    public void log(String userEmail, AuditAction action, String details) {

        AuditLog auditLog =
                AuditLog.builder()
                        .auditId(
                                generateAuditId())
                        .userEmail(userEmail)
                        .action(action)
                        .details(details)
                        .build();

        auditLogRepository.save(auditLog);
    }

    private String generateAuditId() {

        AuditSequence sequence =
                auditSequenceRepository.save(
                        new AuditSequence());

        return String.format(
                "AUD%08d",
                sequence.getId()
        );
    }
}
