package com.petadoption.notification.service;

import com.petadoption.notification.model.OtpRecord;
import com.petadoption.notification.repository.OtpRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.security.SecureRandom;
import java.time.LocalDateTime;

@Service
public class OtpService {

    private static final Logger log = LoggerFactory.getLogger(OtpService.class);

    @Autowired
    private OtpRepository otpRepository;

    @Autowired
    private EmailService emailService;

    @Value("${otp.expiry.minutes:5}")
    private int otpExpiryMinutes;

    @Value("${otp.length:6}")
    private int otpLength;

    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
    private final SecureRandom random = new SecureRandom();

    public String generateAndSendOtp(String email, String purpose) {
        // Invalidate previous OTPs
        otpRepository.invalidateAllByEmailAndPurpose(email, purpose);

        // Generate OTP
        String otp = generateOtp();
        String otpHash = encoder.encode(otp);

        // Save OTP record
        OtpRecord record = new OtpRecord(email, otpHash, purpose, LocalDateTime.now().plusMinutes(otpExpiryMinutes));
        otpRepository.save(record);

        // Send OTP email
        String emailBody = emailService.buildOtpEmailTemplate(otp, purpose);
        emailService.sendEmail(email, "Your OTP - PetAdopt", emailBody, "OTP");

        log.info("OTP generated and sent to: {} for purpose: {}", email, purpose);
        return "OTP sent successfully to " + email;
    }

    public boolean verifyOtp(String email, String otp, String purpose) {
        OtpRecord record = otpRepository
                .findTopByEmailAndPurposeAndUsedFalseOrderByCreatedAtDesc(email, purpose)
                .orElse(null);

        if (record == null) {
            log.warn("No active OTP found for email: {} purpose: {}", email, purpose);
            return false;
        }

        if (LocalDateTime.now().isAfter(record.getExpiresAt())) {
            log.warn("OTP expired for email: {}", email);
            return false;
        }

        if (!encoder.matches(otp, record.getOtpHash())) {
            log.warn("Invalid OTP for email: {}", email);
            return false;
        }

        record.setUsed(true);
        otpRepository.save(record);
        log.info("OTP verified successfully for email: {}", email);
        return true;
    }

    private String generateOtp() {
        StringBuilder otp = new StringBuilder();
        for (int i = 0; i < otpLength; i++) {
            otp.append(random.nextInt(10));
        }
        return otp.toString();
    }

    @Scheduled(fixedRate = 3600000) // Run every hour
    public void cleanupExpiredOtps() {
        otpRepository.deleteExpired(LocalDateTime.now());
        log.info("Cleaned up expired OTP records");
    }
}
