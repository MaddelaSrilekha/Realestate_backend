package com.raynx.escrow.dto;

import com.raynx.common.enums.LedgerType;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
public class LedgerResponse {

    private Long id;
    private Long escrowId;
    private Double amount;
    private LedgerType type;
    private String description;
    private LocalDateTime createdAt;
}