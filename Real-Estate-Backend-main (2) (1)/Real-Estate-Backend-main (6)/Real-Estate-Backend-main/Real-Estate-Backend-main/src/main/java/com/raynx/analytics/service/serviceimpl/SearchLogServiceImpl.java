package com.raynx.analytics.service.serviceimpl;



import com.raynx.analytics.entity.SearchLog;
import com.raynx.analytics.repository.SearchLogRepository;
import com.raynx.analytics.service.SearchLogService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class SearchLogServiceImpl implements SearchLogService {

    private final SearchLogRepository searchLogRepository;

    @Override
    public void logSearch(Long userId, Double lat, Double lng, String filters) {

        SearchLog log = SearchLog.builder()
                .userId(userId)
                .latitude(lat)
                .longitude(lng)
                .filters(filters)
                .build();

        searchLogRepository.save(log);
    }
}