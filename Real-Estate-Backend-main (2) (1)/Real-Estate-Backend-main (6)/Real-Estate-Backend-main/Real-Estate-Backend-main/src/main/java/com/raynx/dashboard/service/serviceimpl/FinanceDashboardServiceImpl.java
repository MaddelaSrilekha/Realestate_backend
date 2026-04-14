package com.raynx.dashboard.service.serviceimpl;

import com.raynx.dashboard.dto.FinanceDashboardDTO;
import com.raynx.dashboard.service.FinanceDashboardService;
import com.raynx.escrow.repository.EscrowRepository;
import com.raynx.escrow.entity.EscrowAccount;

import com.raynx.transaction.repository.TransactionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class FinanceDashboardServiceImpl implements FinanceDashboardService {

    private final TransactionRepository transactionRepository;
    private final EscrowRepository escrowRepository;

    @Override
    public FinanceDashboardDTO getDashboard() {

        // Total payments from all transactions
        double totalPayments = transactionRepository.findAll()
                .stream()
                .mapToDouble(t -> t.getTotalAmount())
                .sum();

        // Total transactions
        long totalTransactions = transactionRepository.count();

        // Escrow balance
        List<EscrowAccount> escrows = escrowRepository.findAll();

        double escrowBalance = escrows.stream()
                .mapToDouble(EscrowAccount::getAmount)
                .sum();

        // Platform commission (2%)
        double commissionEarned = totalPayments * 0.02;

        return FinanceDashboardDTO.builder()
                .totalPayments(totalPayments)
                .escrowBalance(escrowBalance)
                .commissionEarned(commissionEarned)
                .totalTransactions(totalTransactions)
                .build();
    }
}