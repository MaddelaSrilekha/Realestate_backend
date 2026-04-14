package com.raynx.finance.controller;

import com.raynx.finance.dto.FinanceEscrowResponse;
import com.raynx.finance.service.FinanceService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/finance")
@RequiredArgsConstructor
public class FinanceController {

    private final FinanceService financeService;

    @GetMapping("/escrow")
    public List<FinanceEscrowResponse> getAllEscrow() {
        return financeService.getAllEscrow();
    }

    @GetMapping("/escrow/{transactionId}")
    public FinanceEscrowResponse getEscrow(@PathVariable Long transactionId) {
        return financeService.getEscrow(transactionId);
    }

    @GetMapping("/revenue")
    public Double getRevenue() {
        return financeService.getPlatformRevenue();
    }

    @GetMapping("/transactions")
    public Long getTransactionCount() {
        return financeService.getTransactionCount();
    }
}