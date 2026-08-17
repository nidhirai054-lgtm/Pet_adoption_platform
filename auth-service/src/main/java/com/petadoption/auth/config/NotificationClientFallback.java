package com.petadoption.auth.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
public class NotificationClientFallback implements NotificationClient {

    private static final Logger log = LoggerFactory.getLogger(NotificationClientFallback.class);

    @Override
    public Map<String, Object> sendWelcomeEmail(Map<String, String> request) {
        log.warn("Notification service unavailable - welcome email not sent to {}", request.get("email"));
        return Map.of("success", false, "message", "Notification service unavailable");
    }
}
