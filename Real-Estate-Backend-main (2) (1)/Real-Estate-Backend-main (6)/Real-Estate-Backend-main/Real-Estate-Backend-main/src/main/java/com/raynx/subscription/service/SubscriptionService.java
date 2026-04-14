package com.raynx.subscription.service;

import com.raynx.subscription.dto.CreateSubscriptionRequest;
import com.raynx.subscription.dto.SubscriptionResponse;

import java.util.List;

public interface SubscriptionService {

    SubscriptionResponse createSubscription(CreateSubscriptionRequest request);

    List<SubscriptionResponse> getSubscriptions(Long builderId);

    SubscriptionResponse cancelSubscription(Long id);

    SubscriptionResponse upgradeSubscription(Long id, String newPlan);

    List<String> getPlans();

}