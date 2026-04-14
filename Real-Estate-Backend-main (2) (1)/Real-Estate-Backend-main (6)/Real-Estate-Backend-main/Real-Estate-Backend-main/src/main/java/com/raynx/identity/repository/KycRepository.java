package com.raynx.identity.repository;

import com.raynx.identity.entity.KycRecord;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface KycRepository extends JpaRepository<KycRecord, Long> {

    Optional<KycRecord> findTopByUser_EmailOrderBySubmittedAtDesc(String email);

    List<KycRecord> findByStatus(String status);

    List<KycRecord> findByUser_Email(String email);

    long countByUser_Email(String email);
}