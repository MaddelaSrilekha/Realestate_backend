package com.raynx.trust.repository;

import com.raynx.trust.entity.Rating;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface RatingRepository
        extends JpaRepository<Rating, Long> {

    List<Rating> findByRatedUserId(Long userId);
    boolean existsByTransactionIdAndGivenByUserId(Long transactionId, Long givenByUserId);

}