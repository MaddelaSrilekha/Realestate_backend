package com.raynx.subscription.service.serviceimpl;

import com.raynx.audit.aop.AuditLoggable;
import com.raynx.common.enums.SubscriptionPlan;
import com.raynx.notification.service.NotificationService;
import com.raynx.subscription.dto.CreateSubscriptionRequest;
import com.raynx.subscription.dto.SubscriptionResponse;
import com.raynx.subscription.entity.Subscription;
import com.raynx.subscription.repository.SubscriptionRepository;
import com.raynx.subscription.service.SubscriptionService;
import com.raynx.user.entity.User;
import com.raynx.user.repository.UserRepository;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class SubscriptionServiceImpl implements SubscriptionService {

    private final SubscriptionRepository subscriptionRepository;
    private final UserRepository userRepository;
    private final NotificationService notificationService;

    @Override
    @AuditLoggable(action = "SUBSCRIPTION CREATED", module = "SUBSCRIPTION")

    public SubscriptionResponse createSubscription(CreateSubscriptionRequest request) {

        User builder = userRepository.findById(request.getBuilderId())
                .orElseThrow(() -> new RuntimeException("Builder not found"));

        // Convert string → Enum
        SubscriptionPlan plan = SubscriptionPlan.valueOf(request.getPlanName().toUpperCase());

        Subscription subscription = Subscription.builder()
                .builder(builder)
                .planName(plan.name())
                .price(plan.getPrice())
                .status("ACTIVE")
                .build();

        subscriptionRepository.save(subscription);


        // Notify Builder
        notificationService.sendNotification(
                builder.getId(),
                "SUBSCRIPTION_CREATED",
                "Your subscription plan " + request.getPlanName() + " has been activated."
        );

        return map(subscription);
    }

    @Override
    public List<SubscriptionResponse> getSubscriptions(Long builderId) {

        return subscriptionRepository
                .findByBuilder_Id(builderId)
                .stream()
                .map(this::map)
                .collect(Collectors.toList());
    }

    @Override
    @AuditLoggable(action = "SUBSCRIPTION CANCELLED", module = "SUBSCRIPTION")

    public SubscriptionResponse cancelSubscription(Long id) {

        Subscription sub = subscriptionRepository
                .findById(id)
                .orElseThrow(() -> new RuntimeException("Subscription not found"));

        sub.setStatus("CANCELLED");

        Subscription saved = subscriptionRepository.save(sub);

        //  Notify Builder
        notificationService.sendNotification(
                sub.getBuilder().getId(),
                "SUBSCRIPTION_CANCELLED",
                "Your subscription plan " + sub.getPlanName() + " has been cancelled."
        );

        return map(saved);
    }

    @Override
    @AuditLoggable(action = "SUBSCRIPTION UPGRADED", module = "SUBSCRIPTION")

    public SubscriptionResponse upgradeSubscription(Long id, String newPlan) {

        Subscription subscription = subscriptionRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Subscription not found"));

        SubscriptionPlan plan = SubscriptionPlan.valueOf(newPlan.toUpperCase());
        String oldplan = subscription.getPlanName();

        subscription.setPlanName(plan.name());
        subscription.setPrice(plan.getPrice());

        subscriptionRepository.save(subscription);

        //  Notify Builder
        notificationService.sendNotification(
                subscription.getBuilder().getId(),
                "SUBSCRIPTION_UPGRADED",
                "Your subscription has been upgraded from "
                        + oldplan + " to " + newPlan + "."
        );

        return map(subscription);
    }

    @Override
    public List<String> getPlans() {

        return Arrays.stream(SubscriptionPlan.values())
                .map(Enum::name)
                .toList();
    }


    private SubscriptionResponse map(Subscription sub) {

        return SubscriptionResponse.builder()
                .id(sub.getId())
                .builderId(sub.getBuilder().getId())
                .planName(sub.getPlanName())
                .price(sub.getPrice())
                .status(sub.getStatus())
                .build();
    }
}