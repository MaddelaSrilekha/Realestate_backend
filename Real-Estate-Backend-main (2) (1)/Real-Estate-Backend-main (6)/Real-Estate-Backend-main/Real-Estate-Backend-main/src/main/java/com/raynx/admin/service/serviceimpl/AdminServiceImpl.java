package com.raynx.admin.service.serviceimpl;

import com.raynx.admin.dto.AssignmentResponse;
import com.raynx.admin.service.AdminService;
import com.raynx.adminconfig.service.SystemConfigService;
import com.raynx.common.enums.PropertyStatus;
import com.raynx.common.enums.UserRole;
import com.raynx.dispute.repository.DisputeRepository;
import com.raynx.property.dto.PropertyResponse;
import com.raynx.property.entity.Property;
import com.raynx.property.repository.PropertyRepository;
import com.raynx.transaction.repository.TransactionRepository;
import com.raynx.user.entity.User;
import com.raynx.user.repository.UserRepository;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
@RequiredArgsConstructor
public class AdminServiceImpl implements AdminService {

    private final UserRepository userRepository;
    private final PropertyRepository propertyRepository;
    private final TransactionRepository transactionRepository;
    private final DisputeRepository disputeRepository;
    private final SystemConfigService systemConfigService;

    private final Map<String, Boolean> featureFlags = new ConcurrentHashMap<>();

    // ================= DASHBOARD =================

    @Override
    public Map<String, Object> getDashboardStats() {
        return Map.of(
                "totalUsers", userRepository.count(),
                "totalProperties", propertyRepository.count(),
                "totalTransactions", transactionRepository.count(),
                "totalDisputes", disputeRepository.count()
        );
    }

    @Override
    public List<String> getSystemLogs() {
        return List.of(
                "User logged in",
                "Property approved",
                "Transaction completed",
                "Dispute resolved"
        );
    }

    @Override
    public String updateFeatureFlag(String flag, boolean enabled) {
        featureFlags.put(flag, enabled);
        return "Feature '" + flag + "' set to " + enabled;
    }

    // =================  CORE FLOW =================

    //  ASSIGN PROPERTY
    @Override
    public AssignmentResponse assignPropertyToAgent(Long propertyId) {

        Property property = propertyRepository.findById(propertyId)
                .orElseThrow(() -> new RuntimeException("Property not found"));

        if (property.getStatus() != PropertyStatus.CREATED) {
            throw new RuntimeException("Property cannot be assigned in this state");
        }

        List<User> agents = userRepository.findByRole(UserRole.AGENT);
        if (agents.isEmpty()) {
            throw new RuntimeException("No agents available");
        }

        int lastIndex = systemConfigService.getLastAssignedAgentIndex();
        int nextIndex = (lastIndex + 1) % agents.size();

        User agent = agents.get(nextIndex);

        property.setAssignedAgent(agent);
        property.setAssignedAt(LocalDateTime.now());
        property.setStatus(PropertyStatus.ASSIGNED_TO_AGENT);
        property.setAgentRejectionReason(null);
        property.setReassignmentCount(property.getReassignmentCount() + 1);

        propertyRepository.save(property);
        systemConfigService.setLastAssignedAgentIndex(nextIndex);

        return AssignmentResponse.builder()
                .propertyId(property.getId())
                .status(property.getStatus().name())
                .assignedAgentId(agent.getId())
                .assignedAgentEmail(agent.getEmail())
                .assignedAt(property.getAssignedAt())
                .build();
    }
    //  FINAL APPROVE --- PUBLISH
    @Override
    public void finalApproveProperty(Long propertyId) {

        Property property = propertyRepository.findById(propertyId)
                .orElseThrow(() -> new RuntimeException("Property not found"));

        if (property.getStatus() != PropertyStatus.AGENT_APPROVED) {
            throw new RuntimeException("Agent must approve first");
        }

        property.setStatus(PropertyStatus.ADMIN_APPROVED);
        property.setAdminActionAt(LocalDateTime.now());

        //  AUTO PUBLISH
        property.setStatus(PropertyStatus.PUBLISHED);

        propertyRepository.save(property);
    }

    //  ADMIN REJECT
    @Override
    public void rejectProperty(Long propertyId) {

        Property property = propertyRepository.findById(propertyId)
                .orElseThrow(() -> new RuntimeException("Property not found"));

        property.setStatus(PropertyStatus.ADMIN_REJECTED);
        property.setAdminActionAt(LocalDateTime.now());

        propertyRepository.save(property);
    }

    //  REASSIGN AFTER AGENT REJECTION
    @Override
    public void reassignProperty(Long propertyId) {

        Property property = propertyRepository.findById(propertyId)
                .orElseThrow(() -> new RuntimeException("Property not found"));

        if (property.getStatus() != PropertyStatus.AGENT_REJECTED) {
            throw new RuntimeException("Only rejected properties can be reassigned");
        }

        List<User> agents = userRepository.findByRole(UserRole.AGENT);

        if (agents.isEmpty()) {
            throw new RuntimeException("No agents available");
        }

        int lastIndex = systemConfigService.getLastAssignedAgentIndex();
        int nextIndex = (lastIndex + 1) % agents.size();

        User agent = agents.get(nextIndex);

        property.setAssignedAgent(agent);
        property.setAssignedAt(LocalDateTime.now());
        property.setStatus(PropertyStatus.ASSIGNED_TO_AGENT);

        //  CLEAR OLD REASON
        property.setAgentRejectionReason(null);

        propertyRepository.save(property);

        systemConfigService.setLastAssignedAgentIndex(nextIndex);
    }

    //  VIEW REJECTED PROPERTIES
    @Override
    public List<Property> getRejectedProperties() {
        return propertyRepository.findByStatus(PropertyStatus.AGENT_REJECTED);
    }
    @Override
    public List<PropertyResponse> getVerificationQueue() {
        List<PropertyStatus> reviewableStatuses = List.of(
                PropertyStatus.CREATED,
                PropertyStatus.ASSIGNED_TO_AGENT,
                PropertyStatus.AGENT_APPROVED,
                PropertyStatus.AGENT_REJECTED
        );

        return propertyRepository.findByStatusInAndIsDeletedFalse(reviewableStatuses)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }
    private PropertyResponse mapToResponse(Property p) {
        return PropertyResponse.builder()
                .id(p.getId())
                .title(p.getTitle())
                .description(p.getDescription())
                .propertyType(p.getPropertyType())
                .listingType(p.getListingType())
                .bhk(p.getBhk())
                .areaSqft(p.getAreaSqft())
                .price(p.getPrice())
                .city(p.getCity())
                .locality(p.getLocality())
                .latitude(p.getLatitude())
                .longitude(p.getLongitude())
                .status(p.getStatus())
                .imageUrls(p.getImageUrls())
                .sellerId(p.getOwner() != null ? p.getOwner().getId() : null)
                .sellerEmail(p.getOwner() != null ? p.getOwner().getEmail() : null)
                .assignedAgentId(p.getAssignedAgent() != null ? p.getAssignedAgent().getId() : null)
                .assignedAgentEmail(p.getAssignedAgent() != null ? p.getAssignedAgent().getEmail() : null)
                .agentRejectionReason(p.getAgentRejectionReason())
                .createdAt(p.getCreatedAt())
                .assignedAt(p.getAssignedAt())
                .agentActionAt(p.getAgentActionAt())
                .adminActionAt(p.getAdminActionAt())
                .build();
    }
}