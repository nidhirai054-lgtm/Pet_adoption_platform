package com.petadoption.adoption.config;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.Map;

@FeignClient(name = "notification-service", fallback = NotificationClientFallback.class)
public interface NotificationClient {

    @PostMapping("/notifications/email/adoption-status")
    Map<String, Object> sendAdoptionStatusEmail(@RequestBody Map<String, String> request);
}
