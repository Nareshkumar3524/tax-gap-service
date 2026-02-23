package com.taxgap.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import lombok.Data;

import java.util.List;

@Data
public class BatchUploadRequest {

    @NotEmpty(message = "transactions list cannot be empty")
    @Valid
    private List<TransactionInputDto> transactions;
}
