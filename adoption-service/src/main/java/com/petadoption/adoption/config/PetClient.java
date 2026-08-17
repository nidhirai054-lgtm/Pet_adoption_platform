package com.petadoption.adoption.config;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "pet-service", path = "/pets", fallback = PetClientFallback.class)
public interface PetClient {

    @GetMapping("/{id}")
    Object getPetById(@PathVariable Long id);
}
