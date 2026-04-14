package com.raynx.search.dto;

import lombok.Data;

@Data
public class SearchResultDTO {

    private Long id;
    private String title;
    private String city;
    private String locality;
    private Double price;
    private String propertyType;

}