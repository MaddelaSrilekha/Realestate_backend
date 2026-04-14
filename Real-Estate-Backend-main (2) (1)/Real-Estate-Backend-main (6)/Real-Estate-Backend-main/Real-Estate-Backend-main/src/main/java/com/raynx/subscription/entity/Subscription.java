package com.raynx.subscription.entity;

import com.raynx.common.entity.BaseEntity;
import com.raynx.user.entity.User;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Subscription extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "builder_id", nullable = false)
    private User builder;

    private String planName;

    private Double price;

    private String status;

}