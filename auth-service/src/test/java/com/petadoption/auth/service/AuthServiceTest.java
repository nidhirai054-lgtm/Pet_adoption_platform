package com.petadoption.auth.service;

import com.petadoption.auth.config.JwtService;
import com.petadoption.auth.config.NotificationClient;
import com.petadoption.auth.dto.AuthDto;
import com.petadoption.auth.exception.AuthException;
import com.petadoption.auth.model.User;
import com.petadoption.auth.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock private UserRepository userRepository;
    @Mock private PasswordEncoder passwordEncoder;
    @Mock private JwtService jwtService;
    @Mock private NotificationClient notificationClient;
    @InjectMocks private AuthService authService;

    @Test
    void register_success() {
        AuthDto.RegisterRequest req = new AuthDto.RegisterRequest();
        req.setUsername("john"); req.setEmail("john@test.com"); req.setPassword("pass");

        when(userRepository.existsByUsername("john")).thenReturn(false);
        when(userRepository.existsByEmail("john@test.com")).thenReturn(false);
        when(passwordEncoder.encode("pass")).thenReturn("encoded");
        when(userRepository.save(any())).thenReturn(
            User.builder().username("john").email("john@test.com").role(User.Role.ADOPTER).build());
        when(jwtService.generateToken("john", "ADOPTER")).thenReturn("token123");
        when(notificationClient.sendWelcomeEmail(any())).thenReturn(java.util.Map.of("success", true));

        AuthDto.AuthResponse response = authService.register(req);
        assertEquals("token123", response.getToken());
    }

    @Test
    void register_duplicateUsername_throws() {
        AuthDto.RegisterRequest req = new AuthDto.RegisterRequest();
        req.setUsername("john"); req.setEmail("john@test.com"); req.setPassword("pass");
        when(userRepository.existsByUsername("john")).thenReturn(true);
        assertThrows(AuthException.class, () -> authService.register(req));
    }

    @Test
    void register_duplicateEmail_throws() {
        AuthDto.RegisterRequest req = new AuthDto.RegisterRequest();
        req.setUsername("john"); req.setEmail("john@test.com"); req.setPassword("pass");
        when(userRepository.existsByUsername("john")).thenReturn(false);
        when(userRepository.existsByEmail("john@test.com")).thenReturn(true);
        assertThrows(AuthException.class, () -> authService.register(req));
    }

    @Test
    void login_success() {
        AuthDto.LoginRequest req = new AuthDto.LoginRequest();
        req.setUsername("john"); req.setPassword("pass");

        User user = User.builder().username("john").email("john@test.com")
            .password("encoded").role(User.Role.ADOPTER).build();
        when(userRepository.findByUsername("john")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("pass", "encoded")).thenReturn(true);
        when(jwtService.generateToken("john", "ADOPTER")).thenReturn("token123");

        AuthDto.AuthResponse response = authService.login(req);
        assertEquals("token123", response.getToken());
        assertEquals("john", response.getUsername());
    }

    @Test
    void login_userNotFound_throws() {
        AuthDto.LoginRequest req = new AuthDto.LoginRequest();
        req.setUsername("unknown"); req.setPassword("pass");
        when(userRepository.findByUsername("unknown")).thenReturn(Optional.empty());
        assertThrows(AuthException.class, () -> authService.login(req));
    }

    @Test
    void login_wrongPassword_throws() {
        AuthDto.LoginRequest req = new AuthDto.LoginRequest();
        req.setUsername("john"); req.setPassword("wrongpass");
        User user = User.builder().username("john").password("encoded").role(User.Role.ADOPTER).build();
        when(userRepository.findByUsername("john")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("wrongpass", "encoded")).thenReturn(false);
        assertThrows(AuthException.class, () -> authService.login(req));
    }
}
