package com.taxgap.service;

import com.taxgap.dto.CustomerTaxSummaryDto;
import com.taxgap.dto.ExceptionSummaryDto;

import java.util.List;

public interface ReportService {

    List<CustomerTaxSummaryDto> getCustomerTaxSummary();

    ExceptionSummaryDto getExceptionSummary();
}
