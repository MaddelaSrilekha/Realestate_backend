package com.raynx.property.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Unit {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String unitNumber;
    private Double price;
    private Double areaSqft;
    private Boolean isAvailable = true;

    @ManyToOne
    @JoinColumn(name = "project_id")
    private Project project;
}