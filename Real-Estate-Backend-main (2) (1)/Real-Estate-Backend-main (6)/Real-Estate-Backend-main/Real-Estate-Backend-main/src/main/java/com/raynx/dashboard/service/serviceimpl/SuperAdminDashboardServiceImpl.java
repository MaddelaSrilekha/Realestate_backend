package com.raynx.dashboard.service.serviceimpl;

import com.raynx.dashboard.dto.SuperAdminDashboardDTO;
import com.raynx.dashboard.service.SuperAdminDashboardService;
import com.raynx.property.repository.PropertyRepository;
import com.raynx.transaction.repository.TransactionRepository;
import com.raynx.user.repository.UserRepository;
import com.raynx.common.enums.UserRole;
import com.raynx.user.entity.User;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class SuperAdminDashboardServiceImpl implements SuperAdminDashboardService {

    private final UserRepository userRepository;
    private final TransactionRepository transactionRepository;
    private final PropertyRepository propertyRepository;

    @Override
    public SuperAdminDashboardDTO getDashboard() {

        // Total users
        long totalUsers = userRepository.count();

        // Total admins
        List<User> users = userRepository.findAll();
        long totalAdmins = users.stream()
                .filter(u -> u.getRole() == UserRole.ADMIN)
                .count();

        // Total transactions
        long totalTransactions = transactionRepository.count();

        // Platform revenue
        double platformRevenue = transactionRepository.findAll()
                .stream()
                .mapToDouble(t -> t.getTotalAmount())
                .sum();

        // Active properties
        long activeProperties = propertyRepository.count();

        return SuperAdminDashboardDTO.builder()
                .totalUsers(totalUsers)
                .totalAdmins(totalAdmins)
                .totalTransactions(totalTransactions)
                .platformRevenue(platformRevenue)
                .activeProperties(activeProperties)
                .build();
    }
}