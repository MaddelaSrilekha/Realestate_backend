package com.raynx.dashboard.service;

import com.raynx.dashboard.dto.BuilderDashboardDTO;
import com.raynx.property.dto.ProjectResponse;

import java.util.List;

public interface BuilderDashboardService {

    BuilderDashboardDTO getDashboard(String builderId);

    List<ProjectResponse> getMyProjects(String email);

    long getProjects(String builderId);


    long getTransactions(String builderId);

    long getLeads(String builderId);
}