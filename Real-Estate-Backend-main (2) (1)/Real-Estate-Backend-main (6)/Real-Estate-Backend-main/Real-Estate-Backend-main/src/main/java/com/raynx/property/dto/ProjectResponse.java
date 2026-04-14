package com.raynx.property.dto;

import lombok.Data;
import java.util.List;

@Data
public class ProjectResponse {

    private Long id;
    private String name;
    private String description;
    private String city;

    private List<String> imageUrls;

    private List<UnitResponse> units;
}