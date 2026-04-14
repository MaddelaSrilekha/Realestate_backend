package com.raynx.dispute.repository;

import com.raynx.dispute.entity.Dispute;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DisputeRepository extends JpaRepository<Dispute, Long> {

    long countByRaisedByEmail(String email);

}