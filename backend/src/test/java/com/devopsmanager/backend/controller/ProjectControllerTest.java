package com.devopsmanager.backend.controller;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import com.devopsmanager.backend.entity.Project;
import com.devopsmanager.backend.repository.ProjectRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import com.devopsmanager.backend.config.SecurityConfig;
import org.springframework.context.annotation.Import;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
@Import(SecurityConfig.class)
@WebMvcTest(ProjectController.class)
class ProjectControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ProjectRepository projectRepository;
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

        Project project = new Project();
        project.setId(1L);
        project.setName("DevOps Manager");
        project.setDescription("Projet DevOps");
        project.setStatus("TODO");

        when(projectRepository.save(any(Project.class)))
                .thenReturn(project);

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
