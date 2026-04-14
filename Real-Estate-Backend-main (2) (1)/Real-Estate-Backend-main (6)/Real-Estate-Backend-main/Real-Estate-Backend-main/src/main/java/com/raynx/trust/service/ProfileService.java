package com.raynx.trust.service;

import com.raynx.trust.dto.ProfileResponse;
import com.raynx.trust.dto.UpdateProfileRequest;

import java.util.List;

public interface ProfileService {

    ProfileResponse getProfile(Long userId);

    ProfileResponse updateProfile(Long userId,
                                  UpdateProfileRequest request);

    Double getTrustScore(Long userId);

    List<String> getBadges(Long userId);
}