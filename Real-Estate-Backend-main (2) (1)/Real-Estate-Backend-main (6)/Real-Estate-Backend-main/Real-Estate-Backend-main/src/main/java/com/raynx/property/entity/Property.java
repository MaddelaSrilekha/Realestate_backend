package com.raynx.property.entity;
import com.raynx.common.enums.PropertyStatus;
import com.raynx.user.entity.User;
import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Property {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String title;
    private String description;
    private String propertyType;
    private String listingType;
    private Integer bhk;
    private Double areaSqft;
    private Double price;
    private String city;
    private String locality;
    private Double latitude;
    private Double longitude;
    private String furnishing;
    private String possessionStatus;
    @Enumerated(EnumType.STRING)
    private PropertyStatus status;
    private Boolean isDeleted = false;
    @ManyToOne
    @JoinColumn(name = "owner_id")
    private User owner;
    @ManyToOne
    @JoinColumn(name = "assigned_agent_id")
    private User assignedAgent;
    private LocalDateTime assignedAt;
    private LocalDateTime agentActionAt;
    private LocalDateTime adminActionAt;
    private Integer reassignmentCount = 0;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    @Column(name = "floor_plan_url")
    private String floorPlanUrl;
    @Column(name = "agent_rejection_reason")
    private String agentRejectionReason;
    @Column(name = "views")
    private Long views = 0L;
    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "property_image_urls", joinColumns = @JoinColumn(name = "property_id"))
    @Column(name = "image_url")
    private List<String> imageUrls = new ArrayList<>();

    @PrePersist
    public void prePersist() {
        this.createdAt = LocalDateTime.now();
    }

    @PreUpdate
    public void preUpdate() {
        this.updatedAt = LocalDateTime.now();
    }
}