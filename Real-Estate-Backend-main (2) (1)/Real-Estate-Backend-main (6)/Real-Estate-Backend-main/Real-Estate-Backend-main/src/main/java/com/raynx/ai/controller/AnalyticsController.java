package com.raynx.ai.controller;

import com.raynx.ai.service.AnalyticsService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/analytics")
@RequiredArgsConstructor
public class AnalyticsController {

    private final AnalyticsService analyticsService;

    @GetMapping("/dashboard")
    public Map<String, Object> dashboard() {

        return analyticsService.getDashboardAnalytics();
    }

    @GetMapping("/property/{id}")
    public Map<String, Object> propertyAnalytics(@PathVariable Long id) {

        return analyticsService.getPropertyAnalytics(id);
    }

    @GetMapping("/builder/{id}")
    public Map<String, Object> builderAnalytics(@PathVariable Long id) {

        return analyticsService.getBuilderAnalytics(id);
    }
}