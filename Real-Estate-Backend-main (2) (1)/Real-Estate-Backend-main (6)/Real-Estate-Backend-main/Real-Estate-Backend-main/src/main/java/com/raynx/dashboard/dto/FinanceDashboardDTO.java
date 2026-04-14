package com.raynx.dashboard.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class FinanceDashboardDTO {

    private double totalPayments;
    private double escrowBalance;
    private double commissionEarned;
    private long totalTransactions;

}