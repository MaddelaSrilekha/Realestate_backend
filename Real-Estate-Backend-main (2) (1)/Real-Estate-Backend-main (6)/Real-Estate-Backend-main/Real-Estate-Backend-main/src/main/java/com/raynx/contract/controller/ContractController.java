package com.raynx.contract.controller;

import com.raynx.contract.dto.ContractResponseDto;
import com.raynx.contract.dto.SignContractRequest;
import com.raynx.contract.entity.Contract;
import com.raynx.contract.service.ContractService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import org.springframework.security.core.Authentication;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/contracts")
@RequiredArgsConstructor
public class ContractController {

    private final ContractService contractService;
    @GetMapping("/{transactionId}")
    public ContractResponseDto getContract(
            @PathVariable Long transactionId,
            Authentication authentication) {

        return contractService.getContract(transactionId);
    }
    // Sign contract
    @PostMapping("/sign")
    public ContractResponseDto signContract(
            @Valid @RequestBody SignContractRequest request,
            Authentication authentication) {

        String userEmail = (String) authentication.getPrincipal();

        return contractService.signContract(request, userEmail);
    }

    //  Download contract PDF
    @GetMapping("/{transactionId}/download")
    public ResponseEntity<byte[]> downloadContract(@PathVariable Long transactionId) {

        byte[] pdf = contractService.downloadContractPdf(transactionId);

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=contract.pdf")
                .contentType(MediaType.APPLICATION_PDF)
                .body(pdf);
    }
}