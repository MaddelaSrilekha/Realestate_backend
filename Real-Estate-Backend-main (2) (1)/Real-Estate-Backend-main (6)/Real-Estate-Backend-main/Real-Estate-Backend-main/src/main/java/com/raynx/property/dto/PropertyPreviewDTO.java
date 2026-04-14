package com.raynx.property.dto;

import lombok.Data;

@Data
public class PropertyPreviewDTO {

    private Long id;
    private String title;
    private String city;
    private String locality;
    private Double price;
    private Double latitude;
    private Double longitude;
}