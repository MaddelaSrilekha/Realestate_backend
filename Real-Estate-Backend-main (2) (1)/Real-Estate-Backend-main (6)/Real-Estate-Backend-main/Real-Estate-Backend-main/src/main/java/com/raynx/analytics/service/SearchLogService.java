package com.raynx.analytics.service;


public interface SearchLogService {

    void logSearch(Long userId, Double lat, Double lng, String filters);
}