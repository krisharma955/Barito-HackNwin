package com.K955.barito_Backend.Service;

import com.K955.barito_Backend.DTOs.Project.ProjectRequest;
import com.K955.barito_Backend.DTOs.Project.ProjectResponse;
import com.K955.barito_Backend.DTOs.Project.UpdateProjectRequest;
import jakarta.validation.Valid;

import java.util.List;

public interface ProjectService {
    ProjectResponse createProject(Long userId, @Valid ProjectRequest request);

    ProjectResponse getProjectById(Long userId, Long projectId);

    List<ProjectResponse> getUserProjects(Long userId);

    ProjectResponse updateProjectById(Long userId, Long projectId, @Valid UpdateProjectRequest request);

    void deleteProjectById(Long userId, Long projectId);
}
