package com.raynx.verification.service.serviceimpl;

import com.raynx.common.enums.PropertyStatus;
import com.raynx.common.enums.VerificationStatus;
import com.raynx.common.exception.ResourceNotFoundException;
import com.raynx.notification.service.NotificationService;
import com.raynx.property.entity.Property;
import com.raynx.property.repository.PropertyRepository;
import com.raynx.verification.entity.Verification;
import com.raynx.verification.repository.VerificationRepository;
import com.raynx.verification.service.VerificationService;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class VerificationServiceImpl implements VerificationService {

    private final VerificationRepository verificationRepository;
    private final PropertyRepository propertyRepository;
    private final NotificationService notificationService;

    // =========================
    // SUBMIT FOR VERIFICATION
    // =========================
    @Override
    @Transactional
    public Verification submitForVerification(Long propertyId, String submittedBy) {

        Property property = propertyRepository.findById(propertyId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Property not found with id: " + propertyId));

        Verification verification = Verification.builder()
                .property(property)
                .submittedBy(submittedBy)
                .riskScore(0)
                .status(VerificationStatus.PENDING)
                .submittedAt(LocalDateTime.now())
                .build();

        Verification saved = verificationRepository.save(verification);

        // SAFE NOTIFICATION
        try {
            if (property.getOwner() != null && property.getOwner().getId() != null) {

                notificationService.sendNotification(
                        property.getOwner().getId(),
                        "VERIFICATION_SUBMITTED",
                        "Your property '" + property.getTitle() + "' submitted for verification"
                );
            } else {
                System.out.println("⚠ Owner NULL → skipping notification");
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        return saved;
    }

    // =========================
    // GET PENDING
    // =========================
    @Override
    public List<Verification> getPendingQueue() {

        return verificationRepository.findAll()
                .stream()
                .filter(v -> VerificationStatus.PENDING.equals(v.getStatus()))
                .toList();
    }

    // =========================
    // APPROVE
    // =========================
    @Override
    @Transactional
    public Verification approveVerification(String verificationId) {

        Verification verification = verificationRepository.findById(verificationId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Verification not found: " + verificationId));

        if (VerificationStatus.APPROVED.equals(verification.getStatus())) {
            throw new RuntimeException("Already approved");
        }

        Property property = verification.getProperty();

        if (property == null) {
            throw new RuntimeException("Property is NULL in verification");
        }

        // UPDATE STATUS
        verification.setStatus(VerificationStatus.APPROVED);
        verification.setReviewedAt(LocalDateTime.now());

        property.setStatus(PropertyStatus.ADMIN_APPROVED);
        propertyRepository.save(property);

        Verification saved = verificationRepository.save(verification);

        // SAFE NOTIFICATION (NO 500)
        try {
            if (property.getOwner() != null && property.getOwner().getId() != null) {

                notificationService.sendNotification(
                        property.getOwner().getId(),
                        "VERIFICATION_APPROVED",
                        "Your property '" + property.getTitle() + "' has been approved"
                );

            } else {
                System.out.println("⚠ Owner NULL → notification skipped");
            }

        } catch (Exception e) {
            System.out.println("⚠ Notification error: " + e.getMessage());
        }

        return saved;
    }

    // =========================
    // REJECT
    // =========================
    @Override
    @Transactional
    public Verification rejectVerification(String verificationId, String reason) {

        Verification verification = verificationRepository.findById(verificationId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Verification not found: " + verificationId));

        Property property = verification.getProperty();

        if (property == null) {
            throw new RuntimeException("Property is NULL");
        }

        verification.setStatus(VerificationStatus.REJECTED);
        verification.setRejectionReason(reason);
        verification.setReviewedAt(LocalDateTime.now());

        property.setStatus(PropertyStatus.ADMIN_REJECTED);
        propertyRepository.save(property);

        Verification saved = verificationRepository.save(verification);

        //  SAFE NOTIFICATION
        try {
            if (property.getOwner() != null && property.getOwner().getId() != null) {

                notificationService.sendNotification(
                        property.getOwner().getId(),
                        "VERIFICATION_REJECTED",
                        "Property rejected: " + reason
                );
            }

        } catch (Exception e) {
            System.out.println("⚠ Notification failed");
        }

        return saved;
    }

    // =========================
    // STATUS
    // =========================
    @Override
    public Verification getStatus(String verificationId) {

        return verificationRepository.findById(verificationId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Verification not found: " + verificationId));
    }

    // =========================
    // ADMIN
    // =========================
    @Override
    public List<Property> getPendingProperties() {
        return propertyRepository.findByStatus(PropertyStatus.PENDING);
    }
}