package com.raynx.transaction.controller;

import com.raynx.transaction.entity.Transaction;
import com.raynx.transaction.entity.TransactionMilestone;
import com.raynx.transaction.service.TransactionService;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/transactions")
public class TransactionController {

    private final TransactionService transactionService;

    // Initiate booking
    @PostMapping("/initiate")
    public Transaction initiate(@NotNull @RequestParam Long propertyId,
                                Authentication authentication) {

        return transactionService.initiateTransaction(
                propertyId,
                authentication.getName()
        );
    }

    //  Get transaction
    @GetMapping("/{id}")
    public Transaction get(@PathVariable Long id) {

        return transactionService.getTransaction(id);
    }

    // Add milestone
    @PostMapping("/{id}/milestone")
    public TransactionMilestone milestone(@PathVariable Long id,
                                          @RequestParam String name,
                                          @RequestParam Double amount) {

        return transactionService.addMilestone(id, name, amount);
    }

    // Cancel transaction
    @PutMapping("/{id}/cancel")
    public Transaction cancel(@PathVariable Long id) {

        return transactionService.cancelTransaction(id);
    }

    //  Get all milestones
    @GetMapping("/{id}/milestones")
    public List<TransactionMilestone> milestones(@PathVariable Long id) {

        return transactionService.getMilestones(id);
    }

    //  Update milestone
    @PutMapping("/{id}/milestone/{milestoneId}")
    public TransactionMilestone updateMilestone(@PathVariable Long id,
                                                @PathVariable Long milestoneId,
                                                @RequestParam String status) {

        return transactionService.updateMilestoneStatus(id, milestoneId, status);
    }

    // Transaction timeline
    @GetMapping("/{id}/timeline")
    public List<Map<String, Object>> timeline(@PathVariable Long id) {

        return transactionService.getTransactionTimeline(id);
    }

    //  Contract details
    @GetMapping("/{id}/contract")
    public Map<String, Object> contract(@PathVariable Long id) {

        return transactionService.getContractDetails(id);
    }
    @PostMapping("/{id}/milestone/{milestoneId}/pay")
    public String payMilestone(@PathVariable Long id,
                               @PathVariable Long milestoneId,
                               @RequestParam String status) {

        transactionService.handlePaymentWebhook(id, milestoneId, status);

        return "Payment processed";
    }
}