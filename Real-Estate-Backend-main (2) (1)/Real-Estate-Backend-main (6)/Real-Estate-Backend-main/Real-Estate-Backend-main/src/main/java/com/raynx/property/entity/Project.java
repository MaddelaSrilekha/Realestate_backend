package com.raynx.property.entity;

import com.raynx.user.entity.User;
import jakarta.persistence.*;
import lombok.*;

import java.util.ArrayList;
import java.util.List;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Project {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;
    private String description;
    private String city;

    @ManyToOne
    @JoinColumn(name = "builder_id")
    private User builder;

    @OneToMany(mappedBy = "project", cascade = CascadeType.ALL)
    private List<Unit> units;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "project_image_urls",
            joinColumns = @JoinColumn(name = "project_id"))
    @Column(name = "image_url")
    private List<String> imageUrls = new ArrayList<>();
}