package com.taxgap.controller;

import com.taxgap.dto.CustomerTaxSummaryDto;
import com.taxgap.dto.ExceptionSummaryDto;
import com.taxgap.service.ReportService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/reports")
@RequiredArgsConstructor
public class ReportController {

    private final ReportService reportService;

    @GetMapping("/customer-tax-summary")
    public ResponseEntity<List<CustomerTaxSummaryDto>> getCustomerTaxSummary() {
        return ResponseEntity.ok(reportService.getCustomerTaxSummary());
    }

    @GetMapping("/exception-summary")
    public ResponseEntity<ExceptionSummaryDto> getExceptionSummary() {
        return ResponseEntity.ok(reportService.getExceptionSummary());
    }
}
