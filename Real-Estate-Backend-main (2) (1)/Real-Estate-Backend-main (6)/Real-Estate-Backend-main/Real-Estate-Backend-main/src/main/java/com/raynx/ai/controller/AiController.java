package com.raynx.ai.controller;

import com.raynx.ai.service.AiService;
import com.raynx.property.entity.Property;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/ai")
@RequiredArgsConstructor
public class AiController {

    private final AiService aiService;

    @GetMapping("/price-prediction/{propertyId}")
    public Map<String, Object> predictPrice(@PathVariable Long propertyId) {

        return aiService.predictPrice(propertyId);
    }
    @GetMapping("/recommendations")
    public List<Property> recommendations(Authentication auth) {

        Long userId = Long.parseLong(auth.getName());

        return aiService.getRecommendations(userId);
    }
}