package com.raynx.property.dto;

import com.raynx.common.enums.PropertyStatus;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
public class PropertyResponse {

    private Long id;
    private String title;
    private String description;
    private String propertyType;
    private String listingType;
    private Integer bhk;
    private Double areaSqft;
    private Double price;
    private String city;
    private String locality;
    private Double latitude;
    private Double longitude;
    private String furnishing;
    private String possessionStatus;
    private PropertyStatus status;

    private List<String> imageUrls;

    private Long sellerId;
    private String sellerEmail;

    private Long assignedAgentId;
    private String assignedAgentEmail;

    private String agentRejectionReason;

    private LocalDateTime createdAt;
    private LocalDateTime assignedAt;
    private LocalDateTime agentActionAt;
    private LocalDateTime adminActionAt;
}
