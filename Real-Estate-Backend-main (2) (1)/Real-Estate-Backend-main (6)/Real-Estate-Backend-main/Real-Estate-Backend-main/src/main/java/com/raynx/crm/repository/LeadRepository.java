package com.raynx.crm.repository;

import com.raynx.crm.entity.Lead;
import com.raynx.common.enums.LeadStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface LeadRepository extends JpaRepository<Lead, Long> {

    List<Lead> findByAssignedAgent_Id(Long agentId);

    List<Lead> findByStatus(LeadStatus status);

    long countByStatus(LeadStatus status);
    long countByAssignedAgent_Id(Long agentId);

    long countByAssignedAgent_IdAndStatus(Long agentId, LeadStatus status);

}