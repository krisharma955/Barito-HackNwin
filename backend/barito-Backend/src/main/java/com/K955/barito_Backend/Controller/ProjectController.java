package com.K955.barito_Backend.Controller;

import com.K955.barito_Backend.DTOs.Project.ProjectRequest;
import com.K955.barito_Backend.DTOs.Project.ProjectResponse;
import com.K955.barito_Backend.DTOs.Project.UpdateProjectRequest;
import com.K955.barito_Backend.Service.ProjectService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/projects")
public class ProjectController {

    private final ProjectService projectService;

    @PostMapping
    public ResponseEntity<ProjectResponse> createProject(@Valid @RequestBody ProjectRequest request) {
        Long userId = 1L;
        return ResponseEntity.status(HttpStatus.CREATED).body(projectService.createProject(userId, request));
    }

    @GetMapping("/{projectId}")
    public ResponseEntity<ProjectResponse> getProject(@PathVariable Long projectId) {
        Long userId = 1L;
        return ResponseEntity.ok(projectService.getProjectById(userId, projectId));
    }

    @GetMapping
    public ResponseEntity<List<ProjectResponse>> getUserProjects() {
        Long userId = 1L;
        return ResponseEntity.ok(projectService.getUserProjects(userId));
    }

    @PatchMapping("/{projectId}")
    public ResponseEntity<ProjectResponse> updateProject(@PathVariable Long projectId,
                                                         @Valid @RequestBody UpdateProjectRequest request) {
        Long userId = 1L;
        return ResponseEntity.ok(projectService.updateProjectById(userId, projectId, request));
    }

    @DeleteMapping("/{projectId}")
    public ResponseEntity<Void> deleteProject(@PathVariable Long projectId) {
        Long userId = 1L;
        projectService.deleteProjectById(userId, projectId);
        return ResponseEntity.noContent().build();
    }

}
