
package com.raynx.property.controller;

import com.raynx.property.dto.ProjectResponse;
import com.raynx.property.dto.UnitResponse;
import com.raynx.property.entity.Project;
import com.raynx.property.entity.Unit;
import com.raynx.property.service.ProjectService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/projects")
@RequiredArgsConstructor
public class ProjectController {

    private final ProjectService projectService;

    @PostMapping(consumes = "multipart/form-data")
    public Project createProject(
            @RequestPart("project") Project project,
            @RequestPart(value = "images", required = false) List<MultipartFile> images,
            Authentication authentication
    ) {
        return projectService.createProject(project, images, authentication.getName());
    }

    @GetMapping("/{id}")
    public ProjectResponse getProject(@PathVariable Long id) {
        return projectService.getProject(id);
    }

    @PutMapping("/{id}")
    public Project updateProject(@PathVariable Long id,
                                 @RequestBody Project project) {
        return projectService.updateProject(id, project);
    }

    @DeleteMapping("/{id}")
    public String deleteProject(@PathVariable Long id) {
        projectService.deleteProject(id);
        return "Project deleted successfully";
    }

    @PostMapping("/{id}/publish")
    public Project publishProject(@PathVariable Long id) {
        return projectService.publishProject(id);
    }

    @PostMapping("/{id}/units")
    public UnitResponse addUnit(@PathVariable Long id,
                                @RequestBody Unit unit) {
        return projectService.addUnit(id, unit);
    }

    @GetMapping("/{id}/units")
    public List<UnitResponse> getUnits(@PathVariable Long id) {
        return projectService.getProjectUnits(id);
    }

    @PutMapping("/{id}/units/{unitId}")
    public UnitResponse updateUnit(@PathVariable Long id,
                                   @PathVariable Long unitId,
                                   @RequestBody Unit unit) {
        return projectService.updateUnit(id, unitId, unit);
    }

    @DeleteMapping("/{id}/units/{unitId}")
    public String deleteUnit(@PathVariable Long id,
                             @PathVariable Long unitId) {
        projectService.deleteUnit(id, unitId);
        return "Unit deleted successfully";
    }
}