package com.taxgap.dto;

import com.taxgap.domain.TransactionType;
import jakarta.validation.constraints.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
public class TransactionInputDto {

    @NotBlank(message = "transactionId is required")
    @Size(max = 64)
    private String transactionId;

    @NotNull(message = "date is required")
    private LocalDate date;

    @NotBlank(message = "customerId is required")
    @Size(max = 64)
    private String customerId;

    @NotNull(message = "amount is required")
    @DecimalMin(value = "0.0001", message = "amount must be > 0")
    @Digits(integer = 15, fraction = 4)
    private BigDecimal amount;

    @NotNull(message = "taxRate is required")
    @DecimalMin(value = "0")
    @DecimalMax(value = "1")
    @Digits(integer = 1, fraction = 4)
    private BigDecimal taxRate;

    @Digits(integer = 15, fraction = 4)
    private BigDecimal reportedTax;

    @NotNull(message = "transactionType is required")
    private TransactionType transactionType;
}
