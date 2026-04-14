package com.raynx.property.repository;

import com.raynx.property.entity.Unit;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface UnitRepository extends JpaRepository<Unit, Long> {

    // Get all units under a project
    List<Unit> findByProjectId(Long projectId);

    // Get only available units under a project
    List<Unit> findByProjectIdAndIsAvailableTrue(Long projectId);

    // Count units under a project
    long countByProjectId(Long projectId);

    // Count available units
    long countByProjectIdAndIsAvailableTrue(Long projectId);
}