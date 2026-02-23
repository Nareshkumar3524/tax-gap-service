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
public class GstSlabViolationRule implements TaxRuleExecutor {

    public static final String RULE_KEY = "GST_SLAB_VIOLATION";
    private static final String CONFIG_AMOUNT_THRESHOLD = "amountThreshold";
    private static final String CONFIG_REQUIRED_TAX_RATE = "requiredTaxRate";
    private static final BigDecimal DEFAULT_AMOUNT_THRESHOLD = new BigDecimal("50000");
    private static final BigDecimal DEFAULT_REQUIRED_RATE = new BigDecimal("0.18");

    private final ObjectMapper objectMapper;

    @Override
    public String getRuleKey() {
        return RULE_KEY;
    }

    @Override
    public void execute(Transaction transaction, RuleContext context, String configJson) {
        BigDecimal amountThreshold = parseAmountThreshold(configJson);
        BigDecimal requiredRate = parseRequiredTaxRate(configJson);
        if (transaction.getAmount().compareTo(amountThreshold) >= 0
                && transaction.getTaxRate().compareTo(requiredRate) < 0) {
            context.getExceptionService().createException(
                    transaction.getTransactionId(),
                    transaction.getCustomerId(),
                    RULE_KEY,
                    ExceptionSeverity.MEDIUM,
                    "Amount " + transaction.getAmount() + " exceeds slab threshold " + amountThreshold
                            + " but tax rate " + transaction.getTaxRate() + " is lower than required " + requiredRate
            );
        }
    }

    private BigDecimal parseAmountThreshold(String configJson) {
        return parseDecimal(configJson, CONFIG_AMOUNT_THRESHOLD, DEFAULT_AMOUNT_THRESHOLD);
    }

    private BigDecimal parseRequiredTaxRate(String configJson) {
        return parseDecimal(configJson, CONFIG_REQUIRED_TAX_RATE, DEFAULT_REQUIRED_RATE);
    }

    private BigDecimal parseDecimal(String configJson, String key, BigDecimal defaultValue) {
        if (configJson == null || configJson.isBlank()) return defaultValue;
        try {
            JsonNode node = objectMapper.readTree(configJson);
            if (node != null && node.has(key)) {
                return node.get(key).decimalValue();
            }
        } catch (Exception e) {
            log.debug("Parse config failed for {} {}", RULE_KEY, key, e);
        }
        return defaultValue;
    }
}
