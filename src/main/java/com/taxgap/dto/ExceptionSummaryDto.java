package com.taxgap.dto;

import com.taxgap.domain.ExceptionSeverity;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ExceptionSummaryDto {

    private long totalExceptions;
    private Map<ExceptionSeverity, Long> countBySeverity;
    private Map<String, Long> countByCustomer;
}
