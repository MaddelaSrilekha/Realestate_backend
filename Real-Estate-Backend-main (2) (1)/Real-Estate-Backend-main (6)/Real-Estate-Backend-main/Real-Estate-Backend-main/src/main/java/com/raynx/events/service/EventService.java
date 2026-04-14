package com.raynx.events.service;

import com.raynx.common.enums.EventType;
import org.springframework.stereotype.Service;

@Service
public interface EventService {

    void trackEvent(Long userId, Long propertyId, EventType eventType, String metadata);
}