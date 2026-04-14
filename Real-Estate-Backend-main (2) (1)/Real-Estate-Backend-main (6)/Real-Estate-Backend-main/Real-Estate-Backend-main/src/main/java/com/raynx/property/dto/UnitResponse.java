package com.raynx.property.dto;

import lombok.Data;

@Data
public class UnitResponse {

    private Long id;
    private String unitNumber;
    private Double price;
    private Double areaSqft;
}