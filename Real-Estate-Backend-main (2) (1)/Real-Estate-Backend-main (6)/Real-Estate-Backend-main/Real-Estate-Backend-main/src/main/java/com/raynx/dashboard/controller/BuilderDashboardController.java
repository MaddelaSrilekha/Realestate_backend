package com.raynx.dashboard.controller;

import com.raynx.property.dto.ProjectResponse;
import lombok.RequiredArgsConstructor;
import org.apache.tomcat.util.net.openssl.ciphers.Authentication;
import org.springframework.web.bind.annotation.*;

import com.raynx.dashboard.dto.BuilderDashboardDTO;
import com.raynx.dashboard.service.BuilderDashboardService;

import java.util.List;

@RestController
@RequestMapping("/api/builder")
@RequiredArgsConstructor
public class BuilderDashboardController {

    private final BuilderDashboardService builderDashboardService;

    @GetMapping("/dashboard")
    public BuilderDashboardDTO dashboard(@RequestParam String builderId) {
        return builderDashboardService.getDashboard(builderId);
    }

    /*@GetMapping("/my-projects")
    public List<ProjectResponse> myProjects(Authentication auth) {
        return builderDashboardService.getMyProjects(auth.getName());
    }*/

    @GetMapping("/transactions")
    public long getTransactions(@RequestParam String builderId) {
        return builderDashboardService.getTransactions(builderId);
    }

    @GetMapping("/leads")
    public long getLeads(@RequestParam String builderId) {
        return builderDashboardService.getLeads(builderId);
    }

}
