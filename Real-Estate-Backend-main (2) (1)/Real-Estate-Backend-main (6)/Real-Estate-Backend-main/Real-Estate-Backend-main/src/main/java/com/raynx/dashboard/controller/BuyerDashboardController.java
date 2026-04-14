package com.raynx.dashboard.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import com.raynx.dashboard.dto.BuyerDashboardDTO;
import com.raynx.dashboard.service.BuyerDashboardService;

@RestController
@RequestMapping("/api/buyer")
@RequiredArgsConstructor
public class BuyerDashboardController {

    private final BuyerDashboardService buyerDashboardService;

    @GetMapping("/dashboard")
    public BuyerDashboardDTO dashboard(@RequestParam String buyerEmail) {
        return buyerDashboardService.getDashboard(buyerEmail);
    }

    @GetMapping("/payments")
    public double getPayments(@RequestParam String buyerEmail) {
        return buyerDashboardService.getTotalPayments(buyerEmail);
    }

    @GetMapping("/transactions")
    public long getTransactions(@RequestParam String buyerEmail) {
        return buyerDashboardService.getTransactions(buyerEmail);
    }

    @GetMapping("/disputes")
    public long getDisputes(@RequestParam String buyerEmail) {
        return buyerDashboardService.getDisputes(buyerEmail);
    }
}