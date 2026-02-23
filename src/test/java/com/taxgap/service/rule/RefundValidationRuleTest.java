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
import java.util.List;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RefundValidationRuleTest {

    @Mock
    private ExceptionService exceptionService;
    @Mock
    private RuleContext ruleContext;
    private RefundValidationRule rule;

    @BeforeEach
    void setUp() {
        rule = new RefundValidationRule();
        when(ruleContext.getExceptionService()).thenReturn(exceptionService);
    }

    @Test
    void execute_createsException_whenRefundExceedsTotalSales() {
        Transaction refund = refundTransaction(new BigDecimal("5000"));
        when(ruleContext.getSalesByCustomer("C1")).thenReturn(List.of(
                sale(new BigDecimal("3000"))
        ));
        rule.execute(refund, ruleContext, null);
        verify(exceptionService).createException(
                eq("REF1"),
                eq("C1"),
                eq("REFUND_VALIDATION"),
                eq(com.taxgap.domain.ExceptionSeverity.HIGH),
                contains("5000")
        );
    }

    @Test
    void execute_noException_whenRefundWithinSales() {
        Transaction refund = refundTransaction(new BigDecimal("2000"));
        when(ruleContext.getSalesByCustomer("C1")).thenReturn(List.of(
                sale(new BigDecimal("5000"))
        ));
        rule.execute(refund, ruleContext, null);
        verify(exceptionService, never()).createException(any(), any(), any(), any(), any());
    }

    @Test
    void execute_doesNothing_whenTransactionIsSale() {
        Transaction sale = sale(new BigDecimal("1000"));
        rule.execute(sale, ruleContext, null);
        verify(ruleContext, never()).getSalesByCustomer(any());
        verify(exceptionService, never()).createException(any(), any(), any(), any(), any());
    }

    private static Transaction refundTransaction(BigDecimal amount) {
        Transaction t = new Transaction();
        t.setTransactionId("REF1");
        t.setCustomerId("C1");
        t.setAmount(amount);
        t.setTransactionType(TransactionType.REFUND);
        t.setDate(LocalDate.now());
        return t;
    }

    private static Transaction sale(BigDecimal amount) {
        Transaction t = new Transaction();
        t.setTransactionId("S1");
        t.setCustomerId("C1");
        t.setAmount(amount);
        t.setTransactionType(TransactionType.SALE);
        t.setDate(LocalDate.now());
        return t;
    }
}
