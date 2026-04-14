package com.raynx.adminanalytics.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class EscrowSummaryDTO {

    private BigDecimal totalEscrowAmount;
    private BigDecimal releasedAmount;
    private BigDecimal pendingAmount;

}

