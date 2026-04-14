package com.raynx.adminconfig.service;

import java.util.Map;

import com.raynx.adminconfig.dto.FeatureFlagDTO;

public interface FeatureFlagService {

    Map<String, Boolean> getAllFlags();

    FeatureFlagDTO updateFlag(String flag, boolean enabled);

}