package com.taxgap.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BatchUploadResponse {

    private int totalReceived;
    private int successCount;
    private int failureCount;
    private List<TransactionResultItem> results;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class TransactionResultItem {
        private String transactionId;
        private String status;  // SUCCESS / FAILURE
        private String failureReasons;  // comma-separated if multiple
    }
}
