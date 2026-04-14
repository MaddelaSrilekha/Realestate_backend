package com.raynx.events.repository;

import com.raynx.common.enums.EventType;
import com.raynx.events.entity.Event;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface EventRepository extends JpaRepository<Event, Long> {

    List<Event> findByUserId(Long userId);

    List<Event> findByPropertyId(Long propertyId);

    List<Event> findByEventType(EventType eventType);
}
