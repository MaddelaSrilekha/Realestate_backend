package com.raynx.property.repository;

import com.raynx.property.entity.PricingHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface PricingHistoryRepository extends JpaRepository<PricingHistory, Long> {
}