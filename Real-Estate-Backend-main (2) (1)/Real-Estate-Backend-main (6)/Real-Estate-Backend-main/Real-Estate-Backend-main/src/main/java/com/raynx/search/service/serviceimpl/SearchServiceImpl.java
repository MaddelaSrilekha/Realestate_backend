package com.raynx.search.service.serviceimpl;

import com.raynx.common.enums.PropertyStatus;
import com.raynx.property.entity.Property;
import com.raynx.property.repository.PropertyRepository;
import com.raynx.search.dto.SaveSearchRequest;
import com.raynx.search.dto.SearchResultDTO;
import com.raynx.search.entity.SearchHistory;
import com.raynx.search.repository.SearchRepository;
import com.raynx.search.service.SearchService;

import lombok.RequiredArgsConstructor;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
@RequiredArgsConstructor
public class SearchServiceImpl implements SearchService {

    private final PropertyRepository propertyRepository;
    private final SearchRepository searchRepository;

    private final Map<Long, List<Long>> shortlistMap = new HashMap<>();

    @Override
    public Page<SearchResultDTO> search(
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

        Page<Property> properties = propertyRepository.searchProperties(
                (city == null || city.isBlank()) ? null : city.trim(),
                minPrice,
                maxPrice,
                normalizedListingType,
                normalizedPropertyType,
                bhk,
                normalizedFurnishing,
                normalizedPossessionStatus,
                List.of(
                        PropertyStatus.PUBLISHED,
                        PropertyStatus.APPROVED,
                        PropertyStatus.ADMIN_APPROVED
                ),
                pageable
        );

        return properties.map(property -> {
            SearchResultDTO dto = new SearchResultDTO();
            dto.setId(property.getId());
            dto.setTitle(property.getTitle());
            dto.setCity(property.getCity());
            dto.setLocality(property.getLocality());
            dto.setPrice(property.getPrice());
            dto.setPropertyType(property.getPropertyType());
            return dto;
        });
    }

    @Override
    public List<String> getPopularSearches() {
        return searchRepository.findAll()
                .stream()
                .map(SearchHistory::getQuery)
                .distinct()
                .limit(10)
                .toList();
    }

    @Override
    public SearchHistory saveSearch(Long userId, SaveSearchRequest request) {

        Optional<SearchHistory> existing =
                searchRepository.findByUserIdAndQuery(userId, request.getQuery());

        if (existing.isPresent()) {
            return existing.get();
        }

        SearchHistory search = SearchHistory.builder()
                .userId(userId)
                .query(request.getQuery())
                .build();

        return searchRepository.save(search);
    }

    @Override
    public Page<SearchHistory> getSavedSearches(Long userId, Pageable pageable) {
        return searchRepository.findByUserId(userId, pageable);
    }

    @Override
    public void deleteSavedSearch(Long id) {
        searchRepository.deleteById(id);
    }

    @Override
    public List<String> getSuggestions(String query) {
        return propertyRepository
                .findTop5ByCityContainingIgnoreCase(query)
                .stream()
                .map(Property::getCity)
                .distinct()
                .toList();
    }

    @Override
    public List<Long> getShortlistedProperties(Long userId) {
        return shortlistMap.getOrDefault(userId, new ArrayList<>());
    }

    @Override
    public String addToShortlist(Long userId, Long propertyId) {
        shortlistMap
                .computeIfAbsent(userId, k -> new ArrayList<>())
                .add(propertyId);

        return "Property added to shortlist";
    }

    @Override
    public String removeFromShortlist(Long userId, Long propertyId) {

        List<Long> shortlist = shortlistMap.get(userId);

        if (shortlist != null) {
            shortlist.remove(propertyId);
        }

        return "Property removed from shortlist";
    }
}