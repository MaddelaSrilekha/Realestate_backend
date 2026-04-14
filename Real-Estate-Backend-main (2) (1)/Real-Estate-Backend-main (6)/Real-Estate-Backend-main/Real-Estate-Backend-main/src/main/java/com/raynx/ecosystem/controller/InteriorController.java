package com.raynx.ecosystem.controller;

import com.raynx.ecosystem.dto.InteriorRequestDTO;
import com.raynx.ecosystem.service.InteriorService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/interior")
public class InteriorController {

    private final InteriorService interiorService;

    @PostMapping("/request")
    public Map<String, Object> requestInterior(@Valid @RequestBody InteriorRequestDTO request,
                                               Authentication auth) {

        Long userId = Long.parseLong(auth.getName());

        return interiorService.requestInterior(userId, request);
    }

    @GetMapping("/{requestId}")
    public Map<String, Object> getInterior(@PathVariable Long requestId) {

        return interiorService.getInteriorRequest(requestId);
    }
}