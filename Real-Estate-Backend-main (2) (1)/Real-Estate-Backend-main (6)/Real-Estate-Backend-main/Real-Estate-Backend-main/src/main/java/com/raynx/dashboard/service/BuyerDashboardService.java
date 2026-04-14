package com.raynx.dashboard.service;

import com.raynx.dashboard.dto.BuyerDashboardDTO;

public interface BuyerDashboardService {

    BuyerDashboardDTO getDashboard(String buyerEmail);

    double getTotalPayments(String buyerEmail);

    long getTransactions(String buyerEmail);

    long getDisputes(String buyerEmail);
}