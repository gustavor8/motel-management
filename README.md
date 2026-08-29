# 🏨 Motel Management System

> Enterprise RESTful API for Motel Operations Management built with Java 26, Spring Boot 4.1.1, PostgreSQL 17, Flyway, Hibernate Envers, and JWT Security.

**Tech Stack:** Java 26 · Spring Boot 4.1.1 · Lombok · Spring Security (JWT) · JPA/Hibernate · Hibernate Envers · PostgreSQL 17 · Flyway · Springdoc OpenAPI (Swagger) · Docker & Docker Compose

---

## 📋 Features & Architecture Highlights

- **Java 26 Ready:** Built and optimized for Java 26.
- **Unified Base Entity (`BaseEntity`):** Centralized base class for all domain entities providing `active` status, `deletedAt` (soft-delete), `createdAt`, and `updatedAt`.
- **Global Soft Delete:** Entities use `@SQLRestriction("deleted_at IS NULL")` to transparently filter soft-deleted records across all JPA queries while preserving historical data.
- **Dual-Layer Audit Logging:** 
  - *JPA Auditing:* Automates timestamping (`created_at`, `updated_at`).
  - *Hibernate Envers:* Tracks full entity revision history in dedicated `_aud` tables with user attribution captured in `revinfo`.
- **Financial & Price Snapshots:**
  - *Suite Rate Snapshot:* `Rental` locks `baseRateAtStart` at check-in so mid-stay suite price changes do not alter ongoing rental charges.
  - *Item Price Snapshot:* `ConsumptionItem` locks `unitPrice` at purchase time so future product price updates do not modify past guest bills.
- **Shift & Cash Drawer Reconciliation (`closingShift`):** `Rental` tracks both opening shift (`shift`) and checkout shift (`closingShift`) to credit revenue to the operator on duty during checkout.
- **Persistent Docker Containerization:** Configured with Docker & Docker Compose utilizing PostgreSQL 17 and named volume (`postgres_data`) for full data persistence across container rebuilds and restarts.
- **Dynamic Entity Management:** Suites, Products, and Roles are managed dynamically in the database.
- **Lookup Tables over Enums:** All status codes, types, and movement classifications are stored in database lookup tables (`suite_types`, `suite_statuses`, `shift_statuses`, `rental_statuses`, `movement_types`) to eliminate hardcoded enums.
- **Single Open Shift Rule:** Enforces that only **1 shift can be OPEN** at any time.
- **Automated Inventory Control:** Product stock is automatically decremented upon consumption and restored upon cancellation or item removal.
- **Specification Queries & Validated Filter DTOs:** All GET search endpoints use JPA Criteria API Specifications with constant constraint fields.
- **Standardized Date/Time Formatting:** Dates and times are formatted as `dd/MM/yyyy HH:mm`.
- **OpenAPI 3.0 / Swagger Documentation:** Integrated Swagger UI with JWT Bearer authentication scheme.

---

## 🏗️ Project Structure

```
management.motel
├── config/              # SecurityConfig, OpenApiConfig, JpaAuditingConfig, AuditRevisionListener
├── controller/          # REST API Controllers (Swagger Annotated)
├── dto/                 # Request & Response DTOs
├── entity/              # JPA Entities (BaseEntity, Hibernate Envers @Audited, DB Lookups)
├── exception/           # Custom Exceptions & GlobalExceptionHandler
├── repository/          # Spring Data Repositories + JpaSpecificationExecutor
├── security/            # JWT Token Provider, Filter & UserDetailsService
├── service/             # Transactional Business Services
├── specification/       # JPA Criteria API Specifications
├── Dockerfile           # Multi-stage Docker build (Java 26)
└── docker-compose.yml   # Docker Compose stack with persistent volume
```

---

## 📊 Database Schema (Flyway Migrations)

### V1__create_schema.sql
- Core tables and lookup tables with soft delete (`deleted_at`) and audit columns (`active`, `created_at`, `updated_at`).

### V2__insert_initial_data.sql
- Pre-populates lookup tables and default admin account (`admin` / `admin123`).

### V3__create_envers_audit_tables.sql
- Dedicated audit history tables (`products_aud`, `suites_aud`, `employees_aud`, `rentals_aud`, `shifts_aud`, `consumption_items_aud`, `stock_movements_aud`, `revinfo`).

---

## 🚀 How to Run with Docker Compose

### 1. Start Docker Stack (Java 26 + PostgreSQL 17)
Run the following command to start PostgreSQL 17 and the Java 26 Backend API automatically:

```bash
docker compose up -d --build
```

- The PostgreSQL container uses a persistent named volume (`postgres_data`). Data **will NOT be lost** if containers are stopped or removed.
- Flyway automatically runs database migrations on startup.

### 2. Check Logs
```bash
docker compose logs -f backend
```

### 3. Access Swagger UI Documentation
Open your browser and navigate to:
```
http://localhost:8888/swagger-ui.html
```

Default Admin Credentials:
- **Username:** `admin`
- **Password:** `admin123`

### 4. Stop Docker Stack
```bash
docker compose down
```
*(Data remains safe in `postgres_data` volume).*
