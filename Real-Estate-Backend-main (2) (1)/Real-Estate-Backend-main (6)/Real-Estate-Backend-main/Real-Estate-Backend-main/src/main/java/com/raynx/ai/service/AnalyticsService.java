package com.raynx.ai.service;

import java.util.Map;

public interface AnalyticsService {

    Map<String, Object> getDashboardAnalytics();

    Map<String, Object> getPropertyAnalytics(Long propertyId);

    Map<String, Object> getBuilderAnalytics(Long builderId);

}