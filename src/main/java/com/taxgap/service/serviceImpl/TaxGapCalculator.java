package com.taxgap.service.serviceImpl;

import com.taxgap.domain.ComplianceStatus;
import com.taxgap.domain.Transaction;
import com.taxgap.domain.ValidationStatus;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;

@Component
public class TaxGapCalculator {

    private static final BigDecimal TOLERANCE = BigDecimal.ONE;
    private static final int SCALE = 4;

    public void computeAndSetTaxGap(Transaction t) {
        if (t.getValidationStatus() != ValidationStatus.SUCCESS) {
            return;
        }
        BigDecimal expectedTax = t.getAmount().multiply(t.getTaxRate()).setScale(SCALE, RoundingMode.HALF_UP);
        t.setExpectedTax(expectedTax);

        BigDecimal reportedTax = t.getReportedTax();
        if (reportedTax == null) {
            t.setTaxGap(null);
            t.setComplianceStatus(ComplianceStatus.NON_COMPLIANT);
            return;
        }

        BigDecimal taxGap = expectedTax.subtract(reportedTax).setScale(SCALE, RoundingMode.HALF_UP);
        t.setTaxGap(taxGap);

        if (taxGap.abs().compareTo(TOLERANCE) <= 0) {
            t.setComplianceStatus(ComplianceStatus.COMPLIANT);
        } else if (taxGap.compareTo(TOLERANCE) > 0) {
            t.setComplianceStatus(ComplianceStatus.UNDERPAID);
        } else {
            t.setComplianceStatus(ComplianceStatus.OVERPAID);
        }
    }
}
