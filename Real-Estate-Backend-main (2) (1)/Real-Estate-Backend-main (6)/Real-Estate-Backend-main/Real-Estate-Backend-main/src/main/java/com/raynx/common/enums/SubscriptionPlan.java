package com.raynx.common.enums;


public enum SubscriptionPlan {

    BASIC(99.0),
    PRO(199.0),
    ENTERPRISE(399.0);

    private final Double price;

    SubscriptionPlan(Double price) {
        this.price = price;
    }

    public Double getPrice() {
        return price;
    }
}