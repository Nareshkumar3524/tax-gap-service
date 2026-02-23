package com.taxgap.service;

import com.taxgap.domain.Transaction;

public interface RuleEngineService {

    void runRules(Transaction transaction);
}
