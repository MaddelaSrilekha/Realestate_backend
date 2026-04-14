package com.raynx.payment.service.serviceimpl;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.raynx.payment.dto.PaymentRequest;
import com.raynx.payment.dto.PaymentResponse;
import com.raynx.payment.entity.Payment;
import com.raynx.payment.repository.PaymentRepository;
import com.raynx.payment.service.PaymentService;
import com.raynx.transaction.entity.Transaction;
import com.raynx.transaction.entity.TransactionMilestone;
import com.raynx.transaction.repository.TransactionMilestoneRepository;
import com.raynx.transaction.service.TransactionService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import com.raynx.transaction.repository.TransactionRepository;

import java.util.Map;
import java.util.UUID;


@Service
@RequiredArgsConstructor
public class PaymentServiceImpl implements PaymentService {

    private final PaymentRepository paymentRepository;
    private final TransactionRepository transactionRepository;
    private final TransactionMilestoneRepository milestoneRepository;
    private final TransactionService transactionService;

    @Transactional
    @Override
    public PaymentResponse initiatePayment(PaymentRequest request) {

        Transaction transaction = transactionRepository.findById(request.getTransactionId())
                .orElseThrow(() -> new RuntimeException("Transaction not found"));

        TransactionMilestone milestone = milestoneRepository
                .findByIdAndTransactionId(request.getMilestoneId(), request.getTransactionId())
                .orElseThrow(() -> new RuntimeException("Milestone not found for this transaction"));

        String paymentId = UUID.randomUUID().toString();

        Payment payment = new Payment();
        payment.setPaymentId(paymentId);
        payment.setAmount(request.getAmount());
        payment.setCurrency(request.getCurrency());
        payment.setStatus("INITIATED");
        payment.setPaymentMethod(request.getPaymentMethod());
        payment.setTransaction(transaction);
        payment.setMilestone(milestone);
        System.out.println("Transaction: " + transaction);
        System.out.println("Milestone: " + milestone);
        System.out.println("Amount: " + request.getAmount());

        paymentRepository.save(payment);

        return new PaymentResponse(paymentId, "INITIATED", "Payment started");
    }
    @Override
    @Transactional
    public String handleWebhook(String payload) {

        try {
            //  Parse JSON payload
            ObjectMapper objectMapper = new ObjectMapper();

            Map<String, Object> data = objectMapper.readValue(payload, Map.class);

            String paymentId = (String) data.get("paymentId");
            String status = (String) data.get("status");

            // Debug (optional)
            System.out.println("Webhook received:");
            System.out.println("PaymentId: " + paymentId);
            System.out.println("Status: " + status);

            //  Fetch payment
            Payment payment = paymentRepository.findByPaymentId(paymentId)
                    .orElseThrow(() -> new RuntimeException("Payment not found"));

            //  Update payment status
            payment.setStatus(status);
            paymentRepository.save(payment);

            // Call transaction module
            transactionService.handlePaymentWebhook(
                    payment.getTransaction().getId(),
                    payment.getMilestone().getId(),
                    status
            );

            return "Webhook processed successfully";

        } catch (Exception e) {
            e.printStackTrace();
            throw new RuntimeException("Webhook processing failed: " + e.getMessage());
        }
    }
}
