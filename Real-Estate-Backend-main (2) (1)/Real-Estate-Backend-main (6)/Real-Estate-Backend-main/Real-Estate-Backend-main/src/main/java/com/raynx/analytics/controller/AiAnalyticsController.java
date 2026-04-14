package com.raynx.analytics.controller;
import com.raynx.analytics.service.AiAnalyticsService;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/analytics")
@RequiredArgsConstructor
public class AiAnalyticsController {

    private final AiAnalyticsService analyticsService;

    @GetMapping("/heatmap")
    public List<Map<String, Object>> getHeatmap() {
        return analyticsService.getHeatmapData();
    }
}
