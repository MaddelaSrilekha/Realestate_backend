package com.raynx.visit.dto;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class CreateVisitRequest {

    @NotNull(message = "Property ID is required")
    private Long propertyId;

    @NotNull(message = "Agent ID is required")
    private Long agentId;

    @NotNull(message = "Visit time is required")
    @Future(message = "Visit time must be in the future")
    private LocalDateTime visitTime;
}