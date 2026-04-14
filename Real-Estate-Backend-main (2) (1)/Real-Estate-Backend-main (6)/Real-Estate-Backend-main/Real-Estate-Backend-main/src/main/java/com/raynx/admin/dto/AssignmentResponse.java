package com.raynx.admin.dto;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
public class AssignmentResponse {
    private Long propertyId;
    private String status;

    private Long assignedAgentId;
    private String assignedAgentName;
    private String assignedAgentEmail;

    private LocalDateTime assignedAt;
}