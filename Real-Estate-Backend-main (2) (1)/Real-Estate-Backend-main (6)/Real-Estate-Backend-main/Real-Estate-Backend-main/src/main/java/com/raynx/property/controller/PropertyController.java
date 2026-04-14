
package com.raynx.property.controller;

import com.raynx.common.enums.EventType;
import com.raynx.common.response.SuccessResponse;
import com.raynx.events.service.EventService;
import com.raynx.property.dto.PropertyPreviewDTO;
import com.raynx.property.dto.PropertyRequest;
import com.raynx.property.dto.PropertyResponse;
import com.raynx.property.entity.Property;
import com.raynx.property.service.PropertyService;

import com.raynx.upload.service.UploadService;
import lombok.RequiredArgsConstructor;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.MediaType;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.bind.annotation.RequestPart;

import com.raynx.analytics.service.SearchLogService;

import java.security.Principal;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/properties")
@RequiredArgsConstructor
public class PropertyController {

    private final PropertyService propertyService;
    private final UploadService uploadService;
    private final SearchLogService searchLogService;

    @Autowired
    private EventService eventService;

    private Long getUserIdFromPrincipal(Principal principal) {
        if (principal == null) return null;

        try {
            return Long.parseLong(principal.getName());
        } catch (Exception e) {
            return null;
        }
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public SuccessResponse<PropertyResponse> createProperty(
            @RequestPart("property") PropertyRequest request,
            @RequestPart(value = "image", required = false) MultipartFile[] image,
            Authentication authentication
    ) {

        List<MultipartFile> imageList = (image == null || image.length == 0)
                ? List.of()
                : Arrays.asList(image);

        PropertyResponse response =
                propertyService.createProperty(request, imageList, authentication.getName());

        return SuccessResponse.of("Property created successfully", response);
    }

    @PutMapping("/{id}")
    public SuccessResponse<PropertyResponse> updateProperty(
            @PathVariable Long id,
            @RequestBody PropertyRequest request) {

        return SuccessResponse.of(
                "Property updated successfully",
                propertyService.updateProperty(id, request)
        );
    }

    @GetMapping("/{id}")
    public SuccessResponse<PropertyResponse> getProperty(@PathVariable Long id) {

        return SuccessResponse.of(
                "Property fetched successfully",
                propertyService.getProperty(id)
        );
    }

    @DeleteMapping("/{id}")
    public SuccessResponse<String> deleteProperty(@PathVariable Long id) {

        propertyService.deleteProperty(id);

        return SuccessResponse.of("Property deleted successfully", null);
    }

    @GetMapping
    public SuccessResponse<Page<PropertyResponse>> getAllProperties(Pageable pageable) {

        return SuccessResponse.of(
                "Properties fetched successfully",
                propertyService.getAllProperties(pageable)
        );
    }

    @GetMapping("/search")
    public SuccessResponse<Page<PropertyResponse>> searchProperties(
            @RequestParam(required = false) String city,
            @RequestParam(required = false) Double minPrice,
            @RequestParam(required = false) Double maxPrice,
            @RequestParam(required = false) String listingType,
            @RequestParam(required = false) String propertyType,
            @RequestParam(required = false) Integer bhk,
            @RequestParam(required = false) String furnishing,
            @RequestParam(required = false) String possessionStatus,
            Pageable pageable,
            Principal principal
    ) {

        Long userId = getUserIdFromPrincipal(principal);

        // 🔥 LOG SEARCH (THIS IS THE MAGIC)
        searchLogService.logSearch(
                userId,
                0.0, // for now (later frontend will send real lat/lng)
                0.0,
                "city=" + city +
                        ", bhk=" + bhk +
                        ", type=" + propertyType +
                        ", listing=" + listingType
        );

        return SuccessResponse.of(
                "Search results fetched",
                propertyService.searchProperties(
                        city,
                        minPrice,
                        maxPrice,
                        listingType,
                        propertyType,
                        bhk,
                        furnishing,
                        possessionStatus,
                        pageable
                )
        );
    }
    @GetMapping("/approved")
    public SuccessResponse<List<PropertyResponse>> getApprovedProperties() {

        return SuccessResponse.of(
                "Approved properties fetched",
                propertyService.getApprovedProperties()
        );
    }

    @GetMapping("/featured")
    public SuccessResponse<List<PropertyResponse>> getFeaturedProperties() {

        return SuccessResponse.of(
                "Featured properties fetched",
                propertyService.getFeaturedProperties()
        );
    }

    @GetMapping("/new-projects")
    public SuccessResponse<List<PropertyResponse>> getNewProjects() {

        return SuccessResponse.of(
                "New projects fetched",
                propertyService.getNewProjects()
        );
    }

    @GetMapping("/count-by-type")
    public SuccessResponse<Map<String, Long>> countByType() {

        return SuccessResponse.of(
                "Property count fetched",
                propertyService.countPropertiesByType()
        );
    }

    @GetMapping("/map")
    public SuccessResponse<List<Map<String, Object>>> getMap() {

        return SuccessResponse.of(
                "Map data fetched",
                propertyService.getPropertiesForMap()
        );
    }

    @GetMapping("/similar/{id}")
    public SuccessResponse<List<PropertyResponse>> getSimilar(@PathVariable Long id) {

        return SuccessResponse.of(
                "Similar properties fetched",
                propertyService.getSimilarProperties(id)
        );
    }

    @GetMapping("/{id}/preview")
    public SuccessResponse<PropertyPreviewDTO> preview(@PathVariable Long id) {

        return SuccessResponse.of(
                "Preview fetched",
                propertyService.getPropertyPreview(id)
        );
    }

    @GetMapping("/{id}/floor-plan")
    public SuccessResponse<String> floorPlan(@PathVariable Long id) {

        return SuccessResponse.of(
                "Floor plan fetched",
                propertyService.getFloorPlan(id)
        );
    }

    @GetMapping("/{id}/views")
    public SuccessResponse<Long> views(@PathVariable Long id) {

        return SuccessResponse.of(
                "Views fetched",
                propertyService.getPropertyViews(id)
        );
    }

    @GetMapping("/{id}")
    public Property getProperty(@PathVariable Long id, Principal principal) {

        Property property = propertyService.findById(id)
                .orElseThrow(() -> new RuntimeException("Property not found"));

        Long userId = getUserIdFromPrincipal(principal); // implement this

        eventService.trackEvent(
                userId,
                id,
                EventType.VIEW,
                "Viewed property"
        );

        return property;
    }
}
