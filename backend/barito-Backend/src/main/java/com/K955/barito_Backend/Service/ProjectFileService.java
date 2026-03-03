package com.K955.barito_Backend.Service;

import com.K955.barito_Backend.DTOs.Project.FileContentResponse;
import com.K955.barito_Backend.DTOs.Project.FileNode;

import java.util.List;

public interface ProjectFileService {

    List<FileNode> getFileTree(Long projectId, Long userId);

    FileContentResponse getFileContent(Long projectId, String path, Long userId);


    void saveFile(Long projectId, String filePath, String fileContent);
}
