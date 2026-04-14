package com.raynx.dispute.controller;

import com.raynx.dispute.dto.CreateDisputeRequest;
import com.raynx.dispute.entity.Dispute;
import com.raynx.dispute.service.DisputeService;
import com.raynx.upload.service.UploadService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/disputes")
@RequiredArgsConstructor
public class DisputeController {

    private final DisputeService disputeService;
    private final UploadService uploadService;

    // ======================
    // CREATE DISPUTE
    // ======================
    @PostMapping
    public Dispute createDispute(@Valid @RequestBody CreateDisputeRequest request,
                                 Authentication auth) {

        return disputeService.createDispute(request, auth.getName());
    }

    // ======================
    // GET DISPUTE
    // ======================
    @GetMapping("/{id}")
    public Dispute getDispute(@PathVariable Long id) {
        return disputeService.getDispute(id);
    }

    // ======================
    // UPLOAD MULTIPLE EVIDENCE
    // ======================
    @PostMapping("/{id}/evidence")
    public String uploadEvidence(@PathVariable Long id,
                                 @RequestParam List<MultipartFile> files,
                                 Authentication auth) {

        for (MultipartFile file : files) {

            if (file.getContentType() == null ||
                    (!file.getContentType().startsWith("image/")
                            && !file.getContentType().equals("application/pdf"))) {

                throw new RuntimeException("Only images and PDFs allowed");
            }

            String fileUrl = uploadService
                    .uploadFile(file, "documents", "disputes")
                    .getUrl();

            disputeService.uploadEvidence(id, fileUrl, auth.getName());
        }

        return "Evidence uploaded successfully";
    }

    // ======================
    // GET ALL EVIDENCE
    // ======================
    @GetMapping("/{id}/evidence")
    public List<String> getEvidence(@PathVariable Long id) {
        return disputeService.getEvidenceUrls(id);
    }
}