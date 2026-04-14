package com.raynx.dispute.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class CreateDisputeRequest {

    @NotNull(message = "Transaction ID is required")
    private Long transactionId;

    @NotBlank(message = "Reason is required")
    @Size(max = 200, message = "Reason cannot exceed 200 characters")
    private String reason;

    @Size(max = 1000, message = "Description cannot exceed 1000 characters")
    private String description;
}