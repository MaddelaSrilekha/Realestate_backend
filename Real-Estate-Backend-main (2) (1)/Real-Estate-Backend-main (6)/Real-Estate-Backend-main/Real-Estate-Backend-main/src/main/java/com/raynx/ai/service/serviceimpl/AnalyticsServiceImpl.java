package com.raynx.ai.service.serviceimpl;
import com.raynx.ai.service.AnalyticsService;
import com.raynx.events.entity.Event;
import com.raynx.events.repository.EventRepository;
import com.raynx.property.repository.PropertyRepository;
import com.raynx.transaction.repository.TransactionRepository;
import com.raynx.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class AnalyticsServiceImpl implements AnalyticsService {

    private final UserRepository userRepository;
    private final PropertyRepository propertyRepository;
    private final TransactionRepository transactionRepository;
    private final EventRepository eventRepository;

    @Override
    public Map<String, Object> getDashboardAnalytics() {

        Map<String, Object> data = new HashMap<>();

        long totalUsers = userRepository.count();
        long totalProperties = propertyRepository.count();
        long totalTransactions = transactionRepository.count();

        long totalViews = eventRepository.findAll().stream()
                .filter(e -> e.getEventType().name().equals("VIEW"))
                .count();

        data.put("totalUsers", totalUsers);
        data.put("totalProperties", totalProperties);
        data.put("totalTransactions", totalTransactions);
        data.put("totalViews", totalViews);

        return data;
    }

    @Override
    public Map<String, Object> getPropertyAnalytics(Long propertyId) {

        Map<String, Object> data = new HashMap<>();

        List<Event> events = eventRepository.findByPropertyId(propertyId);

        long views = events.stream()
                .filter(e -> e.getEventType().name().equals("VIEW"))
                .count();

        long clicks = events.stream()
                .filter(e -> e.getEventType().name().equals("CLICK"))
                .count();

        long leads = events.stream()
                .filter(e -> e.getEventType().name().equals("LEAD_CREATED"))
                .count();

        data.put("propertyId", propertyId);
        data.put("views", views);
        data.put("clicks", clicks);
        data.put("leads", leads);

        return data;
    }

    @Override
    public Map<String, Object> getBuilderAnalytics(Long builderId) {

        Map<String, Object> data = new HashMap<>();

        long totalProperties = propertyRepository.count();

        long totalViews = eventRepository.findAll().stream()
                .filter(e -> e.getEventType().name().equals("VIEW"))
                .count();

        data.put("builderId", builderId);
        data.put("totalProperties", totalProperties);
        data.put("totalViews", totalViews);

        return data;
    }
}