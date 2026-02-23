package com.taxgap.service.rule;

import com.taxgap.domain.Transaction;

/**
 * Executes a single tax rule against a transaction. May create exceptions.
 * configJson is the rule's stored JSON from DB (can be null).
 */
public interface TaxRuleExecutor {

    String getRuleKey();

    void execute(Transaction transaction, RuleContext context, String configJson);
}
