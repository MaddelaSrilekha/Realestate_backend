package com.raynx.adminanalytics.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class LeadsAnalyticsDTO {

    private long totalLeads;
    private long activeLeads;
    private long closedLeads;

}