# Spring National Bank — Bank Management System

A complete, production-style **Bank Management System** built with **Spring Boot 3**, **Spring Security**, **Spring Data JPA / Hibernate**, **PostgreSQL**, and a server-rendered **Thymeleaf + Bootstrap Icons + Chart.js** frontend. No JavaScript frameworks — one self-contained Spring Boot project that runs in the browser.

---

## Features

**Two roles with Role-Based Access Control (Spring Security):**

- **Admin** — dashboard with charts & statistics, manage tellers (add / edit / delete / activate / deactivate / reset password), manage customers, manage accounts (open / activate / freeze / close), view all transactions, activity logs, daily & monthly reports with **PDF and Excel export**, profile & change password.
- **Teller** — dashboard, register customers, open accounts, **deposit / withdraw / transfer**, printable receipts, transaction history search, profile & change password.

**Core banking rules enforced server-side:**

- Unique account numbers and national IDs
- Email & phone validation
- Withdrawal cannot exceed balance
- Deposit / transfer amounts must be greater than zero
- Transfers verify both sender and receiver accounts (paired TRANSFER_IN / TRANSFER_OUT records)
- Customers cannot be deleted while non-closed accounts exist
- Closed accounts reject all transactions; frozen accounts block withdrawals and transfers

**Security:** BCrypt password hashing, role-based authorization, session management & timeout, CSRF protection, remember-me, custom login & access-denied pages.

---

## Technology Stack

| Layer     | Technology |
|-----------|------------|
| Language  | Java 17 |
| Framework | Spring Boot 3.2.x |
| Security  | Spring Security 6 |
| Data      | Spring Data JPA + Hibernate |
| Database  | PostgreSQL |
| View      | Thymeleaf, HTML5, CSS3, JavaScript |
| UI        | Bootstrap Icons, Chart.js |
| Reports   | OpenPDF (PDF), Apache POI (Excel) |
| Build     | Maven |
| Utility   | Lombok |

---

## Prerequisites

- **JDK 17** (`java -version` should report 17)
- **Maven 3.8+** (or use the IntelliJ-bundled Maven)
- **PostgreSQL 13+** running locally on port `5432`
- **IntelliJ IDEA** (Community or Ultimate)

---

## Setup

### 1. Create the database

In `psql` or pgAdmin:

```sql
CREATE DATABASE bank_management;
```

The application uses `spring.jpa.hibernate.ddl-auto=update`, so **all tables are created automatically** on first run. A full reference schema is also provided at `src/main/resources/db/schema.sql` if you prefer to create tables manually.

### 2. Configure database credentials

Edit `src/main/resources/application.properties` if your PostgreSQL username/password differ from the defaults:

```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/bank_management
spring.datasource.username=postgres
spring.datasource.password=postgres
```

### 3. Open & run in IntelliJ IDEA

1. **File → Open** and select the project folder (the one containing `pom.xml`).
2. Wait for IntelliJ to import the Maven project and download dependencies.
3. Run `BankManagementSystemApplication` (green ▶ next to the `main` method), **or** from a terminal:

   ```bash
   mvn spring-boot:run
   ```

### 4. Open in the browser

```
http://localhost:8080
```

You'll be redirected to the login page.

---

## Demo Logins

Seeded automatically at first startup (passwords stored BCrypt-hashed):

| Role   | Username  | Password   |
|--------|-----------|------------|
| Admin  | `admin`   | `admin123` |
| Teller | `teller1` | `teller123`|

Two sample customers (with accounts) are also seeded so you can immediately test deposits, withdrawals, and transfers.

> Seeding is controlled by `app.seed.enabled=true` in `application.properties`. Set it to `false` to disable.

---

## Project Structure

```
bank-management-system/
├── pom.xml
├── README.md
└── src/main/
    ├── java/com/bank/bms/
    │   ├── BankManagementSystemApplication.java
    │   ├── config/        # SecurityConfig, DataInitializer, success handler
    │   ├── controller/    # Auth, Admin, Teller, Report controllers
    │   ├── dto/           # Request/response DTOs with Bean Validation
    │   ├── entity/        # JPA entities + enums
    │   ├── exception/     # Custom exceptions + GlobalExceptionHandler
    │   ├── mapper/        # Entity <-> DTO mappers
    │   ├── repository/    # Spring Data JPA repositories
    │   ├── security/      # CustomUserDetails(Service)
    │   ├── service/       # Service interfaces
    │   │   └── impl/      # Service implementations (business rules)
    │   └── util/          # ReferenceGenerator, AppConstants
    └── resources/
        ├── application.properties
        ├── db/schema.sql              # Reference SQL schema + sample data
        ├── static/css/styles.css      # Full design system
        ├── static/js/app.js           # Sidebar, modals, dark mode, toasts
        └── templates/                 # Thymeleaf views
            ├── login.html
            ├── fragments/             # layout, forms, profile (reusable)
            ├── admin/                 # dashboard, tellers, customers, accounts, ...
            ├── teller/                # dashboard, transactions, receipt, history, ...
            └── error/                 # access-denied, custom-error
```

---

## Architecture

Clean layered architecture following SOLID principles:

`controller → service (interface) → service.impl → repository → entity`

- **DTOs** carry validated input (`jakarta.validation` annotations).
- **GlobalExceptionHandler** (`@ControllerAdvice`) renders friendly error pages and flash messages.
- **Activity logging** records key actions for the admin audit trail.

---

## Reports & Export

From **Admin → Reports**, generate **Daily** or **Monthly** transaction reports and export them as **PDF** (OpenPDF) or **Excel** (Apache POI), or print directly from the browser. Teller receipts are print-optimized via a dedicated print stylesheet.

---

## Troubleshooting

- **Port 8080 in use** — change `server.port` in `application.properties`.
- **Login fails after manual SQL seeding** — the runtime `DataInitializer` is the authoritative source of BCrypt hashes; let the app seed users, or generate your own hashes with `BCryptPasswordEncoder`.
- **Database connection refused** — confirm PostgreSQL is running and the `bank_management` database exists, and that the credentials in `application.properties` match.

---

© Spring National Bank — built for educational/demonstration purposes.
