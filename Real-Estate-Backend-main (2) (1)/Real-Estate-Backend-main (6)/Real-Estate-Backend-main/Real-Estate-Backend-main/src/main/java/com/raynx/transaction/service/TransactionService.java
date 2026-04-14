package com.raynx.transaction.service;

import com.raynx.transaction.entity.Transaction;
import com.raynx.transaction.entity.TransactionMilestone;

import java.util.List;
import java.util.Map;

public interface TransactionService {

    // =========================
    // 🚀 TRANSACTION FLOW
    // =========================

    Transaction initiateTransaction(Long propertyId, String buyerEmail);

    Transaction getTransaction(Long id);

    Transaction cancelTransaction(Long transactionId);

    List<Transaction> getAllTransactionsForAdmin();


    // =========================
    // 💰 MILESTONE FLOW
    // =========================

    TransactionMilestone addMilestone(Long transactionId,
                                      String milestoneName,
                                      Double amount);

    List<TransactionMilestone> getMilestones(Long transactionId);

    TransactionMilestone updateMilestoneStatus(Long transactionId,
                                               Long milestoneId,
                                               String status);

    void handlePaymentWebhook(Long transactionId,
                              Long milestoneId,
                              String paymentStatus);


    // =========================
    // 📊 TIMELINE & CONTRACT
    // =========================

    List<Map<String, Object>> getTransactionTimeline(Long transactionId);

    Map<String, Object> getContractDetails(Long transactionId);


    // =========================
    // 📈 DASHBOARDS (NEW 🔥)
    // =========================

    // 🏢 Builder Dashboard
    Map<String, Object> getBuilderDashboard(String builderEmail);

    // 🏠 Seller Dashboard (Resale)
    Map<String, Object> getSellerDashboard(String sellerEmail);

    // 👤 Buyer Dashboard
    Map<String, Object> getBuyerDashboard(String buyerEmail);
}