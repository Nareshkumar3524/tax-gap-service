package com.taxgap.service.serviceImpl;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.taxgap.domain.AuditEventType;
import com.taxgap.domain.ComplianceStatus;
import com.taxgap.domain.ExceptionSeverity;
import com.taxgap.domain.Transaction;
import com.taxgap.domain.ValidationStatus;
import com.taxgap.dto.BatchUploadRequest;
import com.taxgap.dto.BatchUploadResponse;
import com.taxgap.dto.TransactionInputDto;
import com.taxgap.repository.TransactionRepository;
import com.taxgap.service.AuditService;
import com.taxgap.service.ExceptionService;
import com.taxgap.service.RuleEngineService;
import com.taxgap.service.TransactionService;
import com.taxgap.service.serviceImpl.TransactionValidationService.ValidationResult;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Slf4j
public class TransactionServiceImpl implements TransactionService {

    private final TransactionRepository transactionRepository;
    private final TransactionValidationService validationService;
    private final TaxGapCalculator taxGapCalculator;
    private final RuleEngineService ruleEngineService;
    private final AuditService auditService;
    private final ExceptionService exceptionService;
    
    private static String TAX_COMPUTATION ="TAX_COMPUTATION";
    private static String SUCCESS ="SUCCESS";
    private static String FAILURE ="FAILURE";
    private static String REASONS ="reasons";

    @Override
    @Transactional
    public BatchUploadResponse uploadBatch(BatchUploadRequest request) {
        List<BatchUploadResponse.TransactionResultItem> results = new ArrayList<>();
        int successCount = 0;
        int failureCount = 0;

        for (TransactionInputDto dto : request.getTransactions()) {
        	
        	// Frist we checking Every thing validating here
            ValidationResult validation = validationService.validate(dto);
            String failureReasons = validation.failureReasons().isEmpty()
                    ? null
                    : String.join("; ", validation.failureReasons());

            if (validation.status() == ValidationStatus.FAILURE) {
                failureCount++;
                // if Failure Rate is there means we Store failure reason Filed we are Setting the failure reason here
                persistFailedTransaction(dto, failureReasons);
				results.add(BatchUploadResponse.TransactionResultItem.builder().transactionId(dto.getTransactionId())
						.status(FAILURE).failureReasons(failureReasons).build());
                
                
				auditService.logAsJson(AuditEventType.INGESTION, dto.getTransactionId(),
						Map.of("status", FAILURE, REASONS, validation.failureReasons()));
                continue;
            }

            if (transactionRepository.existsByTransactionId(dto.getTransactionId())) {
                failureCount++;
                String reason = "Duplicate transactionId";
				results.add(BatchUploadResponse.TransactionResultItem.builder().transactionId(dto.getTransactionId())
						.status(FAILURE).failureReasons(reason).build());
				
                auditService.logAsJson(
                        com.taxgap.domain.AuditEventType.INGESTION,
                        dto.getTransactionId(),
                        Map.of("status", FAILURE, REASONS, reason)
                );
                continue;
            }

            Transaction t = mapToEntity(dto);
            t.setValidationStatus(ValidationStatus.SUCCESS);
            t.setFailureReasons(null);
            transactionRepository.save(t);

            taxGapCalculator.computeAndSetTaxGap(t);
            transactionRepository.save(t);

            if (t.getComplianceStatus() == ComplianceStatus.NON_COMPLIANT) {
                exceptionService.createException(
                        t.getTransactionId(),
                        t.getCustomerId(),
                        TAX_COMPUTATION,
                        ExceptionSeverity.HIGH,
                        "Reported tax is missing"
                );
            }

            auditService.logAsJson(
                    com.taxgap.domain.AuditEventType.INGESTION,
                    t.getTransactionId(),
                    java.util.Map.of("status",SUCCESS)
            );
            Map<String, Object> taxDetail = new HashMap<>();
            taxDetail.put("expectedTax", t.getExpectedTax());
            taxDetail.put("taxGap", t.getTaxGap());
            taxDetail.put("complianceStatus", t.getComplianceStatus() != null ? t.getComplianceStatus().toString() : null);
            auditService.logAsJson(
                    com.taxgap.domain.AuditEventType.TAX_COMPUTATION,
                    t.getTransactionId(),
                    taxDetail
            );

            ruleEngineService.runRules(t);
            successCount++;
            results.add(BatchUploadResponse.TransactionResultItem.builder()
                    .transactionId(dto.getTransactionId())
                    .status(SUCCESS)
                    .failureReasons(null)
                    .build());
        }

        return BatchUploadResponse.builder()
                .totalReceived(request.getTransactions().size())
                .successCount(successCount)
                .failureCount(failureCount)
                .results(results)
                .build();
    }

    private void persistFailedTransaction(TransactionInputDto dto, String failureReasons) {
        Transaction t = mapToEntity(dto);
        t.setValidationStatus(ValidationStatus.FAILURE);
        t.setFailureReasons(failureReasons);
        t.setExpectedTax(null);
        t.setTaxGap(null);
        t.setComplianceStatus(null);
        transactionRepository.save(t);
    }

    private Transaction mapToEntity(TransactionInputDto dto) {
        return Transaction.builder()
                .transactionId(dto.getTransactionId())
                .date(dto.getDate())
                .customerId(dto.getCustomerId())
                .amount(dto.getAmount())
                .taxRate(dto.getTaxRate())
                .reportedTax(dto.getReportedTax())
                .transactionType(dto.getTransactionType())
                .createdAt(LocalDateTime.now())
                .build();
    }
}
