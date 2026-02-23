package com.taxgap.repository;

import com.taxgap.domain.ExceptionSeverity;
import com.taxgap.domain.TaxException;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface TaxExceptionRepository extends JpaRepository<TaxException, Long> {

    List<TaxException> findByCustomerId(String customerId);

    List<TaxException> findBySeverity(ExceptionSeverity severity);

    List<TaxException> findByRuleName(String ruleName);

    @Query("SELECT e FROM TaxException e WHERE " +
            "(:customerId IS NULL OR e.customerId = :customerId) AND " +
            "(:severity IS NULL OR e.severity = :severity) AND " +
            "(:ruleName IS NULL OR e.ruleName = :ruleName)")
    List<TaxException> findByFilters(@Param("customerId") String customerId,
                                     @Param("severity") ExceptionSeverity severity,
                                     @Param("ruleName") String ruleName);

    long countBySeverity(ExceptionSeverity severity);

    @Query("SELECT e.customerId, COUNT(e) FROM TaxException e GROUP BY e.customerId")
    List<Object[]> countByCustomer();
}
