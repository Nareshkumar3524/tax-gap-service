package com.taxgap.controller;

import com.taxgap.domain.ExceptionSeverity;
import com.taxgap.dto.ExceptionResponseDto;
import com.taxgap.service.ExceptionService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/exceptions")
@RequiredArgsConstructor
public class ExceptionController {

    private final ExceptionService exceptionService;

    @GetMapping
    public ResponseEntity<List<ExceptionResponseDto>> getExceptions(
            @RequestParam(required = false) String customerId,
            @RequestParam(required = false) ExceptionSeverity severity,
            @RequestParam(required = false) String ruleName) {
        List<ExceptionResponseDto> list = exceptionService.getAllExceptions(customerId, severity, ruleName);
        return ResponseEntity.ok(list);
    }
}
