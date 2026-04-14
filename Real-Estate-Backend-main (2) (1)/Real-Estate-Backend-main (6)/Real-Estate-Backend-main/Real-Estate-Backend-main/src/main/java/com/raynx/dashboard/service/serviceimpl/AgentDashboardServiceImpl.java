package com.raynx.dashboard.service.serviceimpl;

import com.raynx.common.enums.LeadStatus;
import com.raynx.common.enums.PropertyStatus;
import com.raynx.crm.repository.LeadRepository;
import com.raynx.dashboard.dto.AgentDashboardDTO;
import com.raynx.dashboard.service.AgentDashboardService;
import com.raynx.property.dto.PropertyResponse;
import com.raynx.property.entity.Property;
import com.raynx.property.repository.PropertyRepository;
import com.raynx.transaction.repository.TransactionRepository;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class AgentDashboardServiceImpl implements AgentDashboardService {

    private final LeadRepository leadRepository;
    private final TransactionRepository transactionRepository;
    private final PropertyRepository propertyRepository;

    @Override
    public AgentDashboardDTO getDashboard(Long agentId) {

        return AgentDashboardDTO.builder()
                .totalLeads(leadRepository.countByAssignedAgent_Id(agentId))
                .scheduledVisits(
                        leadRepository.countByAssignedAgent_IdAndStatus(
                                agentId,
                                LeadStatus.SITE_VISIT_SCHEDULED
                        )
                )
                .dealsClosed(
                        leadRepository.countByAssignedAgent_IdAndStatus(
                                agentId,
                                LeadStatus.BOOKED
                        )
                )
                .commissionEarned(
                        transactionRepository.getSellerRevenue(String.valueOf(agentId)) * 0.02
                )
                .build();
    }

    @Override
    public long getAgentLeads(String agentId) {
        return leadRepository.countByAssignedAgent_Id(Long.parseLong(agentId));
    }

    @Override
    public long getAgentVisits(String agentId) {
        return leadRepository.countByAssignedAgent_IdAndStatus(
                Long.parseLong(agentId),
                LeadStatus.SITE_VISIT_SCHEDULED
        );
    }

    @Override
    public long getAgentPerformance(String agentId) {
        return leadRepository.countByAssignedAgent_IdAndStatus(
                Long.parseLong(agentId),
                LeadStatus.BOOKED
        );
    }

    @Override
    public double getAgentCommission(String agentEmail) {
        return transactionRepository.getSellerRevenue(agentEmail) * 0.02;
    }

    // ================= PROPERTY APPROVAL =================


    @Override
    public void approveProperty(Long propertyId, Long agentId) {

        Property property = propertyRepository.findById(propertyId)
                .orElseThrow(() -> new RuntimeException("Property not found"));

        // SECURITY CHECK
        if (property.getAssignedAgent() == null ||
                !property.getAssignedAgent().getId().equals(agentId)) {
            throw new RuntimeException("Unauthorized");
        }

        if (property.getStatus() != PropertyStatus.ASSIGNED_TO_AGENT) {
            throw new RuntimeException("Invalid state");
        }

        property.setStatus(PropertyStatus.AGENT_APPROVED);
        property.setAgentActionAt(LocalDateTime.now());

        propertyRepository.save(property);
    }

    // ================= REJECT =================

    @Override
    public void rejectProperty(Long propertyId, Long agentId, String reason) {

        Property property = propertyRepository.findById(propertyId)
                .orElseThrow(() -> new RuntimeException("Property not found"));

        if (property.getAssignedAgent() == null ||
                !property.getAssignedAgent().getId().equals(agentId)) {
            throw new RuntimeException("Unauthorized");
        }

        if (property.getStatus() != PropertyStatus.ASSIGNED_TO_AGENT) {
            throw new RuntimeException("Invalid state");
        }

        property.setStatus(PropertyStatus.AGENT_REJECTED);
        property.setAgentRejectionReason(reason);
        property.setAgentActionAt(LocalDateTime.now());

        propertyRepository.save(property);
    }

    // ================= ACTIVE QUEUE ONLY =================

    @Override
    public List<PropertyResponse> getMyAssignedProperties(Long agentId) {

        return propertyRepository
                .findByAssignedAgentIdAndStatus(
                        agentId,
                        PropertyStatus.ASSIGNED_TO_AGENT
                )
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    // ================= DTO MAPPER =================

    private PropertyResponse mapToResponse(Property p) {
        return PropertyResponse.builder()
                .id(p.getId())
                .title(p.getTitle())
                .description(p.getDescription())
                .city(p.getCity())
                .price(p.getPrice())
                .imageUrls(p.getImageUrls())

                .status(p.getStatus())

                .sellerId(p.getOwner().getId())
                .sellerEmail(p.getOwner().getEmail())

                .assignedAgentId(
                        p.getAssignedAgent() != null ? p.getAssignedAgent().getId() : null
                )
                .assignedAgentEmail(
                        p.getAssignedAgent() != null ? p.getAssignedAgent().getEmail() : null
                )

                .agentRejectionReason(p.getAgentRejectionReason())

                .createdAt(p.getCreatedAt())
                .assignedAt(p.getAssignedAt())
                .agentActionAt(p.getAgentActionAt())

                .build();
    }
}