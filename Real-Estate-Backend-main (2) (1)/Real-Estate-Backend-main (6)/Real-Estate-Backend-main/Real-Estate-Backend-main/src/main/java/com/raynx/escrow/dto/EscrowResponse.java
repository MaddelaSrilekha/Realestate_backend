package com.raynx.escrow.dto;

import com.raynx.common.enums.EscrowStatus;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
public class EscrowResponse {

    private Long id;
    private Long transactionId;
    private Double amount;
    private EscrowStatus status;
    private LocalDateTime createdAt;
}