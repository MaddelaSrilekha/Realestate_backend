package com.raynx.ecosystem.controller;

import com.raynx.ecosystem.service.PartnerService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/services")
public class PartnerServiceController {

    private final PartnerService partnerService;

    @GetMapping("/partners")
    public List<Map<String, Object>> getPartners() {

        return partnerService.getPartners();
    }
}