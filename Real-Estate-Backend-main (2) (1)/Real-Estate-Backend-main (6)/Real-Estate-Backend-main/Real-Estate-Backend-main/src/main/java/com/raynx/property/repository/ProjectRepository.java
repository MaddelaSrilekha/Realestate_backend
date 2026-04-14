package com.raynx.property.repository;

import com.raynx.property.entity.Project;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface ProjectRepository extends JpaRepository<Project, Long> {

    @Query("SELECT p FROM Project p LEFT JOIN FETCH p.units WHERE p.id = :id")
    Optional<Project> findByIdWithUnits(Long id);

    List<Project> findByBuilder_Email(String email);

    long countByBuilder_Email(String email);
}