package com.raynx.escrow.repository;

import com.raynx.escrow.entity.EscrowAccount;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface EscrowRepository extends JpaRepository<EscrowAccount, Long> {

    Optional<EscrowAccount> findByTransactionId(Long transactionId);

}