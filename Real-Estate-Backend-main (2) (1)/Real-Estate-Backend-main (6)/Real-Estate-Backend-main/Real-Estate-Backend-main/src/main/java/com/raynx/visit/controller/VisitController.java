package com.raynx.visit.controller;

import com.raynx.user.entity.User;
import com.raynx.user.repository.UserRepository;
import com.raynx.visit.dto.CreateVisitRequest;
import com.raynx.visit.entity.Visit;
import com.raynx.visit.service.VisitService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/visits")
@RequiredArgsConstructor
public class VisitController {

    private final VisitService visitService;
    private final UserRepository userRepository;
    @GetMapping
    public List<Visit> getMyVisits(Authentication auth) {

        String email = auth.getName();

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        Long buyerId = user.getId();

        return visitService.getBuyerVisits(buyerId);
    }

    @PostMapping
    public Visit createVisit(@Valid @RequestBody CreateVisitRequest request,
                             Authentication auth) {

        String email = auth.getName();

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        Long buyerId = user.getId();

        return visitService.scheduleVisit(request, buyerId);
    }
    @GetMapping("/agent")
    public List<Visit> getAgentVisits(@RequestParam Long agentId) {

        return visitService.getAgentVisits(agentId);
    }

    @GetMapping("/{id}")
    public Visit getVisit(@PathVariable Long id) {

        return visitService.getVisit(id);
    }

    @PutMapping("/{id}")
    public Visit updateVisit(@PathVariable Long id,
                             @RequestBody CreateVisitRequest request) {

        return visitService.updateVisit(id, request);
    }

    @PutMapping("/{id}/cancel")
    public Visit cancelVisit(@PathVariable Long id) {

        return visitService.cancelVisit(id);
    }

    @PutMapping("/{id}/confirm")
    public Visit confirmVisit(@PathVariable Long id) {

        return visitService.confirmVisit(id);
    }
}