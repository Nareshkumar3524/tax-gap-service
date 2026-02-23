package com.taxgap.service.serviceImpl;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.taxgap.domain.ExceptionSeverity;
import com.taxgap.domain.TaxException;
import com.taxgap.dto.ExceptionResponseDto;
import com.taxgap.dto.ExceptionSummaryDto;
import com.taxgap.repository.TaxExceptionRepository;
import com.taxgap.service.ExceptionService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ExceptionServiceImpl implements ExceptionService {

    private final TaxExceptionRepository exceptionRepository;

    @Override
    @Transactional
    public void createException(String transactionId, String customerId, String ruleName,
                                ExceptionSeverity severity, String message) {
        TaxException ex = TaxException.builder()
                .transactionId(transactionId)
                .customerId(customerId)
                .ruleName(ruleName)
                .severity(severity)
                .message(message)
                .build();
        exceptionRepository.save(ex);
    }

    @Override
    public List<ExceptionResponseDto> getAllExceptions(String customerId, ExceptionSeverity severity, String ruleName) {
        List<TaxException> list = exceptionRepository.findByFilters(customerId, severity, ruleName);
        return list.stream().map(this::toDto).toList();
    }

    @Override
    public ExceptionSummaryDto getExceptionSummary() {
        long total = exceptionRepository.count();
        Map<ExceptionSeverity, Long> bySeverity = Map.of(
                ExceptionSeverity.HIGH, exceptionRepository.countBySeverity(ExceptionSeverity.HIGH),
                ExceptionSeverity.MEDIUM, exceptionRepository.countBySeverity(ExceptionSeverity.MEDIUM),
                ExceptionSeverity.LOW, exceptionRepository.countBySeverity(ExceptionSeverity.LOW)
        );
        List<Object[]> byCustomerRows = exceptionRepository.countByCustomer();
        Map<String, Long> byCustomer = byCustomerRows.stream()
                .collect(Collectors.toMap(row -> (String) row[0], row -> (Long) row[1]));
        return ExceptionSummaryDto.builder()
                .totalExceptions(total)
                .countBySeverity(bySeverity)
                .countByCustomer(byCustomer)
                .build();
    }

    private ExceptionResponseDto toDto(TaxException e) {
        return ExceptionResponseDto.builder()
                .id(e.getId())
                .transactionId(e.getTransactionId())
                .customerId(e.getCustomerId())
                .ruleName(e.getRuleName())
                .severity(e.getSeverity())
                .message(e.getMessage())
                .timestamp(e.getCreatedAt())
                .build();
    }
}
