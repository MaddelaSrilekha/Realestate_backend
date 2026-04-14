package com.raynx.dashboard.service.serviceimpl;

import com.raynx.dashboard.dto.BuyerDashboardDTO;
import com.raynx.dashboard.service.BuyerDashboardService;
import com.raynx.dispute.repository.DisputeRepository;

import com.raynx.transaction.repository.TransactionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class BuyerDashboardServiceImpl implements BuyerDashboardService {

    private final TransactionRepository transactionRepository;
    private final DisputeRepository disputeRepository;

    @Override
    public BuyerDashboardDTO getDashboard(String buyerEmail) {

        long activeTransactions =
                transactionRepository.countByBuyer_Email(buyerEmail);

        double totalPayments =
                transactionRepository.getBuyerPayments(buyerEmail);


        long disputes =
                disputeRepository.countByRaisedByEmail(buyerEmail);

        long savedProperties = 0;   // until wishlist module added
        long visitsScheduled = 0;   // until visit tracking added

        return BuyerDashboardDTO.builder()
                .savedProperties(savedProperties)
                .visitsScheduled(visitsScheduled)
                .activeTransactions(activeTransactions)
                .totalPayments(totalPayments)
                .build();
    }

    @Override
    public double getTotalPayments(String buyerEmail) {
        return transactionRepository.getBuyerPayments(buyerEmail);
    }

    @Override
    public long getTransactions(String buyerEmail) {
        return transactionRepository.countByBuyer_Email(buyerEmail);
    }

    @Override
    public long getDisputes(String buyerEmail) {
        return disputeRepository.countByRaisedByEmail(buyerEmail);
    }
}

