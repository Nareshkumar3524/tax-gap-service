package com.taxgap.controller;

import com.taxgap.dto.BatchUploadRequest;
import com.taxgap.dto.BatchUploadResponse;
import com.taxgap.service.TransactionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/transactions")
@RequiredArgsConstructor
public class TransactionController {

    private final TransactionService transactionService;

    @PostMapping("/batch-save")
    public ResponseEntity<BatchUploadResponse> uploadBatch(@Valid @RequestBody BatchUploadRequest request) {
        BatchUploadResponse response = transactionService.uploadBatch(request);
        return ResponseEntity.ok(response);
    }
}
