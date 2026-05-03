package com.example.loyalty.repo;

import com.example.loyalty.domain.Transaction;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface TransactionRepository extends JpaRepository<Transaction, Long> {

    @Query("SELECT COALESCE(SUM(t.pointsDelta), 0) FROM Transaction t " +
           "WHERE t.customer.id = :customerId AND t.merchant.id = :merchantId")
    int sumPointsDelta(@Param("customerId") Long customerId,
                       @Param("merchantId") Long merchantId);

    Page<Transaction> findByCustomerIdAndMerchantId(Long customerId, Long merchantId, Pageable pageable);
}
