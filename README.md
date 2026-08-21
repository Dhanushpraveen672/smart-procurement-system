# Smart Procurement & Vendor Management System

An enterprise-grade, full-stack digital procurement platform designed to streamline vendor lifecycle management, purchase requisitions, automated purchase order dispatch, performance evaluations, and executive analytics.

Built using **Java 17**, **Spring Boot 3.2.5**, **MySQL 8.0**, and a **React 18 + Tailwind CSS** frontend.

---

## 🚀 Key System Features

1. **Vendor Onboarding & Compliance Management**
   - Self-service registration with automated 15-digit GSTIN format validation (`22AAAAA0000A1Z5`).
   - Duplicate GST/Email protection and status tracking (`PENDING`, `APPROVED`, `REJECTED`, `BLACKLISTED`).
2. **Purchase Requisition (PR) Workflow**
   - Internal request creation, role-based approval matrix, status lifecycle (`DRAFT` -> `SUBMITTED` -> `APPROVED` / `REJECTED`).
3. **Automated Purchase Order (PO) Module**
   - Generates POs from approved requisitions with auto-increment PO numbering (`PO-YYYY-XXXX`).
   - Line-item total calculation and workflow state progression (`CREATED` -> `SENT` -> `ACKNOWLEDGED` -> `DELIVERED` -> `CLOSED`).
4. **Smart Vendor Evaluation & Auto-Flagging Engine**
   - Weighted average performance formula: **Quality (40%)**, **Delivery Timeliness (35%)**, **Price Competitiveness (25%)**.
   - Auto-flags underperforming vendors for review if overall score falls below `3.0` across 3 consecutive evaluations.
5. **Executive Analytics & Dashboard**
   - JPQL aggregate queries for spend analysis (by Department, Vendor, Month) and top-performing vendors.
   - UI-ready chart data format (`labels[]`, `values[]`).
6. **Spring Security 3.x with JWT & Role Authorization**
   - HMAC-SHA256 JWT tokens, BCrypt password hashing, method-level `@PreAuthorize` rules (`ROLE_ADMIN`, `ROLE_PROCUREMENT_OFFICER`, `ROLE_APPROVER`, `ROLE_VENDOR`).

---

## 🛠 Technology Stack

### Backend
- **Core**: Java 17, Spring Boot 3.2.5
- **Modules**: `spring-boot-starter-web`, `spring-boot-starter-data-jpa`, `spring-boot-starter-security`, `spring-boot-starter-validation`
- **Database**: MySQL 8.0 / H2 In-Memory (Tests)
- **Security**: JJWT `0.11.5`, BCrypt
- **Documentation**: `springdoc-openapi-starter-webmvc-ui` 2.5.0
- **Build Tool**: Apache Maven

### Frontend
- **Framework**: React 18 (Vite SPA)
- **Styling**: Tailwind CSS v3 (Custom Violet Palette: `#7C3AED`, `#4C1D95`, `#F5F3FF`, `#DDD6FE`)
- **Icons & Charts**: `lucide-react`, `recharts`
- **HTTP Client**: `axios` with JWT request interceptor

---

## 📐 Entity Relationship (ER) Architecture

```mermaid
erDiagram
    USER ||--o{ PURCHASE_REQUISITION : "requests"
    USER ||--o{ PURCHASE_REQUISITION : "approves"
    PRODUCT ||--o{ PURCHASE_REQUISITION : "contains"
    VENDOR ||--o{ PURCHASE_ORDER : "receives"
    PURCHASE_REQUISITION ||--o| PURCHASE_ORDER : "generates"
    PURCHASE_ORDER ||--|{ PURCHASE_ORDER_ITEM : "includes"
    PRODUCT ||--o{ PURCHASE_ORDER_ITEM : "specifies"
    VENDOR ||--o{ CONTRACT : "holds"
    VENDOR ||--o{ VENDOR_EVALUATION : "evaluated"

    USER {
        Long id PK
        String name
        String email UK
        String password
        Role role
    }

    VENDOR {
        Long id PK
        String companyName
        String gstNumber UK
        String category
        VendorStatus status
        Double rating
    }

    PURCHASE_REQUISITION {
        Long id PK
        String department
        Double quantity
        RequisitionStatus status
    }

    PURCHASE_ORDER {
        Long id PK
        String poNumber UK
        BigDecimal totalAmount
        POStatus status
    }

    VENDOR_EVALUATION {
        Long id PK
        Double qualityScore
        Double deliveryScore
        Double priceScore
        Double overallScore
    }
```

---

## ⚡ Quick Start Guide

### Prerequisites
- Java 17 SDK
- Node.js 18+ & npm
- Docker & Docker Compose (Optional for containerized run)
- MySQL Server 8.0 (For local running)

---

### Option A: Running Containerized with Docker Compose (Recommended)

```bash
# Clone the repository and navigate to root directory
cd "Vendor Management System"

# Build and launch MySQL & Spring Boot containers
docker-compose up --build
```
The backend API will be available at `http://localhost:8080`.

---

### Option B: Local Maven & Frontend Run

#### 1. Start Spring Boot Backend
```bash
cd "smart-procurement-system"

# Compile and run unit/integration test suite
mvn clean test

# Run Spring Boot backend application
mvn spring-boot:run
```

#### 2. Start React Frontend
```bash
cd "../smart-procurement-frontend"

# Install frontend dependencies
npm install

# Start Vite React development server
npm run dev
```
Access the web frontend interface at `http://localhost:5173`.

---

## 🔐 Pre-seeded Demo Credentials (`data.sql`)

| Role | Email | Password | Allowed Capabilities |
| :--- | :--- | :--- | :--- |
| **System Admin** | `admin@procurement.com` | `password123` | Full administrative access, vendor approvals, blacklist, deletes |
| **Procurement Officer** | `officer@procurement.com` | `password123` | Create/submit requisitions, generate POs, dispatch orders |
| **Approver** | `approver@procurement.com` | `password123` | Approve or reject pending purchase requisitions |
| **Vendor** | `vendor@nexusit.com` | `password123` | View assigned purchase orders and company details |

---

## 📖 API Documentation & Swagger UI

Once the Spring Boot application is running, interactive API documentation is available at:

- **Swagger UI**: [http://localhost:8080/swagger-ui.html](http://localhost:8080/swagger-ui.html)
- **OpenAPI JSON Spec**: [http://localhost:8080/v3/api-docs](http://localhost:8080/v3/api-docs)

---

## 📬 Postman API Collection

A ready-to-import Postman Collection is included at the root of the repository:
- **File**: `smart_procurement_system_postman_collection.json`
- Includes pre-configured environment variables (`{{baseUrl}}`, `{{accessToken}}`) and test scripts that automatically capture JWT access tokens upon login.

---

## 🎨 Violet-Themed Frontend UI Highlights

The user interface follows a curated violet design palette (`#7C3AED`, `#4C1D95`, `#F5F3FF`, `#DDD6FE`):

- **Executive Analytics Dashboard**: Interactive KPI metrics, Recharts spend trend area charts, and top vendor bar charts.
- **Vendor Management Directory**: Filterable data table with search, status badges (`#22C55E`, `#F59E0B`, `#EF4444`), and registration modals.
- **Requisition & PO Workflow Hub**: Forms for internal requisitions, role-based approval buttons, and violet status timeline steppers.
- **Performance Scorecard Engine**: Progress bars in violet gradients, weighted average score calculations, and auto-flagged review alerts.
