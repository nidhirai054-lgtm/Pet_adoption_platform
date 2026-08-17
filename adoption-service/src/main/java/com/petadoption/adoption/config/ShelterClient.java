package com.petadoption.adoption.config;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "shelter-service", path = "/shelters", fallback = ShelterClientFallback.class)
public interface ShelterClient {

    @GetMapping("/{id}")
    Object getShelterById(@PathVariable Long id);
}
