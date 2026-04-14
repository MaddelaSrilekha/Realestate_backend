package com.raynx.events.service.serviceimpl;



import com.raynx.common.enums.EventType;
import com.raynx.events.entity.Event;
import com.raynx.events.repository.EventRepository;
import com.raynx.events.service.EventService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class EventServiceImpl implements EventService {

    @Autowired
    private EventRepository eventRepository;

    @Override
    public void trackEvent(Long userId, Long propertyId, EventType eventType, String metadata) {

        Event event = new Event();
        event.setUserId(userId);
        event.setPropertyId(propertyId);
        event.setEventType(eventType);
        event.setMetadata(metadata);

        eventRepository.save(event);
    }
}