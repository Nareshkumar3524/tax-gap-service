package com.taxgap.service.serviceImpl;

import com.taxgap.domain.ComplianceStatus;
import com.taxgap.domain.Transaction;
import com.taxgap.domain.ValidationStatus;
import com.taxgap.dto.CustomerTaxSummaryDto;
import com.taxgap.dto.ExceptionSummaryDto;
import com.taxgap.repository.TransactionRepository;
import com.taxgap.service.ExceptionService;
import com.taxgap.service.ReportService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ReportServiceImpl implements ReportService {

    private final TransactionRepository transactionRepository;
    private final ExceptionService exceptionService;

    @Override
    public List<CustomerTaxSummaryDto> getCustomerTaxSummary() {
        List<Transaction> successTx = transactionRepository.findByValidationStatus(ValidationStatus.SUCCESS);
        Map<String, List<Transaction>> byCustomer = successTx.stream().collect(Collectors.groupingBy(Transaction::getCustomerId));
        return byCustomer.entrySet().stream().map(entry -> {
            String customerId = entry.getKey();
            List<Transaction> txs = entry.getValue();
            BigDecimal totalAmount = txs.stream().map(Transaction::getAmount).reduce(BigDecimal.ZERO, BigDecimal::add);
            BigDecimal totalReportedTax = txs.stream().map(Transaction::getReportedTax).filter(java.util.Objects::nonNull).reduce(BigDecimal.ZERO, BigDecimal::add);
            BigDecimal totalExpectedTax = txs.stream().map(Transaction::getExpectedTax).filter(java.util.Objects::nonNull).reduce(BigDecimal.ZERO, BigDecimal::add);
            BigDecimal totalTaxGap = txs.stream().map(Transaction::getTaxGap).filter(java.util.Objects::nonNull).reduce(BigDecimal.ZERO, BigDecimal::add);
            long total = txs.size();
            long nonCompliant = txs.stream().filter(t -> t.getComplianceStatus() != ComplianceStatus.COMPLIANT).count();
            double complianceScore = total > 0 ? 100.0 - (nonCompliant * 100.0 / total) : 100.0;
            return CustomerTaxSummaryDto.builder()
                    .customerId(customerId)
                    .totalAmount(totalAmount)
                    .totalReportedTax(totalReportedTax)
                    .totalExpectedTax(totalExpectedTax)
                    .totalTaxGap(totalTaxGap)
                    .totalTransactions(total)
                    .nonCompliantTransactions(nonCompliant)
                    .complianceScore(complianceScore)
                    .build();
        }).toList();
    }

    @Override
    public ExceptionSummaryDto getExceptionSummary() {
        return exceptionService.getExceptionSummary();
    }
}
