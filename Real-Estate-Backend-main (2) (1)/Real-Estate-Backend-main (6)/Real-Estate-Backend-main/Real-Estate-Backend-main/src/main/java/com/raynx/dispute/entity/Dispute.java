package com.raynx.dispute.entity;

import com.raynx.common.enums.DisputeStatus;
import com.raynx.common.enums.ResolutionAction;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "disputes")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Dispute {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long transactionId;

    private String raisedByEmail;

    private String reason;

    @Column(length = 2000)
    private String description;

    @Enumerated(EnumType.STRING)
    private DisputeStatus status;

    @Enumerated(EnumType.STRING)
    private ResolutionAction resolutionAction;

    private LocalDateTime createdAt;

    private LocalDateTime resolvedAt;

    @PrePersist
    public void onCreate() {
        createdAt = LocalDateTime.now();
        status = DisputeStatus.OPEN;
    }
}