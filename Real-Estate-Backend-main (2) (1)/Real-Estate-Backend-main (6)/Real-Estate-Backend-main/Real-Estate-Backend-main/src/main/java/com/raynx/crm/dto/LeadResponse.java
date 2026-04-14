package com.raynx.crm.dto;

import com.raynx.common.enums.LeadStatus;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class LeadResponse {

    private Long id;
    private String buyerEmail;
    private String agentEmail;
    private String propertyTitle;
    private LeadStatus status;
    private String notes;
}