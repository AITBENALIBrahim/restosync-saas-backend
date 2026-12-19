# 🍽️ RestoSync Enterprise SaaS Restaurant Management Backend

**RestoSync ** is a production-ready, multi-tenant backend platform designed for Moroccan restaurants and multi-branch chains. Built with **Spring Boot**, **PostgreSQL**, **Spring Security 6 (JWT + RBAC)**, **Server-Sent Events (SSE)**, **Resilience4j**, and **Docker**, it handles the complete restaurant lifecycle from POS ordering and real-time kitchen displays to asynchronous recipe-based inventory deductions and revenue analytics.

---

## ✨ Key Features

- **Multi-Tenancy (Branch Isolation):** Request-level isolation using `ThreadLocal` (`TenantContext` + `TenantFilter`) via the `X-Branch-Id` HTTP header, with guaranteed cleanup in `finally` blocks.
- **Security & RBAC:** Stateless authentication with **JWT** (externalized secret via `.env`) and role-based access control for `ROLE_MANAGER`, `ROLE_CASHIER`, and `ROLE_KITCHEN`. Includes CORS configuration ready for React.js (`localhost:5173` / `localhost:3000`).
- **POS Order Management:** Full order lifecycle (`PENDING` → `PREPARING` → `READY` → `PAID`) with branch validation and event publishing.
- **Real-Time Kitchen Display System (KDS):** Live push updates via **SSE (`SseEmitter`)** partitioned per branch, complete with a **30-second scheduled heartbeat (`PING`)** to keep connections alive and auto-clean disconnected clients.
- **Resilient Table Reservations:** Concurrency protection using **Optimistic Locking** and **Resilience4j `@Bulkhead`** to prevent double-booking under high load.
- **Branch-Isolated Digital Menu & Caching:** Fast menu retrieval using **Spring Cache** keyed per branch (`TenantContext.getCurrentBranch()`), with automatic cache eviction on updates.
- **Asynchronous Recipe-Based Inventory:** `@Async` + `@EventListener` workflow that automatically deducts raw ingredients from the correct branch's stock when an order is paid, triggering low-stock threshold alerts.
- **Payments & Invoicing:** Secure payment processing with duplicate-payment protection, unique transaction references (`TXN-XXXXXXXX`), and branch-level revenue checks.
- **Analytics & Reporting:** JPQL aggregation endpoints for branch revenue, payment counts, and breakdown by payment method.
- **Global Exception Handling:** Centralized `@RestControllerAdvice` returning unified JSON error payloads (`ApiErrorResponse`) with proper HTTP status codes (`400`, `401`, `403`, `404`, `409`, `500`).
- **DevOps & Observability:** Multi-stage `Dockerfile` (non-root user), `docker-compose.yml` with PostgreSQL healthchecks, **Spring Boot Actuator**, and a custom `RestoSyncHealthIndicator`.

---

## 🛠️ Tech Stack

| Layer | Technology |
| :--- | :--- |
| **Language & Framework** | Java 21, Spring Boot (Web, Data JPA, Security, Cache, Actuator, Scheduling) |
| **Database** | PostgreSQL 16 (production / Docker) |
| **Security** | Spring Security 6, JJWT (HS256, BCrypt) |
| **Real-Time & Async** | Server-Sent Events (`SseEmitter`), Spring Events, `@Async`, `@Scheduled` |
| **Resilience** | Resilience4j (`@Bulkhead`, Spring AOP) |
| **Containerization** | Docker (multi-stage build), Docker Compose |
| **Build Tool** | Maven |

---

## 🚀 Getting Started (Docker Compose)

### 1. Prerequisites
- **Docker** & **Docker Compose** installed and running.
- (Optional) **Java 21** & **Maven** for local non-Docker runs.

### 2. Environment Configuration (`.env`)
Create a `.env` file in the root directory (next to `docker-compose.yml`). **Never commit this file.**

DB_NAME=restosync_db
DB_USER=restosync_admin
DB_PASSWORD=YourStrongPassword2026!
JWT_SECRET=RestoSyncMoroccoEnterpriseSuperSecretKeyForJwtAuthentication2026!
SERVER_PORT=8081

> **Note:** Port `8081` is used by default to avoid conflicts with local services like Jenkins on `8080`.

### 3. Build & Launch
docker compose up --build -d

PostgreSQL automatically creates the `restosync_db` database and Hibernate generates/updates the schema. Once healthy, check the API status:
curl http://localhost:8081/actuator/health

### 4. View Logs / Stop Containers
# Follow backend logs
docker compose logs -f restosync-backend

# Stop containers (preserves database volume)
docker compose down

# Stop and wipe database volume
docker compose down -v

---

## 🌱 Default Seeded Data (`DataSeeder`)

