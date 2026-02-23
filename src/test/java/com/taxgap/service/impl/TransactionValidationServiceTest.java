package com.taxgap.service.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.time.LocalDate;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.taxgap.domain.TransactionType;
import com.taxgap.dto.TransactionInputDto;
import com.taxgap.service.serviceImpl.TransactionValidationService;

class TransactionValidationServiceTest {

    private TransactionValidationService validationService;

    @BeforeEach
    void setUp() {
        validationService = new TransactionValidationService();
    }

    @Test
    void validate_success_whenAllFieldsValid() {
        TransactionInputDto dto = validDto();
        var result = validationService.validate(dto);
        assertEquals(com.taxgap.domain.ValidationStatus.SUCCESS, result.status());
        assertTrue(result.failureReasons().isEmpty());
    }

    @Test
    void validate_failure_whenTransactionIdBlank() {
        TransactionInputDto dto = validDto();
        dto.setTransactionId("");
        var result = validationService.validate(dto);
        assertEquals(com.taxgap.domain.ValidationStatus.FAILURE, result.status());
        assertTrue(result.failureReasons().stream().anyMatch(s -> s.contains("transactionId")));
    }

    @Test
    void validate_failure_whenAmountZero() {
        TransactionInputDto dto = validDto();
        dto.setAmount(BigDecimal.ZERO);
        var result = validationService.validate(dto);
        assertEquals(com.taxgap.domain.ValidationStatus.FAILURE, result.status());
        assertTrue(result.failureReasons().stream().anyMatch(s -> s.contains("amount")));
    }

    @Test
    void validate_failure_whenAmountNegative() {
        TransactionInputDto dto = validDto();
        dto.setAmount(new BigDecimal("-100"));
        var result = validationService.validate(dto);
        assertEquals(com.taxgap.domain.ValidationStatus.FAILURE, result.status());
    }

    @Test
    void validate_failure_whenDateNull() {
        TransactionInputDto dto = validDto();
        dto.setDate(null);
        var result = validationService.validate(dto);
        assertEquals(com.taxgap.domain.ValidationStatus.FAILURE, result.status());
        assertTrue(result.failureReasons().stream().anyMatch(s -> s.contains("date")));
    }

    private static TransactionInputDto validDto() {
        TransactionInputDto dto = new TransactionInputDto();
        dto.setTransactionId("TX001");
        dto.setDate(LocalDate.of(2024, 1, 15));
        dto.setCustomerId("CUST001");
        dto.setAmount(new BigDecimal("1000.00"));
        dto.setTaxRate(new BigDecimal("0.18"));
        dto.setReportedTax(new BigDecimal("180.00"));
        dto.setTransactionType(TransactionType.SALE);
        return dto;
    }
}
