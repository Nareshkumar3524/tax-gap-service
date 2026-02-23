package com.taxgap.service.rule;

import com.taxgap.domain.ExceptionSeverity;
import com.taxgap.domain.Transaction;
import com.taxgap.domain.TransactionType;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;

@Component
@Slf4j
public class RefundValidationRule implements TaxRuleExecutor {

    public static final String RULE_KEY = "REFUND_VALIDATION";

    @Override
    public String getRuleKey() {
        return RULE_KEY;
    }

    @Override
    public void execute(Transaction transaction, RuleContext context, String configJson) {
        if (transaction.getTransactionType() != TransactionType.REFUND) {
            return;
        }
        List<Transaction> sales = context.getSalesByCustomer(transaction.getCustomerId());
        BigDecimal totalSales = sales.stream()
                .map(Transaction::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal refundAmount = transaction.getAmount();
        if (refundAmount.compareTo(totalSales) > 0) {
            context.getExceptionService().createException(
                    transaction.getTransactionId(),
                    transaction.getCustomerId(),
                    RULE_KEY,
                    ExceptionSeverity.HIGH,
                    "Refund amount " + refundAmount + " exceeds total sales " + totalSales + " for customer"
            );
        }
    }
}
