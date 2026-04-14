package com.raynx.property.dto;

import lombok.Data;

@Data
public class PropertySearchRequest {

    private String city;

    private String propertyType;

    private String listingType;

    private Integer bhk;

    private Double minPrice;

    private Double maxPrice;
}