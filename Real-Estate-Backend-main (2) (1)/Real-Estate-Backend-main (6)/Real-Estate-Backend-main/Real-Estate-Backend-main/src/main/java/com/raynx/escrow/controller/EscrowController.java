package com.raynx.escrow.controller;

import com.raynx.audit.aop.AuditLoggable;
import com.raynx.escrow.dto.EscrowResponse;
import com.raynx.escrow.service.EscrowService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/escrow")
@RequiredArgsConstructor
public class EscrowController {

    private final EscrowService escrowService;

    @GetMapping("/{transactionId}")
    public EscrowResponse getEscrow(@PathVariable Long transactionId) {
        return escrowService.getEscrow(transactionId);
    }
    @PostMapping("/{transactionId}/release")
    public EscrowResponse release(@PathVariable Long transactionId) {
        return escrowService.release(transactionId);
    }
    @AuditLoggable(action = "TRANSACTION RELEASE", module = "ESCROW")
    @PostMapping("/{transactionId}/refund")
    public EscrowResponse refund(@PathVariable Long transactionId) {
        return escrowService.refund(transactionId);
    }

    @PostMapping("/{transactionId}/freeze")
    public EscrowResponse freeze(@PathVariable Long transactionId) {
        return escrowService.freeze(transactionId);
    }
}