package com.raynx.dashboard.controller;

import com.raynx.dashboard.dto.AgentDashboardDTO;
import com.raynx.dashboard.dto.BuilderDashboardDTO;
import com.raynx.dashboard.service.AgentDashboardService;
import com.raynx.property.dto.PropertyResponse;
import com.raynx.property.entity.Property;
import com.raynx.user.entity.User;
import com.raynx.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/agent")
@RequiredArgsConstructor
public class AgentDashboardController {

    private final AgentDashboardService agentDashboardService;
    private final UserRepository userRepository;

    //  Dashboard (use auth, not request param)
    @GetMapping("/dashboard")
    public AgentDashboardDTO dashboard(Authentication authentication) {

        String email = authentication.getName();

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        return agentDashboardService.getDashboard(user.getId());
    }

    //  Approve (with agent validation)
    @PostMapping("/approve/{propertyId}")
    public String approve(@PathVariable Long propertyId,
                          Authentication authentication) {

        Long agentId = getAgentId(authentication);
        agentDashboardService.approveProperty(propertyId, agentId);

        return "Property approved by agent";
    }

    // Reject (with agent validation)
    @PostMapping("/reject/{propertyId}")
    public String reject(@PathVariable Long propertyId,
                         @RequestParam String reason,
                         Authentication authentication) {

        Long agentId = getAgentId(authentication);
        agentDashboardService.rejectProperty(propertyId, agentId, reason);

        return "Property rejected with reason";
    }

    // ONLY ACTIVE QUEUE
    @GetMapping("/my-properties")
    public List<PropertyResponse> getMyProperties(Authentication authentication) {

        Long agentId = getAgentId(authentication);
        return agentDashboardService.getMyAssignedProperties(agentId);
    }

    // 🔹 helper
    private Long getAgentId(Authentication authentication) {
        String email = authentication.getName();

        return userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"))
                .getId();
    }
}