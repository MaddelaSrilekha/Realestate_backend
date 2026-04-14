package com.raynx.audit.controller;

import com.raynx.audit.entity.AuditLog;
import com.raynx.audit.service.AuditService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/audit")
@RequiredArgsConstructor
public class AuditController {

    private final AuditService auditService;

    // SUPER ADMIN → Get all logs
    @GetMapping("/all")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public List<AuditLog> getAllLogs() {
        return auditService.getAllLogs();
    }

    // SUPER ADMIN → Get logs by user
    @GetMapping("/user/{email}")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public List<AuditLog> getLogsByUser(@PathVariable String email) {
        return auditService.getLogsByUser(email);
    }
}