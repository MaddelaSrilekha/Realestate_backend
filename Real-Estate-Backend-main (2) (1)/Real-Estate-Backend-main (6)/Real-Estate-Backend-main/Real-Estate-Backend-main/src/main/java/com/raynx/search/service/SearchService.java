
package com.raynx.search.service;

import com.raynx.search.dto.SaveSearchRequest;
import com.raynx.search.dto.SearchResultDTO;
import com.raynx.search.entity.SearchHistory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface SearchService {

    // ADVANCED SEARCH + PAGINATION
    Page<SearchResultDTO> search(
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

    List<String> getPopularSearches();

    SearchHistory saveSearch(Long userId, SaveSearchRequest request);

    // PAGINATED HISTORY
    Page<SearchHistory> getSavedSearches(Long userId, Pageable pageable);

    void deleteSavedSearch(Long id);

    List<String> getSuggestions(String query);

    // SHORTLIST
    List<Long> getShortlistedProperties(Long userId);

    String addToShortlist(Long userId, Long propertyId);

    String removeFromShortlist(Long userId, Long propertyId);
}