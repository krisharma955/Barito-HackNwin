package com.K955.barito_Backend.Mapper;

import com.K955.barito_Backend.DTOs.Project.ProjectResponse;
import com.K955.barito_Backend.Entity.Project;
import com.K955.barito_Backend.Entity.User;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring")
public interface ProjectMapper {

    @Mapping(source = "user.id", target = "user.id")
    @Mapping(source = "user.name", target = "user.name")
    @Mapping(source = "user.email", target = "user.email")
    ProjectResponse toProjectResponse(Project project);

    List<ProjectResponse> toListOfProjectResponse(List<Project> projectList);

}
