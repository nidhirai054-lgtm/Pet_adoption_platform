package com.petadoption.auth.config;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.Map;

@FeignClient(name = "notification-service", fallback = NotificationClientFallback.class)
public interface NotificationClient {

    @PostMapping("/notifications/email/welcome")
    Map<String, Object> sendWelcomeEmail(@RequestBody Map<String, String> request);
}
