package com.raynx.crm.service;

import com.raynx.common.enums.LeadStatus;
import com.raynx.crm.dto.LeadRequest;
import com.raynx.crm.dto.LeadResponse;

import java.util.List;

public interface LeadService {

    LeadResponse createLead(LeadRequest request, String buyerEmail);

    LeadResponse getLead(Long id);

    LeadResponse updateStatus(Long leadId, LeadStatus status);

    LeadResponse addNotes(Long leadId, String notes);

    List<LeadResponse> getAgentLeads(Long agentId);

    LeadResponse assignAgent(Long leadId, Long agentId);
}