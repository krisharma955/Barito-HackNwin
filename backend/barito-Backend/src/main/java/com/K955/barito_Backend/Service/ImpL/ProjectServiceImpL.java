package com.K955.barito_Backend.Service.ImpL;

import com.K955.barito_Backend.DTOs.Project.ProjectRequest;
import com.K955.barito_Backend.DTOs.Project.ProjectResponse;
import com.K955.barito_Backend.DTOs.Project.UpdateProjectRequest;
import com.K955.barito_Backend.Entity.Project;
import com.K955.barito_Backend.Entity.User;
import com.K955.barito_Backend.Exceptions.BadRequestException;
import com.K955.barito_Backend.Exceptions.ResourceNotFoundException;
import com.K955.barito_Backend.Mapper.ProjectMapper;
import com.K955.barito_Backend.Repository.ProjectRepository;
import com.K955.barito_Backend.Repository.UserRepository;
import com.K955.barito_Backend.Service.ProjectService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@Transactional
@RequiredArgsConstructor
public class ProjectServiceImpL implements ProjectService {

    private final UserRepository userRepository;
    private final ProjectRepository projectRepository;
    private final ProjectMapper projectMapper;

    @Override
    public ProjectResponse createProject(Long userId, ProjectRequest request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", userId.toString()));

        Project project = Project.builder()
                .name(request.name())
                .user(user)
                .build();
        projectRepository.save(project);

        return projectMapper.toProjectResponse(project);
    }

    @Override
    public ProjectResponse getProjectById(Long userId, Long projectId) {
        Project project = projectRepository.findById(projectId)
                .orElseThrow(() -> new ResourceNotFoundException("Project", projectId.toString()));

        if(!project.getUser().getId().equals(userId)) {
            throw new BadRequestException("Access Denied");
        }

        return projectMapper.toProjectResponse(project);
    }

    @Override
    public List<ProjectResponse> getUserProjects(Long userId) {
        List<Project> projectList = projectRepository.getListOfProjectsByUserId(userId);
        return projectMapper.toListOfProjectResponse(projectList);
    }

    @Override
    public ProjectResponse updateProjectById(Long userId, Long projectId, UpdateProjectRequest request) {
        Project project = projectRepository.findById(projectId)
                .orElseThrow(() -> new ResourceNotFoundException("Project", projectId.toString()));

        if(!project.getUser().getId().equals(userId)) {
            throw new BadRequestException("Access Denied");
        }

        if(request.name() != null) project.setName(request.name());
        Project saved = projectRepository.save(project);

        return projectMapper.toProjectResponse(saved);
    }

    @Override
    public void deleteProjectById(Long userId, Long projectId) {
        Project project = projectRepository.findById(projectId)
                .orElseThrow(() -> new ResourceNotFoundException("Project", projectId.toString()));

        if(!project.getUser().getId().equals(userId)) {
            throw new BadRequestException("Access Denied");
        }

        projectRepository.delete(project);
    }
}
