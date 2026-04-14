
package com.raynx.search.controller;

import com.raynx.search.dto.SaveSearchRequest;
import com.raynx.search.dto.SearchResultDTO;
import com.raynx.search.entity.SearchHistory;
import com.raynx.search.service.SearchService;
import com.raynx.user.entity.User;
import com.raynx.user.repository.UserRepository;

import lombok.RequiredArgsConstructor;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/search")
@RequiredArgsConstructor
public class SearchController {

    private final SearchService searchService;
    private final UserRepository userRepository;

    @GetMapping
    public Page<SearchResultDTO> search(
            @RequestParam(required = false) String city,
            @RequestParam(required = false) Double minPrice,
            @RequestParam(required = false) Double maxPrice,
            @RequestParam(required = false) String listingType,
            @RequestParam(required = false) String propertyType,
            @RequestParam(required = false) Integer bhk,
            @RequestParam(required = false) String furnishing,
            @RequestParam(required = false) String possessionStatus,
            Pageable pageable
    ) {
        return searchService.search(
                city,
                minPrice,
                maxPrice,
                listingType,
                propertyType,
                bhk,
                furnishing,
                possessionStatus,
                pageable
        );
    }

    @GetMapping("/popular")
    public List<String> popularSearches() {
        return searchService.getPopularSearches();
    }

    @PostMapping("/save")
    public SearchHistory saveSearch(@RequestBody SaveSearchRequest request,
                                    Authentication auth) {

        String email = auth.getName();

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        return searchService.saveSearch(user.getId(), request);
    }

    @GetMapping("/saved")
    public Page<SearchHistory> savedSearches(Authentication auth, Pageable pageable) {

        String email = auth.getName();

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        return searchService.getSavedSearches(user.getId(), pageable);
    }

    @DeleteMapping("/saved/{id}")
    public String deleteSaved(@PathVariable Long id) {
        searchService.deleteSavedSearch(id);
        return "Search deleted successfully";
    }

    @GetMapping("/suggestions")
    public List<String> suggestions(@RequestParam String query) {
        return searchService.getSuggestions(query);
    }

    @GetMapping("/shortlist")
    public List<Long> getShortlist(Authentication auth) {

        String email = auth.getName();

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        return searchService.getShortlistedProperties(user.getId());
    }

    @PostMapping("/shortlist/{propertyId}")
    public String addShortlist(@PathVariable Long propertyId,
                               Authentication auth) {

        String email = auth.getName();

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        return searchService.addToShortlist(user.getId(), propertyId);
    }

    @DeleteMapping("/shortlist/{propertyId}")
    public String removeShortlist(@PathVariable Long propertyId,
                                  Authentication auth) {

        String email = auth.getName();

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        return searchService.removeFromShortlist(user.getId(), propertyId);
    }
}