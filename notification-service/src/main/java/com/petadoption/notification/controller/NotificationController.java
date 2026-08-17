package com.petadoption.notification.controller;

import com.petadoption.notification.dto.NotificationDto;
import com.petadoption.notification.service.EmailService;
import com.petadoption.notification.service.OtpService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/notifications")
@Tag(name = "Notification", description = "Email, OTP and Notification endpoints")
public class NotificationController {

    @Autowired
    private EmailService emailService;

    @Autowired
    private OtpService otpService;

    @PostMapping("/email/send")
    @Operation(summary = "Send a custom email")
    public ResponseEntity<NotificationDto.NotificationResponse> sendEmail(
            @Valid @RequestBody NotificationDto.EmailRequest request) {
        emailService.sendEmail(request.getTo(), request.getSubject(), request.getBody(), request.getType());
        return ResponseEntity.ok(new NotificationDto.NotificationResponse(true, "Email queued for delivery"));
    }

    @PostMapping("/email/welcome")
    @Operation(summary = "Send welcome email to new user")
    public ResponseEntity<NotificationDto.NotificationResponse> sendWelcomeEmail(
            @Valid @RequestBody NotificationDto.WelcomeEmailRequest request) {
        String body = emailService.buildWelcomeEmailTemplate(request.getUsername());
        emailService.sendEmail(request.getEmail(), "Welcome to PetAdopt! 🐾", body, "WELCOME");
        return ResponseEntity.ok(new NotificationDto.NotificationResponse(true, "Welcome email sent to " + request.getEmail()));
    }

    @PostMapping("/email/adoption-status")
    @Operation(summary = "Send adoption status update email")
    public ResponseEntity<NotificationDto.NotificationResponse> sendAdoptionStatusEmail(
            @Valid @RequestBody NotificationDto.AdoptionEmailRequest request) {
        String body = emailService.buildAdoptionStatusTemplate(request.getAdopterName(), request.getPetName(), request.getStatus());
        emailService.sendEmail(request.getEmail(), "Adoption Request Update - PetAdopt", body, "ADOPTION_STATUS");
        return ResponseEntity.ok(new NotificationDto.NotificationResponse(true, "Adoption status email sent"));
    }

    @PostMapping("/otp/generate")
    @Operation(summary = "Generate and send OTP to email")
    public ResponseEntity<NotificationDto.NotificationResponse> generateOtp(
            @Valid @RequestBody NotificationDto.OtpRequest request) {
        String result = otpService.generateAndSendOtp(request.getEmail(), request.getPurpose());
        return ResponseEntity.ok(new NotificationDto.NotificationResponse(true, result));
    }

    @PostMapping("/otp/verify")
    @Operation(summary = "Verify OTP")
    public ResponseEntity<NotificationDto.NotificationResponse> verifyOtp(
            @Valid @RequestBody NotificationDto.OtpVerifyRequest request) {
        boolean valid = otpService.verifyOtp(request.getEmail(), request.getOtp(), request.getPurpose());
        return ResponseEntity.ok(new NotificationDto.NotificationResponse(valid,
                valid ? "OTP verified successfully" : "Invalid or expired OTP"));
    }

    @GetMapping("/health")
    @Operation(summary = "Health check")
    public ResponseEntity<?> health() {
        return ResponseEntity.ok(java.util.Map.of("status", "UP", "service", "notification-service"));
    }
}
