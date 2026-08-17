package com.petadoption.adoption.config;

import org.springframework.stereotype.Component;

@Component
public class PetClientFallback implements PetClient {

    @Override
    public Object getPetById(Long id) {
        // Return a fallback response when pet service is unavailable
        return new Object() {
            public final Long id = null;
            public final String name = "Pet service unavailable";
            public final String status = "SERVICE_UNAVAILABLE";
        };
    }
}