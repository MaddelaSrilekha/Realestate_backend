package com.raynx.transaction.repository;

import com.raynx.transaction.entity.TransactionMilestone;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface TransactionMilestoneRepository extends JpaRepository<TransactionMilestone, Long> {

    List<TransactionMilestone> findByTransactionId(Long transactionId);


    Optional<TransactionMilestone> findByIdAndTransactionId(Long id, Long transactionId);
}

