package com.raynx.payment.service;

import com.raynx.payment.dto.PaymentRequest;
import com.raynx.payment.dto.PaymentResponse;

public interface PaymentService {

    PaymentResponse initiatePayment(PaymentRequest request);

    String handleWebhook(String payload);

}