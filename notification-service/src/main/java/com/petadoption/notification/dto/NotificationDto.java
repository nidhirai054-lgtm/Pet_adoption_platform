package com.petadoption.notification.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public class NotificationDto {

    public static class EmailRequest {
        @NotBlank @Email
        private String to;
        @NotBlank
        private String subject;
        @NotBlank
        private String body;
        private String type = "GENERAL";

        public String getTo() { return to; }
        public void setTo(String to) { this.to = to; }
        public String getSubject() { return subject; }
        public void setSubject(String subject) { this.subject = subject; }
        public String getBody() { return body; }
        public void setBody(String body) { this.body = body; }
        public String getType() { return type; }
        public void setType(String type) { this.type = type; }
    }

    public static class OtpRequest {
        @NotBlank @Email
        private String email;
        @NotBlank
        private String purpose;

        public String getEmail() { return email; }
        public void setEmail(String email) { this.email = email; }
        public String getPurpose() { return purpose; }
        public void setPurpose(String purpose) { this.purpose = purpose; }
    }

    public static class OtpVerifyRequest {
        @NotBlank @Email
        private String email;
        @NotBlank
        private String otp;
        @NotBlank
        private String purpose;

        public String getEmail() { return email; }
        public void setEmail(String email) { this.email = email; }
        public String getOtp() { return otp; }
        public void setOtp(String otp) { this.otp = otp; }
        public String getPurpose() { return purpose; }
        public void setPurpose(String purpose) { this.purpose = purpose; }
    }

    public static class NotificationResponse {
        private boolean success;
        private String message;

        public NotificationResponse(boolean success, String message) {
            this.success = success;
            this.message = message;
        }

        public boolean isSuccess() { return success; }
        public String getMessage() { return message; }
    }

    public static class WelcomeEmailRequest {
        @NotBlank @Email
        private String email;
        @NotBlank
        private String username;

        public String getEmail() { return email; }
        public void setEmail(String email) { this.email = email; }
        public String getUsername() { return username; }
        public void setUsername(String username) { this.username = username; }
    }

    public static class AdoptionEmailRequest {
        @NotBlank @Email
        private String email;
        @NotBlank
        private String adopterName;
        @NotBlank
        private String petName;
        @NotBlank
        private String status;

        public String getEmail() { return email; }
        public void setEmail(String email) { this.email = email; }
        public String getAdopterName() { return adopterName; }
        public void setAdopterName(String adopterName) { this.adopterName = adopterName; }
        public String getPetName() { return petName; }
        public void setPetName(String petName) { this.petName = petName; }
        public String getStatus() { return status; }
        public void setStatus(String status) { this.status = status; }
    }
}
