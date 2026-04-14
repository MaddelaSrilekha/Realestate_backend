package com.raynx.adminanalytics.controller;

import com.raynx.adminanalytics.dto.*;
import com.raynx.adminanalytics.service.AdminAnalyticsService;
import com.raynx.audit.entity.AuditLog;
import com.raynx.audit.repository.AuditLogRepository;
import com.raynx.audit.spec.AuditLogSpecification;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
@PreAuthorize("hasAnyRole('ADMIN','SUPER_ADMIN')")
public class AdminAnalyticsController {

    private final AdminAnalyticsService adminAnalyticsService;
    private final AuditLogRepository auditLogRepository;
    @GetMapping("/analytics/leads")
    public LeadsAnalyticsDTO getLeadsAnalytics() {
        return adminAnalyticsService.getLeadsAnalytics();
    }

    @GetMapping("/analytics/revenue")
    public RevenueAnalyticsDTO getRevenueAnalytics() {
        return adminAnalyticsService.getRevenueAnalytics();
    }

    @GetMapping("/analytics/users")
    public UserAnalyticsDTO getUserAnalytics() {
        return adminAnalyticsService.getUserAnalytics();
    }

    @GetMapping("/system-health")
    public SystemHealthDTO getSystemHealth() {
        return adminAnalyticsService.getSystemHealth();
    }
    @GetMapping("/analytics/logs")
    public List<AuditLog> getLogs(

            @RequestParam(required = false) String userEmail,
            @RequestParam(required = false) String action,
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size
    ) {

        return adminAnalyticsService.getLogs(
                userEmail, action, startDate, endDate, page, size
        );
    }

    @GetMapping("/escrow/summary")
    public EscrowSummaryDTO getEscrowSummary() {
        return adminAnalyticsService.getEscrowSummary();
    }
}