package com.K955.barito_Backend.Mapper;

import com.K955.barito_Backend.DTOs.Project.FileNode;
import com.K955.barito_Backend.Entity.ProjectFile;
import org.mapstruct.Mapper;

import java.util.List;

@Mapper(componentModel = "spring")
public interface ProjectFileMapper {

    List<FileNode> toListOfFileNode(List<ProjectFile> projectFileList);

}
