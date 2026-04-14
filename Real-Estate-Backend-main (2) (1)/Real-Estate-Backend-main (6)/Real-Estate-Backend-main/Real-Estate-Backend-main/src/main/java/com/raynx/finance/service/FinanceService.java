package com.raynx.finance.service;

import com.raynx.finance.dto.FinanceEscrowResponse;

import java.util.List;

public interface FinanceService {

    List<FinanceEscrowResponse> getAllEscrow();

    FinanceEscrowResponse getEscrow(Long transactionId);

    Double getPlatformRevenue();

    Long getTransactionCount();
}