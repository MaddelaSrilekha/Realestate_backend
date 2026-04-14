package com.raynx.verification.controller;

import com.raynx.admin.service.AdminService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/admin")
@RequiredArgsConstructor
public class AdminVerificationController {

    private final AdminService adminService;

    // =========================
    // APPROVE PROPERTY
    // =========================
    @PostMapping("/verification/{propertyId}/approve")
    public String approveProperty(@PathVariable Long propertyId) {
        adminService.finalApproveProperty(propertyId);
        return "Property approved and published";
    }

    // =========================
    // REJECT PROPERTY
    // =========================
    @PostMapping("/verification/{propertyId}/reject")
    public String rejectProperty(@PathVariable Long propertyId) {
        adminService.rejectProperty(propertyId);
        return "Property rejected successfully";
    }
}