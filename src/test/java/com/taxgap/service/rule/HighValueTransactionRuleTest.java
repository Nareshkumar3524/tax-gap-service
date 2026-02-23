package com.taxgap.service.rule;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.contains;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.LocalDate;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.taxgap.domain.Transaction;
import com.taxgap.domain.TransactionType;
import com.taxgap.service.ExceptionService;

@ExtendWith(MockitoExtension.class)
class HighValueTransactionRuleTest {

    @Mock
    private ExceptionService exceptionService;
    @Mock
    private RuleContext ruleContext;
    private HighValueTransactionRule rule;

    @BeforeEach
    void setUp() {
        rule = new HighValueTransactionRule(new com.fasterxml.jackson.databind.ObjectMapper());
        when(ruleContext.getExceptionService()).thenReturn(exceptionService);
    }

    @Test
    void execute_createsException_whenAmountExceedsDefaultThreshold() {
        Transaction t = transaction(new BigDecimal("150000"));
        rule.execute(t, ruleContext, null);
        verify(exceptionService).createException(
                eq("TX1"),
                eq("C1"),
                eq("HIGH_VALUE_TRANSACTION"),
                eq(com.taxgap.domain.ExceptionSeverity.HIGH),
                contains("150000")
        );
    }

    @Test
    void execute_noException_whenAmountBelowThreshold() {
        Transaction t = transaction(new BigDecimal("50000"));
        rule.execute(t, ruleContext, null);
        verify(exceptionService, never()).createException(any(), any(), any(), any(), any());
    }

    @Test
    void execute_usesConfigThreshold_whenProvided() {
        Transaction t = transaction(new BigDecimal("60000"));
        String config = "{\"amountThreshold\": 50000}";
        rule.execute(t, ruleContext, config);
        verify(exceptionService).createException(
                eq("TX1"),
                eq("C1"),
                eq("HIGH_VALUE_TRANSACTION"),
                any(),
                contains("60000")
        );
    }

    private static Transaction transaction(BigDecimal amount) {
        Transaction t = new Transaction();
        t.setTransactionId("TX1");
        t.setCustomerId("C1");
        t.setAmount(amount);
        t.setTaxRate(new BigDecimal("0.18"));
        t.setTransactionType(TransactionType.SALE);
        t.setDate(LocalDate.now());
        return t;
    }
}
