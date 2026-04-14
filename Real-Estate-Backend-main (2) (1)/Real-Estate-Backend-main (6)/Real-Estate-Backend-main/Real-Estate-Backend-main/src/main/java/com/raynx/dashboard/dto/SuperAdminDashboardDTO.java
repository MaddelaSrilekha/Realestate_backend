package com.raynx.dashboard.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class SuperAdminDashboardDTO {

    private long totalUsers;
    private long totalAdmins;
    private long totalTransactions;
    private double platformRevenue;
    private long activeProperties;

}