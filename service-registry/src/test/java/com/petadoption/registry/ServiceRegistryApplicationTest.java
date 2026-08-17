package com.petadoption.registry;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
class ServiceRegistryApplicationTest {

    @Test
    void contextLoads() {
    }

    @Test
    void main_runs() {
        ServiceRegistryApplication.main(new String[]{"--server.port=0"});
    }
}
