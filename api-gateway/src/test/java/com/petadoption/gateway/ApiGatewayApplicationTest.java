package com.petadoption.gateway;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest(properties = "spring.main.web-application-type=reactive")
class ApiGatewayApplicationTest {

    @Test
    void contextLoads() {
    }

    @Test
    void main_runs() {
        ApiGatewayApplication.main(new String[]{"--spring.main.web-application-type=reactive", "--server.port=0"});
    }
}
