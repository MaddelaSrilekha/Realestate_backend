

package com.raynx.subscription.controller;

import com.raynx.subscription.dto.CreateSubscriptionRequest;
import com.raynx.subscription.dto.SubscriptionResponse;
import com.raynx.subscription.service.SubscriptionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/subscriptions")
@RequiredArgsConstructor
public class SubscriptionController {

    private final SubscriptionService subscriptionService;

    @PostMapping
    public SubscriptionResponse createSubscription(
            @Valid @RequestBody CreateSubscriptionRequest request) {

        return subscriptionService.createSubscription(request);
    }

    @GetMapping("/{builderId}")
    public List<SubscriptionResponse> getSubscriptions(
            @PathVariable Long builderId) {

        return subscriptionService.getSubscriptions(builderId);
    }

    @PutMapping("/{id}/cancel")
    public SubscriptionResponse cancelSubscription(
            @PathVariable Long id) {

        return subscriptionService.cancelSubscription(id);
    }

    @PutMapping("/{id}/upgrade")
    public SubscriptionResponse upgradeSubscription(
            @PathVariable Long id,
            @RequestParam String plan) {

        return subscriptionService.upgradeSubscription(id, plan);
    }

    @GetMapping("/plans")
    public List<String> getPlans() {

        return subscriptionService.getPlans();
    }
}