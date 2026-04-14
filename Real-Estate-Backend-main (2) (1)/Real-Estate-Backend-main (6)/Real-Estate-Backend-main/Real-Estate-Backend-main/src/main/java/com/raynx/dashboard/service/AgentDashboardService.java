package com.raynx.dashboard.service;

import com.raynx.dashboard.dto.AgentDashboardDTO;
import com.raynx.property.dto.PropertyResponse;
import com.raynx.property.entity.Property;

import java.util.List;

public interface AgentDashboardService {

    AgentDashboardDTO getDashboard(Long agentId);
    long getAgentLeads(String agentId);

    long getAgentVisits(String agentId);

    long getAgentPerformance(String agentId);

    double getAgentCommission(String agentEmail);


    void approveProperty(Long propertyId, Long agentId);

    void rejectProperty(Long propertyId, Long agentId, String reason);

    List<PropertyResponse> getMyAssignedProperties(Long agentId);
}

