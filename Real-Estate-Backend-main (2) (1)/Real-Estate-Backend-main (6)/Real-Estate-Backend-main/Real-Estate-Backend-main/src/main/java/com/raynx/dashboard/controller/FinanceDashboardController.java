package com.raynx.dashboard.controller;

import com.raynx.dashboard.dto.FinanceDashboardDTO;
import com.raynx.dashboard.service.FinanceDashboardService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/finance")
@RequiredArgsConstructor
public class FinanceDashboardController {

    private final FinanceDashboardService financeDashboardService;

    @GetMapping("/dashboard")
    public FinanceDashboardDTO getDashboard() {
        return financeDashboardService.getDashboard();
    }
}