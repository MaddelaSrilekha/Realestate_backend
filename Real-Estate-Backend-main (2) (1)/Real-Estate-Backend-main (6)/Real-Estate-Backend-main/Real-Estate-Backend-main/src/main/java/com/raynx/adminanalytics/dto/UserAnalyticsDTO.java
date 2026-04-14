package com.raynx.adminanalytics.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class UserAnalyticsDTO {

    private long totalUsers;
    private long activeUsers;
    private long newUsers;

}