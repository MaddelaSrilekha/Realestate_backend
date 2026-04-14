package com.raynx.visit.repository;

import com.raynx.visit.entity.Visit;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface VisitRepository extends JpaRepository<Visit, Long> {

    List<Visit> findByBuyerId(Long buyerId);

    List<Visit> findByAgentId(Long agentId);
}