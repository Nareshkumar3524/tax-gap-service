package com.taxgap.service.serviceImpl;

import com.taxgap.domain.Transaction;
import com.taxgap.repository.TransactionRepository;
import com.taxgap.service.ExceptionService;
import com.taxgap.service.rule.RuleContext;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
public class RuleContextImpl implements RuleContext {

    private final ExceptionService exceptionService;
    private final TransactionRepository transactionRepository;

    @Override
    public ExceptionService getExceptionService() {
        return exceptionService;
    }

    @Override
    public List<Transaction> getSalesByCustomer(String customerId) {
        return transactionRepository.findSalesByCustomerId(customerId);
    }
}
