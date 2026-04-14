package com.raynx.property.controller;

import com.raynx.admin.service.AdminService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/admin/property")
@RequiredArgsConstructor
public class AdminPropertyController {

    private final AdminService adminService;

    // =========================
    // APPROVE PROPERTY
    // =========================
    @PutMapping("/{id}/approve")
    public String approveProperty(@PathVariable Long id) {
        adminService.finalApproveProperty(id);
        return "Property approved and published";
    }

    // =========================
    // REJECT PROPERTY
    // =========================
    @PutMapping("/{id}/reject")
    public String rejectProperty(@PathVariable Long id) {
        adminService.rejectProperty(id);
        return "Property rejected successfully";
    }
}