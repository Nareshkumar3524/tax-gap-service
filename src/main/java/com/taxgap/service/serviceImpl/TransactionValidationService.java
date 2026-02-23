package com.taxgap.service.serviceImpl;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Component;

import com.taxgap.domain.ValidationStatus;
import com.taxgap.dto.TransactionInputDto;

import lombok.extern.slf4j.Slf4j;

@Component
@Slf4j
public class TransactionValidationService {

    private static final BigDecimal ZERO = BigDecimal.ZERO;

    public record ValidationResult(ValidationStatus status, List<String> failureReasons) {
        public static ValidationResult success() {
            return new ValidationResult(ValidationStatus.SUCCESS, List.of());
        }

        public static ValidationResult failure(List<String> reasons) {
            return new ValidationResult(ValidationStatus.FAILURE, reasons);
        }
    }

    public ValidationResult validate(TransactionInputDto dto) {
        List<String> reasons = new ArrayList<>();

        if (dto.getTransactionId() == null || dto.getTransactionId().isBlank()) {
            reasons.add("transactionId is required");
        }
        if (dto.getDate() == null) {
            reasons.add("date is required");
        }
        if (dto.getCustomerId() == null || dto.getCustomerId().isBlank()) {
            reasons.add("customerId is required");
        }
        if (dto.getAmount() == null) {
            reasons.add("amount is required");
        } else if (dto.getAmount().compareTo(ZERO) <= 0) {
            reasons.add("amount must be > 0");
        }
        if (dto.getTaxRate() == null) {
            reasons.add("taxRate is required");
        }
        if (dto.getTransactionType() == null) {
            reasons.add("transactionType is required");
        }

        if (!reasons.isEmpty()) {
            return ValidationResult.failure(reasons);
        }
        return ValidationResult.success();
    }
}
