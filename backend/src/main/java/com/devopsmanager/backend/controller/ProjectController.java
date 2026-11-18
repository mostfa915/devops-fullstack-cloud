
package com.devopsmanager.backend.controller;

import com.devopsmanager.backend.entity.Project;
import com.devopsmanager.backend.repository.ProjectRepository;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import jakarta.validation.Valid;
import com.devopsmanager.backend.exception.ResourceNotFoundException;

import java.util.List;

@RestController
@RequestMapping("/api/projects")
public class ProjectController {

    private final ProjectRepository projectRepository;

    public ProjectController(ProjectRepository projectRepository) {
        this.projectRepository = projectRepository;
    }

  
@PostMapping
@ResponseStatus(HttpStatus.CREATED)
public Project createProject(@Valid @RequestBody Project project) {
    return projectRepository.save(project);
}

    @GetMapping
    public List<Project> getAllProjects() {
        return projectRepository.findAll();
    }

    @GetMapping("/{id}")
    public Project getProjectById(@PathVariable Long id) {
        return projectRepository.findById(id)
                .orElseThrow(() ->
                    new ResourceNotFoundException("Project not found: " + id));
    }
 @PutMapping("/{id}")
public Project updateProject(
        @PathVariable Long id,
        @RequestBody Project updatedProject) {

    Project project = projectRepository.findById(id)
            .orElseThrow(() ->
               new ResourceNotFoundException("Project not found: " + id));

    project.setName(updatedProject.getName());
    project.setDescription(updatedProject.getDescription());
    project.setStatus(updatedProject.getStatus());

    return projectRepository.save(project);
}
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteProject(@PathVariable Long id) {
        projectRepository.deleteById(id);
    }
}
