package com.raynx.escrow.service;

import com.raynx.escrow.dto.EscrowResponse;
import com.raynx.transaction.entity.Transaction;

public interface EscrowService {

    EscrowResponse getEscrow(Long transactionId);

    EscrowResponse release(Long transactionId);

    EscrowResponse refund(Long transactionId);

    EscrowResponse freeze(Long transactionId);
    boolean existsByTransactionId(Long transactionId);

    void addAmount(Long transactionId, Double amount);

    void createEscrow(Transaction transaction, Double amount);
}