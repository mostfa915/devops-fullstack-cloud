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
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;

@Import(SecurityConfig.class)
@WebMvcTest(ProjectController.class)
class ProjectControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ProjectService projectService;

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

        ProjectResponse response = new ProjectResponse(
                1L,
                "DevOps Manager",
                "Projet DevOps",
                "TODO",
                LocalDateTime.now()
        );

        when(projectService.createProject(any(ProjectRequest.class)))
                .thenReturn(response);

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
}