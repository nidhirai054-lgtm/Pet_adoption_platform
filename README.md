# 🐾 Pet Adoption Platform

![Java](https://img.shields.io/badge/Java-21-orange?logo=openjdk)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.2.0-brightgreen?logo=springboot)
![React](https://img.shields.io/badge/React-18-blue?logo=react)
![MySQL](https://img.shields.io/badge/MySQL-8.0-blue?logo=mysql)
![License](https://img.shields.io/badge/License-MIT-yellow)

An enterprise-grade **Java Full Stack microservices** application for managing pet adoptions — built with Spring Boot, Spring Cloud, React, and MySQL.

---

## 📐 Architecture

```
Frontend (React + Vite)
        ↓
API Gateway (Spring Cloud Gateway) :8080
        ↓
┌─────────────────────────────────────────────┐
│         Eureka Service Registry :8761        │
└─────────────────────────────────────────────┘
        ↓ (Load Balanced via Eureka)
┌──────────────┬──────────────┬───────────────┐
│ Auth Service │ Pet Service  │Shelter Service│
│    :8081     │    :8083     │    :8082      │
├──────────────┼──────────────┼───────────────┤
│Adoption Svc  │Billing Svc   │Notification   │
│    :8085     │    :8084     │    :8086      │
└──────────────┴──────────────┴───────────────┘
        ↓
   MySQL Database
```

---

## 🛠️ Tech Stack

| Layer | Technology |
|-------|-----------|
| Frontend | React 18, Vite, TailwindCSS, Axios |
| Backend | Java 21, Spring Boot 3.2.0 |
| Gateway | Spring Cloud Gateway |
| Discovery | Netflix Eureka |
| Security | JWT, Spring Security, BCrypt |
| Database | MySQL 8, JPA/Hibernate |
| Logging | SLF4J + Logback + AOP |
| Docs | Swagger / OpenAPI 3 |
| Communication | OpenFeign |

---

## 📦 Services

| Service | Port | Description |
|---------|------|-------------|
| service-registry | 8761 | Eureka Server |
| api-gateway | 8080 | Spring Cloud Gateway + JWT Filter |
| auth-service | 8081 | Register, Login, JWT |
| shelter-service | 8082 | Shelter CRUD |
| pet-service | 8083 | Pet CRUD, Health Records, Vaccinations |
| billing-service | 8084 | Payment lifecycle management |
| adoption-service | 8085 | Adoption request workflow |
| notification-service | 8086 | Email + OTP service |
| frontend | 5173 | React SPA |

---

## 📁 Project Structure

```
Pet_adoption_platform/
├── api-gateway/
├── auth-service/
├── adoption-service/
├── billing-service/
├── notification-service/
├── pet-service/
├── shelter-service/
├── service-registry/
├── frontend/
│   ├── src/
│   │   ├── api/
│   │   ├── components/
│   │   ├── context/
│   │   ├── hooks/
│   │   └── pages/
├── data-population/
├── pom.xml
└── run.sh
```

---

## ✅ Prerequisites

- Java 21
- Maven 3.8+
- MySQL 8.0
- Node.js 18+
- npm 9+

---

## 🚀 Setup Guide

### 1. Clone the Repository
```bash
git clone https://github.com/nidhirai054-lgtm/Pet_adoption_platform.git
cd Pet_adoption_platform
```

### 2. Start MySQL
```bash
# macOS
sudo /usr/local/mysql/support-files/mysql.server start

# Verify connection
mysql -u root -proot123 -h 127.0.0.1 -P 3306
```

### 3. Configure Email (Notification Service)
Edit `notification-service/src/main/resources/application.properties`:
```properties
spring.mail.username=your-email@gmail.com
spring.mail.password=your-app-password
```
> Use a Gmail App Password — enable 2FA and generate one from Google Account settings.

### 4. Configure AI Chatbot (Optional)
Create `frontend/.env`:
```
VITE_OPENAI_API_KEY=your-openai-api-key
```
> Without this, the chatbot falls back to built-in FAQ responses.

### 5. Start All Services
```bash
chmod +x run.sh
./run.sh
```

### 6. Stop All Services
```bash
./run.sh stop
```

---

## 🌐 Access URLs

| URL | Description |
|-----|-------------|
| http://localhost:5173 | Frontend Application |
| http://localhost:8761 | Eureka Dashboard |
| http://localhost:8080/api | API Gateway |
| http://localhost:8081/swagger-ui.html | Auth Service Swagger |
| http://localhost:8082/swagger-ui.html | Shelter Service Swagger |
| http://localhost:8083/swagger-ui.html | Pet Service Swagger |
| http://localhost:8084/swagger-ui.html | Billing Service Swagger |
| http://localhost:8085/swagger-ui.html | Adoption Service Swagger |
| http://localhost:8086/swagger-ui.html | Notification Service Swagger |

---

## 🔐 Roles & Permissions

| Feature | ADMIN | SHELTER_STAFF | ADOPTER |
|---------|-------|---------------|---------|
| View Pets/Shelters/Adoptions | ✅ | ✅ | ✅ |
| Create/Edit Pets & Shelters | ✅ | ✅ | ❌ |
| Submit Adoption Request | ✅ | ✅ | ✅ |
| Approve/Reject Adoptions | ✅ | ✅ | ❌ |

### Promote a User to Admin
```sql
mysql -u root -proot123 -h 127.0.0.1 -P 3306 -e "
USE pet_auth_db;
UPDATE users SET role = 'ADMIN' WHERE username = 'your_username';
"
```

---

## 📡 API Reference

All services expose Swagger UI at `/swagger-ui.html`.

**Auth** (`/api/auth`)
- `POST /api/auth/register` — Register new user
- `POST /api/auth/login` — Login and get JWT

**Pets** (`/api/pets`)
- `GET /api/pets?species=dog&status=AVAILABLE&page=0&size=10` — List pets with filters
- `POST /api/pets` — Create pet _(ADMIN / SHELTER_STAFF)_
- `GET /api/pets/{id}/health-records` — Get health records

**Shelters** (`/api/shelters`)
- `GET /api/shelters?city=Mumbai&page=0&size=10` — List shelters with filters
- `POST /api/shelters` — Create shelter

**Adoptions** (`/api/adoptions`)
- `POST /api/adoptions` — Submit adoption request
- `PATCH /api/adoptions/{id}/status?status=APPROVED` — Update status

**Billing** (`/api/payments`)
- `POST /api/payments` — Create payment
- `PUT /api/payments/{id}/status` — Update payment status

**Notifications** (`/api/notifications`)
- `POST /api/notifications/email/welcome` — Send welcome email
- `POST /api/notifications/otp/generate` — Generate & send OTP
- `POST /api/notifications/otp/verify` — Verify OTP
- `POST /api/notifications/email/adoption-status` — Send adoption status email

---

## ⚙️ Enterprise Features

| Feature | Implementation |
|---------|---------------|
| JWT Authentication | `JwtAuthFilter` in API Gateway |
| RBAC | `ProtectedRoute` in frontend + role checks |
| AOP Logging | `LoggingAspect` in all services |
| Global Exception Handling | `GlobalExceptionHandler` in all services |
| Pagination & Filtering | Pet and Shelter services |
| Bean Validation | All DTOs with `@Valid` |
| Email Service | SMTP via Spring Mail |
| OTP Service | BCrypt hashed, 5-min expiry |
| AI Chatbot | PetBot widget with FAQ + OpenAI fallback |
| Retry Logic | Axios interceptor (3 attempts, backoff) |
| Correlation ID | `CorrelationIdFilter` in API Gateway |
| Service Discovery | Netflix Eureka |
| Load Balancing | Spring Cloud LoadBalancer |
| Circuit Breaker | Feign fallbacks |

---

## 🗄️ Database Schema

Databases are auto-created by Spring Boot JPA (`ddl-auto=update`):

| Database | Service |
|----------|---------|
| pet_auth_db | auth-service |
| pet_shelter_db | shelter-service |
| pet_pet_db | pet-service |
| pet_adoption_db | adoption-service |
| pet_billing_db | billing-service |
| pet_notification_db | notification-service |

---

## 📄 License

This project is licensed under the [MIT License](LICENSE).
