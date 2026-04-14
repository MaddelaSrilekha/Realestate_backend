package com.raynx.transaction.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Data;


@Data
public class TransactionRequest {

    @NotNull(message = "Property ID is required")
    private Long propertyId;

    @NotNull(message = "Offer price is required")
    @Positive(message = "Offer price must be greater than 0")
    private Double offerPrice;
}