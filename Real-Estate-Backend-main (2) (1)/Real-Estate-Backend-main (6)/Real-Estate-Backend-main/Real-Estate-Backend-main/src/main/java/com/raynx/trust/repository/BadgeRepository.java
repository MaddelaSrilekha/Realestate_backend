package com.raynx.trust.repository;

import com.raynx.trust.entity.Badge;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface BadgeRepository
        extends JpaRepository<Badge, Long> {

    List<Badge> findByUserId(Long userId);
    boolean existsByUserIdAndBadgeName(Long userId, String badgeName);
}