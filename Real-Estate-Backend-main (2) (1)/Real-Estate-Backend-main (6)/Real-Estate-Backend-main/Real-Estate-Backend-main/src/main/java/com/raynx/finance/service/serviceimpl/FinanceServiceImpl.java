package com.raynx.finance.service.serviceimpl;

import com.raynx.escrow.entity.EscrowAccount;
import com.raynx.escrow.repository.EscrowRepository;
import com.raynx.finance.dto.FinanceEscrowResponse;
import com.raynx.finance.service.FinanceService;

import com.raynx.transaction.repository.TransactionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class FinanceServiceImpl implements FinanceService {

    private final EscrowRepository escrowRepository;
    private final TransactionRepository transactionRepository;


    @Override
    public List<FinanceEscrowResponse> getAllEscrow() {

        List<EscrowAccount> escrows = escrowRepository.findAll();

        return escrows.stream()
                .map(e -> FinanceEscrowResponse.builder()
                        .escrowId(e.getId())
                        .transactionId(e.getTransaction().getId())
                        .amount(e.getAmount())
                        .status(e.getStatus())
                        .build())
                .collect(Collectors.toList());
    }

    @Override
    public FinanceEscrowResponse getEscrow(Long transactionId) {

        EscrowAccount escrow = escrowRepository
                .findByTransactionId(transactionId)
                .orElseThrow(() -> new RuntimeException("Escrow not found"));

        return FinanceEscrowResponse.builder()
                .escrowId(escrow.getId())
                .transactionId(transactionId)
                .amount(escrow.getAmount())
                .status(escrow.getStatus())
                .build();
    }

    @Override
    public Double getPlatformRevenue() {

        return escrowRepository.findAll()
                .stream()
                .mapToDouble(EscrowAccount::getAmount)
                .sum() * 0.02; // assume 2% platform fee
    }

    @Override
    public Long getTransactionCount() {

        return transactionRepository.count();
    }
}