On a fresh database, `DataSeeder` automatically initializes the default branch **`AGADIR-01`** (*RestoSync Marina Agadir*), 8 tables, sample Moroccan dishes (beef tagine, chicken tagine, Moroccan mint tea) with linked inventory recipes, and 3 staff accounts:

| Role | Username | Password |
| :--- | :--- | :--- |
| **Manager** | `admin_agadir` | `Admin123!` |
| **Cashier** | `cashier_agadir` | `Cashier123!` |
| **Kitchen** | `chef_agadir` | `Chef123!` |

---

## 📡 API Endpoints Overview

Include the header `X-Branch-Id: AGADIR-01` for branch-scoped operations and `Authorization: Bearer <token>` for protected routes.

| Module | Method | Endpoint | Access | Description |
| :--- | :--- | :--- | :--- | :--- |
| **Auth** | `POST` | `/api/auth/signup` | Public | Register a new user (`roles`: array) |
| **Auth** | `POST` | `/api/auth/signin` | Public | Authenticate and receive JWT token |
| **Menu** | `GET` | `/api/menu` | Public | Get available branch menu (cached) |
| **Menu** | `GET` | `/api/menu/category/{category}` | Public | Filter available menu by category |
| **Menu** | `POST` | `/api/menu` | `MANAGER` | Add a new product (evicts branch cache) |
| **Menu** | `PATCH` | `/api/menu/{id}/availability` | `MANAGER` | Toggle product availability |
| **Tables** | `POST` | `/api/tables/{tableNumber}/reserve` | Authenticated | Reserve a table (Optimistic Locking) |
| **POS** | `POST` | `/api/pos/orders/create` | `CASHIER`, `MANAGER` | Create a new order & broadcast to KDS |
| **KDS** | `GET` | `/api/kds/stream` | `KITCHEN`, `MANAGER` | Subscribe to live SSE kitchen feed |
| **KDS** | `PATCH` | `/api/kds/orders/{id}/status?status=READY` | `KITCHEN`, `MANAGER` | Update status (`PREPARING` / `READY`) |
| **Payments** | `POST` | `/api/payments/pay` | `CASHIER`, `MANAGER` | Pay order & trigger async stock deduction |
| **Payments** | `GET` | `/api/payments/receipt/{reference}` | `CASHIER`, `MANAGER` | Retrieve receipt by transaction reference |
| **Inventory** | `GET` | `/api/inventory` | `MANAGER` | List branch ingredients and stock levels |
| **Inventory** | `GET` | `/api/inventory/low-stock` | `MANAGER` | List ingredients below `minThreshold` |
| **Inventory** | `PATCH` | `/api/inventory/{id}/restock` | `MANAGER` | Add stock quantity to an ingredient |
| **Analytics** | `GET` | `/api/analytics/revenue` | `MANAGER` | Get branch revenue & payment breakdown |
| **Health** | `GET` | `/actuator/health` | Public | System + custom business health check |

---

## 📁 Project Structure

```text
RestoSync/
├── src/main/java/com/example/RestoSync/
│   ├── config/          # DataSeeder
│   ├── controller/      # REST Controllers (Auth, Menu, POS, KDS, Payments, Inventory, Analytics)
│   ├── dto/             # Request/Response DTOs
│   ├── event/           # OrderCreatedEvent, OrderPaidEvent, OrderItemDto
│   ├── exception/       # ApiErrorResponse, GlobalExceptionHandler
│   ├── health/          # RestoSyncHealthIndicator
│   ├── model/           # JPA Entities (Product, Ingredient, PosOrder, Payment, Branch, User, TableEntity)
│   ├── multitenancy/    # TenantContext, TenantFilter
│   ├── repository/      # Spring Data JPA Repositories
│   ├── security/        # SecurityConfig, JwtUtils, AuthTokenFilter
│   └── service/         # Business logic (Menu, Kds, Payment, InventoryEventListener, etc.)
├── src/main/resources/
│   └── application.properties
├── Dockerfile
├── docker-compose.yml
├── pom.xml
└── README.md
```

---

## 🧪 Testing with Postman
1. Call `POST /api/auth/signin` with `admin_agadir` / `Admin123!` to obtain a JWT token.
2. Send `GET /api/menu` with `X-Branch-Id: AGADIR-01` twice and watch container logs to confirm `[Database Hit]` runs only once (Spring Cache).
3. Create an order (`POST /api/pos/orders/create`), pay it (`POST /api/payments/pay`), and check `GET /api/inventory` to verify asynchronous recipe deduction.
4. Call `GET /api/analytics/revenue` to confirm updated branch revenue.

---

## 📄 License
This project is developed as an enterprise SaaS backend portfolio & engineering project.