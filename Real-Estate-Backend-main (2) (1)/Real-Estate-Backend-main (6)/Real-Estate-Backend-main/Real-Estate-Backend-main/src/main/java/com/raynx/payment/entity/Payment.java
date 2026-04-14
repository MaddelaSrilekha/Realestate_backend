package com.raynx.payment.entity;

import com.raynx.transaction.entity.Transaction;
import com.raynx.transaction.entity.TransactionMilestone;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Data
@AllArgsConstructor
@NoArgsConstructor
public class Payment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String paymentId; // UUID or gateway id

    private Double amount;

    private String currency;

    private String status; // INITIATED, SUCCESS, FAILED

    @ManyToOne
    private Transaction transaction;

    @ManyToOne
    private TransactionMilestone milestone;

    private LocalDateTime createdAt;
    private String paymentMethod;
}
