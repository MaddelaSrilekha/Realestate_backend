package com.raynx.dispute.controller;

import com.raynx.dispute.dto.ResolveDisputeRequest;
import com.raynx.dispute.entity.Dispute;
import com.raynx.dispute.service.DisputeService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.Value;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin/disputes")
@RequiredArgsConstructor
@PreAuthorize("hasAnyRole('ADMIN','SUPER_ADMIN')")
public class AdminDisputeController {

    private final DisputeService disputeService;

    // GET /api/admin/disputes
    @GetMapping
    public List<Dispute> getAllDisputes() {
        return disputeService.getAllDisputesForAdmin();
    }

    // POST /api/admin/disputes/{id}/resolve
    @PostMapping("/{id}/resolve")
    public Dispute resolveDispute(@PathVariable Long id,
                                  @Valid @RequestBody ResolveDisputeRequest request) {

        return disputeService.resolveDispute(id, request);
    }
}