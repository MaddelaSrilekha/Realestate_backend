package com.raynx.verification.service;

import com.raynx.verification.entity.Verification;
import com.raynx.property.entity.Property;

import java.util.List;

public interface VerificationService {

    Verification submitForVerification(Long propertyId, String submittedBy);

    List<Verification> getPendingQueue();

    Verification approveVerification(String verificationId);

    Verification rejectVerification(String verificationId, String reason);

    Verification getStatus(String verificationId);
    List<Property> getPendingProperties();
}