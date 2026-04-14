package com.raynx.ecosystem.service.serviceimpl;

import com.raynx.ecosystem.service.PartnerService;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
public class PartnerServiceImpl implements PartnerService {

    @Override
    public List<Map<String, Object>> getPartners() {

        return List.of(
                Map.of("name", "HDFC Bank", "service", "Home Loan"),
                Map.of("name", "Urban Interiors", "service", "Interior Design"),
                Map.of("name", "LIC Housing", "service", "Mortgage Loan")
        );
    }
}