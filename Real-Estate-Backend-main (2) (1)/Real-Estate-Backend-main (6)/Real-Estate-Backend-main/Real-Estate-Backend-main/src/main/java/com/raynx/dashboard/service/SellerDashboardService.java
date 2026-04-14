package com.raynx.dashboard.service;

import com.raynx.dashboard.dto.SellerDashboardDTO;
import com.raynx.property.dto.PropertyResponse;
import com.raynx.property.entity.Property;

import java.util.List;

public interface SellerDashboardService {

    SellerDashboardDTO getDashboard(String sellerEmail);

    double getSellerEarnings(String sellerEmail);

    long getPropertiesListed(String sellerEmail);

    long getTransactions(String sellerEmail);

    List<PropertyResponse> getSellerProperties(String sellerEmail);
}