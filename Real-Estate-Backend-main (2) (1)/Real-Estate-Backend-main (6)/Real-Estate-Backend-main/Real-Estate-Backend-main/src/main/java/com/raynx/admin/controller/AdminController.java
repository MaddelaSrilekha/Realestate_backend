package com.raynx.admin.controller;

import com.raynx.admin.dto.AssignmentResponse;
import com.raynx.admin.service.AdminService;
import com.raynx.property.entity.Property;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import com.raynx.property.dto.PropertyResponse;

import java.util.List;

@RestController
@RequestMapping("api/admin")
@RequiredArgsConstructor
@PreAuthorize("hasAnyRole('ADMIN','SUPER_ADMIN')")
public class AdminController {

    private final AdminService adminService;

    // Assign
    @PostMapping("/assign/{id}")
    public AssignmentResponse assign(@PathVariable Long id) {
        return adminService.assignPropertyToAgent(id);
    }

    // Final approve
    @PostMapping("/final-approve/{id}")
    public String approve(@PathVariable Long id) {
        adminService.finalApproveProperty(id);
        return "Property published";
    }

    // Reject
    @PostMapping("/reject/{id}")
    public String reject(@PathVariable Long id) {
        adminService.rejectProperty(id);
        return "Property rejected";
    }

    //  Reassign
    @PostMapping("/reassign/{id}")
    public String reassign(@PathVariable Long id) {
        adminService.reassignProperty(id);
        return "Property reassigned";
    }

    //  View rejected
    @GetMapping("/rejected")
    public List<Property> rejected() {
        return adminService.getRejectedProperties();
    }

    @GetMapping("/properties/queue")
    public List<PropertyResponse> verificationQueue() {
        return adminService.getVerificationQueue();
    }
}
