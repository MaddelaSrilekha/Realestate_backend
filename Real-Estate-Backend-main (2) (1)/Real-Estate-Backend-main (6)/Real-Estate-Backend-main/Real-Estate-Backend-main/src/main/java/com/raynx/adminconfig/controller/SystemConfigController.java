package com.raynx.adminconfig.controller;

import lombok.RequiredArgsConstructor;

import java.util.Map;

import org.springframework.web.bind.annotation.*;

import com.raynx.adminconfig.dto.ConfigDTO;
import com.raynx.adminconfig.service.SystemConfigService;

@RestController
@RequestMapping("/api/admin/config")
@RequiredArgsConstructor
public class SystemConfigController {

    private final SystemConfigService configService;

    @GetMapping
    public Map<String, String> getAllConfigs() {
        return configService.getAllConfigs();
    }

    @GetMapping("/{key}")
    public ConfigDTO getConfig(@PathVariable String key) {
        return configService.getConfig(key);
    }

    @PutMapping("/{key}")
    public ConfigDTO updateConfig(
            @PathVariable String key,
            @RequestParam String value) {

        return configService.updateConfig(key, value);
    }
}