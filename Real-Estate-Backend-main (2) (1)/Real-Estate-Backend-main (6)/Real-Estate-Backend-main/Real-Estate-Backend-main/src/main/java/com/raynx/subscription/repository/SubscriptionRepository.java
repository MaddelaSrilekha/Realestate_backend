package com.raynx.subscription.repository;

import com.raynx.subscription.entity.Subscription;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface SubscriptionRepository extends JpaRepository<Subscription, Long> {

    List<Subscription> findByBuilder_Id(Long builderId);

}