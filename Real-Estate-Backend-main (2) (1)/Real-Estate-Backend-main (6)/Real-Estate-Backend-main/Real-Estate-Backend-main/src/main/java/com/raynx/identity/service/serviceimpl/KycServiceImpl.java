package com.raynx.identity.service.serviceimpl;

import com.raynx.audit.aop.AuditLoggable;
import com.raynx.common.exception.ResourceNotFoundException;
import com.raynx.identity.entity.KycRecord;
import com.raynx.identity.repository.KycRepository;
import com.raynx.identity.service.KycService;
import com.raynx.notification.service.NotificationService;
import com.raynx.user.entity.User;
import com.raynx.user.repository.UserRepository;

import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class KycServiceImpl implements KycService {

    private final KycRepository kycRepository;
    private final NotificationService notificationService;
    private final UserRepository userRepository;

    // ======================
    // VALIDATION
    // ======================
    private void validateKyc(String aadhaar, String pan) {

        if (aadhaar != null && !aadhaar.matches("\\d{12}")) {
            throw new RuntimeException("Invalid Aadhaar");
        }

        if (pan != null && !pan.matches("[A-Z]{5}[0-9]{4}[A-Z]")) {
            throw new RuntimeException("Invalid PAN");
        }
    }

    // ======================
    // UPLOAD KYC
    // ======================
    @Override
    @Transactional
    @AuditLoggable(action = "KYC UPLOADED", module = "IDENTITY")
    public void uploadKyc(String email, List<String> documentUrls,
                          String aadhaar, String pan) {

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        // Fraud check
        if (kycRepository.countByUser_Email(email) > 5) {
            throw new RuntimeException("Too many attempts");
        }

        // Prevent duplicate pending
        KycRecord existing = kycRepository
                .findTopByUser_EmailOrderBySubmittedAtDesc(email)
                .orElse(null);

        if (existing != null && "PENDING".equals(existing.getStatus())) {
            throw new RuntimeException("KYC already under review");
        }

        validateKyc(aadhaar, pan);

        KycRecord record = KycRecord.builder()
                .user(user)
                .documentUrls(documentUrls)
                .aadhaarNumber(aadhaar)
                .panNumber(pan)
                .status("PENDING")
                .submittedAt(LocalDateTime.now())
                .build();

        kycRepository.save(record);

        notificationService.sendNotification(
                user.getId(),
                "KYC_SUBMITTED",
                "Your KYC is under review"
        );
    }

    // ======================
    // STATUS
    // ======================
    @Override
    public String getKycStatus(String email) {

        return kycRepository
                .findTopByUser_EmailOrderBySubmittedAtDesc(email)
                .map(KycRecord::getStatus)
                .orElse("NOT_SUBMITTED");
    }

    // ======================
    // REVIEW
    // ======================
    @Override
    @Transactional
    public void reviewKyc(Long id, String status) {

        KycRecord record = kycRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("KYC not found"));

        record.setStatus(status);

        kycRepository.save(record);

        notificationService.sendNotification(
                record.getUser().getId(),
                "KYC_" + status,
                "Your KYC is " + status
        );
    }

    // ======================
    // ADMIN QUEUE
    // ======================
    @Override
    public List<KycRecord> getPendingKycs() {
        return kycRepository.findByStatus("PENDING");
    }

    // ======================
    // DOCUMENTS
    // ======================
    @Override
    public List<String> getKycDocuments(String email) {

        return kycRepository
                .findTopByUser_EmailOrderBySubmittedAtDesc(email)
                .map(KycRecord::getDocumentUrls)
                .orElseThrow(() -> new ResourceNotFoundException("KYC not found"));
    }

    // ======================
    // HISTORY
    // ======================
    @Override
    public List<KycRecord> getKycHistory(String email) {
        return kycRepository.findByUser_Email(email);
    }
}