package com.raynx.trust.service.serviceimpl;

import com.raynx.common.exception.ResourceNotFoundException;
import com.raynx.trust.dto.ProfileResponse;
import com.raynx.trust.dto.UpdateProfileRequest;
import com.raynx.trust.entity.Badge;
import com.raynx.trust.entity.UserProfile;
import com.raynx.trust.repository.BadgeRepository;
import com.raynx.trust.repository.UserProfileRepository;
import com.raynx.trust.service.ProfileService;
import com.raynx.user.entity.User;
import com.raynx.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ProfileServiceImpl implements ProfileService {

    private final UserProfileRepository profileRepository;
    private final UserRepository userRepository;
    private final BadgeRepository badgeRepository;

    @Override
    public ProfileResponse getProfile(Long userId) {

        User user = userRepository.findById(userId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("User not found"));

        UserProfile profile = profileRepository.findById(userId)
                .orElse(null);

        List<String> badges = badgeRepository
                .findByUserId(userId)
                .stream()
                .map(Badge::getBadgeName)
                .toList();

        return ProfileResponse.builder()
                .userId(userId)
                .email(user.getEmail())
                .bio(profile != null ? profile.getBio() : null)
                .companyName(profile != null ? profile.getCompanyName() : null)
                .averageRating(profile != null ? profile.getAverageRating() : 0.0)
                .trustScore(profile != null ? profile.getTrustScore() : 0.0)
                .totalRatings(profile != null ? profile.getTotalRatings() : 0)
                .badges(badges)
                .build();
    }

    @Override
    public ProfileResponse updateProfile(Long userId,
                                         UpdateProfileRequest request) {

        User user = userRepository.findById(userId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("User not found"));

        UserProfile profile = profileRepository.findById(userId)
                .orElse(UserProfile.builder()
                        .user(user)
                        .userId(userId)
                        .averageRating(0.0)
                        .trustScore(0.0)
                        .totalRatings(0)
                        .build());

        profile.setBio(request.getBio());
        profile.setCompanyName(request.getCompanyName());

        profileRepository.save(profile);

        return getProfile(userId);
    }

    @Override
    public Double getTrustScore(Long userId) {

        return profileRepository.findById(userId)
                .map(UserProfile::getTrustScore)
                .orElse(0.0);
    }

    @Override
    public List<String> getBadges(Long userId) {

        return badgeRepository.findByUserId(userId)
                .stream()
                .map(Badge::getBadgeName)
                .toList();
    }
}
