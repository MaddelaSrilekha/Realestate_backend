package com.raynx.ai.service.serviceimpl;
import com.raynx.ai.service.AiService;
import com.raynx.events.entity.Event;
import com.raynx.events.repository.EventRepository;
import com.raynx.property.entity.Property;
import com.raynx.property.repository.PropertyRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AiServiceImpl implements AiService {

    private final PropertyRepository propertyRepository;
    private final EventRepository eventRepository;

    @Override
    public Map<String, Object> predictPrice(Long propertyId) {

        double predictedPrice = 8500000;

        return Map.of(
                "propertyId", propertyId,
                "predictedPrice", predictedPrice,
                "confidence", "80%"
        );
    }
    @Override
    public List<Property> getRecommendations(Long userId) {

        List<Event> events = eventRepository.findByUserId(userId);

        if (events == null || events.isEmpty()) {
            return propertyRepository.findTop5ByOrderByCreatedAtDesc();
        }

        Set<Long> viewedPropertyIds = events.stream()
                .map(Event::getPropertyId)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());

        if (viewedPropertyIds.isEmpty()) {
            return propertyRepository.findTop5ByOrderByCreatedAtDesc();
        }

        List<Property> viewedProperties = propertyRepository.findAllById(viewedPropertyIds);

        if (viewedProperties.isEmpty()) {
            return propertyRepository.findTop5ByOrderByCreatedAtDesc();
        }

        // ✅ USING YOUR ENTITY FIELDS
        Set<String> preferredCities = viewedProperties.stream()
                .map(Property::getCity)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());

        Set<Integer> preferredBhk = viewedProperties.stream()
                .map(Property::getBhk)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());

        List<Property> allProperties = propertyRepository.findAll();

        return allProperties.stream()
                .filter(p -> !viewedPropertyIds.contains(p.getId()))
                .sorted((p1, p2) ->
                        score(p2, preferredCities, preferredBhk)
                                - score(p1, preferredCities, preferredBhk))
                .limit(5)
                .toList();
    }

    private int score(Property property, Set<String> cities, Set<Integer> bhkSet) {

        int score = 0;

        if (property.getCity() != null && cities.contains(property.getCity())) {
            score += 5;
        }

        if (property.getBhk() != null && bhkSet.contains(property.getBhk())) {
            score += 3;
        }

        return score;
    }
}