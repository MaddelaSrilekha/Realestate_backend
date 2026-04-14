package com.raynx.property.service.serviceimpl;

import com.raynx.audit.aop.AuditLoggable;
import com.raynx.common.exception.ResourceNotFoundException;
import com.raynx.property.dto.ProjectResponse;
import com.raynx.property.dto.UnitResponse;
import com.raynx.property.entity.Project;
import com.raynx.property.entity.Unit;
import com.raynx.property.repository.ProjectRepository;
import com.raynx.property.repository.UnitRepository;
import com.raynx.property.service.ProjectService;
import com.raynx.upload.service.serviceimpl.S3FileStorageService;
import com.raynx.user.entity.User;
import com.raynx.user.repository.UserRepository;

import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ProjectServiceImpl implements ProjectService {

    private final ProjectRepository projectRepository;
    private final UnitRepository unitRepository;
    private final UserRepository userRepository;
    private final S3FileStorageService s3FileStorageService;

    // ======================
    // CREATE PROJECT WITH IMAGES
    // ======================
    @Override
    @AuditLoggable(action = "PROJECT CREATED", module = "PROPERTY")
    public Project createProject(Project project,
                                 List<MultipartFile> images,
                                 String builderEmail) {

        User builder = userRepository.findByEmail(builderEmail)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Builder not found"));

        project.setBuilder(builder);

        // Upload images to S3
        List<String> imageUrls = new ArrayList<>();

        if (images != null && !images.isEmpty()) {
            for (MultipartFile file : images) {
                String url = s3FileStorageService.uploadFile(file, "project", "images");
                imageUrls.add(url);
            }
        }

        project.setImageUrls(imageUrls);

        return projectRepository.save(project);
    }

    // ======================
    // GET PROJECT
    // ======================
    @Override
    public ProjectResponse getProject(Long id) {

        Project project = projectRepository.findByIdWithUnits(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Project not found"));

        return mapProject(project);
    }

    // ======================
    // UPDATE PROJECT
    // ======================
    @Override
    @AuditLoggable(action = "PROJECT UPDATED", module = "PROPERTY")
    public Project updateProject(Long id, Project updated) {

        Project project = projectRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Project not found"));

        project.setName(updated.getName());
        project.setDescription(updated.getDescription());
        project.setCity(updated.getCity());

        return projectRepository.save(project);
    }

    // ======================
    // DELETE PROJECT
    // ======================
    @Override
    @AuditLoggable(action = "PROJECT DELETED", module = "PROPERTY")
    public void deleteProject(Long id) {

        Project project = projectRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Project not found"));

        projectRepository.delete(project);
    }

    // ======================
    // PUBLISH PROJECT
    // ======================
    @Override
    public Project publishProject(Long id) {

        Project project = projectRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Project not found"));

        return projectRepository.save(project);
    }

    // ======================
    // ADD UNIT
    // ======================
    @Override
    @AuditLoggable(action = "UNIT CREATED", module = "PROJECT")
    public UnitResponse addUnit(Long projectId, Unit unit) {

        Project project = projectRepository.findById(projectId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Project not found"));

        unit.setProject(project);

        Unit saved = unitRepository.save(unit);

        return mapUnit(saved);
    }

    // ======================
    // GET UNITS
    // ======================
    @Override
    public List<UnitResponse> getProjectUnits(Long projectId) {

        List<Unit> units = unitRepository.findByProjectId(projectId);

        return units.stream()
                .map(this::mapUnit)
                .toList();
    }

    // ======================
    // UPDATE UNIT
    // ======================
    @Override
    @AuditLoggable(action = "UNIT UPDATED", module = "PROPERTY")
    public UnitResponse updateUnit(Long projectId, Long unitId, Unit unit) {

        Unit existing = unitRepository.findById(unitId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Unit not found"));

        existing.setUnitNumber(unit.getUnitNumber());
        existing.setPrice(unit.getPrice());
        existing.setAreaSqft(unit.getAreaSqft());

        Unit saved = unitRepository.save(existing);

        return mapUnit(saved);
    }

    // ======================
    // DELETE UNIT
    // ======================
    @Override
    @AuditLoggable(action = "UNIT DELETED", module = "PROPERTY")
    public void deleteUnit(Long projectId, Long unitId) {

        Unit unit = unitRepository.findById(unitId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Unit not found"));

        unitRepository.delete(unit);
    }

    // ======================
    // MAPPERS
    // ======================
    private ProjectResponse mapProject(Project project) {

        ProjectResponse response = new ProjectResponse();

        response.setId(project.getId());
        response.setName(project.getName());
        response.setDescription(project.getDescription());
        response.setCity(project.getCity());
        response.setImageUrls(project.getImageUrls());

        List<UnitResponse> units = project.getUnits()
                .stream()
                .map(this::mapUnit)
                .toList();

        response.setUnits(units);

        return response;
    }

    private UnitResponse mapUnit(Unit unit) {

        UnitResponse response = new UnitResponse();

        response.setId(unit.getId());
        response.setUnitNumber(unit.getUnitNumber());
        response.setPrice(unit.getPrice());
        response.setAreaSqft(unit.getAreaSqft());

        return response;
    }
}