package com.raynx.dispute.service;

import com.raynx.dispute.dto.CreateDisputeRequest;
import com.raynx.dispute.dto.ResolveDisputeRequest;
import com.raynx.dispute.entity.Dispute;

import java.util.List;

public interface DisputeService {

    Dispute createDispute(CreateDisputeRequest request, String userEmail);

    Dispute getDispute(Long id);

    void uploadEvidence(Long disputeId, String fileUrl, String userEmail);

    Dispute resolveDispute(Long id, ResolveDisputeRequest request);

    List<Dispute> getAllDisputesForAdmin();

    List<String> getEvidenceUrls(Long disputeId);
}