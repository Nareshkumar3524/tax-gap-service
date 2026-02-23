package com.taxgap.service.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.taxgap.domain.ExceptionSeverity;
import com.taxgap.dto.ExceptionSummaryDto;
import com.taxgap.repository.TaxExceptionRepository;
import com.taxgap.service.serviceImpl.ExceptionServiceImpl;

@ExtendWith(MockitoExtension.class)
class ExceptionServiceImplTest {

    @Mock
    private TaxExceptionRepository exceptionRepository;
    private ExceptionServiceImpl exceptionService;

    @BeforeEach
    void setUp() {
        exceptionService = new ExceptionServiceImpl(exceptionRepository);
    }

    @Test
    void createException_savesEntity() {
        exceptionService.createException("TX1", "C1", "RULE1", ExceptionSeverity.HIGH, "msg");
        ArgumentCaptor<com.taxgap.domain.TaxException> captor = ArgumentCaptor.forClass(com.taxgap.domain.TaxException.class);
        verify(exceptionRepository).save(captor.capture());
        assertEquals("TX1", captor.getValue().getTransactionId());
        assertEquals("C1", captor.getValue().getCustomerId());
        assertEquals("RULE1", captor.getValue().getRuleName());
        assertEquals(ExceptionSeverity.HIGH, captor.getValue().getSeverity());
        assertEquals("msg", captor.getValue().getMessage());
    }

    @Test
    void getExceptionSummary_returnsAggregatedCounts() {
        when(exceptionRepository.count()).thenReturn(10L);
        when(exceptionRepository.countBySeverity(ExceptionSeverity.HIGH)).thenReturn(3L);
        when(exceptionRepository.countBySeverity(ExceptionSeverity.MEDIUM)).thenReturn(5L);
        when(exceptionRepository.countBySeverity(ExceptionSeverity.LOW)).thenReturn(2L);
        when(exceptionRepository.countByCustomer()).thenReturn(List.of(
                new Object[]{"C1", 4L},
                new Object[]{"C2", 6L}
        ));
        ExceptionSummaryDto dto = exceptionService.getExceptionSummary();
        assertEquals(10L, dto.getTotalExceptions());
        assertEquals(3L, dto.getCountBySeverity().get(ExceptionSeverity.HIGH));
        assertEquals(5L, dto.getCountBySeverity().get(ExceptionSeverity.MEDIUM));
        assertEquals(2L, dto.getCountBySeverity().get(ExceptionSeverity.LOW));
        assertEquals(4L, dto.getCountByCustomer().get("C1"));
        assertEquals(6L, dto.getCountByCustomer().get("C2"));
    }
}
