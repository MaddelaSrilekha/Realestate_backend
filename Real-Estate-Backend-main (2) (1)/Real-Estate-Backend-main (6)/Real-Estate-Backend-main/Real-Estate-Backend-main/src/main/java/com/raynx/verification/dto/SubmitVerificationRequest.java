package com.raynx.verification.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class SubmitVerificationRequest {

    @NotBlank(message = "Submitted by is required")
    private String submittedBy;
}