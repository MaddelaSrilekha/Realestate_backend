package com.raynx.dispute.repository;

import com.raynx.dispute.entity.DisputeEvidence;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface DisputeEvidenceRepository
        extends JpaRepository<DisputeEvidence, Long> {

    List<DisputeEvidence> findByDisputeId(Long disputeId);
}