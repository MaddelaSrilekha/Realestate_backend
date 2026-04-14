package com.raynx.search.repository;

import com.raynx.search.entity.SearchHistory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface SearchRepository extends JpaRepository<SearchHistory, Long> {

    List<SearchHistory> findByUserId(Long userId);

    //  PAGINATION
    Page<SearchHistory> findByUserId(Long userId, Pageable pageable);

    //  RECENT SEARCHES
    List<SearchHistory> findTop5ByUserIdOrderByCreatedAtDesc(Long userId);

    Optional<SearchHistory> findByUserIdAndQuery(Long userId, String query);
}