package com.raynx.adminanalytics.service;

import com.raynx.adminanalytics.dto.*;
import com.raynx.audit.entity.AuditLog;

import java.util.List;

public interface AdminAnalyticsService {

    LeadsAnalyticsDTO getLeadsAnalytics();

    RevenueAnalyticsDTO getRevenueAnalytics();

    UserAnalyticsDTO getUserAnalytics();



    List<String> getLogs();

    EscrowSummaryDTO getEscrowSummary();
    SystemHealthDTO getSystemHealth();

    List<AuditLog> getLogs(
            String userEmail, String action, String startDate, String endDate, int page, int size
    );
}