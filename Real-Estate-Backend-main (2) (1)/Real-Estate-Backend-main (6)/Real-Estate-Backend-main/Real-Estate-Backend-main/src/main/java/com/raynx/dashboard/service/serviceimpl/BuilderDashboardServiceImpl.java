package com.raynx.dashboard.service.serviceimpl;

import com.raynx.dashboard.dto.BuilderDashboardDTO;
import com.raynx.dashboard.service.BuilderDashboardService;
import com.raynx.property.dto.ProjectResponse;
import com.raynx.property.dto.UnitResponse;
import com.raynx.property.entity.Project;
import com.raynx.property.repository.ProjectRepository;
import com.raynx.crm.repository.LeadRepository;
import com.raynx.transaction.repository.TransactionRepository;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class BuilderDashboardServiceImpl implements BuilderDashboardService {

    private final ProjectRepository projectRepository;
    private final TransactionRepository transactionRepository;
    private final LeadRepository leadRepository;

    // ======================
    // DASHBOARD
    // ======================
    @Override
    public BuilderDashboardDTO getDashboard(String email) {

        long totalProjects =
                projectRepository.countByBuilder_Email(email);

        long totalUnits =
                projectRepository.findByBuilder_Email(email)
                        .stream()
                        .mapToLong(p -> p.getUnits() != null ? p.getUnits().size() : 0)
                        .sum();

        // ✅ FIXED HERE
        long unitsSold =
                transactionRepository.countBuilderTransactions(email);

        double revenue =
                transactionRepository.getBuilderRevenue(email);

        return BuilderDashboardDTO.builder()
                .totalProjects(totalProjects)
                .totalUnits(totalUnits)
                .unitsSold(unitsSold)
                .revenue(revenue)
                .build();
    }

    // ======================
    // SIMPLE METRICS
    // ======================
    @Override
    public long getProjects(String email) {
        return projectRepository.countByBuilder_Email(email);
    }

    @Override
    public long getTransactions(String email) {
        // ✅ FIXED HERE
        return transactionRepository.countBuilderTransactions(email);
    }

    @Override
    public long getLeads(String email) {
        return leadRepository.count(); // optional: filter by builder
    }

    // ======================
    // MY PROJECTS 🔥
    // ======================
    @Override
    public List<ProjectResponse> getMyProjects(String email) {

        return projectRepository.findByBuilder_Email(email)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    // ======================
    // MAPPER
    // ======================
    private ProjectResponse mapToResponse(Project p) {

        ProjectResponse response = new ProjectResponse();

        response.setId(p.getId());
        response.setName(p.getName());
        response.setDescription(p.getDescription());
        response.setCity(p.getCity());
        response.setImageUrls(p.getImageUrls());

        if (p.getUnits() != null) {
            response.setUnits(
                    p.getUnits().stream().map(u -> {
                        UnitResponse ur = new UnitResponse();
                        ur.setId(u.getId());
                        ur.setUnitNumber(u.getUnitNumber());
                        ur.setPrice(u.getPrice());
                        ur.setAreaSqft(u.getAreaSqft());
                        return ur;
                    }).toList()
            );
        }

        return response;
    }
}