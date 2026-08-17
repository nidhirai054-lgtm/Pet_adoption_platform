# Pet Adoption Platform - Implementation Plan

## Project Overview
A platform to list pets for adoption, manage pet health records, track vaccination history, and connect adopters with shelters.

## Tech Stack
- Java 17, Maven, Spring Boot 3
- Spring Data JPA, Spring MVC & REST, Spring Cloud, Spring Security JWT
- MySQL (independent DB per service)
- Feign Client (service-to-service), Spring Cloud LoadBalancer (ALB)
- Eureka (service discovery)
- Lombok + Logback (console + file appender)
- Swagger (SpringDoc OpenAPI)
- JUnit + Mockito + JaCoCo (100% coverage)
- SonarQube (no high severity issues)
- Async/Parallel design (@Async, CompletableFuture)

## Services & Ports
| Service           | Port  | DB                    |
|-------------------|-------|-----------------------|
| service-registry  | 8761  | -                     |
| api-gateway       | 8080  | -                     |
| auth-service      | 8081  | pet_auth_db           |
| shelter-service   | 8082  | pet_shelter_db        |
| pet-service       | 8083  | pet_pet_db            |
| adoption-service  | 8084  | pet_adoption_db       |
| billing-service   | 8085  | pet_billing_db        |

## Project Structure
```
Pet_adoption_platform/
├── PLAN.md
├── pom.xml                          (parent pom)
├── sonar-project.properties
├── service-registry/
├── api-gateway/
├── auth-service/
├── shelter-service/
├── pet-service/
├── adoption-service/
└── billing-service/
```

Each service follows:
```
src/
├── main/
│   ├── java/com/petadoption/<service>/
│   │   ├── controller/
│   │   ├── service/
│   │   ├── repository/
│   │   ├── model/
│   │   ├── dto/
│   │   ├── config/
│   │   └── exception/
│   └── resources/
│       ├── application.properties
│       └── logback-spring.xml
└── test/
    └── java/com/petadoption/<service>/
        ├── controller/
        └── service/
```

## Implementation Progress

### Phase 1 - Project Skeleton
- [x] Create folder structure
- [x] Parent pom.xml
- [x] sonar-project.properties
- [x] PLAN.md

### Phase 2 - Infrastructure Services
- [x] service-registry (Eureka Server)
- [x] api-gateway (Spring Cloud Gateway + JWT filter)

### Phase 3 - Auth Service
- [x] auth-service (JWT login/register, Spring Security)

### Phase 4 - Functional Services
- [x] shelter-service (CRUD, Feign, Async)
- [x] pet-service (CRUD, health records, vaccination history, Feign, Async)
- [x] adoption-service (CRUD, connects adopters & shelters, Feign, Async)
- [x] billing-service (CRUD, billing records, Feign, Async)

### Phase 5 - Cross-cutting
- [x] Logback config (console + file) per service
- [x] Swagger config per service
- [x] JaCoCo + SonarQube config per service
- [x] Exception handling per service

## Notes
- All services register with Eureka and are accessed only via api-gateway
- Service-to-service calls use Feign Client with Spring Cloud LoadBalancer
- JWT is validated at the gateway level and propagated downstream
- Each service has its own MySQL database (no shared schema)
