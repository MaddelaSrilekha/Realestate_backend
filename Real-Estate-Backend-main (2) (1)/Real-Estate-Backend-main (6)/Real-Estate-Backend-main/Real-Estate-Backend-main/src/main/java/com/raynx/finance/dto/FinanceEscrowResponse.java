package com.raynx.finance.dto;

import com.raynx.common.enums.EscrowStatus;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class FinanceEscrowResponse {

    private Long escrowId;
    private Long transactionId;
    private Double amount;
    private EscrowStatus status;

}