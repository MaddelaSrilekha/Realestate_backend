package com.raynx.escrow.service.serviceimpl;

import com.raynx.escrow.dto.LedgerResponse;
import com.raynx.escrow.repository.LedgerRepository;
import com.raynx.escrow.service.LedgerService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class LedgerServiceImpl implements LedgerService {

    private final LedgerRepository ledgerRepository;

    @Override
    public List<LedgerResponse> getLedgerEntries(Long escrowId) {

        return ledgerRepository
                .findByEscrowIdOrderByCreatedAtDesc(escrowId)
                .stream()
                .map(entry -> LedgerResponse.builder()
                        .id(entry.getId())
                        .escrowId(entry.getEscrowId())
                        .amount(entry.getAmount())
                        .type(entry.getType())
                        .description(entry.getDescription())
                        .createdAt(entry.getCreatedAt())
                        .build())
                .toList();
    }
}