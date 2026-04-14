package com.raynx.ecosystem.service;

import com.raynx.ecosystem.dto.InteriorRequestDTO;

import java.util.Map;

public interface InteriorService {

    Map<String, Object> requestInterior(Long userId, InteriorRequestDTO request);

    Map<String, Object> getInteriorRequest(Long requestId);

}