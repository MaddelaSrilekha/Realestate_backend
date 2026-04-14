package com.raynx.dashboard.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class BuyerDashboardDTO {

    private long savedProperties;
    private long visitsScheduled;
    private long activeTransactions;
    private double totalPayments;

}