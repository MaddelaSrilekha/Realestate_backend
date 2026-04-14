package com.raynx.transaction.controller;

import com.raynx.transaction.entity.Transaction;
import com.raynx.transaction.service.TransactionService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin/transactions")
@RequiredArgsConstructor
@PreAuthorize("hasRole('SUPER_ADMIN')")
public class AdminTransactionController {

    private final TransactionService transactionService;

    // GET /api/admin/transactions
    @GetMapping
    public List<Transaction> getAllTransactions() {
        return transactionService.getAllTransactionsForAdmin();
    }
}