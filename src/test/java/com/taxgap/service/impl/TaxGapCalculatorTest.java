package com.taxgap.service.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.time.LocalDate;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.taxgap.domain.ComplianceStatus;
import com.taxgap.domain.Transaction;
import com.taxgap.domain.TransactionType;
import com.taxgap.domain.ValidationStatus;
import com.taxgap.service.serviceImpl.TaxGapCalculator;

class TaxGapCalculatorTest {

    private TaxGapCalculator calculator;

    @BeforeEach
    void setUp() {
        calculator = new TaxGapCalculator();
    }

    @Test
    void computeAndSetTaxGap_compliant_whenGapWithinTolerance() {
        Transaction t = transaction(BigDecimal.valueOf(1000), new BigDecimal("0.18"), BigDecimal.valueOf(180));
        t.setValidationStatus(ValidationStatus.SUCCESS);
        calculator.computeAndSetTaxGap(t);
        assertEquals(new BigDecimal("180.0000"), t.getExpectedTax());
        assertEquals(new BigDecimal("0.0000"), t.getTaxGap());
        assertEquals(ComplianceStatus.COMPLIANT, t.getComplianceStatus());
    }

    @Test
    void computeAndSetTaxGap_underpaid_whenGapAboveTolerance() {
        Transaction t = transaction(BigDecimal.valueOf(1000), new BigDecimal("0.18"), BigDecimal.valueOf(100));
        t.setValidationStatus(ValidationStatus.SUCCESS);
        calculator.computeAndSetTaxGap(t);
        assertEquals(new BigDecimal("180.0000"), t.getExpectedTax());
        assertTrue(t.getTaxGap().compareTo(BigDecimal.ONE) > 0);
        assertEquals(ComplianceStatus.UNDERPAID, t.getComplianceStatus());
    }

    @Test
    void computeAndSetTaxGap_overpaid_whenGapBelowNegativeTolerance() {
        Transaction t = transaction(BigDecimal.valueOf(1000), new BigDecimal("0.18"), BigDecimal.valueOf(200));
        t.setValidationStatus(ValidationStatus.SUCCESS);
        calculator.computeAndSetTaxGap(t);
        assertEquals(ComplianceStatus.OVERPAID, t.getComplianceStatus());
    }

    @Test
    void computeAndSetTaxGap_nonCompliant_whenReportedTaxMissing() {
        Transaction t = transaction(BigDecimal.valueOf(1000), new BigDecimal("0.18"), null);
        t.setValidationStatus(ValidationStatus.SUCCESS);
        calculator.computeAndSetTaxGap(t);
        assertEquals(new BigDecimal("180.0000"), t.getExpectedTax());
        assertNull(t.getTaxGap());
        assertEquals(ComplianceStatus.NON_COMPLIANT, t.getComplianceStatus());
    }

    @Test
    void computeAndSetTaxGap_doesNothing_whenValidationFailure() {
        Transaction t = transaction(BigDecimal.valueOf(1000), new BigDecimal("0.18"), BigDecimal.valueOf(180));
        t.setValidationStatus(ValidationStatus.FAILURE);
        calculator.computeAndSetTaxGap(t);
        assertNull(t.getExpectedTax());
        assertNull(t.getTaxGap());
        assertNull(t.getComplianceStatus());
    }

    private static Transaction transaction(BigDecimal amount, BigDecimal taxRate, BigDecimal reportedTax) {
        Transaction t = new Transaction();
        t.setTransactionId("TX1");
        t.setDate(LocalDate.now());
        t.setCustomerId("C1");
        t.setAmount(amount);
        t.setTaxRate(taxRate);
        t.setReportedTax(reportedTax);
        t.setTransactionType(TransactionType.SALE);
        return t;
    }
}
