package com.petadoption.notification.service;

import com.petadoption.notification.model.NotificationLog;
import com.petadoption.notification.repository.NotificationLogRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.retry.annotation.Backoff;
import org.springframework.retry.annotation.Retryable;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;

@Service
public class EmailService {

    private static final Logger log = LoggerFactory.getLogger(EmailService.class);

    @Autowired
    private JavaMailSender mailSender;

    @Autowired
    private NotificationLogRepository notificationLogRepository;

    @Async
    public void sendEmail(String to, String subject, String htmlBody, String type) {
        sendEmailWithRetry(to, subject, htmlBody, type);
    }

    @Retryable(retryFor = Exception.class, maxAttempts = 3, backoff = @Backoff(delay = 2000))
    public void sendEmailWithRetry(String to, String subject, String htmlBody, String type) {
        NotificationLog notifLog = new NotificationLog(to, type, subject, htmlBody);
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
            helper.setTo(to);
            helper.setSubject(subject);
            helper.setText(htmlBody, true);
            mailSender.send(message);
            notifLog.setStatus(NotificationLog.Status.SENT);
            log.info("Email sent successfully to: {}", to);
        } catch (MessagingException e) {
            notifLog.setStatus(NotificationLog.Status.FAILED);
            notifLog.setErrorMessage(e.getMessage());
            log.error("Failed to send email to {}: {}", to, e.getMessage());
            throw new RuntimeException("Email sending failed", e);
        } finally {
            notificationLogRepository.save(notifLog);
        }
    }

    public String buildWelcomeEmailTemplate(String username) {
        return """
                <html><body style="font-family: Arial, sans-serif; background-color: #f4f4f4; padding: 20px;">
                <div style="max-width: 600px; margin: auto; background: white; border-radius: 10px; padding: 30px;">
                    <h2 style="color: #4f46e5;">🐾 Welcome to PetAdopt!</h2>
                    <p>Hi <strong>%s</strong>,</p>
                    <p>Thank you for joining PetAdopt! We're excited to have you on board.</p>
                    <p>You can now browse available pets, submit adoption requests, and track your adoption journey.</p>
                    <a href="http://localhost:3000/dashboard" style="background-color: #4f46e5; color: white; padding: 10px 20px; border-radius: 5px; text-decoration: none;">Go to Dashboard</a>
                    <p style="margin-top: 20px; color: #888;">The PetAdopt Team 🐶🐱</p>
                </div></body></html>
                """.formatted(username);
    }

    public String buildOtpEmailTemplate(String otp, String purpose) {
        return """
                <html><body style="font-family: Arial, sans-serif; background-color: #f4f4f4; padding: 20px;">
                <div style="max-width: 600px; margin: auto; background: white; border-radius: 10px; padding: 30px;">
                    <h2 style="color: #4f46e5;">🔐 Your OTP Code</h2>
                    <p>Your OTP for <strong>%s</strong> is:</p>
                    <div style="font-size: 36px; font-weight: bold; color: #4f46e5; letter-spacing: 8px; text-align: center; padding: 20px; background: #f0f0ff; border-radius: 8px;">%s</div>
                    <p style="color: #888; margin-top: 15px;">This OTP is valid for <strong>5 minutes</strong>. Do not share it with anyone.</p>
                    <p style="color: #888;">The PetAdopt Team 🐾</p>
                </div></body></html>
                """.formatted(purpose, otp);
    }

    public String buildAdoptionStatusTemplate(String adopterName, String petName, String status) {
        String statusColor = status.equalsIgnoreCase("APPROVED") ? "#16a34a" : status.equalsIgnoreCase("REJECTED") ? "#dc2626" : "#d97706";
        return """
                <html><body style="font-family: Arial, sans-serif; background-color: #f4f4f4; padding: 20px;">
                <div style="max-width: 600px; margin: auto; background: white; border-radius: 10px; padding: 30px;">
                    <h2 style="color: #4f46e5;">🐾 Adoption Request Update</h2>
                    <p>Hi <strong>%s</strong>,</p>
                    <p>Your adoption request for <strong>%s</strong> has been updated.</p>
                    <div style="font-size: 20px; font-weight: bold; color: %s; padding: 10px; background: #f9f9f9; border-radius: 8px; text-align: center;">Status: %s</div>
                    <a href="http://localhost:3000/adoptions" style="display: inline-block; margin-top: 20px; background-color: #4f46e5; color: white; padding: 10px 20px; border-radius: 5px; text-decoration: none;">View Adoption</a>
                    <p style="margin-top: 20px; color: #888;">The PetAdopt Team 🐶🐱</p>
                </div></body></html>
                """.formatted(adopterName, petName, statusColor, status);
    }
}
