package com.raynx.contract.entity;

import com.raynx.transaction.entity.Transaction;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Contract {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne
    private Transaction transaction;

    private String contractUrl;

    private Boolean buyerSigned;

    private Boolean sellerSigned;

    private LocalDateTime createdAt;

}