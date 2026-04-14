package com.raynx.verification.dto;

import com.raynx.common.enums.VerificationStatus;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
@Builder
public class VerificationResponse {

    private String id;
    private Long propertyId;
    private String submittedBy;
    private Integer riskScore;
    private VerificationStatus status;
    private String rejectionReason;
    private LocalDateTime submittedAt;
    private LocalDateTime reviewedAt;
}