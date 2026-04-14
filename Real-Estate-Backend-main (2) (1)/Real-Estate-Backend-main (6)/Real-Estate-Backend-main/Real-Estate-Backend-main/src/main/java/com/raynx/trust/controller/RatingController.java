package com.raynx.trust.controller;

import com.raynx.trust.dto.CreateRatingRequest;
import com.raynx.trust.entity.Rating;
import com.raynx.trust.service.RatingService;
import com.raynx.user.repository.UserRepository;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/ratings")
@RequiredArgsConstructor
public class RatingController {

    private final RatingService ratingService;
    private final UserRepository userRepository;

    @PostMapping
    public Rating createRating(
            @Valid @RequestBody CreateRatingRequest request,
            Authentication authentication) {

        String email = authentication.getName();

        Long givenByUserId = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"))
                .getId();

        return ratingService.createRating(request, givenByUserId);
    }

    @GetMapping("/user/{userId}")
    public List<Rating> getRatings(@PathVariable Long userId) {
        return ratingService.getRatingsForUser(userId);
    }
}