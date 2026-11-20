package com.devopsmanager.backend.controller;

import com.devopsmanager.backend.auth.AuthController;
import com.devopsmanager.backend.auth.AuthRequest;
import com.devopsmanager.backend.auth.AuthResponse;
import com.devopsmanager.backend.auth.AuthService;
import com.devopsmanager.backend.config.SecurityConfig;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(AuthController.class)
@Import(SecurityConfig.class)
@TestPropertySource(properties = {
    "app.jwt.secret=VGhpc0lzQVRlc3RTZWNyZXRLZXlGb3JEZXZPcHNNYW5hZ2VyIQ==",
    "app.jwt.expiration-ms=86400000"
})
class AuthControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private AuthService authService;

    @Test
    void shouldRegisterUser() throws Exception {
        when(authService.register(any(AuthRequest.class)))
                .thenReturn(new AuthResponse("fake-jwt-token",
                        "mostfa.test@example.com", "USER"));

        mockMvc.perform(post("/api/auth/register")
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {
                        "username": "mostfa",
                        "email": "mostfa.test@example.com",
                        "password": "Test123456!"
                    }
                    """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.token").value("fake-jwt-token"))
                .andExpect(jsonPath("$.email").value("mostfa.test@example.com"))
                .andExpect(jsonPath("$.role").value("USER"));
    }

    @Test
    void shouldLoginUser() throws Exception {
        when(authService.login(any(AuthRequest.class)))
                .thenReturn(new AuthResponse("fake-jwt-token",
                        "mostfa.test@example.com", "USER"));

        mockMvc.perform(post("/api/auth/login")
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {
                        "email": "mostfa.test@example.com",
                        "password": "Test123456!"
                    }
                    """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").value("fake-jwt-token"))
                .andExpect(jsonPath("$.email").value("mostfa.test@example.com"))
                .andExpect(jsonPath("$.role").value("USER"));
    }
}
