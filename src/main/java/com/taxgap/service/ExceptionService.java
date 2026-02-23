package com.taxgap.service;

import java.util.List;

import com.taxgap.domain.ExceptionSeverity;
import com.taxgap.dto.ExceptionResponseDto;
import com.taxgap.dto.ExceptionSummaryDto;

public interface ExceptionService {

    void createException(String transactionId, String customerId, String ruleName,
                         ExceptionSeverity severity, String message);

    List<ExceptionResponseDto> getAllExceptions(String customerId, ExceptionSeverity severity, String ruleName);

    ExceptionSummaryDto getExceptionSummary();
}
