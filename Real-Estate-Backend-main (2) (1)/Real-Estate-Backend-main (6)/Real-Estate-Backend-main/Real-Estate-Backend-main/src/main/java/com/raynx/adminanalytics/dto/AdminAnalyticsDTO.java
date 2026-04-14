package com.raynx.adminanalytics.dto;

import lombok.Data;

@Data
public class AdminAnalyticsDTO {

    private long totalUsers;
    private long totalLeads;
    private double totalRevenue;
    private double escrowBalance;
    private String systemStatus;
}