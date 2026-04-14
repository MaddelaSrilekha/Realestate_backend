package com.raynx.trust.dto;

import lombok.Builder;
import lombok.Data;

import java.util.List;

@Data
@Builder
public class ProfileResponse {

    private Long userId;
    private String email;
    private String bio;
    private String companyName;

    private Double averageRating;
    private Double trustScore;
    private Integer totalRatings;

    private List<String> badges;
}