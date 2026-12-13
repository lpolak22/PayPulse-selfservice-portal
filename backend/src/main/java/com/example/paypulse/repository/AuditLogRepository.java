package com.example.paypulse.repository;

import com.example.paypulse.model.AuditLog;
import org.springframework.data.repository.Repository;

public interface AuditLogRepository extends Repository<AuditLog, Long> {

    AuditLog save(AuditLog entry);
}
