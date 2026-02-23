package com.taxgap.service;

import com.taxgap.dto.BatchUploadRequest;
import com.taxgap.dto.BatchUploadResponse;

public interface TransactionService {

    BatchUploadResponse uploadBatch(BatchUploadRequest request);
}
