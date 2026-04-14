package com.raynx.dashboard.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class SellerDashboardDTO {

    private long propertiesListed;
    private long propertiesSold;
    private double earnings;
    private long totalViews;

}