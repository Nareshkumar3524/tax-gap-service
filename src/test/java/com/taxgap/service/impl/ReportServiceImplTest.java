package com.taxgap.service.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.taxgap.domain.ComplianceStatus;
import com.taxgap.domain.Transaction;
import com.taxgap.domain.ValidationStatus;
import com.taxgap.dto.CustomerTaxSummaryDto;
import com.taxgap.repository.TransactionRepository;
import com.taxgap.service.ExceptionService;
import com.taxgap.service.serviceImpl.ReportServiceImpl;

@ExtendWith(MockitoExtension.class)
class ReportServiceImplTest {

    @Mock
    private TransactionRepository transactionRepository;
    @Mock
    private ExceptionService exceptionService;
    private ReportServiceImpl reportService;

    @BeforeEach
    void setUp() {
        reportService = new ReportServiceImpl(transactionRepository, exceptionService);
    }

    @Test
    void getCustomerTaxSummary_aggregatesByCustomerAndComputesComplianceScore() {
        Transaction t1 = new Transaction();
        t1.setCustomerId("C1");
        t1.setAmount(new BigDecimal("1000"));
        t1.setReportedTax(new BigDecimal("180"));
        t1.setExpectedTax(new BigDecimal("180"));
        t1.setTaxGap(BigDecimal.ZERO);
        t1.setComplianceStatus(ComplianceStatus.COMPLIANT);
        t1.setValidationStatus(ValidationStatus.SUCCESS);
        Transaction t2 = new Transaction();
        t2.setCustomerId("C1");
        t2.setAmount(new BigDecimal("500"));
        t2.setReportedTax(null);
        t2.setExpectedTax(new BigDecimal("90"));
        t2.setTaxGap(null);
        t2.setComplianceStatus(ComplianceStatus.NON_COMPLIANT);
        t2.setValidationStatus(ValidationStatus.SUCCESS);
        when(transactionRepository.findByValidationStatus(ValidationStatus.SUCCESS)).thenReturn(List.of(t1, t2));

        List<CustomerTaxSummaryDto> result = reportService.getCustomerTaxSummary();
        assertEquals(1, result.size());
        CustomerTaxSummaryDto dto = result.get(0);
        assertEquals("C1", dto.getCustomerId());
        assertEquals(new BigDecimal("1500"), dto.getTotalAmount());
        assertEquals(2, dto.getTotalTransactions());
        assertEquals(1, dto.getNonCompliantTransactions());
        assertEquals(50.0, dto.getComplianceScore());
    }
}
