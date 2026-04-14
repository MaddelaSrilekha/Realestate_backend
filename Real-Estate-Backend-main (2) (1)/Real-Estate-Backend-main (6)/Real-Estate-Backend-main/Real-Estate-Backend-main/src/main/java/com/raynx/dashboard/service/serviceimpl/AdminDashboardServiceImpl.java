package com.raynx.dashboard.service.serviceimpl;

import com.raynx.dashboard.dto.AdminDashboardDTO;
import com.raynx.dashboard.service.AdminDashboardService;
import com.raynx.crm.repository.LeadRepository;
import com.raynx.property.repository.PropertyRepository;
import com.raynx.transaction.repository.TransactionRepository;
import com.raynx.user.repository.UserRepository;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AdminDashboardServiceImpl implements AdminDashboardService {

    private final UserRepository userRepository;
    private final PropertyRepository propertyRepository;
    private final LeadRepository leadRepository;
    private final TransactionRepository transactionRepository;

    @Override
    public AdminDashboardDTO getDashboard() {

        long totalUsers = userRepository.count();

        long totalProperties = propertyRepository.count();

        long totalLeads = leadRepository.count();

        long totalTransactions = transactionRepository.count();

        double totalRevenue = transactionRepository.findAll()
                .stream()
                .mapToDouble(t -> t.getTotalAmount())
                .sum();

        return AdminDashboardDTO.builder()
                .totalUsers(totalUsers)
                .totalProperties(totalProperties)
                .totalLeads(totalLeads)
                .totalTransactions(totalTransactions)
                .totalRevenue(totalRevenue)
                .build();
    }
}