package com.devopsmanager.backend.controller;

import com.devopsmanager.backend.config.SecurityConfig;
import com.devopsmanager.backend.dto.ProjectRequest;
import com.devopsmanager.backend.dto.ProjectResponse;
import com.devopsmanager.backend.service.ProjectService;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@Import(SecurityConfig.class)
@WithMockUser
@WebMvcTest(ProjectController.class)
class ProjectControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ProjectService projectService;

    private ProjectResponse createResponse() {
        return new ProjectResponse(
                1L,
                "DevOps Manager",
                "Projet DevOps",
                "TODO",
                LocalDateTime.now()
        );
    }

    @Test
    void shouldRejectProjectWithoutName() throws Exception {
        mockMvc.perform(post("/api/projects")
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {
                        "name": "",
                        "description": "Projet sans nom",
                        "status": "TODO"
                    }
                    """))
                .andExpect(status().isBadRequest());
    }

    @Test
    void shouldCreateProject() throws Exception {
        when(projectService.createProject(any(ProjectRequest.class)))
                .thenReturn(createResponse());

        mockMvc.perform(post("/api/projects")
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {
                        "name": "DevOps Manager",
                        "description": "Projet DevOps",
                        "status": "TODO"
                    }
                    """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name").value("DevOps Manager"))
                .andExpect(jsonPath("$.id").value(1));
    }

    @Test
    void shouldGetAllProjects() throws Exception {
        when(projectService.getAllProjects())
                .thenReturn(List.of(createResponse()));

        mockMvc.perform(get("/api/projects"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].name").value("DevOps Manager"));
    }

    @Test
    void shouldGetProjectById() throws Exception {
        when(projectService.getProjectById(1L))
                .thenReturn(createResponse());

        mockMvc.perform(get("/api/projects/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("DevOps Manager"));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void shouldUpdateProject() throws Exception {
        ProjectResponse response = new ProjectResponse(
                1L,
                "Projet Modifié",
                "Description modifiée",
                "IN_PROGRESS",
                LocalDateTime.now()
        );

        when(projectService.updateProject(
                org.mockito.ArgumentMatchers.eq(1L),
                any(ProjectRequest.class)))
                .thenReturn(response);

        mockMvc.perform(put("/api/projects/1")
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {
                        "name": "Projet Modifié",
                        "description": "Description modifiée",
                        "status": "IN_PROGRESS"
                    }
                    """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Projet Modifié"))
                .andExpect(jsonPath("$.status").value("IN_PROGRESS"));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void shouldDeleteProject() throws Exception {
        mockMvc.perform(delete("/api/projects/1")
                .with(csrf()))
                .andExpect(status().isNoContent());
    }
}
