package com.raynx.payment.controller;

import com.raynx.payment.dto.PaymentRequest;
import com.raynx.payment.dto.PaymentResponse;
import com.raynx.payment.service.PaymentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/payments")
@RequiredArgsConstructor
public class PaymentController {

    private final PaymentService paymentService;

    @PostMapping("/initiate")
    public PaymentResponse initiatePayment(@Valid @RequestBody PaymentRequest request) {

        return paymentService.initiatePayment(request);
    }

    @PostMapping("/webhook")
    public String paymentWebhook(@RequestBody String payload) {

        return paymentService.handleWebhook(payload);
    }
}
