package com.taxgap.service;

import com.taxgap.domain.AuditEventType;

public interface AuditService {

    void log(AuditEventType eventType, String transactionId, String detailJson);

    void logAsJson(AuditEventType eventType, String transactionId, Object detail);
}
