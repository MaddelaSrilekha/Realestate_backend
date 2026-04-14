package com.raynx.escrow.service.serviceimpl;

import com.raynx.audit.aop.AuditLoggable;
import com.raynx.common.enums.EscrowStatus;
import com.raynx.common.enums.LedgerType;
import com.raynx.common.exception.ResourceNotFoundException;
import com.raynx.escrow.dto.EscrowResponse;
import com.raynx.escrow.entity.EscrowAccount;
import com.raynx.escrow.entity.LedgerEntry;
import com.raynx.escrow.repository.EscrowRepository;
import com.raynx.escrow.repository.LedgerRepository;
import com.raynx.escrow.service.EscrowService;
import com.raynx.transaction.entity.Transaction;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
@Transactional
public class EscrowServiceImpl implements EscrowService {

    private final EscrowRepository escrowRepository;
    private final LedgerRepository ledgerRepository;

    // =========================
    // GET ESCROW
    // =========================
    @Override
    public EscrowResponse getEscrow(Long transactionId) {
        EscrowAccount escrow = getEscrowEntity(transactionId);
        return mapToResponse(escrow);
    }

    // =========================
    // CREATE ESCROW
    // =========================
    @Override
    public void createEscrow(Transaction transaction, Double amount) {

        EscrowAccount escrow = EscrowAccount.builder()
                .transaction(transaction)
                .amount(amount)
                .status(EscrowStatus.HELD)
                .createdAt(LocalDateTime.now())
                .build();

        escrowRepository.save(escrow);

        createLedger(escrow, "Escrow created with initial payment");
    }

    // =========================
    // CHECK EXISTS
    // =========================
    @Override
    public boolean existsByTransactionId(Long transactionId) {
        return escrowRepository.findByTransactionId(transactionId).isPresent();
    }

    // =========================
    // ADD AMOUNT
    // =========================
    @Override
    public void addAmount(Long transactionId, Double amount) {

        EscrowAccount escrow = getEscrowEntity(transactionId);

        escrow.setAmount(escrow.getAmount() + amount);

        escrowRepository.save(escrow);

        createLedger(escrow, "Additional payment added to escrow");
    }

    // =========================
    // RELEASE
    // =========================
    @Override
    @AuditLoggable(action = "TRANSACTION RELEASE", module = "ESCROW")
    public EscrowResponse release(Long transactionId) {

        EscrowAccount escrow = getEscrowEntity(transactionId);

        escrow.setStatus(EscrowStatus.RELEASED);

        createLedger(escrow, "Funds released to seller");

        return mapToResponse(escrowRepository.save(escrow));
    }

    // =========================
    // REFUND
    // =========================
    @Override
    @AuditLoggable(action = "TRANSACTION REFUND", module = "ESCROW")
    public EscrowResponse refund(Long transactionId) {

        EscrowAccount escrow = getEscrowEntity(transactionId);

        escrow.setStatus(EscrowStatus.REFUNDED);

        createLedger(escrow, "Refunded to buyer");

        return mapToResponse(escrowRepository.save(escrow));
    }

    // =========================
    // FREEZE
    // =========================
    @Override
    @AuditLoggable(action = "TRANSACTION FREEZE", module = "ESCROW")
    public EscrowResponse freeze(Long transactionId) {

        EscrowAccount escrow = getEscrowEntity(transactionId);

        escrow.setStatus(EscrowStatus.FROZEN);

        return mapToResponse(escrowRepository.save(escrow));
    }

    // =========================
    // INTERNAL METHODS
    // =========================
    private EscrowAccount getEscrowEntity(Long transactionId) {
        return escrowRepository.findByTransactionId(transactionId)
                .orElseThrow(() -> new ResourceNotFoundException("Escrow not found"));
    }

    @AuditLoggable(action = "LEDGER CREATE", module = "ESCROW")
    private void createLedger(EscrowAccount escrow, String description) {

        ledgerRepository.save(
                LedgerEntry.builder()
                        .escrowId(escrow.getId())
                        .amount(escrow.getAmount())
                        .type(LedgerType.DEBIT)
                        .description(description)
                        .createdAt(LocalDateTime.now())
                        .build()
        );
    }

    private EscrowResponse mapToResponse(EscrowAccount escrow) {
        return EscrowResponse.builder()
                .id(escrow.getId())
                .transactionId(escrow.getTransaction().getId())
                .amount(escrow.getAmount())
                .status(escrow.getStatus())
                .createdAt(escrow.getCreatedAt())
                .build();
    }
}