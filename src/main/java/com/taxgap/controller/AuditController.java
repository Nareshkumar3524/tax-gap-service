package com.taxgap.controller;

import com.taxgap.domain.AuditLog;
import com.taxgap.repository.AuditLogRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/audit")
@RequiredArgsConstructor
public class AuditController {

    private final AuditLogRepository auditLogRepository;

    @GetMapping
    public ResponseEntity<List<AuditLog>> getAuditLogs(
            @RequestParam(required = false) String transactionId) {
        if (transactionId != null && !transactionId.isBlank()) {
            return ResponseEntity.ok(auditLogRepository.findByTransactionIdOrderByCreatedAtDesc(transactionId));
        }
        return ResponseEntity.ok(auditLogRepository.findAll());
    }
}
