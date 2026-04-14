package com.raynx.crm.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class LeadRequest {
    @NotNull(message = "Property ID is required")
    private Long propertyId;
    private String notes;
}