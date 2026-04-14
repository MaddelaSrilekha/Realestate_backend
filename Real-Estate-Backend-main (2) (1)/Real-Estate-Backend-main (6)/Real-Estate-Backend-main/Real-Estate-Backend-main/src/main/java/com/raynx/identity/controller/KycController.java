package com.raynx.identity.controller;

import com.raynx.identity.dto.KycRequestDto;
import com.raynx.identity.entity.KycRecord;
import com.raynx.identity.service.KycService;
import com.raynx.upload.service.UploadService;

import lombok.RequiredArgsConstructor;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class KycController {

    private final KycService kycService;
    private final UploadService uploadService;

    // ======================
    // UPLOAD KYC 🔥
    // ======================
    @PostMapping("/kyc/upload")
    public ResponseEntity<String> uploadKyc(
            @RequestParam("files") List<MultipartFile> files,
            @RequestParam(required = false) String aadhaar,
            @RequestParam(required = false) String pan,
            Authentication authentication) {

        String email = authentication.getName();

        List<String> urls = new ArrayList<>();

        for (MultipartFile file : files) {

            String url = uploadService
                    .uploadFile(file, "kyc", email)
                    .getUrl();

            urls.add(url);
        }

        kycService.uploadKyc(email, urls, aadhaar, pan);

        return ResponseEntity.ok("KYC submitted");
    }

    // ======================
    // STATUS
    // ======================
    @GetMapping("/kyc/status")
    public ResponseEntity<String> status(Authentication auth) {
        return ResponseEntity.ok(
                kycService.getKycStatus(auth.getName())
        );
    }

    // ======================
    // DOCUMENTS
    // ======================
    @GetMapping("/kyc/documents")
    public List<String> docs(Authentication auth) {
        return kycService.getKycDocuments(auth.getName());
    }

    // ======================
    // HISTORY
    // ======================
    @GetMapping("/kyc/history")
    public List<KycRecord> history(Authentication auth) {
        return kycService.getKycHistory(auth.getName());
    }

    // ======================
    // ADMIN REVIEW
    // ======================
    @PreAuthorize("hasAnyRole('ADMIN','SUPER_ADMIN')")
    @PutMapping("/admin/kyc/{id}")
    public ResponseEntity<String> review(
            @PathVariable Long id,
            @RequestParam String status) {

        kycService.reviewKyc(id, status);
        return ResponseEntity.ok("Reviewed");
    }

    // ======================
    // ADMIN QUEUE
    // ======================
    @GetMapping("/kyc-queue")
    public List<KycRecord> queue() {
        return kycService.getPendingKycs();
    }
}