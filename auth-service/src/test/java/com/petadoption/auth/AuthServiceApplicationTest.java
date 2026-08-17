package com.petadoption.auth;

import com.petadoption.auth.dto.AuthDto;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.assertNotNull;

@SpringBootTest
class AuthServiceApplicationTest {

    @Test
    void contextLoads() {
    }

    @Test
    void main_runs() {
        AuthServiceApplication.main(new String[]{"--server.port=0"});
    }

    @Test
    void authDto_outerConstructor() {
        assertNotNull(new AuthDto());
    }
}
