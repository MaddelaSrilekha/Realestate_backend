package com.raynx.adminconfig.service.serviceimpl;

import java.util.HashMap;
import java.util.Map;

import org.springframework.stereotype.Service;

import com.raynx.adminconfig.dto.ConfigDTO;
import com.raynx.adminconfig.service.SystemConfigService;

@Service
public class SystemConfigServiceImpl implements SystemConfigService {

    private final Map<String, String> configStore = new HashMap<>();

    public SystemConfigServiceImpl() {

        configStore.put("max_upload_size", "50MB");
        configStore.put("maintenance_mode", "false");
        configStore.put("default_currency", "INR");
    }

    @Override
    public Map<String, String> getAllConfigs() {
        return configStore;
    }

    @Override
    public ConfigDTO getConfig(String key) {

        String value = configStore.get(key);

        return ConfigDTO.builder()
                .key(key)
                .value(value)
                .build();
    }

    @Override
    public ConfigDTO updateConfig(String key, String value) {

        configStore.put(key, value);

        return ConfigDTO.builder()
                .key(key)
                .value(value)
                .build();
    }
    private int lastAssignedAgentIndex = -1;
    @Override
    public int getLastAssignedAgentIndex() {
        return lastAssignedAgentIndex;
    }

    @Override
    public void setLastAssignedAgentIndex(int index) {
        this.lastAssignedAgentIndex = index;
    }
}