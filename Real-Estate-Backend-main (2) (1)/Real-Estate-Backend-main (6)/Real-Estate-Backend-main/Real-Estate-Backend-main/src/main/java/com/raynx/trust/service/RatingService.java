package com.raynx.trust.service;

import com.raynx.trust.dto.CreateRatingRequest;
import com.raynx.trust.entity.Rating;

import java.util.List;

public interface RatingService {

    Rating createRating(CreateRatingRequest request,
                        Long givenByUserId);

    List<Rating> getRatingsForUser(Long userId);
}