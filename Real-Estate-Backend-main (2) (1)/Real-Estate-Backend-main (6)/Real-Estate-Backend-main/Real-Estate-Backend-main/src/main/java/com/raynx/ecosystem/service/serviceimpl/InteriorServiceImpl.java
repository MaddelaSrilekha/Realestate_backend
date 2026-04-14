package com.raynx.ecosystem.service.serviceimpl;

import com.raynx.ecosystem.dto.InteriorRequestDTO;
import com.raynx.ecosystem.service.InteriorService;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@Service
public class InteriorServiceImpl implements InteriorService {

    @Override
    public Map<String, Object> requestInterior(Long userId, InteriorRequestDTO request) {

        Map<String, Object> response = new HashMap<>();

        response.put("requestId", UUID.randomUUID().toString());
        response.put("status", "REQUESTED");

        return response;
    }

    @Override
    public Map<String, Object> getInteriorRequest(Long requestId) {

        Map<String, Object> response = new HashMap<>();

        response.put("requestId", requestId);
        response.put("status", "ASSIGNED_DESIGNER");

        return response;
    }
}