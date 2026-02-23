package com.taxgap.repository;

import com.taxgap.domain.Transaction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface TransactionRepository extends JpaRepository<Transaction, Long> {

    Optional<Transaction> findByTransactionId(String transactionId);

    List<Transaction> findByCustomerId(String customerId);

    @Query("SELECT t FROM Transaction t WHERE t.customerId = :customerId AND t.transactionType = 'SALE'")
    List<Transaction> findSalesByCustomerId(@Param("customerId") String customerId);

    boolean existsByTransactionId(String transactionId);

    List<Transaction> findByValidationStatus(com.taxgap.domain.ValidationStatus status);
}
