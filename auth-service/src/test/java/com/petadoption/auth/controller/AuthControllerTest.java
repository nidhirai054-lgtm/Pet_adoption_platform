package com.petadoption.auth.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.petadoption.auth.config.NotificationClient;
import com.petadoption.auth.dto.AuthDto;
import com.petadoption.auth.service.AuthService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import com.petadoption.auth.config.SecurityConfig;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(AuthController.class)
@Import(SecurityConfig.class)
class AuthControllerTest {

    @Autowired private MockMvc mockMvc;
    @Autowired private ObjectMapper objectMapper;
    @MockBean private AuthService authService;
    @MockBean private NotificationClient notificationClient;

    @Test
    void register_returns200() throws Exception {
        AuthDto.RegisterRequest req = new AuthDto.RegisterRequest();
        req.setUsername("john"); req.setEmail("john@test.com"); req.setPassword("pass");

        AuthDto.AuthResponse response = AuthDto.AuthResponse.builder()
                .token("token123").username("john").role("ADOPTER").build();
        when(authService.register(any())).thenReturn(response);

        mockMvc.perform(post("/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").value("token123"));
    }

    @Test
    void login_returns200() throws Exception {
        AuthDto.LoginRequest req = new AuthDto.LoginRequest();
        req.setUsername("john"); req.setPassword("pass");

        AuthDto.AuthResponse response = AuthDto.AuthResponse.builder()
                .token("token123").username("john").role("ADOPTER").build();
        when(authService.login(any())).thenReturn(response);

        mockMvc.perform(post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").value("token123"));
    }
}
