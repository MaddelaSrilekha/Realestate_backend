package com.raynx.transaction.entity;

import com.raynx.common.enums.TransactionStatus;
import com.raynx.property.entity.Property;
import com.raynx.property.entity.Project;
import com.raynx.property.entity.Unit;
import com.raynx.user.entity.User;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "transactions")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Transaction {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    //  PROPERTY FLOW (resale)
    @ManyToOne
    @JoinColumn(name = "property_id")
    private Property property;

    //  PROJECT FLOW (builder)
    @ManyToOne
    @JoinColumn(name = "project_id")
    private Project project;

    @ManyToOne
    @JoinColumn(name = "unit_id")
    private Unit unit;

    @ManyToOne
    @JoinColumn(name = "buyer_id")
    private User buyer;

    private Double totalAmount;

    private Double paidAmount;
    private Double remainingAmount;

    @Enumerated(EnumType.STRING)
    private TransactionStatus status;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    @PrePersist
    public void onCreate() {
        createdAt = LocalDateTime.now();
        status = TransactionStatus.INITIATED;

        if (totalAmount != null) {
            paidAmount = 0.0;
            remainingAmount = totalAmount;
        }
    }

    @PreUpdate
    public void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}