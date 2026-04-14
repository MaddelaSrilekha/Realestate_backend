package com.raynx.contract.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class ContractResponseDto {

    private Long contractId;
    private Long transactionId;

    private String buyerEmail;
    private String sellerEmail;

    private Boolean buyerSigned;
    private Boolean sellerSigned;

    private String status;
}