package com.raynx.admin.service;

import com.raynx.admin.dto.AssignmentResponse;
import com.raynx.property.entity.Property;
import com.raynx.property.dto.PropertyResponse;
import java.util.List;
import java.util.Map;

public interface AdminService {

    Map<String, Object> getDashboardStats();

    List<String> getSystemLogs();

    String updateFeatureFlag(String flag, boolean enabled);

    AssignmentResponse assignPropertyToAgent(Long propertyId);

    void finalApproveProperty(Long propertyId);

    void rejectProperty(Long propertyId);


    void reassignProperty(Long propertyId);

    List<Property> getRejectedProperties();
    List<PropertyResponse> getVerificationQueue();
}