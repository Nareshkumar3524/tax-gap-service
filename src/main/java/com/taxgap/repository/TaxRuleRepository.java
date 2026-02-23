package com.taxgap.repository;

import com.taxgap.domain.TaxRule;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TaxRuleRepository extends JpaRepository<TaxRule, Long> {

    List<TaxRule> findByEnabledTrue();

    java.util.Optional<TaxRule> findByRuleKey(String ruleKey);
}
