package com.raynx.dashboard.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class AgentDashboardDTO {

    private long totalLeads;
    private long scheduledVisits;
    private long dealsClosed;
    private double commissionEarned;

}