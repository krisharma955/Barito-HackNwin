package com.K955.barito_Backend.Repository;

import com.K955.barito_Backend.Entity.Project;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProjectRepository extends JpaRepository<Project, Long> {

    List<Project> getListOfProjectsByUserId(Long userId);

}
