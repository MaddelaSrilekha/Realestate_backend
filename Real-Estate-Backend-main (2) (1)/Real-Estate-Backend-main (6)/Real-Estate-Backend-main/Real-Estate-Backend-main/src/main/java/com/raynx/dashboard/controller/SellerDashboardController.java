package com.raynx.dashboard.controller;

import com.raynx.property.dto.PropertyResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.core.Authentication;
import com.raynx.dashboard.dto.SellerDashboardDTO;
import com.raynx.dashboard.service.SellerDashboardService;

import java.util.List;

@RestController
@RequestMapping("/api/seller")
@RequiredArgsConstructor
public class SellerDashboardController {

    private final SellerDashboardService sellerDashboardService;

    @GetMapping("/dashboard")
    public SellerDashboardDTO dashboard(@RequestParam String sellerEmail) {
        return sellerDashboardService.getDashboard(sellerEmail);
    }

    @GetMapping("/earnings")
    public double getEarnings(@RequestParam String sellerEmail) {
        return sellerDashboardService.getSellerEarnings(sellerEmail);
    }

    @GetMapping("/my-properties")
    public List<PropertyResponse> getMyProperties(Authentication auth) {
        String email = auth.getName();
        return sellerDashboardService.getSellerProperties(email);
    }


    @GetMapping("/transactions")
    public long getTransactions(@RequestParam String sellerEmail) {
        return sellerDashboardService.getTransactions(sellerEmail);
    }

}