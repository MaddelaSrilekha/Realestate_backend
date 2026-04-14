package com.raynx.dashboard.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class BuilderDashboardDTO {

    private long totalProjects;
    private long totalUnits;
    private long unitsSold;
    private double revenue;

}