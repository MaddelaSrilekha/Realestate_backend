package com.raynx.ecosystem.service.serviceimpl;

import com.raynx.ecosystem.dto.LoanApplicationRequest;
import com.raynx.ecosystem.service.LoanService;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@Service
public class LoanServiceImpl implements LoanService {

    @Override
    public Map<String, Object> applyLoan(Long userId, LoanApplicationRequest request) {

        Map<String, Object> response = new HashMap<>();

        response.put("applicationId", UUID.randomUUID().toString());
        response.put("status", "PENDING");
        response.put("message", "Loan application submitted");

        return response;
    }

    @Override
    public Map<String, Object> getLoanApplication(Long applicationId) {

        Map<String, Object> response = new HashMap<>();

        response.put("applicationId", applicationId);
        response.put("status", "UNDER_REVIEW");

        return response;
    }
}