package com.devopsmanager.backend.mapper;

import com.devopsmanager.backend.dto.ProjectRequest;
import com.devopsmanager.backend.dto.ProjectResponse;
import com.devopsmanager.backend.entity.Project;

public class ProjectMapper {

    public static Project toEntity(ProjectRequest request) {
        Project project = new Project();

        project.setName(request.getName());
        project.setDescription(request.getDescription());
        project.setStatus(request.getStatus());

        return project;
    }

    public static void updateEntity(Project project, ProjectRequest request) {
        project.setName(request.getName());
        project.setDescription(request.getDescription());
        project.setStatus(request.getStatus());
    }

    public static ProjectResponse toResponse(Project project) {
        return new ProjectResponse(
                project.getId(),
                project.getName(),
                project.getDescription(),
                project.getStatus(),
                project.getCreatedAt()
        );
    }
}
