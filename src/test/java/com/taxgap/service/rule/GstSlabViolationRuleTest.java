package com.taxgap.service.rule;

import com.taxgap.domain.Transaction;
import com.taxgap.domain.TransactionType;
import com.taxgap.service.ExceptionService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class GstSlabViolationRuleTest {

    @Mock
    private ExceptionService exceptionService;
    @Mock
    private RuleContext ruleContext;
    private GstSlabViolationRule rule;

    @BeforeEach
    void setUp() {
        rule = new GstSlabViolationRule(new com.fasterxml.jackson.databind.ObjectMapper());
        when(ruleContext.getExceptionService()).thenReturn(exceptionService);
    }

    @Test
    void execute_createsException_whenAmountAboveSlabButTaxRateLower() {
        Transaction t = transaction(new BigDecimal("60000"), new BigDecimal("0.05"));
        rule.execute(t, ruleContext, null);
        verify(exceptionService).createException(
                eq("TX1"),
                eq("C1"),
                eq("GST_SLAB_VIOLATION"),
                eq(com.taxgap.domain.ExceptionSeverity.MEDIUM),
                anyString()
        );
    }

    @Test
    void execute_noException_whenTaxRateMeetsSlab() {
        Transaction t = transaction(new BigDecimal("60000"), new BigDecimal("0.18"));
        rule.execute(t, ruleContext, null);
        verify(exceptionService, never()).createException(any(), any(), any(), any(), any());
    }

    @Test
    void execute_noException_whenAmountBelowSlab() {
        Transaction t = transaction(new BigDecimal("10000"), new BigDecimal("0.05"));
        rule.execute(t, ruleContext, null);
        verify(exceptionService, never()).createException(any(), any(), any(), any(), any());
    }

    private static Transaction transaction(BigDecimal amount, BigDecimal taxRate) {
        Transaction t = new Transaction();
        t.setTransactionId("TX1");
        t.setCustomerId("C1");
        t.setAmount(amount);
        t.setTaxRate(taxRate);
        t.setTransactionType(TransactionType.SALE);
        t.setDate(LocalDate.now());
        return t;
    }
}
