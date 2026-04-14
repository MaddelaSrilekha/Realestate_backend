package com.raynx.analytics.service.serviceimpl;


import com.raynx.analytics.entity.SearchLog;
import com.raynx.analytics.repository.SearchLogRepository;
import com.raynx.analytics.service.AiAnalyticsService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
@RequiredArgsConstructor
public class AiAnalyticsServiceImpl implements AiAnalyticsService {

    private final SearchLogRepository searchLogRepository;

    @Override
    public List<Map<String, Object>> getHeatmapData() {

        List<SearchLog> logs = searchLogRepository.findAll();

        Map<String, Integer> countMap = new HashMap<>();

        for (SearchLog log : logs) {
            String key = log.getLatitude() + "," + log.getLongitude();
            countMap.put(key, countMap.getOrDefault(key, 0) + 1);
        }

        List<Map<String, Object>> result = new ArrayList<>();

        for (String key : countMap.keySet()) {

            String[] parts = key.split(",");

            Map<String, Object> m = new HashMap<>();
            m.put("lat", Double.parseDouble(parts[0]));
            m.put("lng", Double.parseDouble(parts[1]));
            m.put("count", countMap.get(key));

            result.add(m);
        }

        return result;
    }
}