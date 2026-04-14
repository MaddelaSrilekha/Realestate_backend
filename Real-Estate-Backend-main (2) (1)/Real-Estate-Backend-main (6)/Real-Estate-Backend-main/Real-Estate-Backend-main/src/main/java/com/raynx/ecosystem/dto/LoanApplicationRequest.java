package com.raynx.ecosystem.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Data;

@Data
public class LoanApplicationRequest {

    @NotNull(message = "Property ID is required")
    private Long propertyId;

    @NotNull(message = "Loan amount is required")
    @Positive(message = "Loan amount must be greater than 0")
    private Double loanAmount;

    @NotNull(message = "Tenure is required")
    @Positive(message = "Tenure must be greater than 0")
    private Integer tenure;

    @NotNull(message = "Income is required")
    @Positive(message = "Income must be greater than 0")
    private Double income;

}