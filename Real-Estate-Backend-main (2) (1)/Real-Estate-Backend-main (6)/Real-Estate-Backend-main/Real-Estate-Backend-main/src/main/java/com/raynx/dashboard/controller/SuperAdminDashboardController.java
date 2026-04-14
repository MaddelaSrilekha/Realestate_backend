package com.raynx.dashboard.controller;

import com.raynx.dashboard.dto.SuperAdminDashboardDTO;
import com.raynx.dashboard.service.SuperAdminDashboardService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/superadmin")
@RequiredArgsConstructor
public class SuperAdminDashboardController {

    private final SuperAdminDashboardService superAdminDashboardService;

    @GetMapping("/dashboard")
    public SuperAdminDashboardDTO getDashboard() {
        return superAdminDashboardService.getDashboard();
    }
}