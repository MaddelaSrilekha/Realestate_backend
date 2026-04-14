package com.raynx.subscription.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class SubscriptionResponse {

    private Long id;
    private Long builderId;
    private String planName;
    private Double price;
    private String status;

}