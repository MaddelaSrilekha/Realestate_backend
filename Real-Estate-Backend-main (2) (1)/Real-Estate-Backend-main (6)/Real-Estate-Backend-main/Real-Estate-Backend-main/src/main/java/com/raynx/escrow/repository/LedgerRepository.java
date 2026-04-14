

package com.raynx.escrow.repository;

import com.raynx.escrow.entity.LedgerEntry;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface LedgerRepository extends JpaRepository<LedgerEntry, Long> {

    List<LedgerEntry> findByEscrowIdOrderByCreatedAtDesc(Long escrowId);
}