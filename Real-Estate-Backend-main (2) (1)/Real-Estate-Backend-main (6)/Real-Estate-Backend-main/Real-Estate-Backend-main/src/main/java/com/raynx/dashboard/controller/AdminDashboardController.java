package com.raynx.dashboard.controller;

import com.raynx.dashboard.dto.AdminDashboardDTO;
import com.raynx.dashboard.service.AdminDashboardService;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin/analytics")
@RequiredArgsConstructor
public class AdminDashboardController {

    private final AdminDashboardService adminDashboardService;

    @GetMapping
    public AdminDashboardDTO getDashboard() {
        return adminDashboardService.getDashboard();
    }
}