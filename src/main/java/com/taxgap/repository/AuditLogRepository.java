package com.taxgap.repository;

import com.taxgap.domain.AuditLog;
import com.taxgap.domain.AuditEventType;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AuditLogRepository extends JpaRepository<AuditLog, Long> {

    List<AuditLog> findByTransactionIdOrderByCreatedAtDesc(String transactionId);

    List<AuditLog> findByEventType(AuditEventType eventType);
}
