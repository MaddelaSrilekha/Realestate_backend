package com.raynx.adminconfig.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import com.raynx.adminconfig.dto.FeatureFlagDTO;
import com.raynx.adminconfig.service.FeatureFlagService;

import java.util.Map;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
public class FeatureFlagController {

    private final FeatureFlagService featureFlagService;

    // GET all flags
    @GetMapping("/feature-flags")
    public Map<String, Boolean> getAllFlags() {
        return featureFlagService.getAllFlags();
    }

    // UPDATE flag
    @PutMapping("/feature-flag/{flag}")
    public FeatureFlagDTO updateFlag(
            @PathVariable String flag,
            @RequestParam boolean enabled) {

        return featureFlagService.updateFlag(flag, enabled);
    }
}