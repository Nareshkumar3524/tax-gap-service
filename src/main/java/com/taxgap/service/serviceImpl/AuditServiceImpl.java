package com.taxgap.service.serviceImpl;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.taxgap.domain.AuditLog;
import com.taxgap.domain.AuditEventType;
import com.taxgap.repository.AuditLogRepository;
import com.taxgap.service.AuditService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Slf4j
public class AuditServiceImpl implements AuditService {

    private final AuditLogRepository auditLogRepository;
    private final ObjectMapper objectMapper;

    @Override
    @Transactional(propagation = Propagation.REQUIRES_NEW, rollbackFor = Exception.class)
    public void log(AuditEventType eventType, String transactionId, String detailJson) {
        try {
            AuditLog auditLog = AuditLog.builder()
                    .eventType(eventType)
                    .transactionId(transactionId)
                    .detailJson(detailJson != null ? detailJson : "{}")
                    .build();
            auditLogRepository.save(auditLog);
        } catch (Exception e) {
            log.warn("Audit log failed for {} {}: {}", eventType, transactionId, e.getMessage());
        }
    }

    @Override
    public void logAsJson(AuditEventType eventType, String transactionId, Object detail) {
        try {
            String json = detail != null ? objectMapper.writeValueAsString(detail) : "{}";
            log(eventType, transactionId, json);
        } catch (JsonProcessingException e) {
            log(eventType, transactionId, "{\"error\":\"" + e.getMessage() + "\"}");
        }
    }
}
