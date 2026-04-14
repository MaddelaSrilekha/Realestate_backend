package com.raynx.property.service;

import com.raynx.property.dto.ProjectResponse;
import com.raynx.property.dto.UnitResponse;
import com.raynx.property.entity.Project;
import com.raynx.property.entity.Unit;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

public interface ProjectService {

    Project createProject(Project project,
                          List<MultipartFile> images,
                          String builderEmail);

    ProjectResponse getProject(Long id);

    Project updateProject(Long id, Project project);

    void deleteProject(Long id);

    Project publishProject(Long id);

    UnitResponse addUnit(Long projectId, Unit unit);

    List<UnitResponse> getProjectUnits(Long projectId);

    UnitResponse updateUnit(Long projectId, Long unitId, Unit unit);

    void deleteUnit(Long projectId, Long unitId);
}