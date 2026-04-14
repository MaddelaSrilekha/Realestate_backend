package com.raynx.trust.controller;

import com.raynx.trust.dto.ProfileResponse;
import com.raynx.trust.dto.UpdateProfileRequest;
import com.raynx.trust.service.ProfileService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class ProfileController {

    private final ProfileService profileService;

    //  GET Profile
    @GetMapping("/profile/{userId}")
    public ProfileResponse getProfile(@PathVariable Long userId) {
        return profileService.getProfile(userId);
    }

    // UPDATE Profile
    @PutMapping("/profile/update")
    public ProfileResponse updateProfile(
            @NotNull @RequestParam Long userId,
            @Valid @RequestBody UpdateProfileRequest request) {

        return profileService.updateProfile(userId, request);
    }

    //  GET Trust Score
    @GetMapping("/trust-score/{userId}")
    public Double getTrustScore(@PathVariable Long userId) {
        return profileService.getTrustScore(userId);
    }

    //  GET Badges
    @GetMapping("/badges/{userId}")
    public Object getBadges(@PathVariable Long userId) {
        return profileService.getBadges(userId);
    }
}