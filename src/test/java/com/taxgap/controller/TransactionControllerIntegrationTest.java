package com.taxgap.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.taxgap.dto.BatchUploadRequest;
import com.taxgap.dto.TransactionInputDto;
import com.taxgap.domain.TransactionType;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class TransactionControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void uploadBatch_returnsSuccessAndFailureCounts() throws Exception {
        BatchUploadRequest request = new BatchUploadRequest();
        request.setTransactions(List.of(
                validTransaction("TX1", "C1", "1000", "0.18", "180"),
                invalidTransaction("TX2")
        ));
        String body = objectMapper.writeValueAsString(request);
        ResultActions result = mockMvc.perform(post("/api/v1/transactions/batch")
                .contentType(MediaType.APPLICATION_JSON)
                .content(body));
        result.andExpect(status().isOk())
                .andExpect(jsonPath("$.totalReceived").value(2))
                .andExpect(jsonPath("$.results[0].transactionId").value("TX1"))
                .andExpect(jsonPath("$.results[0].status").value("SUCCESS"));
    }

    @Test
    void uploadBatch_validatesRequiredFields() throws Exception {
        BatchUploadRequest request = new BatchUploadRequest();
        TransactionInputDto dto = new TransactionInputDto();
        dto.setTransactionId("TX0");
        dto.setDate(LocalDate.now());
        dto.setCustomerId("C1");
        dto.setAmount(BigDecimal.ZERO);
        dto.setTaxRate(BigDecimal.ONE);
        dto.setTransactionType(TransactionType.SALE);
        request.setTransactions(List.of(dto));
        String body = objectMapper.writeValueAsString(request);
        mockMvc.perform(post("/api/v1/transactions/batch")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.results[0].status").value("FAILURE"));
    }

    private static TransactionInputDto validTransaction(String id, String cust, String amount, String rate, String reported) {
        TransactionInputDto dto = new TransactionInputDto();
        dto.setTransactionId(id);
        dto.setDate(LocalDate.of(2024, 1, 15));
        dto.setCustomerId(cust);
        dto.setAmount(new BigDecimal(amount));
        dto.setTaxRate(new BigDecimal(rate));
        dto.setReportedTax(new BigDecimal(reported));
        dto.setTransactionType(TransactionType.SALE);
        return dto;
    }

    private static TransactionInputDto invalidTransaction(String id) {
        TransactionInputDto dto = new TransactionInputDto();
        dto.setTransactionId(id);
        dto.setDate(null);
        dto.setCustomerId("");
        dto.setAmount(BigDecimal.valueOf(-1));
        dto.setTaxRate(null);
        dto.setTransactionType(null);
        return dto;
    }
}
