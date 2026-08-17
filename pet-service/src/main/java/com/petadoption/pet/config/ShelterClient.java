package com.petadoption.pet.config;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "shelter-service")
public interface ShelterClient {

    @GetMapping("/api/shelters/{id}")
    Object getShelterById(@PathVariable Long id);
}
