package com.raynx.transaction.service.serviceimpl;

import com.raynx.audit.aop.AuditLoggable;
import com.raynx.common.enums.MilestoneStatus;
import com.raynx.common.enums.TransactionStatus;
import com.raynx.common.exception.ResourceNotFoundException;
import com.raynx.escrow.service.EscrowService; // 🔥 NEW IMPORT
import com.raynx.notification.service.NotificationService;
import com.raynx.property.entity.Property;
import com.raynx.property.repository.PropertyRepository;
import com.raynx.transaction.entity.Transaction;
import com.raynx.transaction.entity.TransactionMilestone;
import com.raynx.transaction.repository.TransactionMilestoneRepository;
import com.raynx.transaction.repository.TransactionRepository;
import com.raynx.transaction.service.TransactionService;
import com.raynx.user.entity.User;
import com.raynx.user.repository.UserRepository;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class TransactionServiceImpl implements TransactionService {

    private final TransactionRepository transactionRepository;
    private final TransactionMilestoneRepository milestoneRepository;
    private final PropertyRepository propertyRepository;
    private final UserRepository userRepository;
    private final NotificationService notificationService;
    private final EscrowService escrowService;

    // =========================
    // INITIATE TRANSACTION
    // =========================
    @Override
    @AuditLoggable(action = "TRANSACTION INITIATED", module = "TRANSACTION")
    public Transaction initiateTransaction(Long propertyId, String buyerEmail) {

        Property property = propertyRepository.findById(propertyId)
                .orElseThrow(() -> new ResourceNotFoundException("Property not found"));

        User buyer = userRepository.findByEmail(buyerEmail)
                .orElseThrow(() -> new ResourceNotFoundException("Buyer not found"));

        Transaction transaction = Transaction.builder()
                .property(property)
                .buyer(buyer)
                .totalAmount(property.getPrice())
                .paidAmount(0.0)
                .remainingAmount(property.getPrice())
                .status(TransactionStatus.INITIATED)
                .build();

        return transactionRepository.save(transaction);
    }

    // =========================
    // GET TRANSACTION
    // =========================
    @Override
    public Transaction getTransaction(Long id) {
        return transactionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Transaction not found"));
    }

    // =========================
    // ADD MILESTONE
    // =========================
    @Override
    @AuditLoggable(action = "MILESTONE ADDED", module = "TRANSACTION")
    public TransactionMilestone addMilestone(Long transactionId,
                                             String milestoneName,
                                             Double amount) {

        Transaction transaction = getTransaction(transactionId);

        double existingTotal = milestoneRepository
                .findByTransactionId(transactionId)
                .stream()
                .mapToDouble(TransactionMilestone::getAmount)
                .sum();

        if (existingTotal + amount > transaction.getTotalAmount()) {
            throw new RuntimeException("Milestones exceed total transaction amount");
        }

        TransactionMilestone milestone = TransactionMilestone.builder()
                .transaction(transaction)
                .milestoneName(milestoneName)
                .amount(amount)
                .status(MilestoneStatus.CREATED)
                .build();

        return milestoneRepository.save(milestone);
    }

    // =========================
    // HANDLE PAYMENT WEBHOOK
    // =========================
    @Override
    public void handlePaymentWebhook(Long transactionId,
                                     Long milestoneId,
                                     String paymentStatus) {

        Transaction transaction = getTransaction(transactionId);

        TransactionMilestone milestone = milestoneRepository.findById(milestoneId)
                .orElseThrow(() -> new ResourceNotFoundException("Milestone not found"));

        if (!milestone.getTransaction().getId().equals(transactionId)) {
            throw new ResourceNotFoundException("Milestone does not belong to this transaction");
        }

        double paidAmount = transaction.getPaidAmount() == null ? 0.0 : transaction.getPaidAmount();
        double totalAmount = transaction.getTotalAmount();

        if ("SUCCESS".equalsIgnoreCase(paymentStatus)) {

            if (milestone.getStatus() == MilestoneStatus.PAID) {
                throw new IllegalStateException("Milestone already paid");
            }

            if (paidAmount + milestone.getAmount() > totalAmount) {
                throw new IllegalStateException("Overpayment not allowed");
            }

            //  Update milestone
            milestone.setStatus(MilestoneStatus.PAID);
            milestoneRepository.save(milestone);

            // Update transaction
            double newPaid = paidAmount + milestone.getAmount();
            double remaining = totalAmount - newPaid;

            transaction.setPaidAmount(newPaid);
            transaction.setRemainingAmount(remaining);

            if (remaining == 0) {
                transaction.setStatus(TransactionStatus.PAYMENT_COMPLETED);
            } else {
                transaction.setStatus(TransactionStatus.PARTIALLY_PAID);
            }

            transactionRepository.save(transaction);

            //   CREATE ESCROW
            createOrUpdateEscrow(transaction, milestone.getAmount());

        } else {
            milestone.setStatus(MilestoneStatus.FAILED);
            milestoneRepository.save(milestone);
        }
    }

    // =========================
    //  ESCROW LOGIC
    // =========================
    private void createOrUpdateEscrow(Transaction transaction, Double amount) {

        // If escrow already exists → update amount
        if (escrowService.existsByTransactionId(transaction.getId())) {
            escrowService.addAmount(transaction.getId(), amount);
        } else {
            escrowService.createEscrow(transaction, amount);
        }
    }

    // =========================
    // CANCEL TRANSACTION
    // =========================
    @Override
    @AuditLoggable(action = "TRANSACTION CANCELLED", module = "TRANSACTION")
    public Transaction cancelTransaction(Long transactionId) {
        Transaction transaction = getTransaction(transactionId);
        transaction.setStatus(TransactionStatus.CANCELLED);
        return transactionRepository.save(transaction);
    }

    // =========================
    // GET MILESTONES
    // =========================
    @Override
    public List<TransactionMilestone> getMilestones(Long transactionId) {
        return milestoneRepository.findByTransactionId(transactionId);
    }

    // =========================
    // UPDATE MILESTONE
    // =========================
    @Override
    @AuditLoggable(action = "MILESTONE UPDATED", module = "TRANSACTION")
    public TransactionMilestone updateMilestoneStatus(Long transactionId,
                                                      Long milestoneId,
                                                      String status) {

        TransactionMilestone milestone = milestoneRepository.findById(milestoneId)
                .orElseThrow(() -> new ResourceNotFoundException("Milestone not found"));

        milestone.setStatus(MilestoneStatus.valueOf(status));

        return milestoneRepository.save(milestone);
    }

    // =========================
    // TIMELINE
    // =========================
    @Override
    public List<Map<String, Object>> getTransactionTimeline(Long transactionId) {

        Transaction transaction = getTransaction(transactionId);
        List<TransactionMilestone> milestones =
                milestoneRepository.findByTransactionId(transactionId);

        List<Map<String, Object>> timeline = new java.util.ArrayList<>();

        Map<String, Object> start = new java.util.HashMap<>();
        start.put("event", "Transaction Initiated");
        start.put("time", transaction.getCreatedAt());
        timeline.add(start);

        for (TransactionMilestone m : milestones) {
            Map<String, Object> step = new java.util.HashMap<>();
            step.put("milestone", m.getMilestoneName());
            step.put("amount", m.getAmount());
            step.put("status", m.getStatus());
            step.put("createdAt", m.getCreatedAt());
            timeline.add(step);
        }

        return timeline;
    }

    // =========================
    // CONTRACT
    // =========================
    @Override
    public Map<String, Object> getContractDetails(Long transactionId) {

        Transaction t = getTransaction(transactionId);

        Map<String, Object> contract = new java.util.HashMap<>();
        contract.put("transactionId", t.getId());
        contract.put("buyer", t.getBuyer().getEmail());
        contract.put("seller", t.getProperty().getOwner().getEmail());
        contract.put("property", t.getProperty().getTitle());
        contract.put("totalAmount", t.getTotalAmount());
        contract.put("paidAmount", t.getPaidAmount());
        contract.put("remainingAmount", t.getRemainingAmount());
        contract.put("status", t.getStatus());

        return contract;
    }

    // =========================
    // ADMIN
    // =========================
    @Override
    public List<Transaction> getAllTransactionsForAdmin() {
        return transactionRepository.findAll();
    }

    // =========================
// 🏢 BUILDER DASHBOARD
// =========================
    @Override
    public Map<String, Object> getBuilderDashboard(String email) {

        long unitsSold = transactionRepository.countBuilderTransactions(email);
        double revenue = transactionRepository.getBuilderRevenue(email);

        Map<String, Object> dashboard = new java.util.HashMap<>();
        dashboard.put("unitsSold", unitsSold);
        dashboard.put("revenue", revenue);

        return dashboard;
    }


    // =========================
// 🏠 SELLER DASHBOARD
// =========================
    @Override
    public Map<String, Object> getSellerDashboard(String email) {

        long propertiesSold = transactionRepository.countTransactionsBySeller(email);
        double revenue = transactionRepository.getSellerRevenue(email);

        Map<String, Object> dashboard = new java.util.HashMap<>();
        dashboard.put("propertiesSold", propertiesSold);
        dashboard.put("revenue", revenue);

        return dashboard;
    }


    // =========================
// 👤 BUYER DASHBOARD
// =========================
    @Override
    public Map<String, Object> getBuyerDashboard(String email) {

        long purchases = transactionRepository.countByBuyer_Email(email);
        double spent = transactionRepository.getBuyerPayments(email);

        Map<String, Object> dashboard = new java.util.HashMap<>();
        dashboard.put("totalPurchases", purchases);
        dashboard.put("totalSpent", spent);

        return dashboard;
    }
}