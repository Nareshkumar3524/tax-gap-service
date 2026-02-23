package com.taxgap.service.rule;

import com.taxgap.domain.Transaction;
import com.taxgap.service.ExceptionService;

import java.util.List;

/**
 * Context passed to rule executors: exception service and customer sales for refund validation.
 */
public interface RuleContext {

    ExceptionService getExceptionService();

    List<Transaction> getSalesByCustomer(String customerId);
}
