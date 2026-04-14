package com.raynx.trust.service.serviceimpl;

import com.raynx.common.enums.TransactionStatus;
import com.raynx.common.exception.ResourceNotFoundException;
import com.raynx.transaction.entity.Transaction;
import com.raynx.transaction.repository.TransactionRepository;
import com.raynx.trust.dto.CreateRatingRequest;
import com.raynx.trust.entity.Badge;
import com.raynx.trust.entity.Rating;
import com.raynx.trust.entity.UserProfile;
import com.raynx.trust.repository.BadgeRepository;
import com.raynx.trust.repository.RatingRepository;
import com.raynx.trust.repository.UserProfileRepository;
import com.raynx.trust.service.RatingService;
import com.raynx.user.entity.User;
import com.raynx.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
@Service
@RequiredArgsConstructor
public class RatingServiceImpl implements RatingService {

    private final RatingRepository ratingRepository;
    private final UserProfileRepository profileRepository;
    private final BadgeRepository badgeRepository;
    private final TransactionRepository transactionRepository;
    private final UserRepository userRepository; // 🔥 ADD THIS

    @Override
    public Rating createRating(CreateRatingRequest request,
                               Long givenByUserId) {

        //  Validate transaction
        Transaction transaction = transactionRepository
                .findById(request.getTransactionId())
                .orElseThrow(() ->
                        new ResourceNotFoundException("Transaction not found"));

        // Check status
        if (transaction.getStatus() != TransactionStatus.PAYMENT_COMPLETED) {
            throw new RuntimeException("Transaction not completed yet");
        }

        Long buyerId = transaction.getBuyer().getId();
        Long sellerId = transaction.getProperty().getOwner().getId();

        // Validate user belongs to transaction
        if (!givenByUserId.equals(buyerId) && !givenByUserId.equals(sellerId)) {
            throw new RuntimeException("You are not part of this transaction");
        }

        // Validate rated user
        if (!request.getRatedUserId().equals(buyerId) &&
                !request.getRatedUserId().equals(sellerId)) {

            throw new RuntimeException("Rated user not part of transaction");
        }

        // Prevent self rating
        if (request.getRatedUserId().equals(givenByUserId)) {
            throw new RuntimeException("You cannot rate yourself");
        }

        // Prevent duplicate
        if (ratingRepository.existsByTransactionIdAndGivenByUserId(
                request.getTransactionId(), givenByUserId)) {

            throw new RuntimeException("Already rated");
        }

        //  Validate score
        if (request.getScore() < 1 || request.getScore() > 5) {
            throw new RuntimeException("Score must be 1-5");
        }

        //Save rating
        Rating rating = Rating.builder()
                .transactionId(request.getTransactionId())
                .ratedUserId(request.getRatedUserId())
                .givenByUserId(givenByUserId)
                .score(request.getScore())
                .comment(request.getComment())
                .build();

        ratingRepository.save(rating);

        // Update trust
        recalculateTrustScore(request.getRatedUserId());

        return rating;
    }

    @Override
    public List<Rating> getRatingsForUser(Long userId) {
        return ratingRepository.findByRatedUserId(userId);
    }


    private void recalculateTrustScore(Long userId) {

        List<Rating> ratings =
                ratingRepository.findByRatedUserId(userId);

        double average = ratings.stream()
                .mapToInt(Rating::getScore)
                .average()
                .orElse(0);

        double trustScore = average * 20;

        UserProfile profile = profileRepository.findById(userId)
                .orElseGet(() -> {

                    User user = userRepository.findById(userId)
                            .orElseThrow(() -> new RuntimeException("User not found"));

                    return UserProfile.builder()
                            .user(user) // 🔥 CRITICAL FIX
                            .userId(userId)
                            .averageRating(0.0)
                            .trustScore(0.0)
                            .totalRatings(0)
                            .build();
                });

        profile.setAverageRating(average);
        profile.setTrustScore(trustScore);
        profile.setTotalRatings(ratings.size());

        profileRepository.save(profile);

        assignBadge(profile);
    }

    private void assignBadge(UserProfile profile) {

        String badge = null;

        if (profile.getTrustScore() >= 95) badge = "PLATINUM";
        else if (profile.getTrustScore() >= 85) badge = "ELITE";
        else if (profile.getTrustScore() >= 70) badge = "TRUSTED";

        if (badge != null &&
                !badgeRepository.existsByUserIdAndBadgeName(profile.getUserId(), badge)) {

            badgeRepository.save(
                    Badge.builder()
                            .userId(profile.getUserId())
                            .badgeName(badge)
                            .build());
        }
    }
}