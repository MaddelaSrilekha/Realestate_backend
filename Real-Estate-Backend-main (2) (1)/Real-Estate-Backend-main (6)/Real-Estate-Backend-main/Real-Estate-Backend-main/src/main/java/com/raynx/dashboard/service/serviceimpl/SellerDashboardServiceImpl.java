package com.raynx.dashboard.service.serviceimpl;

import com.raynx.dashboard.dto.SellerDashboardDTO;
import com.raynx.dashboard.service.SellerDashboardService;
import com.raynx.property.dto.PropertyResponse;
import com.raynx.property.entity.Property;
import com.raynx.property.repository.PropertyRepository;
import com.raynx.transaction.repository.TransactionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class SellerDashboardServiceImpl implements SellerDashboardService {

    private final PropertyRepository propertyRepository;
    private final TransactionRepository transactionRepository;

    @Override
    public SellerDashboardDTO getDashboard(String sellerEmail) {

        long propertiesListed =
                propertyRepository.countByOwner_Email(sellerEmail);

        long propertiesSold =
                transactionRepository.countTransactionsBySeller(sellerEmail);

        double earnings =
                transactionRepository.getSellerRevenue(sellerEmail);

        long totalViews = 0;

        return SellerDashboardDTO.builder()
                .propertiesListed(propertiesListed)
                .propertiesSold(propertiesSold)
                .earnings(earnings)
                .totalViews(totalViews)
                .build();
    }

    @Override
    public double getSellerEarnings(String sellerEmail) {
        return transactionRepository.getSellerRevenue(sellerEmail);
    }

    @Override
    public long getPropertiesListed(String sellerEmail) {
        return propertyRepository.countByOwner_Email(sellerEmail);
    }

    @Override
    public long getTransactions(String sellerEmail) {
        return transactionRepository.countTransactionsBySeller(sellerEmail);
    }

    @Override
    public List<PropertyResponse> getSellerProperties(String sellerEmail) {

        return propertyRepository.findByOwner_Email(sellerEmail)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    private PropertyResponse mapToResponse(Property p) {
        return PropertyResponse.builder()
                .id(p.getId())
                .title(p.getTitle())
                .description(p.getDescription())
                .propertyType(p.getPropertyType())
                .listingType(p.getListingType())
                .bhk(p.getBhk())
                .areaSqft(p.getAreaSqft())
                .price(p.getPrice())
                .city(p.getCity())
                .locality(p.getLocality())
                .latitude(p.getLatitude())
                .longitude(p.getLongitude())
                .status(p.getStatus())
                .imageUrls(p.getImageUrls())
                .build();
    }
}