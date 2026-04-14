package com.raynx.identity.dto;

import lombok.Data;

@Data
public class KycRequestDto {

    private String aadhaarNumber;
    private String panNumber;
}