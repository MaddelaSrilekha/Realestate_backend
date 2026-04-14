package com.raynx.account.entity;

import com.raynx.common.entity.BaseEntity;
import com.raynx.common.enums.AccountType;
import com.raynx.user.entity.User;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Account extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;

    @Enumerated(EnumType.STRING)
    private AccountType type;


    @ManyToOne
    @JoinColumn(name = "user_id")
    private User user;
}