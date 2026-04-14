package com.raynx.dashboard.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class AdminDashboardDTO {

    private long totalUsers;
    private long totalProperties;
    private long totalTransactions;
    private long totalLeads;
    private double totalRevenue;

}