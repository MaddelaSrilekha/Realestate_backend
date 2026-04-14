package com.raynx.ecosystem.controller;

import com.raynx.ecosystem.dto.LoanApplicationRequest;
import com.raynx.ecosystem.service.LoanService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api")
public class LoanController {

    private final LoanService loanService;

    @PostMapping("/loans/apply")
    public Map<String, Object> applyLoan(@Valid @RequestBody LoanApplicationRequest request,
                                         Authentication auth) {

        Long userId = Long.parseLong(auth.getName());

        return loanService.applyLoan(userId, request);
    }

    @GetMapping("/loans/{applicationId}")
    public Map<String, Object> getLoan(@PathVariable Long applicationId) {

        return loanService.getLoanApplication(applicationId);
    }
}