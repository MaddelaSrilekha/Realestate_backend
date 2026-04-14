package com.raynx.trust.entity;

import com.raynx.user.entity.User;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserProfile {

    @Id
    private Long userId;

    @OneToOne
    @MapsId
    private User user;

    private String bio;
    private String companyName;

    private Double averageRating;
    private Double trustScore;

    private Integer totalRatings;
}