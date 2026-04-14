package com.raynx.dispute.service.serviceimpl;

import com.raynx.audit.aop.AuditLoggable;
import com.raynx.common.enums.DisputeStatus;
import com.raynx.common.enums.EscrowStatus;
import com.raynx.dispute.dto.CreateDisputeRequest;
import com.raynx.dispute.dto.ResolveDisputeRequest;
import com.raynx.dispute.entity.Dispute;
import com.raynx.dispute.entity.DisputeEvidence;
import com.raynx.dispute.repository.DisputeRepository;
import com.raynx.dispute.repository.DisputeEvidenceRepository;
import com.raynx.dispute.service.DisputeService;
import com.raynx.escrow.entity.EscrowAccount;
import com.raynx.escrow.repository.EscrowRepository;
import com.raynx.notification.service.NotificationService;

import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class DisputeServiceImpl implements DisputeService {

    private final DisputeRepository disputeRepository;
    private final DisputeEvidenceRepository evidenceRepository;
    private final EscrowRepository escrowRepository;
    private final NotificationService notificationService;

    // ======================
    // CREATE DISPUTE
    // ======================
    @Override
    @Transactional
    @AuditLoggable(action = "DISPUTE CREATE", module = "DISPUTE")
    public Dispute createDispute(CreateDisputeRequest request, String userEmail) {

        EscrowAccount escrow = escrowRepository
                .findByTransactionId(request.getTransactionId())
                .orElseThrow(() -> new RuntimeException("Escrow not found"));

        // Prevent duplicate disputes
        if (disputeRepository.countByRaisedByEmail(userEmail) > 10) {
            throw new RuntimeException("Too many disputes raised");
        }

        // Freeze escrow
        escrow.setStatus(EscrowStatus.FROZEN);
        escrowRepository.save(escrow);

        Dispute dispute = Dispute.builder()
                .transactionId(request.getTransactionId())
                .raisedByEmail(userEmail)
                .reason(request.getReason())
                .description(request.getDescription())
                .status(DisputeStatus.OPEN)
                .createdAt(LocalDateTime.now())
                .build();

        Dispute savedDispute = disputeRepository.save(dispute);

        // Notifications
        notificationService.sendNotification(
                escrow.getTransaction().getBuyer().getId(),
                "Dispute Raised",
                "A dispute has been raised for transaction " + escrow.getTransaction().getId()
        );

        notificationService.sendNotification(
                escrow.getTransaction().getProperty().getOwner().getId(),
                "Dispute Raised",
                "A dispute has been raised for property "
                        + escrow.getTransaction().getProperty().getTitle()
        );

        return savedDispute;
    }

    // ======================
    // GET DISPUTE
    // ======================
    @Override
    public Dispute getDispute(Long id) {
        return disputeRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Dispute not found"));
    }

    // ======================
    // UPLOAD EVIDENCE
    // ======================
    @Override
    @Transactional
    @AuditLoggable(action = "DISPUTE EVIDENCE", module = "DISPUTE")
    public void uploadEvidence(Long disputeId, String fileUrl, String userEmail) {

        // Validate dispute exists
        Dispute dispute = getDispute(disputeId);

        if (dispute.getStatus() == DisputeStatus.RESOLVED) {
            throw new RuntimeException("Cannot upload evidence to resolved dispute");
        }

        DisputeEvidence evidence = DisputeEvidence.builder()
                .disputeId(disputeId)
                .fileUrl(fileUrl)
                .uploadedBy(userEmail)
                .uploadedAt(LocalDateTime.now())
                .build();

        evidenceRepository.save(evidence);

        notificationService.sendNotification(
                null,
                "Evidence Uploaded",
                "New evidence uploaded for dispute ID " + disputeId
        );
    }

    // ======================
    // RESOLVE DISPUTE
    // ======================
    @Override
    @Transactional
    @AuditLoggable(action = "DISPUTE RESOLVED", module = "DISPUTE")
    public Dispute resolveDispute(Long id, ResolveDisputeRequest request) {

        Dispute dispute = getDispute(id);

        if (dispute.getStatus() == DisputeStatus.RESOLVED) {
            throw new RuntimeException("Dispute already resolved");
        }

        EscrowAccount escrow = escrowRepository
                .findByTransactionId(dispute.getTransactionId())
                .orElseThrow(() -> new RuntimeException("Escrow not found"));

        switch (request.getResolutionAction()) {

            case RELEASE_FUNDS:
                escrow.setStatus(EscrowStatus.RELEASED);
                break;

            case REFUND_BUYER:
                escrow.setStatus(EscrowStatus.REFUNDED);
                break;

            default:
                throw new RuntimeException("Invalid resolution action");
        }

        escrowRepository.save(escrow);

        dispute.setStatus(DisputeStatus.RESOLVED);
        dispute.setResolutionAction(request.getResolutionAction());
        dispute.setResolvedAt(LocalDateTime.now());

        Dispute savedDispute = disputeRepository.save(dispute);

        // Notifications
        notificationService.sendNotification(
                escrow.getTransaction().getBuyer().getId(),
                "Dispute Resolved",
                "Your dispute for transaction "
                        + escrow.getTransaction().getId()
                        + " has been resolved."
        );

        notificationService.sendNotification(
                escrow.getTransaction().getProperty().getOwner().getId(),
                "Dispute Resolved",
                "Dispute for property "
                        + escrow.getTransaction().getProperty().getTitle()
                        + " has been resolved."
        );

        return savedDispute;
    }

    // ======================
    // GET ALL DISPUTES (ADMIN)
    // ======================
    @Override
    public List<Dispute> getAllDisputesForAdmin() {
        return disputeRepository.findAll();
    }

    // ======================
    // NEW: GET EVIDENCE URLs
    // ======================
    public List<String> getEvidenceUrls(Long disputeId) {

        return evidenceRepository.findByDisputeId(disputeId)
                .stream()
                .map(DisputeEvidence::getFileUrl)
                .toList();
    }
}