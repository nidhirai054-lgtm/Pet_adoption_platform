package com.petadoption.adoption;

import com.petadoption.adoption.dto.AdoptionDto;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.assertNotNull;

@SpringBootTest
class AdoptionServiceApplicationTest {

    @Test
    void contextLoads() {
    }

    @Test
    void main_runs() {
        AdoptionServiceApplication.main(new String[]{"--server.port=0"});
    }

    @Test
    void adoptionDto_outerConstructor() {
        assertNotNull(new AdoptionDto());
    }
}
