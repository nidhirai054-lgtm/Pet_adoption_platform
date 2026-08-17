package com.petadoption.auth.dto;

import com.petadoption.auth.model.User;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public class AuthDto {

    public static class RegisterRequest {
        @NotBlank private String username;
        @NotBlank @Email private String email;
        @NotBlank private String password;
        private User.Role role;
        
        public RegisterRequest() {}
        public RegisterRequest(String username, String email, String password, User.Role role) {
            this.username = username; this.email = email; this.password = password; this.role = role;
        }
        
        public String getUsername() { return username; }
        public void setUsername(String username) { this.username = username; }
        public String getEmail() { return email; }
        public void setEmail(String email) { this.email = email; }
        public String getPassword() { return password; }
        public void setPassword(String password) { this.password = password; }
        public User.Role getRole() { return role; }
        public void setRole(User.Role role) { this.role = role; }
    }

    public static class LoginRequest {
        @NotBlank private String username;
        @NotBlank private String password;
        
        public LoginRequest() {}
        public LoginRequest(String username, String password) {
            this.username = username; this.password = password;
        }
        
        public String getUsername() { return username; }
        public void setUsername(String username) { this.username = username; }
        public String getPassword() { return password; }
        public void setPassword(String password) { this.password = password; }
    }

    public static class AuthResponse {
        private String token, username, role;
        
        public AuthResponse() {}
        public AuthResponse(String token, String username, String role) {
            this.token = token; this.username = username; this.role = role;
        }
        
        public String getToken() { return token; }
        public void setToken(String token) { this.token = token; }
        public String getUsername() { return username; }
        public void setUsername(String username) { this.username = username; }
        public String getRole() { return role; }
        public void setRole(String role) { this.role = role; }
        
        public static AuthResponseBuilder builder() { return new AuthResponseBuilder(); }
        public static class AuthResponseBuilder {
            private String token, username, role;
            public AuthResponseBuilder token(String token) { this.token = token; return this; }
            public AuthResponseBuilder username(String username) { this.username = username; return this; }
            public AuthResponseBuilder role(String role) { this.role = role; return this; }
            public AuthResponse build() { return new AuthResponse(token, username, role); }
        }
    }
}
