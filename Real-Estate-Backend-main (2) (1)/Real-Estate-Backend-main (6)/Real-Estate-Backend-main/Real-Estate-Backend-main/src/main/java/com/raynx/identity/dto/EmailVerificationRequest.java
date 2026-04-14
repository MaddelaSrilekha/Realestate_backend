package com.raynx.identity.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class EmailVerificationRequest {

    @NotBlank
    private String email;

    @NotBlank
    private String otp;
}