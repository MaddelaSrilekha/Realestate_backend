package com.raynx.adminconfig.service.serviceimpl;

import com.raynx.adminconfig.dto.FeatureFlagDTO;
import com.raynx.adminconfig.entity.FeatureFlag;
import com.raynx.adminconfig.repository.FeatureFlagRepository;
import com.raynx.adminconfig.service.FeatureFlagService;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class FeatureFlagServiceImpl implements FeatureFlagService {

    private final FeatureFlagRepository featureFlagRepository;

    //  GET ALL FLAGS FROM DATABASE
    @Override
    public Map<String, Boolean> getAllFlags() {

        return featureFlagRepository.findAll()
                .stream()
                .collect(Collectors.toMap(
                        FeatureFlag::getFlag,
                        FeatureFlag::isEnabled
                ));
    }

    //  UPDATE FLAG IN DATABASE
    @Override
    public FeatureFlagDTO updateFlag(String flag, boolean enabled) {

        FeatureFlag featureFlag = featureFlagRepository
                .findById(flag)
                .orElse(FeatureFlag.builder().flag(flag).build());

        featureFlag.setEnabled(enabled);

        featureFlagRepository.save(featureFlag);

        return FeatureFlagDTO.builder()
                .flag(flag)
                .enabled(enabled)
                .build();
    }
}