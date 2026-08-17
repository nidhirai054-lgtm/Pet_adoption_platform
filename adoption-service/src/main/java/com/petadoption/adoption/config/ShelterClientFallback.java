package com.petadoption.adoption.config;

import org.springframework.stereotype.Component;

@Component
public class ShelterClientFallback implements ShelterClient {

    @Override
    public Object getShelterById(Long id) {
        // Return a fallback response when shelter service is unavailable
        return new Object() {
            public final Long id = null;
            public final String name = "Shelter service unavailable";
            public final String status = "SERVICE_UNAVAILABLE";
        };
    }
}