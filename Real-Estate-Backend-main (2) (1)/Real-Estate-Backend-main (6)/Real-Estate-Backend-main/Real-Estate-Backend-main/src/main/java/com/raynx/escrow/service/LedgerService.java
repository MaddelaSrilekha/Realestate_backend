package com.raynx.escrow.service;

import com.raynx.escrow.dto.LedgerResponse;

import java.util.List;

public interface LedgerService {

    List<LedgerResponse> getLedgerEntries(Long escrowId);
}