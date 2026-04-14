package com.raynx.adminanalytics.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class SystemHealthDTO {

    private String status;
    private String databaseStatus;
    private String uptime;

}