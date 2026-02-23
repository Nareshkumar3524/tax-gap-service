package com.taxgap.service.rule;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.taxgap.domain.ExceptionSeverity;
import com.taxgap.domain.Transaction;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component
@RequiredArgsConstructor
@Slf4j
public class HighValueTransactionRule implements TaxRuleExecutor {

    public static final String RULE_KEY = "HIGH_VALUE_TRANSACTION";
    private static final String CONFIG_THRESHOLD = "amountThreshold";
    private static final BigDecimal DEFAULT_THRESHOLD = new BigDecimal("100000");

    private final ObjectMapper objectMapper;

    @Override
    public String getRuleKey() {
        return RULE_KEY;
    }

    @Override
    public void execute(Transaction transaction, RuleContext context, String configJson) {
        BigDecimal threshold = parseThreshold(configJson);
        if (transaction.getAmount().compareTo(threshold) > 0) {
            context.getExceptionService().createException(
                    transaction.getTransactionId(),
                    transaction.getCustomerId(),
                    RULE_KEY,
                    ExceptionSeverity.HIGH,
                    "Transaction amount " + transaction.getAmount() + " exceeds high-value threshold " + threshold
            );
        }
    }

    private BigDecimal parseThreshold(String configJson) {
        if (configJson == null || configJson.isBlank()) return DEFAULT_THRESHOLD;
        try {
            JsonNode node = objectMapper.readTree(configJson);
            if (node != null && node.has(CONFIG_THRESHOLD)) {
                return node.get(CONFIG_THRESHOLD).decimalValue();
            }
        } catch (Exception e) {
            log.debug("Parse config failed for {}, using default", RULE_KEY, e);
        }
        return DEFAULT_THRESHOLD;
    }
}
