package com.raynx.crm.entity;

import com.raynx.common.enums.LeadStatus;
import com.raynx.property.entity.Property;
import com.raynx.user.entity.User;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "leads")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Lead {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;


    @ManyToOne
    @JoinColumn(name = "buyer_id")
    private User buyer;


    @ManyToOne
    @JoinColumn(name = "property_id")
    private Property property;


    @ManyToOne
    @JoinColumn(name = "agent_id")
    private User assignedAgent;

    @Enumerated(EnumType.STRING)
    private LeadStatus status;

    private String notes;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    @PrePersist
    public void onCreate() {
        createdAt = LocalDateTime.now();
        status = LeadStatus.NEW;
    }

    @PreUpdate
    public void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}