package com.BankingApplication.mapper;

import com.BankingApplication.dto.AuditLogResponse;
import com.BankingApplication.entity.AuditLog;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface AuditLogMapper {

    AuditLogResponse toResponse(AuditLog auditLog);
}

