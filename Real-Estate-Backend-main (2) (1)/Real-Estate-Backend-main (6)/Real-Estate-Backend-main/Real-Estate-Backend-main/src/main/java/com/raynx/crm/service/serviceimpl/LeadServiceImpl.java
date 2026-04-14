package com.raynx.crm.service.serviceimpl;

import com.raynx.audit.aop.AuditLoggable;
import com.raynx.common.enums.LeadStatus;
import com.raynx.common.exception.ResourceNotFoundException;
import com.raynx.crm.dto.LeadRequest;
import com.raynx.crm.dto.LeadResponse;
import com.raynx.crm.entity.Lead;
import com.raynx.crm.repository.LeadRepository;
import com.raynx.crm.service.LeadService;
import com.raynx.notification.event.NotificationEvent;
import com.raynx.property.entity.Property;
import com.raynx.property.repository.PropertyRepository;
import com.raynx.user.entity.User;
import com.raynx.user.repository.UserRepository;

import lombok.RequiredArgsConstructor;

import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class LeadServiceImpl implements LeadService {

    private final LeadRepository leadRepository;
    private final PropertyRepository propertyRepository;
    private final UserRepository userRepository;
    private final ApplicationEventPublisher eventPublisher;

    @Override
    @AuditLoggable(action = "CREATE", module = "CRM")
    public LeadResponse createLead(LeadRequest request, String buyerEmail) {

        User buyer = userRepository.findByEmail(buyerEmail)
                .orElseThrow(() -> new ResourceNotFoundException("Buyer not found"));

        Property property = propertyRepository.findById(request.getPropertyId())
                .orElseThrow(() -> new ResourceNotFoundException("Property not found"));

        Lead lead = Lead.builder()
                .buyer(buyer)
                .property(property)
                .notes(request.getNotes())
                .status(LeadStatus.NEW)
                .build();

        leadRepository.save(lead);

        //  Notify agent if assigned
        if (lead.getAssignedAgent() != null) {
            eventPublisher.publishEvent(
                    new NotificationEvent(
                            lead.getAssignedAgent().getId(),
                            "New Lead Assigned",
                            "A new property lead has been assigned to you"
                    )
            );
        }

        return mapToResponse(lead);
    }

    @Override
    public LeadResponse getLead(Long id) {

        Lead lead = leadRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Lead not found"));

        return mapToResponse(lead);
    }

    @Override
    @AuditLoggable(action = "UPDATE", module = "CRM")
    public LeadResponse updateStatus(Long leadId, LeadStatus status) {

        Lead lead = leadRepository.findById(leadId)
                .orElseThrow(() -> new ResourceNotFoundException("Lead not found"));

        lead.setStatus(status);
        leadRepository.save(lead);

        //  Notify buyer
        eventPublisher.publishEvent(
                new NotificationEvent(
                        lead.getBuyer().getId(),
                        "Lead Status Updated",
                        "Your property inquiry status has been updated to " + status
                )
        );

        return mapToResponse(lead);
    }

    @Override
    public LeadResponse addNotes(Long leadId, String notes) {

        Lead lead = leadRepository.findById(leadId)
                .orElseThrow(() -> new ResourceNotFoundException("Lead not found"));

        lead.setNotes(notes);
        leadRepository.save(lead);

        //  Notify agent
        if (lead.getAssignedAgent() != null) {
            eventPublisher.publishEvent(
                    new NotificationEvent(
                            lead.getAssignedAgent().getId(),
                            "Lead Updated",
                            "New notes were added to a lead you are handling"
                    )
            );
        }

        return mapToResponse(lead);
    }

    @Override
    public LeadResponse assignAgent(Long leadId, Long agentId) {

        Lead lead = leadRepository.findById(leadId)
                .orElseThrow(() -> new ResourceNotFoundException("Lead not found"));

        User agent = userRepository.findById(agentId)
                .orElseThrow(() -> new ResourceNotFoundException("Agent not found"));

        //  Ensure user is actually AGENT
        if (!"AGENT".equalsIgnoreCase(agent.getRole().name())) {
            throw new RuntimeException("User is not an agent");
        }

        lead.setAssignedAgent(agent);
        leadRepository.save(lead);

        return mapToResponse(lead);
    }

    @Override
    public List<LeadResponse> getAgentLeads(Long agentId) {

        return leadRepository.findByAssignedAgent_Id(agentId)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    private LeadResponse mapToResponse(Lead lead) {

        return LeadResponse.builder()
                .id(lead.getId())
                .buyerEmail(lead.getBuyer().getEmail())
                .agentEmail(
                        lead.getAssignedAgent() != null ?
                                lead.getAssignedAgent().getEmail() : null
                )
                .propertyTitle(lead.getProperty().getTitle())
                .status(lead.getStatus())
                .notes(lead.getNotes())
                .build();
    }
}