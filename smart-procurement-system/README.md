# Smart Procurement & Vendor Management System

An enterprise-grade, RESTful web platform designed to streamline vendor lifecycle management and procurement workflows. Built using **Java 17** and **Spring Boot 3.x**.

---

## 🎯 System Purpose & Core Modules

The **Smart Procurement & Vendor Management System** provides an end-to-end digital procurement process with five core operational modules:

1. **Vendor Onboarding & Management**
   - Self-service vendor registration, compliance checking, profile management, and documentation verification.
2. **Purchase Requisitions (PR)**
   - Internal purchase requests, multi-tier approval routing, budget validation, and status tracking.
3. **Purchase Orders (PO)**
   - Automatic conversion of approved requisitions to purchase orders, vendor dispatch, and fulfillment tracking.
4. **Contract Management**
   - Contract lifecycle tracking, terms repository, expiration/renewal alerts, and SLA monitoring.
5. **Vendor Performance Scoring**
   - Data-driven vendor evaluations based on delivery timeliness, quality ratings, cost efficiency, and automated scorecard metrics.

---

## 🛠 Tech Stack & Dependencies

- **Java Version**: 17
- **Framework**: Spring Boot 3.2.5
- **Build Tool**: Apache Maven
- **Modules**:
  - `spring-boot-starter-web` - Building RESTful API web applications
  - `spring-boot-starter-data-jpa` - Data persistence with JPA / Hibernate
  - `spring-boot-starter-security` - Authentication and authorization mechanisms
  - `spring-boot-starter-validation` - Request DTO bean validation (`@NotNull`, `@Valid`, `@Size`, etc.)
  - `mysql-connector-j` - MySQL Database Connectivity
  - `lombok` - Reducing boilerplate Java code (`@Data`, `@Builder`, `@AllArgsConstructor`, etc.)
  - `springdoc-openapi-starter-webmvc-ui` - OpenAPI 3 / Swagger UI API interactive documentation

---

## 📂 Project Package Structure (`com.procurement.system`)

```
com.procurement.system
├── config          # SecurityFilterChain, Cors, and Swagger/OpenAPI configurations
├── controller      # REST Controllers exposes API endpoints
├── service         # Business logic interfaces & implementation services
├── repository      # Spring Data JPA Repository interfaces
├── entity          # Database JPA Entities
├── dto             # Request/Response Data Transfer Objects & Validation rules
├── exception       # Global Exception Handler (ControllerAdvice) & custom exceptions
├── security        # Custom authentication providers, JWT filters & user details
└── util            # Common helper functions, constants, and utilities
```

---

## ⚙ Application Profiles & Configuration

The application supports profile-driven configuration via YAML files in `src/main/resources`:

- **Active Profile**: `dev` (configured in `application.yml`)
- **Server Port**: `8080`

### Profiles Overview

- **Development (`application-dev.yml`)**:
  - Database: `jdbc:mysql://localhost:3306/procurement_db?createDatabaseIfNotExist=true`
  - DDL Auto: `update`
  - SQL Logging: Enabled (`show-sql: true`)

- **Production (`application-prod.yml`)**:
  - Database: Configured via environment variables (`SPRING_DATASOURCE_URL`, `SPRING_DATASOURCE_USERNAME`, `SPRING_DATASOURCE_PASSWORD`)
  - DDL Auto: `validate`
  - SQL Logging: Disabled

---

## 🚀 Getting Started

### Prerequisites

- Java 17 SDK
- Maven 3.8+
- MySQL Server 8.x running on port `3306`

### Running the Application

```bash
# Navigate into the project folder
cd smart-procurement-system

# Compile project
mvn clean compile

# Run application with default (dev) profile
mvn spring-boot:run
```

---

## 📖 API Documentation & Swagger UI

Once the application is running, you can access the interactive Swagger UI and OpenAPI documentation at:

- **Swagger UI**: [http://localhost:8080/swagger-ui.html](http://localhost:8080/swagger-ui.html)
- **OpenAPI JSON Docs**: [http://localhost:8080/v3/api-docs](http://localhost:8080/v3/api-docs)

---

## 🛡 Global Exception Handling

The system includes a centralized `@RestControllerAdvice` (`GlobalExceptionHandler`) that formats all API errors into a standardized `ErrorResponse` structure:

```json
{
  "timestamp": "2026-08-21T18:45:00",
  "status": 422,
  "error": "Unprocessable Entity",
  "message": "Validation failed for one or more fields",
  "path": "/api/v1/vendors",
  "validationErrors": [
    {
      "field": "taxId",
      "rejectedValue": "",
      "message": "Tax ID is required for vendor onboarding"
    }
  ]
}
```
