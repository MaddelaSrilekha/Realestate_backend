package com.raynx.adminanalytics.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.math.BigDecimal;

@Data
@AllArgsConstructor
public class RevenueAnalyticsDTO {

    private BigDecimal totalRevenue;
    private BigDecimal monthlyRevenue;
}