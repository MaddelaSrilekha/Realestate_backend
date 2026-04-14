package com.raynx.identity.entity;

import com.raynx.user.entity.User;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "kyc_records")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class KycRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "kyc_documents",
            joinColumns = @JoinColumn(name = "kyc_id"))
    @Column(name = "document_url")
    private List<String> documentUrls = new ArrayList<>();

    private String status;

    private String aadhaarNumber;
    private String panNumber;

    @ManyToOne
    @JoinColumn(name = "user_id")
    private User user;

    private LocalDateTime submittedAt;
}