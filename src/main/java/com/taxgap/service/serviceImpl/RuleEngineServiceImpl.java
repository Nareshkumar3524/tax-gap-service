package com.taxgap.service.serviceImpl;

import com.taxgap.domain.TaxRule;
import com.taxgap.domain.Transaction;
import com.taxgap.repository.TaxRuleRepository;
import com.taxgap.service.AuditService;
import com.taxgap.service.RuleEngineService;
import com.taxgap.service.rule.RuleContext;
import com.taxgap.service.rule.TaxRuleExecutor;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class RuleEngineServiceImpl implements RuleEngineService {

    private final TaxRuleRepository taxRuleRepository;
    private final RuleContext ruleContext;
    private final AuditService auditService;
    private final List<TaxRuleExecutor> executors;

    private Map<String, TaxRuleExecutor> executorMap;

    @PostConstruct
    public void init() {
        this.executorMap = executors.stream()
                .collect(Collectors.toMap(TaxRuleExecutor::getRuleKey, Function.identity()));
    }

    @Override
    public void runRules(Transaction transaction) {
        if (executorMap == null) return;
        List<TaxRule> enabledRules = taxRuleRepository.findByEnabledTrue();
        for (TaxRule rule : enabledRules) {
            TaxRuleExecutor executor = executorMap.get(rule.getRuleKey());
            if (executor == null) {
                log.debug("No executor for rule key: {}", rule.getRuleKey());
                continue;
            }
            try {
                executor.execute(transaction, ruleContext, rule.getConfigJson());
                auditService.logAsJson(
                        com.taxgap.domain.AuditEventType.RULE_EXECUTION,
                        transaction.getTransactionId(),
                        Map.of("ruleKey", rule.getRuleKey(), "ruleName", rule.getName())
                );
            } catch (Exception e) {
                log.warn("Rule execution failed for {}: {}", rule.getRuleKey(), e.getMessage());
                auditService.logAsJson(
                        com.taxgap.domain.AuditEventType.RULE_EXECUTION,
                        transaction.getTransactionId(),
                        Map.of("ruleKey", rule.getRuleKey(), "error", e.getMessage())
                );
            }
        }
    }
}
