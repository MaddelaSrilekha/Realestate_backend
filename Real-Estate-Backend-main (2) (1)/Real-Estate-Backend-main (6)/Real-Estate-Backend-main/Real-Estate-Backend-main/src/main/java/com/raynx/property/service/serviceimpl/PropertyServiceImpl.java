
package com.raynx.property.service.serviceimpl;

import com.raynx.audit.aop.AuditLoggable;
import com.raynx.common.enums.PropertyStatus;
import com.raynx.common.exception.ResourceNotFoundException;
import com.raynx.property.dto.PropertyPreviewDTO;
import com.raynx.property.dto.PropertyRequest;
import com.raynx.property.dto.PropertyResponse;
import com.raynx.property.entity.Property;
import com.raynx.property.repository.PropertyRepository;
import com.raynx.property.service.PropertyService;
import com.raynx.upload.service.serviceimpl.S3FileStorageService;
import com.raynx.upload.service.FileStorageService;
import com.raynx.user.entity.User;
import com.raynx.user.repository.UserRepository;

import lombok.RequiredArgsConstructor;

import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;


import java.util.*;

@Service
@RequiredArgsConstructor
public class PropertyServiceImpl implements PropertyService {

    private final PropertyRepository propertyRepository;
    private final UserRepository userRepository;
    private final ApplicationEventPublisher eventPublisher;
    private final FileStorageService fileStorageService;
    private final S3FileStorageService s3FileStorageService;

    @Override
    public Optional<Property> findById(Long id) {
        return propertyRepository.findById(id);
    }

