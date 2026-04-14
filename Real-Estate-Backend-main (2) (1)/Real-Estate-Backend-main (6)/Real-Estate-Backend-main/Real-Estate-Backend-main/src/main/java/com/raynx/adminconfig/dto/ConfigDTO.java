package com.raynx.adminconfig.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class ConfigDTO {

    private String key;
    private String value;

}