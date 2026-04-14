package com.raynx.crm.controller;

import com.raynx.common.enums.LeadStatus;
import com.raynx.crm.dto.LeadRequest;
import com.raynx.crm.dto.LeadResponse;
import com.raynx.crm.service.LeadService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
public class LeadController {

    private final LeadService leadService;

    //  Create Lead
    @PostMapping("/api/leads")
    public LeadResponse createLead(@Valid @RequestBody LeadRequest request,
                                   Authentication authentication) {

        return leadService.createLead(request, authentication.getName());
    }

    //  Get Lead by ID
    @GetMapping("/api/leads/{id}")
    public LeadResponse getLead(@PathVariable Long id) {

        return leadService.getLead(id);
    }

    // Update Lead Status
    @PutMapping("/api/leads/{id}/status")
    public LeadResponse updateStatus(@PathVariable Long id,
                                     @RequestParam LeadStatus status) {

        return leadService.updateStatus(id, status);
    }

    // Add Notes
    @PostMapping("/api/leads/{id}/notes")
    public LeadResponse addNotes(@PathVariable Long id,
                                 @RequestParam String notes) {

        return leadService.addNotes(id, notes);
    }
    @PutMapping("/api/leads/{id}/assign")
    public LeadResponse assignAgent(
            @PathVariable Long id,
            @RequestParam Long agentId) {

        return leadService.assignAgent(id, agentId);
    }
    // Agent Leads
    @GetMapping("/api/agent/{id}/leads")
    public List<LeadResponse> getAgentLeads(@PathVariable Long id) {

        return leadService.getAgentLeads(id);
    }
}