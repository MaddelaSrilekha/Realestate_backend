package com.raynx.adminconfig.dto;


import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class FeatureFlagDTO {

    private String flag;
    private boolean enabled;

}