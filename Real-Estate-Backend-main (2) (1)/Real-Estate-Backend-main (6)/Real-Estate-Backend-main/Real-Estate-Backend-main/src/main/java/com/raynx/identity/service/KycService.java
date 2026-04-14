package com.raynx.identity.service;

import com.raynx.identity.entity.KycRecord;

import java.util.List;

public interface KycService {

    void uploadKyc(String email, List<String> documentUrls,
                   String aadhaar, String pan);

    String getKycStatus(String email);

    void reviewKyc(Long id, String status);

    List<KycRecord> getPendingKycs();

    List<String> getKycDocuments(String email);

    List<KycRecord> getKycHistory(String email);
}