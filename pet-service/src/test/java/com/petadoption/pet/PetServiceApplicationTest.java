package com.petadoption.pet;

import com.petadoption.pet.dto.PetDto;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.assertNotNull;

@SpringBootTest
class PetServiceApplicationTest {

    @Test
    void contextLoads() {
    }

    @Test
    void main_runs() {
        PetServiceApplication.main(new String[]{"--server.port=0"});
    }

    @Test
    void petDto_outerConstructor() {
        assertNotNull(new PetDto());
    }
}
