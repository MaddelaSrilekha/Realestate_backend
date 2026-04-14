
package com.raynx.property.repository;

import com.raynx.common.enums.PropertyStatus;
import com.raynx.property.entity.Property;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface PropertyRepository extends JpaRepository<Property, Long> {
    @EntityGraph(attributePaths = {"imageUrls"})
    List<Property> findByStatusAndIsDeletedFalse(PropertyStatus status);

    @EntityGraph(attributePaths = {"imageUrls"})
    List<Property> findByStatus(PropertyStatus status);

    @EntityGraph(attributePaths = {"imageUrls"})
    List<Property> findByStatusInAndIsDeletedFalse(List<PropertyStatus> statuses);

    List<Property> findTop5ByCityContainingIgnoreCase(String query);

    List<Property> findByCityContainingIgnoreCaseOrLocalityContainingIgnoreCase(String query, String query1);

    @EntityGraph(attributePaths = {"imageUrls"})
    List<Property> findTop5ByOrderByCreatedAtDesc();

    long countByOwner_Email(String email);

    @EntityGraph(attributePaths = {"imageUrls"})
    List<Property> findAllByStatusAndAssignedAgentIsNullAndCreatedAtBefore(
            PropertyStatus status,
            LocalDateTime time
    );

    @EntityGraph(attributePaths = {"imageUrls"})
    List<Property> findTop10ByStatusAndIsDeletedFalseOrderByCreatedAtDesc(PropertyStatus status);

    @EntityGraph(attributePaths = {"imageUrls"})
    List<Property> findTop6ByStatusAndIsDeletedFalseOrderByPriceDesc(PropertyStatus status);

    @EntityGraph(attributePaths = {"imageUrls"})
    List<Property> findTop6ByCityAndStatusAndIsDeletedFalse(String city, PropertyStatus status);

    @EntityGraph(attributePaths = {"imageUrls"})
    Page<Property> findAllByIsDeletedFalse(Pageable pageable);

    @EntityGraph(attributePaths = {"imageUrls"})
    @Query("""
            SELECT p FROM Property p
            WHERE p.isDeleted = false
              AND p.status IN :statuses
              AND (
                    :city IS NULL
                    OR LOWER(p.city) LIKE LOWER(CONCAT('%', :city, '%'))
                    OR LOWER(p.locality) LIKE LOWER(CONCAT('%', :city, '%'))
                    OR LOWER(p.title) LIKE LOWER(CONCAT('%', :city, '%'))
                  )
              AND (:minPrice IS NULL OR p.price >= :minPrice)
              AND (:maxPrice IS NULL OR p.price <= :maxPrice)
              AND (:listingType IS NULL OR UPPER(p.listingType) = UPPER(:listingType))
              AND (:propertyType IS NULL OR UPPER(p.propertyType) = UPPER(:propertyType))
              AND (:bhk IS NULL OR p.bhk = :bhk)
              AND (:furnishing IS NULL OR UPPER(p.furnishing) = UPPER(:furnishing))
              AND (:possessionStatus IS NULL OR UPPER(p.possessionStatus) = UPPER(:possessionStatus))
            """)
    Page<Property> searchProperties(
            @Param("city") String city,
            @Param("minPrice") Double minPrice,
            @Param("maxPrice") Double maxPrice,
            @Param("listingType") String listingType,
            @Param("propertyType") String propertyType,
            @Param("bhk") Integer bhk,
            @Param("furnishing") String furnishing,
            @Param("possessionStatus") String possessionStatus,
            @Param("statuses") List<PropertyStatus> statuses,
            Pageable pageable
    );

    @EntityGraph(attributePaths = {"imageUrls"})
    List<Property> findAllByStatusAndAssignedAtBefore(
            PropertyStatus status,
            LocalDateTime time
    );

    List<Property> findByAssignedAgentIdAndStatus(
            Long agentId,
            PropertyStatus status
    );

    List<Property> findByAssignedAgentId(Long agentId);

    List<Property> findByOwner_Email(String email);
}