    @Override
    @AuditLoggable(action = "CREATE", module = "PROPERTY")
    public PropertyResponse createProperty(
            PropertyRequest request,
            List<MultipartFile> images,
            String email
    ) {

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        Property property = new Property();

        property.setTitle(request.getTitle());
        property.setDescription(request.getDescription());
        property.setPropertyType(request.getPropertyType());
        property.setListingType(request.getListingType());
        property.setBhk(request.getBhk());
        property.setAreaSqft(request.getAreaSqft());
        property.setPrice(request.getPrice());
        property.setCity(request.getCity());
        property.setLocality(request.getLocality());
        property.setLatitude(request.getLatitude());
        property.setLongitude(request.getLongitude());
        property.setFurnishing(request.getFurnishing());
        property.setPossessionStatus(request.getPossessionStatus());
        property.setStatus(PropertyStatus.CREATED);

        List<String> imageUrls = new ArrayList<>();

        if (images != null && !images.isEmpty()) {
            for (MultipartFile file : images) {
                String url = s3FileStorageService.uploadFile(file, "property", "images");
                imageUrls.add(url);
            }
        }

        property.setImageUrls(imageUrls);
        property.setOwner(user);

        Property saved = propertyRepository.save(property);

        return mapToResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public PropertyResponse getProperty(Long id) {

        Property property = propertyRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Property not found"));

        property.setViews(Optional.ofNullable(property.getViews()).orElse(0L) + 1);

        Property updated = propertyRepository.save(property);

        return mapToDTO(updated);
    }

    @Override
    @AuditLoggable(action = "UPDATE", module = "PROPERTY")
    public PropertyResponse updateProperty(Long id, PropertyRequest request) {

        Property property = propertyRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Property not found"));

        property.setTitle(request.getTitle());
        property.setDescription(request.getDescription());
        property.setPropertyType(request.getPropertyType());
        property.setListingType(request.getListingType());
        property.setBhk(request.getBhk());
        property.setAreaSqft(request.getAreaSqft());
        property.setPrice(request.getPrice());
        property.setCity(request.getCity());
        property.setLocality(request.getLocality());
        property.setLatitude(request.getLatitude());
        property.setLongitude(request.getLongitude());
        property.setFurnishing(request.getFurnishing());
        property.setPossessionStatus(request.getPossessionStatus());

        return mapToDTO(propertyRepository.save(property));
    }

    @AuditLoggable(action = "DELETE", module = "PROPERTY")
    public void deleteProperty(Long id) {

        Property property = propertyRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Property not found"));

        if (Boolean.TRUE.equals(property.getIsDeleted())) {
            throw new ResourceNotFoundException("Property not found");
        }

        property.setIsDeleted(true);
        propertyRepository.save(property);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<PropertyResponse> getAllProperties(Pageable pageable) {

        return propertyRepository.findAllByIsDeletedFalse(pageable)
                .map(this::mapToDTO);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<PropertyResponse> searchProperties(
            String city,
            Double minPrice,
            Double maxPrice,
            String listingType,
            String propertyType,
            Integer bhk,
            String furnishing,
            String possessionStatus,
            Pageable pageable
    ) {
        String normalizedListingType =
                (listingType == null || listingType.isBlank()) ? null : listingType.trim().toUpperCase();

        if ("BUY".equals(normalizedListingType)) {
            normalizedListingType = "SALE";
        }

        String normalizedPropertyType =
                (propertyType == null || propertyType.isBlank()) ? null : propertyType.trim().toUpperCase();

        if ("COMMERCIAL".equals(normalizedListingType)) {
            normalizedListingType = null;
            normalizedPropertyType = "COMMERCIAL";
        }

        String normalizedFurnishing =
                (furnishing == null || furnishing.isBlank()) ? null : furnishing.trim();

        String normalizedPossessionStatus =
                (possessionStatus == null || possessionStatus.isBlank()) ? null : possessionStatus.trim();

        return propertyRepository
                .searchProperties(
                        (city == null || city.isBlank()) ? null : city.trim(),
                        minPrice,
                        maxPrice,
                        normalizedListingType,
                        normalizedPropertyType,
                        bhk,
                        normalizedFurnishing,
                        normalizedPossessionStatus,
                        publicStatuses(),
                        pageable
                )
                .map(this::mapToDTO);
    }

    @Override
    @Transactional(readOnly = true)
    public List<PropertyResponse> getApprovedProperties() {
        return propertyRepository.findByStatusInAndIsDeletedFalse(publicStatuses())
                .stream()
                .map(this::mapToDTO)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<PropertyResponse> getAllPropertiesForAdmin() {
        return propertyRepository.findAll()
                .stream()
                .map(this::mapToDTO)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<PropertyResponse> getFeaturedProperties() {
        return propertyRepository
                .findTop6ByStatusAndIsDeletedFalseOrderByPriceDesc(PropertyStatus.APPROVED)
                .stream()
                .map(this::mapToDTO)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<PropertyResponse> getNewProjects() {
        return propertyRepository
                .findTop10ByStatusAndIsDeletedFalseOrderByCreatedAtDesc(PropertyStatus.APPROVED)
                .stream()
                .map(this::mapToDTO)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<PropertyResponse> getSimilarProperties(Long id) {

        Property property = propertyRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Property not found"));

        return propertyRepository
                .findTop6ByCityAndStatusAndIsDeletedFalse(property.getCity(), PropertyStatus.PUBLISHED)
                .stream()
                .map(this::mapToDTO)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public Map<String, Long> countPropertiesByType() {

        Map<String, Long> map = new HashMap<>();

        for (Property p : propertyRepository.findByStatus(PropertyStatus.PUBLISHED)) {
            map.put(p.getPropertyType(),
                    map.getOrDefault(p.getPropertyType(), 0L) + 1);
        }

        return map;
    }

    @Override
    @Transactional(readOnly = true)
    public List<Map<String, Object>> getPropertiesForMap() {

        List<Map<String, Object>> result = new ArrayList<>();

        for (Property p : propertyRepository.findByStatus(PropertyStatus.PUBLISHED)) {

            Map<String, Object> m = new HashMap<>();
            m.put("id", p.getId());
            m.put("price", p.getPrice());
            m.put("city", p.getCity());
            m.put("lat", p.getLatitude());
            m.put("lng", p.getLongitude());

            result.add(m);
        }

        return result;
    }

    @Override
    @Transactional(readOnly = true)
    public PropertyPreviewDTO getPropertyPreview(Long id) {

        Property p = propertyRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Property not found"));

        PropertyPreviewDTO dto = new PropertyPreviewDTO();
        dto.setId(p.getId());
        dto.setTitle(p.getTitle());
        dto.setCity(p.getCity());
        dto.setLocality(p.getLocality());
        dto.setPrice(p.getPrice());
        dto.setLatitude(p.getLatitude());
        dto.setLongitude(p.getLongitude());

        return dto;
    }

    @Override
    @Transactional(readOnly = true)
    public String getFloorPlan(Long id) {
        return propertyRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Property not found"))
                .getFloorPlanUrl();
    }

    @Override
    @Transactional(readOnly = true)
    public Long getPropertyViews(Long id) {
        return propertyRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Property not found"))
                .getViews();
    }

    private List<PropertyStatus> publicStatuses() {
        return List.of(
                PropertyStatus.PUBLISHED,
                PropertyStatus.APPROVED,
                PropertyStatus.ADMIN_APPROVED
        );
    }

    private PropertyResponse mapToDTO(Property p) {
        String baseUrl = ServletUriComponentsBuilder
                .fromCurrentContextPath()
                .build()
                .toUriString();

        List<String> finalImageUrls = Optional.ofNullable(p.getImageUrls())
                .orElse(Collections.emptyList())
                .stream()
                .map(img -> {
                    if (img == null || img.isBlank()) return null;
                    if (img.startsWith("http://") || img.startsWith("https://")) return img;
                    if (img.startsWith("/")) return baseUrl + img;
                    return baseUrl + "/" + img;
                })
                .filter(Objects::nonNull)
                .toList();

        return PropertyResponse.builder()
                .id(p.getId())
                .title(p.getTitle())
                .description(p.getDescription())
                .propertyType(p.getPropertyType())
                .listingType(p.getListingType())
                .bhk(p.getBhk())
                .areaSqft(p.getAreaSqft())
                .price(p.getPrice())
                .city(p.getCity())
                .locality(p.getLocality())
                .latitude(p.getLatitude())
                .longitude(p.getLongitude())
                .furnishing(p.getFurnishing())
                .possessionStatus(p.getPossessionStatus())
                .status(p.getStatus())
                .imageUrls(finalImageUrls)
                .sellerId(p.getOwner() != null ? p.getOwner().getId() : null)
                .sellerEmail(p.getOwner() != null ? p.getOwner().getEmail() : null)
                .assignedAgentId(p.getAssignedAgent() != null ? p.getAssignedAgent().getId() : null)
                .assignedAgentEmail(p.getAssignedAgent() != null ? p.getAssignedAgent().getEmail() : null)
                .agentRejectionReason(p.getAgentRejectionReason())
                .createdAt(p.getCreatedAt())
                .assignedAt(p.getAssignedAt())
                .agentActionAt(p.getAgentActionAt())
                .adminActionAt(p.getAdminActionAt())
                .build();
    }

    private PropertyResponse mapToResponse(Property property) {
        String baseUrl = ServletUriComponentsBuilder
                .fromCurrentContextPath()
                .build()
                .toUriString();

        List<String> finalImageUrls = Optional.ofNullable(property.getImageUrls())
                .orElse(Collections.emptyList())
                .stream()
                .map(img -> {
                    if (img == null || img.isBlank()) return null;
                    if (img.startsWith("http://") || img.startsWith("https://")) return img;
                    if (img.startsWith("/")) return baseUrl + img;
                    return baseUrl + "/" + img;
                })
                .filter(Objects::nonNull)
                .toList();

        return PropertyResponse.builder()
                .id(property.getId())
                .title(property.getTitle())
                .description(property.getDescription())
                .propertyType(property.getPropertyType())
                .listingType(property.getListingType())
                .bhk(property.getBhk())
                .areaSqft(property.getAreaSqft())
                .price(property.getPrice())
                .city(property.getCity())
                .locality(property.getLocality())
                .latitude(property.getLatitude())
                .longitude(property.getLongitude())
                .furnishing(property.getFurnishing())
                .possessionStatus(property.getPossessionStatus())
                .status(property.getStatus())
                .imageUrls(finalImageUrls)
                .sellerId(property.getOwner() != null ? property.getOwner().getId() : null)
                .sellerEmail(property.getOwner() != null ? property.getOwner().getEmail() : null)
                .assignedAgentId(property.getAssignedAgent() != null ? property.getAssignedAgent().getId() : null)
                .assignedAgentEmail(property.getAssignedAgent() != null ? property.getAssignedAgent().getEmail() : null)
                .agentRejectionReason(property.getAgentRejectionReason())
                .createdAt(property.getCreatedAt())
                .assignedAt(property.getAssignedAt())
                .agentActionAt(property.getAgentActionAt())
                .adminActionAt(property.getAdminActionAt())
                .build();
    }
}
