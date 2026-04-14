package com.raynx.ecosystem.service;

import com.raynx.ecosystem.dto.LoanApplicationRequest;

import java.util.Map;

public interface LoanService {

    Map<String, Object> applyLoan(Long userId, LoanApplicationRequest request);

    Map<String, Object> getLoanApplication(Long applicationId);

}