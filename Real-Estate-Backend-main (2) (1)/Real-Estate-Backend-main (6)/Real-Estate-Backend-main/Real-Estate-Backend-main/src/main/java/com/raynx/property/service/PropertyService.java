
package com.raynx.property.service;

import com.raynx.property.dto.PropertyPreviewDTO;
import com.raynx.property.dto.PropertyRequest;
import com.raynx.property.dto.PropertyResponse;

import com.raynx.property.entity.Property;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Map;
import java.util.Optional;

public interface PropertyService {

    PropertyResponse createProperty(PropertyRequest request, List<MultipartFile> images, String email);

    PropertyResponse getProperty(Long id);

    PropertyResponse updateProperty(Long id, PropertyRequest request);

    void deleteProperty(Long id);

//    PropertyResponse approveProperty(Long propertyId);
//
//    PropertyResponse rejectProperty(Long propertyId);

    List<PropertyResponse> getApprovedProperties();

    List<PropertyResponse> getAllPropertiesForAdmin();

    Page<PropertyResponse> getAllProperties(Pageable pageable);

    Page<PropertyResponse> searchProperties(
            String city,
            Double minPrice,
            Double maxPrice,
            String listingType,
            String propertyType,
            Integer bhk,
            String furnishing,
            String possessionStatus,
            Pageable pageable
    );

    List<PropertyResponse> getFeaturedProperties();

    List<PropertyResponse> getNewProjects();

    Map<String, Long> countPropertiesByType();

    List<Map<String, Object>> getPropertiesForMap();

    List<PropertyResponse> getSimilarProperties(Long propertyId);

    PropertyPreviewDTO getPropertyPreview(Long propertyId);

    String getFloorPlan(Long propertyId);

    Long getPropertyViews(Long propertyId);

    Optional<Property> findById(Long id);
}
