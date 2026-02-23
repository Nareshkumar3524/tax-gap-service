package com.taxgap.dto;

import com.taxgap.domain.ExceptionSeverity;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ExceptionResponseDto {

    private Long id;
    private String transactionId;
    private String customerId;
    private String ruleName;
    private ExceptionSeverity severity;
    private String message;
    private LocalDateTime timestamp;
}
