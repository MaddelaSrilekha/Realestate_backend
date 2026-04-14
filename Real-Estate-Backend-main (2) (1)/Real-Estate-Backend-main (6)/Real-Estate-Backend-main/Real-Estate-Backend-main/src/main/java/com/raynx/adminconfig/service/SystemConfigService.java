package com.raynx.adminconfig.service;


import java.util.Map;

import com.raynx.adminconfig.dto.ConfigDTO;

public interface SystemConfigService {

    Map<String, String> getAllConfigs();

    ConfigDTO getConfig(String key);

    ConfigDTO updateConfig(String key, String value);
    int getLastAssignedAgentIndex();
    void setLastAssignedAgentIndex(int index);

}