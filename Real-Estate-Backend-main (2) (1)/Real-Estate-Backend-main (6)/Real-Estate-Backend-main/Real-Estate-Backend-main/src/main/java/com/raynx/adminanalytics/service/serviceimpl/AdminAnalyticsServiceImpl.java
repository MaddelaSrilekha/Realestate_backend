package com.raynx.adminanalytics.service.serviceimpl;

import com.raynx.adminanalytics.dto.*;
import com.raynx.adminanalytics.service.AdminAnalyticsService;
import com.raynx.audit.entity.AuditLog;
import com.raynx.audit.repository.AuditLogRepository;
import com.raynx.audit.spec.AuditLogSpecification;
import com.raynx.common.enums.LeadStatus;
import com.raynx.common.enums.UserRole;
import com.raynx.crm.repository.LeadRepository;
import com.raynx.transaction.repository.TransactionRepository;
import com.raynx.user.repository.UserRepository;
import com.raynx.escrow.repository.EscrowRepository;
import com.raynx.escrow.entity.EscrowAccount;
import com.raynx.user.entity.User;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class AdminAnalyticsServiceImpl implements AdminAnalyticsService {

    private final LeadRepository leadRepository;
    private final TransactionRepository transactionRepository;
    private final UserRepository userRepository;
    private final EscrowRepository escrowRepository;
    private final AuditLogRepository auditLogRepository;
    // =============================
    // LEADS ANALYTICS
    // =============================
    @Override
    public LeadsAnalyticsDTO getLeadsAnalytics() {

        long totalLeads = leadRepository.count();
        long convertedLeads = leadRepository.countByStatus(LeadStatus.BOOKED);
        long pendingLeads = totalLeads - convertedLeads;

        return new LeadsAnalyticsDTO(totalLeads, convertedLeads, pendingLeads);
    }

    // =============================
    // REVENUE ANALYTICS
    // =============================
    @Override
    public RevenueAnalyticsDTO getRevenueAnalytics() {

        double totalRevenueDouble = transactionRepository.findAll()
                .stream()
                .mapToDouble(t -> t.getTotalAmount())
                .sum();

        BigDecimal totalRevenue = BigDecimal.valueOf(totalRevenueDouble);

        BigDecimal platformCommission =
                totalRevenue.multiply(BigDecimal.valueOf(0.02));

        return new RevenueAnalyticsDTO(totalRevenue, platformCommission);
    }

    // =============================
    // USER ANALYTICS
    // =============================
    @Override
    public UserAnalyticsDTO getUserAnalytics() {

        List<User> users = userRepository.findAll();

        long totalUsers = users.size();

        long buyers = users.stream()
                .filter(u -> u.getRole() == UserRole.BUYER)
                .count();

        long sellers = users.stream()
                .filter(u -> u.getRole() == UserRole.SELLER)
                .count();

        return new UserAnalyticsDTO(totalUsers, buyers, sellers);
    }

    // =============================
    // SYSTEM HEALTH
    // =============================
    @Override
    public SystemHealthDTO getSystemHealth() {

        return new SystemHealthDTO(
                "UP",
                "Database Connected",
                "99.9%"
        );
    }

    // =============================
    // SYSTEM LOGS
    // =============================
    @Override
    public List<String> getLogs() {

        return List.of(
                "System started successfully",
                "Authentication service running",
                "Payments service operational"
        );
    }

    // =============================
    // ESCROW SUMMARY
    // =============================
    @Override
    public EscrowSummaryDTO getEscrowSummary() {

        List<EscrowAccount> escrows = escrowRepository.findAll();

        double totalEscrowDouble = escrows.stream()
                .mapToDouble(EscrowAccount::getAmount)
                .sum();

        double releasedAmountDouble = escrows.stream()
                .filter(e -> e.getStatus().name().equals("RELEASED"))
                .mapToDouble(EscrowAccount::getAmount)
                .sum();

        BigDecimal totalEscrow = BigDecimal.valueOf(totalEscrowDouble);
        BigDecimal releasedAmount = BigDecimal.valueOf(releasedAmountDouble);
        BigDecimal pendingEscrow =
                totalEscrow.subtract(releasedAmount);

        return new EscrowSummaryDTO(totalEscrow, releasedAmount, pendingEscrow);
    }

    @Override
    public List<AuditLog> getLogs(
            String userEmail,
            String action,
            String startDate,
            String endDate,
            int page,
            int size
    ) {

        LocalDateTime start = startDate != null
                ? LocalDateTime.parse(startDate)
                : null;

        LocalDateTime end = endDate != null
                ? LocalDateTime.parse(endDate)
                : null;

        return auditLogRepository.findAll(
                AuditLogSpecification.filter(userEmail, action, start, end),
                PageRequest.of(page, size, Sort.by("createdAt").descending())
        ).getContent();
    }
}