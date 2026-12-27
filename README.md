<div align="center">

<a href="https://github.com/BhaanuG/Zyndex-MS">
  <img src="https://raw.githubusercontent.com/BhaanuG/Zyndex-MS/main/public/logo.svg" alt="Zyndex Logo" width="100" height="100" />
</a>

# ZYNDEX

### Enterprise Distributed Academic Learning & Digital Resource Management Platform

<p align="center">
  <b>Architected, Engineered & Authored Solely by <a href="mailto:Bhaanugali@gmail.com">Bhaanu G (Bhaanu Gali)</a></b><br/>
  <code>Platform Maintainer & Principal Systems Architect</code><br/>
  <a href="mailto:Bhaanugali@gmail.com">Bhaanugali@gmail.com</a> &bull; <a href="mailto:2400030952@kluniversity.in">2400030952@kluniversity.in</a> &bull; <a href="https://github.com/BhaanuG/Zyndex-MS">GitHub Repository</a>
</p>

---

<p align="center">
  <a href="#core-architectural-highlights"><img src="https://img.shields.io/badge/Architecture-Poly--Service%20Microservices-blueviolet?style=for-the-badge" alt="Architecture" /></a>
  <a href="#backend-runtime-specifications"><img src="https://img.shields.io/badge/Java-21%20LTS-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white" alt="Java 21 LTS" /></a>
  <a href="#backend-runtime-specifications"><img src="https://img.shields.io/badge/Spring%20Boot-4.2.1-6DB33F?style=for-the-badge&logo=springboot&logoColor=white" alt="Spring Boot 4.2.1" /></a>
  <a href="#backend-runtime-specifications"><img src="https://img.shields.io/badge/Spring%20Cloud-2026.0.1-6DB33F?style=for-the-badge&logo=spring&logoColor=white" alt="Spring Cloud 2026.0.1" /></a>
  <a href="#frontend-runtime-specifications"><img src="https://img.shields.io/badge/React-18.3.1-61DAFB?style=for-the-badge&logo=react&logoColor=black" alt="React 18" /></a>
  <a href="#frontend-runtime-specifications"><img src="https://img.shields.io/badge/Vite-6.4.6-646CFF?style=for-the-badge&logo=vite&logoColor=white" alt="Vite 6" /></a>
  <a href="#frontend-runtime-specifications"><img src="https://img.shields.io/badge/Tailwind%20CSS-4.1.12-38B2AC?style=for-the-badge&logo=tailwindcss&logoColor=white" alt="Tailwind CSS 4" /></a>
  <a href="#database-runtime-specifications"><img src="https://img.shields.io/badge/MySQL-8.4%20LTS-4479A1?style=for-the-badge&logo=mysql&logoColor=white" alt="MySQL 8.4" /></a>
  <a href="#containerization--orchestration"><img src="https://img.shields.io/badge/Docker-28.0%20Compose-2496ED?style=for-the-badge&logo=docker&logoColor=white" alt="Docker & Compose" /></a>
  <a href="#frontend-runtime-specifications"><img src="https://img.shields.io/badge/Nginx-Reverse%20Proxy-009639?style=for-the-badge&logo=nginx&logoColor=white" alt="Nginx" /></a>
</p>

<p align="center">
  <a href="LICENSE"><img src="https://img.shields.io/badge/License-MIT%20(Exclusive%20Attribution)-yellow?style=flat-square" alt="License" /></a>
  <a href=".github/SECURITY.md"><img src="https://img.shields.io/badge/Security-Cryptographic%20OTP%20%26%20JWT-2ea44f?style=flat-square" alt="Security" /></a>
  <a href=".github/ACCESSIBILITY.md"><img src="https://img.shields.io/badge/Accessibility-WCAG%202.1%20AA%20%26%20Section%20508-blue?style=flat-square" alt="Accessibility" /></a>
  <img src="https://img.shields.io/badge/Build%20Status-Passing%20(0%20Errors)-brightgreen?style=flat-square" alt="Build Status" />
  <img src="https://img.shields.io/badge/Deployment-Oracle%20Cloud%20Infrastructure%20(OCI)-F80000?style=flat-square&logo=oracle&logoColor=white" alt="Deployment" />
</p>

<p align="center">
  <a href="#system-architecture--microservices-topology"><b>System Topology</b></a> &bull;
  <a href="#core-architectural-highlights"><b>Architectural Highlights</b></a> &bull;
  <a href="#microservice-registry-and-port-allocation"><b>Service Ports</b></a> &bull;
  <a href="#10-comprehensive-rest-api-reference"><b>REST API Documentation</b></a> &bull;
  <a href="#pin-to-pin-local-cluster-execution"><b>Cluster Quickstart</b></a> &bull;
  <a href="#17-quantitative-codebase-statistics--metrics"><b>Quantitative Metrics</b></a>
</p>

</div>

---

### Executive Architectural Abstract

**Zyndex** is a production-grade, distributed academic learning and digital resource management platform designed for universities, campus libraries, research labs, and academic consortia. The platform reduces content redistribution risks and resolves fragmented student entitlements through:

- **Strict Cryptographic Perimeter**: Dynamic 4-digit TLS-relayed OTP authentication, multi-device session management with real-time active session monitoring, 24-hour trusted device recognition with daily midnight IST reset, single-session token version enforcement (`session_token_version`), and signed JWT access tokens that are checked against current session state.

- **Page-Limited PDF Slicing & Advanced Hardware Reader**: Proprietary academic documents are sliced on-the-fly in heap memory via Apache PDFBox for unverified and evaluation tiers, restricting complete-file delivery to entitled requests. The interactive in-browser PDF reader features persistent zoom across page turns, browser-style focal-point zoom for laptop trackpads (Ctrl+Wheel / 2-finger pinch) and touchscreens, and mobile horizontal swipe page transitions.

- **Real-Time Telemetry Engine**: Continuous 15-second client heartbeat aggregation that accurately measures active reading duration, total unique readers, and concurrent live sessions.

- **Dedicated UPI Checkout & Verified Reconciliation**: Dedicated multi-segment checkout route (`/Zyndex/User/:name/:email/Profile/Billing/:amount/Payment/:orderId/UTR/*`) featuring real-time analog clock hands with digital countdown (5-minute QR window, 10-minute UTR window), live UPI payment intent generation, pending bank-reference verification without granting unverified paid access, bank UTR hold verification, browser-authenticated invoice viewer (`/Zyndex/Invoice/:id`), and administrative reconciliation portal. Non-UPI rails (Cards, Net Banking, Wallets) are explicitly guarded under "Coming Soon" with simulated auto-settlement disabled.

- **Unified Custom In-App Modal Dialog Framework**: Complete replacement of insecure native browser alert/confirm URL banners with unified, accessible, glassmorphic modal popups (`DialogContext`) across user and administrator workflows.

---

### Engineering & Systems Matrix

| Architecture Dimension | Technical Implementation | Operational SLA / Characteristic |
| :--- | :--- | :--- |
| **System Model** | Poly-Service Distributed Microservices | Zero shared memory; independent process isolation |
| **Edge Gateway** | Spring Cloud Gateway on Netty (Reactive Non-Blocking I/O) | Sub-50ms reverse-proxy routing; global CORS & rate limiting |
| **Service Registry** | Netflix Eureka Service Discovery | Real-time 30s heartbeat leasing & client-side load balancing |
| **Perimeter Security** | `X-Gateway-Secret` Internal Header Validation | Downstream services block direct external access |
| **Identity & Hashing** | Spring Security 7.2.1 + BCrypt (Adaptive Salt Factor 10) | Brute-force resistant credential storage |
| **Persistence Layer** | MySQL 8.4 LTS with InnoDB Engine | ACID transaction boundaries with relational referential integrity |
| **Frontend Framework** | React 18.3.1 SPA via Vite 6 + Tailwind CSS 3.4 | Dynamic code-split bundle; client-side routing fallback |
| **Sole Authority** | **Bhaanu G (Bhaanu Gali)** | All system designs, IP, and platform rights reserved |

---

## System Architecture & Microservices Topology

[![Architecture diagram of bhaanug/zyndex-ms](https://gitdiagram.com/bhaanug/zyndex-ms/diagram.png)](https://gitdiagram.com/bhaanug/zyndex-ms?utm_source=readme&utm_medium=picture)

<br/>

```mermaid
flowchart TD
    subgraph ClientLayer["🖥️ Presentation & Edge Tier"]
        UI["Zyndex Web SPA\n(React 18 + Vite 6 + Tailwind CSS)"]
    end

    subgraph GatewayTier["🛡️ Reverse Proxy & Edge Perimeter"]
        GW["API Gateway (Port 8080)\nSpring Cloud Gateway + Stateless JWT Validation"]
    end

    subgraph DiscoveryTier["🧭 Discovery & Service Mesh"]
        EUREKA["Eureka Service Registry (Port 8761)\nHeartbeat Monitoring & Distributed Registry"]
    end

    subgraph ServiceMesh["⚙️ Autonomous Domain Microservices (Java 21 LTS + Spring Boot 4.2.1)"]
        AUTH["auth-service (8081)\nIdentity, 4-Digit OTP, 24h Trust, BCrypt"]
        CONTENT["content-service (8082)\nCatalog, PDFBox Slicing, Metadata"]
        ACCESS["access-service (8083)\nTier Entitlements, Quotas, Token Issuance"]
        USAGE["usage-service (8084)\nTelemetry Heartbeats, Aggregation Engine"]
        SUB["subscription-service (8085)\nUPI QR Intent, 12-Digit UTR Hold Pipeline"]
    end

    subgraph StorageTier["💾 Persistence & State Store"]
        DB[("MySQL 8.4 Enterprise RDBMS\nACID Distributed Schemas")]
    end

    UI -->|"HTTPS / REST"| GW
    GW -.->|"Service Discovery"| EUREKA
    AUTH -.->|"Self-Registration"| EUREKA
    CONTENT -.->|"Self-Registration"| EUREKA
    ACCESS -.->|"Self-Registration"| EUREKA
    USAGE -.->|"Self-Registration"| EUREKA
    SUB -.->|"Self-Registration"| EUREKA

    GW -->|"X-Gateway-Secret"| AUTH
    GW -->|"X-Gateway-Secret"| CONTENT
    GW -->|"X-Gateway-Secret"| ACCESS
    GW -->|"X-Gateway-Secret"| USAGE
    GW -->|"X-Gateway-Secret"| SUB

    AUTH --> DB
    CONTENT --> DB
    ACCESS --> DB
    USAGE --> DB
    SUB --> DB
```

---

## 💎 Production Benchmarks & Architectural Highlights

| Enterprise Dimension | Architectural Implementation | Engineering Benefit |
| :--- | :--- | :--- |
| **Edge Routing & Perimeter** | Spring Cloud Gateway on Netty (Non-Blocking Reactive I/O) | Reactive API routing; latency depends on hosting and workload. |
| **Stateless Authentication** | HMAC-signed JWTs with Claims-based RBAC | Protected requests also verify current session version and account status at the auth service. |
| **Two-Factor OTP Relay** | `java.security.SecureRandom` + TLS SMTP Mail Dispatch | Brute-force protected 4-digit numeric verification with 2-minute TTL. |
| **Page-Limited PDF Slicing** | Dynamic in-memory Apache PDFBox Bytecode Stream | Restricts the online reader to entitled pages; no browser-based DRM guarantees against every form of copying. |
| **Real-Time Telemetry** | 15-Second Ping Heartbeat Aggregation Engine | Real-time tracking of active readers and session lengths. |
| **UPI Reconciliation Pipeline** | Direct UPI Deep Links + 12-Digit Bank UTR Hold Verification | Frictionless Indian payments without card credentials. |
| **Accessibility Compliance** | WCAG 2.1 Level AA + Section 508 Standards | Fully keyboard navigatable with 4.5:1 contrast ratios and ARIA tags. |

---

## 📑 Executive Table of Contents

1. [Platform Overview & Mission Architecture](#1-project-identity--overview)

2. [Domain Problem Statement & Solution Matrix](#2-what-is-zyndex-concept-domain--user-journeys)

3. [Function-by-Function Source Code Inventory](#3-function-by-function-source-code-inventory)

4. [Exact End-to-End Execution Flow Traces](#4-exact-end-to-end-execution-flow-traces)

5. [Business Logic & Rules Knowledge Base](#5-business-logic--rules-knowledge-base)

6. [Complete Codebase Directory & File Reference](#6-complete-codebase-directory--file-reference)

7. [Complete Microservices System Architecture](#7-complete-microservices-system-architecture)

8. [Frontend Architecture & Page-by-Page Reference](#8-frontend-architecture--page-by-page-reference)

9. [Security, Authentication & JWT Traceability](#9-security-authentication--jwt-traceability)

10. [Comprehensive REST API Reference](#10-comprehensive-rest-api-reference)

11. [Database Architecture, Schemas & Mermaid ER Diagrams](#11-database-architecture-schemas--mermaid-er-diagrams)

12. [Payment Gateway & Subscription Architecture](#12-payment-gateway--subscription-architecture)

13. [Pin-to-Pin Practical Debugging Handbook](#13-pin-to-pin-practical-debugging-handbook)

14. [Installation, Setup & Local Execution Guide](#14-installation-setup--local-execution-guide)

15. [Testing Documentation & Verification Suites](#15-testing-documentation--verification-suites)

16. [Deployment, Production Readiness & Known Risks](#16-deployment-production-readiness--known-risks)

17. [Quantitative Codebase Statistics & Metrics](#17-quantitative-codebase-statistics--metrics)

18. [Glossary of Technical Terminology](#18-comprehensive-glossary-of-technical-concepts--expanded-acronyms)

19. [Developer Quick Navigation Index](#19-developer-quick-navigation-index)

20. [Comprehensive Explanation of Technologies & Concepts Used in the Platform](#20-comprehensive-explanation-of-technologies--concepts-used-in-the-platform)

---

## 1. Project Identity & Overview

**Zyndex** is a production-grade, distributed digital library and academic resource repository. Designed for higher-education institutions, university campuses, and research organizations, Zyndex provides an end-to-end ecosystem connecting students, researchers, faculty, and administrators with textbooks, academic journals, syllabus guides, research papers, and lecture materials under strict digital access governance, multi-tiered subscription memberships, automated email notifications, and real-time telemetry analytics.

### 1.1 The Problem Zyndex Solves

Academic institutions and independent publishers face severe digital content distribution challenges:
- **Uncontrolled Redistribution & Copyright Infringement**: Universities struggle to distribute copyrighted textbooks and reference materials safely without risk of unauthorized downloading and redistribution.

- **Disconnected Identity & Entitlements**: Traditional learning systems maintain user accounts separately from tier subscriptions, leading to fractured student access and complex entitlement enforcement.

- **Absence of Verifiable Telemetry**: Academic leadership lacks granular data regarding which textbooks students actively read, how many minutes are spent per subject, and whether students meet reading quotas.

- **Payment Verification Complexities in Emerging Markets**: Traditional recurring card billing frequently fails in India due to e-mandate banking regulations. Zyndex solves this through direct **UPI intent and QR code generation**, 12-digit UTR reference submission, and an administrative verification portal.

### 1.2 Quick Project Reference Table

| Attribute | Implementation Details |
| :--- | :--- |
| **Project Name** | **Zyndex** |
| **Primary Domain** | Enterprise Academic Resource Management & Tiered Content Delivery |
| **Architecture** | Poly-Service Microservices orchestrated via Netflix Eureka and Spring Cloud Gateway |
| **Backend Stack** | Java 21 LTS, Spring Boot 4.2.1, Spring Cloud 2026.0.1, Spring Security 7.2.1, JJWT 0.13.0, Spring JDBC |
| **Frontend Stack** | Pure React 18.3.1 (JavaScript + JSX), Vite 6.4.6, Tailwind CSS 4.1.12, Recharts 2.15.2, Lucide Icons |
| **Database Architecture** | MySQL 8.x with 5 isolated schemas (`zyndex_auth`, `zyndex_content`, `zyndex_access`, `zyndex_usage`, `zyndex_subscription`) |
| **Authentication & Tokens**| JWT (HMAC-SHA256, 2h 30m session timeout, prompt at 2h), 4-digit numeric OTPs via SMTP, 24h trusted device bypass, BCrypt password hashing, RBAC |
| **Payment Verification** | Direct UPI QR code generation, 180s/300s session timers, 12-digit UTR submission, 2-minute Verification Hold Processing modal, Admin Review Hold |
| **Community & Compliance**| MIT License, Code of Conduct, Contributing Guide, Security Policy, Accessibility Statement, GitHub Issue & PR Templates |
| **Inter-Service Security**| `X-Gateway-Secret` header validation via `GatewaySecretFilter` across all downstream services |
| **Local Startup** | `npm run dev:all` (orchestrates all 7 Java microservices and the Vite frontend concurrently) |
| **Compilation Status** | Maven compilation and packaging of all seven backend services; focused regression and local HTTP integration checks passed. Vite build previously passed; full MySQL deployment verification remains outstanding. |

---

## 2. What is Zyndex? Concept, Domain & User Journeys

### 2.1 Core Business Concepts & Roles

Zyndex models the academic ecosystem around three foundational concepts: **Catalog Resources**, **Access Entitlements**, and **Reading Telemetry**.

1. **Digital Publishing & Catalog Model**:

   - Content is categorized into **Textbooks**, **Academic Journals**, **Research Papers**, **Syllabus Modules**, and **Lecture Notes**.

   - Resources are organized by academic level (`Undergraduate`, `Postgraduate`, `PhD`), department (`Computer Science`, `Electrical Engineering`, etc.), semester, and required tier (`FREE`, `STUDENT_BASIC`, `STUDENT_PLUS`, `RESEARCHER_PRO`).

   - Files are stored on the server filesystem under `backend/uploads/` and streamed securely. For documents that require a higher plan tier, users are granted a 7-page preview cap with live total page counts, allowing readers to preview the first 7 pages before upgrading. Free users retain unlimited page reading on all resources designated for their plan.

2. **Subscription & Entitlement Model**:

   - **Free / Demo**: Unlimited reading on accessible catalog documents, 7-page preview cap on locked higher-tier documents, maximum 5 readings per day, online viewing only.

   - **Student Basic (₹99/mo)**: Digital books, academic journals, unlimited online reading, personal reading history.

   - **Student Plus (₹199/mo)**: Entire catalog, digital books, journals, research documents, offline browser saving, advanced semantic filtering, engagement metrics.

   - **PhD Scholar / Researcher (₹499/mo)**: Complete research collection, citation exports, download permissions for authorized documents, researcher analytics.

   - **University (₹1,00,000/yr) & Enterprise (₹3 - 5 Lakh/yr)**: Campus-wide SSO access, bulk student seats, institutional reporting, and administrative controls.

3. **Telemetry & Reading Duration**:

   - While a student reads a document, the browser reader executes periodic heartbeats (`POST /api/resources/{id}/track-duration` and `/api/usage/records`).

   - Telemetry data is recorded in `zyndex_usage.usages` and aggregated in real-time, computing active sessions (users active within 15 minutes) and total reading time formatted into hours, minutes, and seconds.

### 2.2 End-to-End User Journeys

```mermaid
journey
    title Student & Administrator User Journeys
    section Student Discovery
      Visit Landing Page: 5: Student
      Explore Catalog & Categories: 4: Student
      Register Account: 3: Student
      Receive 4-digit OTP Email: 4: Student
      Verify OTP & Log In: 5: Student
    section Subscription & Payment
      Select Student Plus Plan: 4: Student
      Generate UPI QR Code: 5: Student
      Scan with PhonePe/GPay: 4: Student
      Submit 12-digit UTR: 4: Student
      Payment Status set to In Hold: 3: Student
    section Admin Verification
      Admin receives email alert: 5: Administrator
      Admin opens Live Payments Portal: 5: Administrator
      Admin verifies UTR vs bank statement: 4: Administrator
      Admin clicks Confirm & Verify: 5: Administrator
    section Fulfillment & Reading
      Student receives Tax Invoice: 5: Student
      Access entitlements unlocked: 5: Student
      Read PDF textbook with live duration tracking: 5: Student
```

---

## 3. Function-by-Function Source Code Inventory

This section provides an exhaustive, class-by-class and method-by-method technical inventory of all application-owned backend controllers, services, security filters, and core utilities across every microservice in Zyndex.

---

### 3.1 Authentication & User Microservice (`auth-service` : 8081)

#### 3.1.1 `AuthController.java`

- **Path**: `auth-service/src/main/java/com/zyndex/auth/AuthController.java`

- **Package**: `com.zyndex.auth`

- **Purpose**: Exposes authentication endpoints including registration, credential verification, JWT issuance, admin signup requests, password resets, and session validation.

- **Dependencies**: `JdbcTemplate jdbc`, `AuthSupport auth`, `AppProperties properties`, `AccountEmailService accountEmailService`.

- **Key Methods**:
  1. `register(@RequestBody Map<String, Object> body)`

     - **Signature**: `Map<String, Object> register(Map<String, Object> body)`

     - **Mapping**: `POST /api/auth/register`

     - **Parameters**: `name`, `email`, `password`, `userType` (or `role`), `collegeName` (optional).

     - **Return**: Map containing `message`, created `user` summary, and default `FREE` tier assignment.

     - **Execution Sequence**:

       1. Validates that `email`, `name`, and `password` are non-blank.

       2. Validates password strength via `auth.validatePasswordStrength(password)` (minimum 8 characters, digit, uppercase, special character).

       3. Queries `zyndex_auth.users` to ensure email is not already registered.

       4. Hashes password using `auth.passwordEncoder.encode(password)` (BCrypt).

       5. Inserts user into `users` table with `status = 'ACTIVE'`, `subscription_plan = 'FREE'`.

       6. Asynchronously sends welcome email via `accountEmailService.sendSignupConfirmationEmail`.

     - **Exceptions**: `ApiException(HttpStatus.BAD_REQUEST)` if fields are missing or email exists.

     - **Database Operations**: `SELECT id FROM users WHERE LOWER(email) = ?`, `INSERT INTO users ...`.

  2. `login(HttpServletRequest request, @RequestBody Map<String, Object> body)`

     - **Signature**: `Map<String, Object> login(HttpServletRequest, Map<String, Object>)`

     - **Mapping**: `POST /api/auth/login`

     - **Parameters**: `email`, `password`, `role` (default `"user"`), `loginProof` or a valid trusted `deviceToken`, and optional `deviceName`, `browser`, `os`, `isTrusted`.

     - **Return**: Map containing `token` (150-minute signed JWT) and sanitized `user` object.

     - **Execution Sequence**:

       1. Queries `users` by lowercase email. Throws 401 if not found.

       2. Verifies account status is `ACTIVE` and `is_terminated == false` (throws 403 if terminated or suspended).

       3. Checks role authorization: if `role="admin"` requested, user must possess `role="ADMIN"`.

       4. Evaluates password with `auth.passwordEncoder.matches(rawPassword, storedHash)`. Throws 401 on mismatch.

       5. Increments `session_token_version = session_token_version + 1` in `users` table to invalidate older active sessions across other devices.

       6. Extracts real client IP via `AuthSupport.getClientIp(request)` (reading `X-Forwarded-For` / remote network address).

       7. If `deviceToken` is supplied, registers/updates the device session in `trusted_devices` table with `is_trusted` flag and expiration timestamp (midnight IST if trusted, 30 days retention for active session tracking).

       8. Generates HMAC-signed JWT via `auth.signToken(user)` containing updated `session_token_version`.

     - **Exceptions**: `ApiException(HttpStatus.UNAUTHORIZED)`, `ApiException(HttpStatus.FORBIDDEN)`.

  3. `checkLogin(HttpServletRequest request, @RequestBody Map<String, Object> body)`

     - **Signature**: `Map<String, Object> checkLogin(HttpServletRequest, Map<String, Object>)`

     - **Mapping**: `POST /api/auth/check-login`

     - **Purpose**: Pre-validates user credentials during multi-step authenticator screens without issuing an active session token.

  4. `checkTrustedDevice(@RequestBody Map<String, Object> body)`

     - **Mapping**: `POST /api/auth/check-trusted-device`

     - **Purpose**: Verifies whether an incoming `deviceToken` is actively recognized and flagged with `is_trusted = true` (within the current day prior to midnight IST) to safely bypass email OTP during login.

  5. `trustDevice(HttpServletRequest request, @RequestBody Map<String, Object> body)`

     - **Mapping**: `POST /api/auth/trust-device`

     - **Purpose**: Stores or renews a device session in `trusted_devices` with device token, device name, browser, OS, real client IP, and trust status.

  6. `untrustDevice(@RequestBody Map<String, Object> body)`
     - **Mapping**: `POST /api/auth/untrust-device`

     - **Purpose**: Sets `is_trusted = false` for the designated device token without wiping its login history from user audit logs.

  7. `adminRequest(@RequestBody Map<String, Object> body)`

     - **Signature**: `Map<String, Object> adminRequest(Map<String, Object> body)`

     - **Mapping**: `POST /api/auth/admin-request`

     - **Purpose**: Allows institutional leaders to submit an administrative access request stored in `admin_requests` table with status `PENDING`.

  8. `decideAdminRequest(HttpServletRequest request, @PathVariable long id, @RequestBody Map<String, Object> body)`

     - **Signature**: `Map<String, Object> decideAdminRequest(HttpServletRequest, long, Map<String, Object>)`

     - **Mapping**: `PUT /api/auth/admin-requests/{id}/decision`

     - **Purpose**: Approves (`APPROVED`) or rejects (`REJECTED`) admin requests. If approved, promotes target user role to `ADMIN`.

#### 3.1.2 `OtpController.java`

- **Path**: `auth-service/src/main/java/com/zyndex/auth/OtpController.java`

- **Package**: `com.zyndex.auth`

- **Purpose**: Generates, stores, throttles, and verifies 4-digit numeric One-Time Passwords (OTPs) for registration, password reset, and sensitive logins.

- **Dependencies**: `JavaMailSender mailSender`, `AppProperties properties`, `AuthSupport auth`.

- **In-Memory Store**: `ConcurrentHashMap<String, OtpRecord> otps` where key is `email:role` and record holds `otp`, `expiresAt` (Instant), and `attempts` count.

- **Key Methods**:
  1. `send(@RequestBody Map<String, Object> body)`

     - **Signature**: `Map<String, Object> send(Map<String, Object> body)`

     - **Mapping**: `POST /api/send-otp`

     - **Parameters**: `email`, `role` (`"user"` or `"admin"`), `purpose` (`"REGISTRATION"`, `"PASSWORD_RESET"`, etc.).

     - **Code Logic**:

       - Generates 4-digit code: `String.valueOf(1000 + RANDOM.nextInt(9000))`.

       - Stores record with 120-second TTL (`OTP_TTL_SECONDS = 120`) and 0 attempts.

       - Dispatches HTML formatted email using `MimeMessageHelper` via configured SMTP relay.

     - **Return**: `{"message": "Verification code sent."}`.
  2. `verify(@RequestBody Map<String, Object> body)`

     - **Signature**: `Map<String, Object> verify(Map<String, Object> body)`

     - **Mapping**: `POST /api/verify-otp`
     - **Parameters**: `email`, `otp`, `role`.
     - **Validation**:

       - Rejects if record missing or expired (`record.expiresAt().isBefore(Instant.now())`).

       - Enforces rate limiting: increments `attempts`. If `attempts > 5`, purges record and throws 429 Too Many Requests.

       - Checks match with `record.otp().equals(candidateOtp)`. On match, removes record from map and returns 200 OK.

#### 3.1.3 `UserController.java`

- **Path**: `auth-service/src/main/java/com/zyndex/auth/UserController.java`

- **Package**: `com.zyndex.auth`

- **Purpose**: User profile management, administrative user CRUD, status updates, multi-device session tracking, device revocation, and internal plan upgrade email dispatches.

- **Key Methods**:

  1. `profile(HttpServletRequest request, @PathVariable("userId") String userId)`: Returns user profile including name, email, department, college, and active subscription plan.

  2. `updateProfile(HttpServletRequest request, @RequestBody Map<String, Object> body)`: Updates name, department, phone, college, and avatar URL.

  3. `getActiveSessions(HttpServletRequest request)`:
     - **Mapping**: `GET /api/users/sessions`
     - **Purpose**: Powers the **Security & Devices** panel.

     - **Logic**: Retrieves active and trusted devices from `trusted_devices` table for the current user ID / email, extracts caller's real client IP (`AuthSupport.getClientIp`), current `session_token_version`, and device trust metadata.

  4. `revokeOtherSessions(HttpServletRequest request, @RequestBody Map<String, Object> body)`:

     - **Mapping**: `POST /api/users/sessions/revoke-others`

     - **Purpose**: Increments user's `session_token_version` to invalidate all other JWT sessions across browsers/devices and purges other device registrations from `trusted_devices`. Re-issues a fresh JWT for the active browser.

  5. `revokeDeviceSession(HttpServletRequest request, @PathVariable("deviceId") long deviceId)`:

     - **Mapping**: `DELETE /api/users/sessions/devices/{deviceId}`

     - **Purpose**: Revokes and purges a specific device login record by ID, logging the action in `system_logs`.

  6. `deleteAccount(HttpServletRequest request, @RequestBody Map<String, Object> body)`:

     - **Mapping**: `DELETE /api/users/profile`

     - **Purpose**: Self-service permanent account deletion protected by 4-digit OTP verification and confirmation challenge phrase. Dispatches farewell and admin audit emails.

  7. `planUpgradeEmail(HttpServletRequest request, @RequestBody Map<String, Object> body)`: Internal inter-service endpoint called by `subscription-service` to dispatch celebratory email when admin confirms UPI payment or subscription is upgraded.

#### 3.1.4 `LogController.java`

- **Path**: `auth-service/src/main/java/com/zyndex/auth/LogController.java`

- **Package**: `com.zyndex.auth`
- **Purpose**: System audit logging engine.
- **Key Methods**:

  1. `listLogs(HttpServletRequest request, @RequestParam Map<String, String> query)`: Retrieves paginated system logs from `system_logs` table with dynamic filtering by `service`, `level` (`ERROR`, `WARN`, `INFO`), and `search` pattern. Returns statistical level counts.

  2. `createLog(HttpServletRequest request, @RequestBody Map<String, Object> body)`: Inserts an audit log entry with IP address, actor email, service name, action, and JSON details.

---

### 3.2 Content & Catalog Microservice (`content-service` : 8082)

#### 3.2.1 `ResourceController.java`

- **Path**: `content-service/src/main/java/com/zyndex/content/ResourceController.java`

- **Package**: `com.zyndex.content`

- **Purpose**: Manages educational resources, catalog search, file uploads, PDF streaming, dynamic in-memory preview page slicing via Apache PDFBox, and reading duration tracking.

- **Dependencies**: `JdbcTemplate jdbc`, `AppProperties properties`, `RestTemplate restTemplate`, `SqlSupport sql`.

- **Key Methods**:

  1. `all(@RequestParam Map<String, String> query)` & `search(@RequestParam Map<String, String> query)`

     - **Mapping**: `GET /api/resources`, `GET /api/resources/search`

     - **Logic**: Executes paginated SQL query against `resources` table with case-insensitive filtering on `category`, `type`, and keyword matching across `title`, `description`, and `author`.

  2. `upload(HttpServletRequest request, @RequestParam Map<String, String> form, @RequestParam(value = "file", required = false) MultipartFile file)`

     - **Mapping**: `POST /api/resources`

     - **Security**: Requires `ADMIN` role via `requireAdmin(request)`.

     - **File Storage**: Saves file to disk via `storeFile(file)` under `backend/uploads/<UUID>.<ext>`.

     - **Database**: Inserts record into `resources` with `required_plan` (`FREE`, `STUDENT_BASIC`, `STUDENT_PLUS`, `RESEARCHER_PRO`).

  3. `serveFile(@PathVariable("id") long id, @RequestParam(value = "token", required = false) String token, HttpServletRequest request)`

     - **Mapping**: `GET /api/resources/{id}/file`

     - **Purpose**: Securely streams document files to the reader.

     - **Execution Flow**:

       1. Validates user via `X-User-Id` header or short-lived download token from `download_tokens` table (60s TTL).

       2. Fetches resource row; resolves file path via `resolveStoredFile(fileUrl)`.

       3. Invokes `checkAccessDetails(userId, id, "READ", role, category, type)` by calling `access-service/api/access/check`.

       4. Throws 403 Forbidden if not authorized.
       5. Logs `VIEW` usage event to `usage-service`.
       6. **Apache PDFBox In-Memory Slicing**:

          - If `accessDetails` contains `pageLimit` (e.g. 10 pages for Free-tier users) and file is a PDF:

          - Loads document via `org.apache.pdfbox.Loader.loadPDF(file.toFile())`.

          - If total pages > `pageLimit`, creates a new `PDDocument`, clones pages `0` to `pageLimit - 1`, saves to `ByteArrayOutputStream`, and returns the sliced byte array as `application/pdf`.

          - Fully prevents unauthorized access to remaining textbook pages at the binary stream level.

  4. `trackDuration(HttpServletRequest request, @PathVariable("id") long id, @RequestBody Map<String, Object> body)`

     - **Mapping**: `POST /api/resources/{id}/track-duration`

     - **Purpose**: Receives client reading heartbeat (e.g. 15 or 30 seconds) and forwards duration to `usage-service/api/usage/records`.

#### 3.2.2 `UserContentController.java`

- **Path**: `content-service/src/main/java/com/zyndex/content/UserContentController.java`

- **Methods**:

  - `favorites(HttpServletRequest request, @RequestParam Map<String, String> query)`: Paginated user favorites from `favorites` table.

  - `addFavorite(HttpServletRequest request, @PathVariable("resourceId") long resourceId)`: Adds bookmark.

  - `removeFavorite(HttpServletRequest request, @PathVariable("resourceId") long resourceId)`: Deletes bookmark.

  - `recentViews(HttpServletRequest request, ...)`: Fetches student reading history.

#### 3.2.3 `FeedbackController.java`

- **Path**: `content-service/src/main/java/com/zyndex/content/FeedbackController.java`

- **Methods**:

  - `submit(HttpServletRequest, @RequestBody Map<String, Object> body)`: Submits platform feedback.

  - `contact(@RequestBody Map<String, Object> body)`: Submits help inquiries and dispatches email via `ContactEmailService`.

  - `all(HttpServletRequest, @RequestParam Map<String, String> query)`: Administrative feedback review portal.

---

### 3.3 Access & Entitlements Microservice (`access-service` : 8083)

#### 3.3.1 `AccessController.java`

- **Path**: `access-service/src/main/java/com/zyndex/access/AccessController.java`

- **Package**: `com.zyndex.access`

- **Purpose**: Authoritative decision point for resource access, subscription gating, daily free-tier reading limits, and download permissions.

- **Dependencies**: `JdbcTemplate jdbc`, `RestTemplate restTemplate`.

- **Key Methods**:

  1. `check(Long userId, Long resourceId, String permission, String role, String category, String type, String requiredPlan)`

     - **Mapping**: `GET /api/access/check`
     - **Decision Hierarchy**:

       1. If `role="admin"`: Returns `{"authorized": true}` immediately (full admin bypass).

       2. Direct Entitlement Check: Queries `access_entitlements` for active record matching `user_id`, `resource_id`, and permission.

       3. Global Plan Check: Queries user's active plan entitlement (`resource_id IS NULL`).

       4. Tier Comparison: Compares `userTier` against `reqTier` (FREE=0, STUDENT_BASIC=1, STUDENT_PLUS=2, RESEARCHER=3, UNIVERSITY=4, ENTERPRISE=5). If `userTier < reqTier`, returns `authorized: false`.

       5. Download Gating: If `permission="DOWNLOAD"` and `userTier < 3` (Researcher Pro), returns `authorized: false`.

       6. Free Tier Daily Limit Check:
          - If `userTier == 0` and content is public/demo:

          - Queries `usage-service/api/usage/views/user/{userId}/today` to count distinct documents viewed today.

          - If count >= `FREE_DAILY_READ_LIMIT` (default 5) and resource not already viewed today, returns `authorized: false`.

          - If permitted, returns `{"authorized": true, "pageLimit": 10}` to enforce PDF slicing.

  2. `subscribe(HttpServletRequest request, @RequestBody Map<String, Object> body)`

     - **Mapping**: `POST /api/access/subscribe`

     - **Security**: Restricted to internal calls containing `X-Internal-Service: subscription-service`.

     - **Logic**: Revokes prior plan entitlements in `access_entitlements` and grants new active entitlement with expiration calculated as `NOW() + INTERVAL durationDays DAY`.

---

### 3.4 Telemetry & Usage Microservice (`usage-service` : 8084)

#### 3.4.1 `UsageController.java`

- **Path**: `usage-service/src/main/java/com/zyndex/usage/UsageController.java`

- **Package**: `com.zyndex.usage`

- **Purpose**: Collects telemetry events, reading duration heartbeats, computes real-time active sessions, and outputs live reading audit logs.

- **Key Methods**:
  1. `logDuration(@RequestBody Map<String, Object> body)`
     - **Mapping**: `POST /api/usage/records`

     - **Parameters**: `userId`, `contentId` (or `resourceId`), `duration` (in seconds or minutes).

     - **Logic**: Inserts record into `zyndex_usage.usages` table with timestamp.

  2. `getEngagementAnalytics()`
     - **Mapping**: `GET /api/usage/engagement/analytics`
     - **Purpose**: Feeds admin analytics dashboard.
     - **Metrics Calculated**:
       - `totalReadingMinutes`: Sum of `duration` across `usages`.
       - `totalSessions`: Count of all reading sessions.

       - `activeSessionsNow`: Users whose `last_active_at` in `zyndex_auth.users` was within the last 15 minutes (`NOW() - INTERVAL 15 MINUTE`).

       - `trendData`: Hourly aggregated reading minutes and unique readers over past 24 hours.

  3. `getLiveReadingHistory(@RequestParam int page, @RequestParam int size)`

     - **Mapping**: `GET /api/usage/history/live`
     - **Purpose**: Powers live system logs in Admin portal.

     - **Logic**: Multi-table cross-schema join (`zyndex_usage.usages` joined with `zyndex_content.resources`, `zyndex_auth.users`, and `zyndex_access.access`) returning user name, user email, document title, category, reading duration, and timestamp.

---

### 3.5 Subscription & Payment Microservice (`subscription-service` : 8085)

#### 3.5.1 `SubscriptionController.java`

- **Path**: `subscription-service/src/main/java/com/zyndex/subscription/SubscriptionController.java`

- **Package**: `com.zyndex.subscription`

- **Purpose**: Plan catalog retrieval, checkout session creation, UTR submission, payment status polling, user subscription cancellation, and admin payment verification.

- **Key Methods**:

  1. `getPlans()`: `GET /api/subscriptions/plans` — Returns active subscription plans ordered by price.

  2. `createCheckout(HttpServletRequest request, @RequestBody Map<String, Object> body)`: `POST /api/subscriptions/checkout` — Delegates to `paymentService.createCheckoutSession`.

  3. `submitUtr(HttpServletRequest request, @PathVariable String paymentId, @RequestBody Map<String, Object> body)`: `POST /api/subscriptions/payment/{paymentId}/submit-utr` — Submits 12-digit UTR reference number for manual admin review.

  4. `getAdminPayments(HttpServletRequest request)`: `GET /api/subscriptions/admin/payments` — Admin portal endpoint to view all transactions with user names and emails.

  5. `verifyAdminPayment(HttpServletRequest request, @PathVariable String paymentId, @RequestBody Map<String, Object> body)`: `POST /api/subscriptions/admin/payments/{paymentId}/verify` — Admin approves (`CONFIRM`) or declines (`DECLINE`) pending payment.

#### 3.5.2 `PaymentService.java`

- **Path**: `subscription-service/src/main/java/com/zyndex/subscription/PaymentService.java`

- **Package**: `com.zyndex.subscription`

- **Purpose**: Core payment processing, UPI intent formatting, QR code generation, UTR hold state transitions, audit logging, admin verification, and subscription entitlement synchronization.

- **Key Methods**:

  1. `createCheckoutSession(Long userId, String requestedPlanId, String requestedPaymentMethod)`

     - Validates plan exists and is active.

     - Inserts record into `payments` with status `PAYMENT_INITIATED`, generates `order_id` (`ORD_...`).

     - Formats direct UPI URI (`upi://pay?pa=zyndex@icici&pn=Zyndex%20Digital&am=...`).

     - Constructs QR code URL using `api.qrserver.com`.

  2. `submitUtrForReview(Long userId, String paymentId, String utrNumber)`

     - Validates non-blank UTR string.

     - Updates payment status to `REVIEW_REQUIRED` and sets `review_reason = 'User submitted UTR for manual verification. Subscription on hold.'`.

     - Logs audit entry `UTR_SUBMITTED_HOLD` in `payment_audit_logs`.

     - Calls `sendAdminHoldNotificationEmail` to notify `Bhaanugali@gmail.com` and `Bhaanugali99sai@gmail.com` with complete user, order, and UTR details.

  3. `verifyAdminPayment(String paymentId, String action, String adminUtr, String note)`

     - When `action="CONFIRM"`:
       - Invokes `activateSuccessfulSubscription`.
       - Updates payment status to `SUCCESS`.

       - Revokes old subscription in `subscriptions` and inserts new active subscription.

       - Calls `access-service/api/access/subscribe` via `RestTemplate` to elevate reading access.

       - Dispatches plan upgrade notification email via `auth-service`.

       - Sends multi-page GST tax invoice receipt email to student.
     - When `action="DECLINE"`:
       - Updates payment status to `FAILED` with `failure_reason`.
  4. `getAllPaymentsForAdmin()`
     - Retrieves all payment records.

     - Enriches each record with user name and user email by querying `zyndex_auth.users` directly or calling `auth-service/api/users/{id}/profile`.

#### 3.5.3 `PaymentWebhookController.java`

- **Path**: `subscription-service/src/main/java/com/zyndex/subscription/PaymentWebhookController.java`

- **Purpose**: Ingests automated payment gateway webhook callbacks, validating HMAC signatures, timestamps, and idempotency delivery IDs.

---

### 3.6 API Gateway & Service Discovery

#### 3.6.1 `JwtValidationFilter.java`

- **Path**: `api-gateway/src/main/java/com/zyndex/gateway/JwtValidationFilter.java`

- **Package**: `com.zyndex.gateway`

- **Type**: Spring Cloud Gateway GlobalFilter (`Ordered.HIGHEST_PRECEDENCE + 10`).

- **Logic**:

  1. Whitelists public paths (`/api/auth/login`, `/api/auth/register`, `/api/send-otp`, etc.).

  2. Extracts `Authorization: Bearer <token>`.

  3. Validates HMAC signature and expiration using JJWT.

  4. Strips inbound client spoofed headers (`X-User-Id`, `X-User-Role`, `X-User-Email`).

  5. Injects verified claims as request headers: `X-User-Id`, `X-User-Role`, `X-User-Email`.

  6. Injects `X-Gateway-Secret` header to authorize downstream service communication.

#### 3.6.2 `GatewaySecretFilter.java` (Present in all 5 downstream services)

- **Purpose**: Intercepts all incoming HTTP servlet requests. Compares `X-Gateway-Secret` header with configured `zyndex.gateway-secret`. Rejects direct port calls with HTTP 403 Forbidden.

---

## 4. Exact End-to-End Execution Flow Traces

This section traces the full execution path across frontend components, gateway filters, microservices, database operations, and outbound communications for every major workflow in Zyndex.

---

### 4.1 Flow 1: User Registration & OTP Verification

#### Why OTP Verification Is Mandatory Across Zyndex (Security & Integrity Rationale)

Zyndex mandates 4-digit TLS-relayed One-Time Passwords (OTPs) with a strict 120-second TTL and brute-force attempt limits across critical user workflows. The system rationale includes:
1. **Preventing Spam & Phantom Account Enumeration**: Blocks automated bots and scripts from registering disposable or non-existent email addresses, preserving database health and ensuring only authentic students, researchers, and faculty join the platform.

2. **Eliminating Account Takeovers (2FA on Sensitive Operations)**: Every login session, password reset request, and password change authorization requires out-of-band email verification, defeating credential stuffing attacks and leaked-password exploitation.

3. **Institutional & Legal Compliance**: Protects copyrighted academic textbooks, research papers, and proprietary study resources by binding access strictly to verified email owners.

4. **Seamless User Experience**: 4-digit codes minimize typing errors, allow rapid input, and trigger interactive geometric visual feedback upon entry, ensuring security without creating unnecessary user friction.

#### Core OTP Use Cases in Zyndex:

- **Use Case 1: Account Registration & Email Proof**: Pre-verifies the student/educator email inbox before committing user records to `zyndex_auth.users`.

- **Use Case 2: Login 2-Step Authentication (2FA)**: Dispatches a dynamic code when authenticating a new session (bypassable only via an optional 24-hour trusted device token).

- **Use Case 3: Self-Service Password Reset (Forgot Password)**: Validates proof-of-inbox possession before allowing a user to overwrite their BCrypt password hash.

- **Use Case 4: In-Session Password Change Authorization**: Requires step-up OTP verification when a logged-in user changes credentials from profile settings.

- **Use Case 5: Real-Time Invalidation & Resend (Anti-Replay)**: Requesting a replacement code immediately destroys the previous OTP in memory to prevent replay vulnerabilities.

```mermaid
sequenceDiagram
    autonumber
    actor Student as Student Browser
    participant UI as Login.jsx / MailOtpVerification.jsx
    participant API as ApiClient (Axios)
    participant GW as API Gateway (8080)
    participant Auth as auth-service (8081)
    participant Mail as SMTP Relay
    participant DB as zyndex_auth (MySQL)

    Student->>UI: Fills registration form & clicks "Send OTP"
    UI->>API: POST /api/send-otp {email, role: "user", purpose: "REGISTRATION"}
    API->>GW: HTTP POST /api/send-otp
    GW->>GW: JwtValidationFilter (matches public whitelist)
    GW->>Auth: Forward with X-Gateway-Secret
    Auth->>Auth: GatewaySecretFilter validates secret
    Auth->>Auth: OtpController.send() generates 4-digit OTP (1000-9999)
    Auth->>Auth: Stores in-memory otps.put(email:user, OtpRecord(otp, TTL=120s))
    Auth->>Mail: Dispatches HTML verification email via JavaMailSender
    Mail-->>Student: Delivers 4-digit OTP code to inbox
    Auth-->>GW: 200 OK {"message": "Verification code sent."}
    GW-->>UI: Displays OTP input modal
    Student->>UI: Enters 4-digit OTP & submits
    UI->>API: POST /api/verify-otp {email, otp, role: "user"}
    API->>GW: HTTP POST /api/verify-otp
    GW->>Auth: Forward request
    Auth->>Auth: OtpController.verify() checks TTL & code match
    Auth-->>GW: 200 OK {"message": "Code verified successfully."}
    UI->>API: POST /api/auth/register {name, email, password, userType: "Student"}
    API->>GW: HTTP POST /api/auth/register
    GW->>Auth: Forward request
    Auth->>Auth: AuthController.register() validates password strength
    Auth->>Auth: Encodes password via BCryptPasswordEncoder
    Auth->>DB: INSERT INTO users (name, email, password, role, subscription_plan)
    DB-->>Auth: Generated user ID
    Auth->>Mail: Dispatches welcome confirmation email
    Auth-->>UI: 200 OK with created user summary
    UI->>Student: Redirects to /Zyndex/User/Log-In with success notification
```

### 4.1.1 Comprehensive Master Table of All Transactional Emails & OTP Services

Across the Zyndex microservices architecture, all transactional emails are rendered with responsive branded HTML templates containing header brand gradients, metadata audit cards, and single-click copy buttons for OTP codes:

| # | Category | Email Service / Type | Source Service & Class | Trigger Occasion | Recipient (`To:`) | Subject Line |
|:---:|:---|:---|:---|:---|:---|:---|
| **1** | **OTP Verification** | **Account Creation OTP** | `auth-service` / `OtpController.java` | Triggered when a new user or admin signs up (pre-checked against database to reject existing accounts). | User/Admin signing up | `Zyndex \| Welcome! Verification Code for Creating Your Account` |
| **2** | **OTP Verification** | **Login Authentication OTP (2FA)** | `auth-service` / `OtpController.java` | Triggered when an authenticated user/admin enters credentials on login. | Registered user email | `Zyndex \| Your Login Authentication Verification Code` |
| **3** | **OTP Verification** | **Password Reset OTP** | `auth-service` / `OtpController.java` | Triggered when a user clicks *"Forgot Password"* and requests a password reset. | Account email | `Zyndex \| Password Reset Verification Code` |
| **4** | **OTP Verification** | **Password Change Authorization OTP** | `auth-service` / `OtpController.java` | Triggered when a logged-in user requests to change password from Profile Settings. | Logged-in user email | `Zyndex \| Password Change Authorization Code` |
| **5** | **OTP Verification** | **Replacement / Resend OTP** | `auth-service` / `OtpController.java` | Triggered when user clicks *"Resend OTP"* (prior code is automatically invalidated). | User waiting on verification | `Zyndex \| Your New Replacement Verification Code (Resent OTP)` |
| **6** | **Account Onboarding** | **Signup Confirmation & Welcome Email** | `auth-service` / `AccountEmailService.java` | Dispatched immediately after account registration and OTP verification succeed. | Newly registered user | `Welcome to Zyndex` |
| **7** | **Contact & Support** | **Admin Contact Enquiry Alert** | `content-service` / `ContactEmailService.java` | When a user/visitor submits the public contact form at `/contact`. | Primary Admin (`Bhaanugali@gmail.com`) | `Zyndex \| New Contact Enquiry from [Name]` |
| **8** | **Contact & Support** | **Contact Submission Receipt** | `content-service` / `ContactEmailService.java` | Auto-reply sent to the user confirming their enquiry was received. | Sender's email | `Zyndex \| We've Received Your Enquiry` |
| **9** | **Payments & Upgrades** | **Plan Upgrade Confirmation** | `auth-service` & `subscription-service` / `AccountEmailService.java` | Sent upon successful plan upgrade containing Order ID, UTR number, exact time, and dates. | Upgraded subscriber | `Zyndex \| Plan Upgrade Confirmation` |
| **10** | **Payments & Upgrades** | **Payment Confirmation Receipt** | `subscription-service` / `PaymentService.java` | Dispatched once payment is recorded and verified in the `payments` table. | Paying customer | `Zyndex Subscription Payment Receipt` |
| **11** | **Payments & Upgrades** | **Subscription Activation Notice** | `auth-service` / `AccountEmailService.java` | Direct notice confirming payment of INR amount and activated lifespan days. | Subscriber email | `Zyndex Subscription Activated - [Plan]` |
| **12** | **Subscription Alerts** | **1-Day Expiry Reminder Alert** | `subscription-service` / `SubscriptionExpiryScheduler.java` | Automated cron scheduler sends reminder 24 hours before paid subscription ends. | Active subscriber | `Zyndex \| Subscription Expiring Soon` |
| **13** | **Subscription Alerts** | **Subscription Expired Notification** | `subscription-service` / `SubscriptionExpiryScheduler.java` | Automated scheduler sends notice when subscription lapses and account reverts to Free. | Expired subscriber | `Zyndex \| Subscription Expired - Reverted to Free Plan` |
| **14** | **Admin Workflow** | **Admin Access Request Alert** | `auth-service` / `AccountEmailService.java` | When an applicant applies for administrator privileges at `/Zyndex/Admin/Sign-Up`. | Primary Admin (`Bhaanugali@gmail.com`) | `Zyndex \| New Admin Access Request` |
| **15** | **Admin Workflow** | **Admin Request Received Receipt** | `auth-service` / `AccountEmailService.java` | Sent to the applicant acknowledging that their admin request is under review. | Admin applicant | `Zyndex \| Admin Access Request Received` |
| **16** | **Admin Workflow** | **Admin Access Request Approved** | `auth-service` / `AccountEmailService.java` | When the super admin clicks "Approve" in the admin management dashboard. | Approved admin | `Zyndex \| Admin Access Request Approved` |
| **17** | **Admin Workflow** | **Admin Access Request Declined** | `auth-service` / `AccountEmailService.java` | When the super admin declines an admin request (includes custom reason note). | Declined applicant | `Zyndex \| Admin Access Request Update` |
| **18** | **Security Alerts** | **Password Changed Confirmation** | `auth-service` / `AccountEmailService.java` | Dispatched immediately after the account password has been successfully updated. | Account owner | `Zyndex \| Password Changed Successfully` |
| **19** | **Feedback & Reviews** | **Feedback Admin Response Email** | `content-service` / `ContactEmailService.java` | Dispatched automatically when an administrator reviews, reacts, or replies to user resource feedback from the Feedback Review admin console. Contains the resource title, star rating, submission date, user review comments, and the administrator's direct response. | User who submitted feedback | `Zyndex \| Response to Your Review on "[Resource Title]"` |
| **20** | **Maintenance Alerts** | **Scheduled Maintenance 15-Minute Warning** | `auth-service` / `AccountEmailService.java` | Broadcast to all users and regular admins the moment the Primary Admin initiates maintenance mode, warning that services will go offline in 15 minutes. | All platform users & admins | `Zyndex System Notice | Scheduled Maintenance in 15 Minutes` |
| **21** | **Maintenance Alerts** | **Maintenance Mode Active Notification** | `auth-service` / `AccountEmailService.java` | Broadcast once the 15-minute countdown finishes and all sessions are terminated, notifying users that Zyndex is officially offline for maintenance. | All platform users & admins | `Zyndex System Notice | Platform Maintenance in Progress` |
| **22** | **Maintenance Alerts** | **Maintenance Completed / Back Online** | `auth-service` / `AccountEmailService.java` | Broadcast when the Primary Admin turns maintenance mode off after an active maintenance session, notifying all users and admins that services are fully restored. | All platform users & admins | `Zyndex System Notice | Platform Maintenance Complete - We're Back Online!` |
| **23** | **Maintenance Alerts** | **Maintenance Postponed / Cancelled Alert** | `auth-service` / `AccountEmailService.java` | Broadcast to all users and regular admins if the Primary Admin turns off maintenance before the 15-minute countdown finishes. Informs users that maintenance was cancelled/postponed due to technical adjustments, the sticky timer is disabled automatically, and normal service continues uninterrupted. | All platform users & admins | `Notice: Scheduled Maintenance Postponed / Cancelled - Normal Access Restored` |
| **24** | **Account Deletion** | **Account Deletion Verification OTP** | `auth-service` / `OtpController.java` | Triggered when a user or regular admin requests permanent self-service account deletion from Profile Settings. | User/Admin initiating deletion | `Zyndex \| Security Verification Code for Account Deletion` |
| **25** | **Account Deletion** | **Account Deletion Farewell Confirmation** | `auth-service` / `AccountEmailService.java` | Dispatched to departing user with full deletion confirmation and empathetic farewell once OTP and 'CONFIRM' challenge pass. | Deleted user email | `Zyndex \| Account Successfully Deleted - We're Sorry to See You Go` |
| **26** | **Account Deletion Audit** | **Platform Owner Account Deletion Alert** | `auth-service` / `AccountEmailService.java` | Instant audit alert sent directly to Primary Platform Administrator (`Bhaanugali@gmail.com`) with departing user's name, email, role, timestamp, and feedback reasons. | Primary Admin (`Bhaanugali@gmail.com`) | `Zyndex Audit \| Account Deleted: [User Name] ([User Email])` |

**Detailed Step Traceability**:
1. **User Action**: Student enters name, email, and password on `src/app/pages/Login.jsx`.

2. **Event Handler**: `handleSendOtp` in `Login.jsx` validates input and calls `sendOtp({ email, role: 'user', purpose: 'REGISTRATION' })`.

3. **API Client**: `src/services/api/authService.js` issues `apiClient.post('/api/send-otp', payload)`.

4. **API Gateway**: `api-gateway/src/main/java/com/zyndex/gateway/JwtValidationFilter.java` inspects path, identifies `/api/send-otp` in `PUBLIC_PATHS`, appends `X-Gateway-Secret`, and routes to `lb://auth-service`.

5. **Security Filter**: `auth-service/.../GatewaySecretFilter.java` checks secret match.

6. **Controller**: `auth-service/.../OtpController.java` executes `send`.

7. **Random Generation**: `String.valueOf(1000 + RANDOM.nextInt(9000))` produces 4-digit code.

8. **In-Memory Cache**: Stored in `ConcurrentHashMap<String, OtpRecord>` with `Instant.now().plusSeconds(120)`.

9. **SMTP Dispatch**: `mailSender.send(mimeMessage)` relays email via configured Gmail credentials.

10. **Client Verification**: Student enters code; `handleVerifyOtp` calls `/api/verify-otp`. `OtpController.verify` validates code, prevents brute force (max 5 attempts), and clears OTP record.

11. **Registration Execution**: `AuthController.register` verifies email uniqueness in `users` table, hashes password using BCrypt (cost factor 10), and inserts user with role `USER` and plan `FREE`.

---

### 4.2 Flow 2: Student Login & JWT Issuance

1. **User Action**: Student enters email and password, clicks **Sign In**.

2. **React Event**: `handleSubmit` in `src/app/pages/Login.jsx` triggers `login(email, password, 'user')` from `AuthContext`.

3. **HTTP Call**: `POST /api/auth/login` with body `{"email": "...", "password": "...", "role": "user"}`.

4. **Gateway**: Matches public route, forwards to `auth-service`.

5. **Backend Processing**:

   - `AuthController.login` queries `SELECT * FROM users WHERE LOWER(email) = ?`.

   - Checks `user.status == 'ACTIVE'`.

   - Validates password via `passwordEncoder.matches(rawPassword, storedHash)`.

   - Requires a valid single-use login proof or currently approved trusted device before JWT issuance. Updates `last_active_at = NOW()`.

   - Generates JWT via `AuthSupport.signToken(user)` using HMAC signing secret. Claims include `sub`: user ID, `email`, `name`, `role`, and 150-minute expiration.

6. **Frontend State**: `AuthContext.jsx` receives token and user object, stores token in `localStorage.setItem('auth_token', token)`, sets `currentUser`, and navigates to `/Zyndex/User/:name/:email/Home`.

---

### 4.3 Flow 3: PDF Document Viewing & Apache PDFBox Slicing

```mermaid
sequenceDiagram
    autonumber
    actor Reader as Student Reader
    participant UI as ResourceDetail.jsx
    participant GW as API Gateway (8080)
    participant Content as content-service (8082)
    participant Access as access-service (8083)
    participant Usage as usage-service (8084)
    participant Disk as Filesystem (backend/uploads/)

    Reader->>UI: Clicks "Read Document" on textbook #42
    UI->>GW: GET /api/resources/42/file (Bearer JWT)
    GW->>GW: JwtValidationFilter decodes claims (UserId: 15, Role: USER)
    GW->>Content: GET /api/resources/42/file (Headers: X-User-Id: 15, X-User-Role: USER)
    Content->>Content: ResourceController.serveFile(42)
    Content->>Access: GET /api/access/check?userId=15&resourceId=42&permission=READ
    Access->>Access: AccessController.check() checks plan tier
    alt User on Free Tier
        Access->>Usage: GET /api/usage/views/user/15/today
        Usage-->>Access: {count: 2, limit: 5} (within limit)
        Access-->>Content: {authorized: true, pageLimit: 10}
    else User on Student Plus Tier
        Access-->>Content: {authorized: true}
    end
    Content->>Usage: POST /api/usage/events {userId: 15, resourceId: 42, eventType: "VIEW"}
    Content->>Disk: Resolves Path to backend/uploads/doc_42.pdf
    alt pageLimit Present (Free Tier)
        Content->>Content: Loader.loadPDF() opens document
        Content->>Content: Clones pages 0 through 9 into new PDDocument
        Content->>Content: Slices in-memory & writes to ByteArrayOutputStream
        Content-->>UI: 200 OK (application/pdf, 10-page preview stream)
    else No pageLimit (Full Tier)
        Content-->>UI: 200 OK (application/pdf, full document stream)
    end
    UI->>Reader: Renders PDF inside interactive viewer
```

---

### 4.4 Flow 4: Reading Telemetry & Duration Aggregation

1. **Reader Timer**: While reading on `src/app/pages/user/ResourceDetail.jsx`, a `setInterval` timer fires every 30 seconds.

2. **Heartbeat Call**: Client calls `POST /api/resources/{id}/track-duration` with `{"duration": 30}`.

3. **Content Forward**: `ResourceController.trackDuration` delegates to `usage-service/api/usage/records`.

4. **Database Insertion**: `UsageController.logDuration` executes `INSERT INTO zyndex_usage.usages (user_id, content_id, duration) VALUES (15, 42, 30)`.

5. **Real-Time Analytics Query**:

   - In `AdminLogs.jsx`, polling calls `GET /api/usage/engagement/analytics`.

   - `UsageController.getEngagementAnalytics` computes `totalReadingMinutes = SUM(duration)`, `totalSessions = COUNT(*)`, and evaluates `activeSessionsNow` by querying `SELECT COUNT(*) FROM zyndex_auth.users WHERE last_active_at >= NOW() - INTERVAL 15 MINUTE`.

   - Formats elapsed time into clean hours, minutes, and seconds for UI display.

---

### 4.5 Flow 5: Dedicated Multi-Segment Checkout, Live Animated Clock & UTR Reconciliation

```mermaid
sequenceDiagram
    autonumber
    actor User as Student / Subscriber
    participant Pricing as Pricing.jsx
    participant PayPage as PaymentPage.jsx (QR & UTR)
    participant GW as API Gateway (8080)
    participant Sub as subscription-service (8085)
    participant AdminUI as AdminPayments.jsx
    participant Access as access-service (8083)
    participant Auth as auth-service (8081)
    participant Mail as SMTP Relay
    participant DB as zyndex_subscription (MySQL)

    User->>Pricing: Selects Plan & clicks "Select Plan"
    Pricing->>GW: POST /api/subscriptions/checkout {planId: "STUDENT_PLUS"}
    GW->>Sub: Forward request (User ID: 15)
    Sub->>Sub: PaymentService.createCheckoutSession()
    Sub->>DB: INSERT INTO payments (status='PAYMENT_INITIATED', order_id='ORD_...')
    Sub-->>Pricing: Returns {paymentId, orderId, upiIntentUri, qrCodeUrl, amountPaise: 19900}
    Pricing->>User: Navigates to dedicated URL: /Zyndex/User/:name/:email/Profile/Billing/:amount/Payment/:orderId/:::::::::
    User->>PayPage: Displays Zyndex Educational Excellence, live dynamic analog clock hands & 5-minute digital countdown
    User->>User: Scans QR code with PhonePe / GPay / Paytm & transfers amount
    User->>PayPage: Clicks "I Have Paid"
    PayPage->>User: Transitions to UTR route: /.../Payment/:orderId/UTR/::::::::: with 10-minute expiry
    User->>PayPage: Inputs 12-digit UTR reference (e.g., "412345678901") & clicks "Verify Payment"
    PayPage->>GW: POST /api/payments/submit-utr {paymentId, utrNumber: "412345678901"}
    GW->>Sub: Forward request
    Sub->>Sub: PaymentService.submitUtrForReview()
    Sub->>DB: UPDATE payments SET status='REVIEW_REQUIRED', utr='412345678901'
    Sub->>DB: INSERT INTO payment_audit_logs (event='UTR_SUBMITTED_HOLD')
    Sub->>Mail: Dispatches Hold Notification email to Bhaanugali@gmail.com
    Sub-->>PayPage: Returns {status: "REVIEW_REQUIRED"}
    PayPage->>User: Shows Payment Submitted status & redirect to Order Details

    Note over AdminUI,Sub: Administrator Verifies Bank Settlement
    AdminUI->>GW: GET /api/payments/admin/all
    GW->>Sub: Forward request (Role: ADMIN)
    Sub->>DB: SELECT * FROM payments ORDER BY created_at DESC
    Sub->>Auth: Fetches user name & email
    Sub-->>AdminUI: Populates transactions table with color-coded badges
    Note over AdminUI: UTR Submitted displays Accept and Decline buttons, while Cancelled at QR displays Info icon only
    alt Admin Confirms Payment
        AdminUI->>GW: POST /api/payments/admin/verify {paymentId, action: "CONFIRM"}
        GW->>Sub: Forward request
        Sub->>Sub: PaymentService.verifyAdminPayment() -> activateSuccessfulSubscription()
        Sub->>DB: UPDATE payments SET status='SUCCESS'
        Sub->>DB: UPDATE subscriptions SET status='REVOKED' WHERE user_id=15
        Sub->>DB: INSERT INTO subscriptions (status='ACTIVE', plan_id='STUDENT_PLUS')
        Sub->>Access: POST /api/access/subscribe {userId: 15, plan: "STUDENT_PLUS", durationDays: 30}
        Sub->>Auth: POST /api/users/internal/plan-upgrade-email
        Auth->>Mail: Dispatches Plan Upgrade Confirmation email with timestamp
        Sub->>Mail: Dispatches multi-page printable GST Tax Invoice
    else Admin Declines Payment
        AdminUI->>AdminUI: Admin clicks Decline, opens modal and enters reason comments
        AdminUI->>GW: POST /api/payments/admin/verify {paymentId, action: "DECLINE", note: "..."}
        Sub->>DB: UPDATE payments SET status='FAILED', failure_reason=note
        Sub->>Mail: Dispatches rejection notice with admin comments to user
    end
```

---

### 4.6 Flow 6: Platform Maintenance Mode Lifecycle (15-Minute Countdown, Automated Termination & Early Cancellation)

#### Why Maintenance Mode Exists & System Rationale

Platform Maintenance Mode is an enterprise safeguard engineered exclusively for the **Primary Platform Administrator** (`Bhaanugali@gmail.com`). Critical infrastructure operations — such as database schema migrations, cross-microservice dependency upgrades, bulk asset indexing, server relocations, and security audits — cannot safely proceed while thousands of students and faculty members are actively submitting form writes, completing UPI checkouts, and streaming PDF files. 

Without maintenance controls, concurrent traffic during upgrades causes data corruption, race conditions in payment state machines, and partial record commits. Maintenance Mode guarantees a controlled, zero-data-loss transition window.

#### What Happens When Maintenance Mode Is Triggered

1. **Initiation by Primary Admin**: The Primary Admin toggles Maintenance Mode ON from `/Zyndex/Admin/.../Dashboard`.

2. **Instant Timestamp Stamping**: `auth-service` stamps `MAINTENANCE_MODE = 'true'` and records the exact start timestamp `MAINTENANCE_SCHEDULED_AT = <ISO_TIMESTAMP>` in `zyndex_auth.system_settings`.

3. **Advance Warning Email Broadcast (Email #20)**: An asynchronous background thread retrieves all registered student, faculty, and regular admin email addresses (excluding the Primary Admin) and dispatches individual advance warning emails:

   - **Subject**: `Zyndex System Notice | Scheduled Maintenance in 15 Minutes`

   - **Body**: Explains that maintenance will begin in 15 minutes, outlines affected services, and advises users to save active research work and download necessary notes.

4. **Active Session Preservation (Zero Immediate Logout)**:
   - Crucially, **no sessions are terminated immediately**.

   - `AuthSupport.isMaintenanceMode()` evaluates `MAINTENANCE_SCHEDULED_AT`; because `elapsedSeconds < 15 * 60`, user authorization tokens remain completely valid. Scholars continue reading and browsing freely during the entire 15-minute preparation period.

5. **Real-Time Visual Countdown Timers**:
   - **For Scholars / Regular Users (`UserLayout.jsx`)**:

     - An animated, high-priority notification popup immediately appears at the **top right corner**: *"Scheduled system maintenance is starting soon. The platform will go to maintenance mode in 15 minutes."*

     - The popup features a 10-second linear progress bar and **automatically closes after 10 seconds** without requiring user clicks.

     - A persistent, pulsing timer badge remains permanently anchored at the **top right corner** beside user navigation controls displaying the live seconds countdown: `Maintenance in: mm:ss`.

   - **For Administrators (`AdminLayout.jsx`)**:

     - A dedicated maintenance card is anchored at the **bottom of the profile navigation sidebar** (directly above Logout).

     - Displays the warning banner, operational impact explanation, and live countdown timer readout: `Time Left: mm:ss`.

6. **Grace Period Expiration & Official Lockout**:

   - When the 15-minute countdown timer reaches `00:00`, client browsers invoke `/api/users/maintenance-officially-active`.

   - `auth-service` increments `session_token_version` globally for all users except the Primary Admin and clears `last_active_at`, immediately invalidating all outstanding JWT sessions across devices.

   - All scholar and regular admin sessions are terminated. An involuntary logout modal is displayed with the explanation: *"The platform is currently in maintenance mode. We are sorry for the inconvenience, please check back shortly."*

   - **Maintenance Active Email Broadcast (Email #21)** is dispatched to all platform members informing them that maintenance is officially in progress.

   - On the public Login page (`Login.jsx`), a dedicated full-width top notification banner is mounted: *"Platform Maintenance Mode Active — Sign in and account registration are temporarily suspended."* Form submission buttons are disabled for non-primary accounts. Only the Primary Admin can sign in.

7. **Early Cancellation & Postponement Workflow (If Turned Off Before 15 Minutes)**:

   - If the Primary Admin toggles maintenance OFF *before* the 15-minute countdown finishes:

     - `auth-service` detects `elapsedSeconds < 15 * 60` and identifies the action as an early cancellation.

     - Removes `MAINTENANCE_SCHEDULED_AT` and sets `MAINTENANCE_MODE = 'false'`.

     - **Maintenance Cancelled / Postponed Email Broadcast (Email #23)** is dispatched to all platform users:

       - **Subject**: `Notice: Scheduled Maintenance Postponed / Cancelled - Normal Access Restored`

       - **Body**: Informs users that maintenance was cancelled/postponed due to technical scheduling adjustments, confirms that systems remain 100% online, and notes that active sessions will not be terminated.

     - The client countdown bar polling (every 3s) detects the cancellation and **immediately dismantles the countdown timer** from user and admin screens in real time without requiring a page refresh.

8. **Maintenance Conclusion & Website Restoration (If Turned Off After Completion)**:

   - When the Primary Admin concludes work and toggles maintenance OFF after maintenance was officially active:

     - Normal authentication, login, and registration gates are reopened immediately.

     - **Maintenance Concluded / Back Online Email Broadcast (Email #22)** is dispatched to all platform members:

       - **Subject**: `Zyndex System Notice | Platform Maintenance Complete - We're Back Online!`

       - **Body**: Congratulates users on system restoration and invites them to log back in to resume academic research.

```mermaid
sequenceDiagram
    autonumber
    actor SuperAdmin as Primary Administrator
    participant Dashboard as AdminDashboard.jsx
    participant GW as API Gateway (8080)
    participant Auth as auth-service (8081)
    participant DB as zyndex_auth (MySQL)
    participant Mail as SMTP Relay (JavaMail)
    actor Scholar as Scholar Browser
    actor RegAdmin as Regular Admin Browser

    Note over SuperAdmin,Dashboard: Primary Admin Initiates Maintenance Window
    SuperAdmin->>Dashboard: Clicks "Maintenance Mode OFF" -> Confirms prompt
    Dashboard->>GW: POST /api/users/maintenance-mode {enabled: true}
    GW->>Auth: Forward with X-Gateway-Secret & Admin JWT
    Auth->>Auth: Validates Primary Admin credentials
    Auth->>DB: INSERT system_settings (MAINTENANCE_MODE='true', MAINTENANCE_SCHEDULED_AT=NOW())
    Auth->>Mail: Starts async thread: Broadcasts 15-Min Warning Email (#20) to all users
    Mail-->>Scholar: Delivers 15-min warning email notice
    Mail-->>RegAdmin: Delivers 15-min warning email notice
    Auth-->>Dashboard: 200 OK {"maintenanceMode": true, "message": "15-minute countdown started"}
    
    Note over Scholar,RegAdmin: 15-Minute Preparation Period (Sessions Remain Active)
    Scholar->>Scholar: Detects scheduledAt -> Surfaces 10s auto-closing popup & top-right countdown timer
    RegAdmin->>RegAdmin: Detects scheduledAt -> Surfaces sidebar bottom maintenance countdown card
    Note over Scholar,RegAdmin: Users continue reading, note-taking, and browsing without interruption

    alt Case A: Primary Admin Cancels Maintenance Early (Before 15 mins)
        SuperAdmin->>Dashboard: Toggles Maintenance Mode OFF before timer hits 0
        Dashboard->>GW: POST /api/users/maintenance-mode {enabled: false}
        GW->>Auth: Forward request
        Auth->>Auth: Detects elapsedSeconds < 900 -> Flags isCancelledBeforeTimer=true
        Auth->>DB: DELETE system_settings WHERE key='MAINTENANCE_SCHEDULED_AT'
        Auth->>DB: UPDATE system_settings SET MAINTENANCE_MODE='false'
        Auth->>Mail: Broadcasts Maintenance Cancelled / Postponed Email (#23)
        Mail-->>Scholar: Delivers postponement notice ("Normal Access Restored")
        Scholar->>Scholar: Polls /api/users/maintenance-mode -> Immediately hides top-right timer
        RegAdmin->>RegAdmin: Polls /api/users/maintenance-mode -> Immediately hides sidebar timer card
    else Case B: 15-Minute Countdown Expires
        Scholar->>GW: POST /api/users/maintenance-officially-active (timer reaches 00:00)
        GW->>Auth: Forward request
        Auth->>DB: UPDATE users SET session_token_version = session_token_version + 1 WHERE role != 'ADMIN' OR email != mainAdmin
        Auth->>Mail: Broadcasts Maintenance Active Email (#21)
        Scholar->>Scholar: AuthContext receives 401/Session Invalidation -> Shows Maintenance Logout Modal
        RegAdmin->>RegAdmin: AuthContext receives 401 -> Shows Maintenance Logout Modal
        Note over SuperAdmin,Auth: Maintenance Offline: Only Primary Admin can log in to perform upgrades
    end
```

### 4.7 Flow 7: Seamless Role Elevation & Demotion Lifecycle (Admin ↔ User)

```mermaid
sequenceDiagram
    autonumber
    actor SuperAdmin as Primary Administrator
    participant Dashboard as Admin Console (UserAccessManagement)
    participant GW as API Gateway (:8080)
    participant Auth as Auth Service (:8081)
    participant DB as MySQL (zyndex_auth)
    actor TargetUser as Target User (Client Browser)

    Note over SuperAdmin,TargetUser: Scenario A: Demoting Admin to User / Scholar
    SuperAdmin->>Dashboard: Selects User & Changes Role dropdown to 'user'
    Dashboard->>GW: PUT /api/users/{id}/role {role: 'user'}
    GW->>Auth: Validates Primary Admin JWT & forwards payload
    Auth->>DB: UPDATE users SET role = 'STUDENT', session_token_version = session_token_version + 1, last_active_at = NULL WHERE id = ?
    Auth->>Auth: Dispatches Role Change Email Notice to target user
    Auth-->>Dashboard: 200 OK {message: 'User role updated successfully.', roleEmailSent: true}
    
    TargetUser->>GW: Any heartbeat, navigation, or API query
    GW->>Auth: GET /api/auth/me (stale JWT with obsolete admin role)
    Auth-->>GW: 401 Unauthorized (claim v < db session_token_version)
    GW-->>TargetUser: 401 Unauthorized ("Your session was terminated by an administrator or superseded by another device login.")
    TargetUser->>TargetUser: SessionTimeoutModal surfaces with accurate reason
    TargetUser->>TargetUser: Logs in as User -> resolveAuthRedirectPath navigates to /Zyndex/User/:name/:email/Home stably without loops

    Note over SuperAdmin,TargetUser: Scenario B: Promoting User to Administrator
    SuperAdmin->>Dashboard: Selects User & Changes Role dropdown to 'admin'
    Dashboard->>GW: PUT /api/users/{id}/role {role: 'admin'}
    GW->>Auth: Validates Primary Admin JWT & forwards payload
    Auth->>DB: UPDATE users SET role = 'ADMIN', session_token_version = session_token_version + 1 WHERE id = ?
    Auth->>Auth: Dispatches Promotion Email Notice with Admin Guidelines
    TargetUser->>TargetUser: Re-authenticates -> Directed directly to /Zyndex/Admin/:name/:email/Dashboard
```

### 4.8 Flow 8: Multi-Device Session Management, Inactivity Timers & Revocation

```mermaid
sequenceDiagram
    autonumber
    actor User as Scholar
    participant Mobile as Mobile Browser (Android/iOS)
    participant Laptop as Laptop Browser
    participant GW as API Gateway (8080)
    participant Auth as auth-service (8081)
    participant DB as zyndex_auth (MySQL)

    Note over User,Mobile: 1. User Logs In On Mobile Phone
    Mobile->>GW: POST /api/auth/login {email, password, role: 'user', deviceToken: 'dev_m1', os: 'Android', browser: 'Chrome'}
    GW->>Auth: Forward login request
    Auth->>Auth: Extracts client IP (e.g., 10.123.11.104) via AuthSupport.getClientIp
    Auth->>DB: UPDATE users SET session_token_version = session_token_version + 1, last_active_at = NOW()
    Auth->>DB: INSERT INTO trusted_devices (device_token='dev_m1', os='Android', ip_address='10.123.11.104', is_trusted=false/true, expires_at=NOW()+30d)
    Auth-->>Mobile: Issues JWT (v=2)

    Note over User,Laptop: 2. User Opens Laptop & Inspects Security & Devices
    Laptop->>GW: GET /api/users/sessions (Bearer JWT)
    GW->>Auth: Forward request
    Auth->>DB: SELECT * FROM trusted_devices WHERE user_id = ?
    Auth-->>Laptop: Returns active devices list & current caller IP
    Laptop->>Laptop: UI displays "This Device • Active Now" (Laptop) and "Login Activity on Other Browsers & Devices" (Android Mobile with IP and login time)

    Note over User,Laptop: 3. Session Revocation / Concurrent Device Invalidation
    alt User Revokes Other Sessions
        Laptop->>GW: POST /api/users/sessions/revoke-others {currentDeviceToken: 'dev_l1'}
        GW->>Auth: Forward request
        Auth->>DB: UPDATE users SET session_token_version = session_token_version + 1
        Auth->>DB: DELETE FROM trusted_devices WHERE device_token != 'dev_l1'
        Auth-->>Laptop: Issues refreshed JWT (v=3)
        Note over Mobile: Mobile next API call receives 401 Unauthorized, displays Session Timeout Modal for active session on another device and auto-logs out in 15 seconds
    else Inactivity Timeout Triggered (2h 30m)
        Note over Laptop: After 2 hours idle surfaces 30-min warning modal, and after 150 minutes idle closes session with 15s countdown modal
    end
```

---

## 5. Business Logic & Rules Knowledge Base

This section compiles all operational constraints, entitlement gates, pricing tables, rate limits, and business decision matrices implemented across the Zyndex codebase.

### 5.1 Comprehensive Business Rules Matrix

| Business Rule | Condition / Criteria | Implementation File | Method / Constant | Database Impact | Result / Consequence |
| :--- | :--- | :--- | :--- | :--- | :--- |
| **Password Strength** | Length >= 8, >= 1 uppercase, >= 1 digit, >= 1 special char | `auth-service/.../AuthSupport.java` | `validatePasswordStrength` | None | Rejects registration or password reset with HTTP 400 if weak. |
| **Email Verification** | Must submit matching 4-digit code within 120 seconds | `auth-service/.../OtpController.java` | `send` / `verify` | None (in-memory concurrent map) | Unlocks registration; blocks unverified accounts. |
| **OTP Rate Limiting** | Max 5 failed attempts per email before purge | `auth-service/.../OtpController.java` | `verify` | None | Purges code and throws HTTP 429 Too Many Requests. |
| **User Inactivity Tracking**| Every successful login updates timestamp | `auth-service/.../AuthController.java` | `login` | Updates `users.last_active_at = NOW()` | Drives real-time active session analytics across the platform. |
| **Admin Privilege Bypass** | User has role `admin` | `access-service/.../AccessController.java` | `check` | None | Bypasses all tier restrictions, page limits, and daily reading quotas. |
| **Free Tier Daily Limit** | Free users restricted to 5 distinct document reads/day | `access-service/.../AccessController.java` | `check` | Queries `zyndex_usage.usages` | Blocks reading 6th document with upgrade prompt. |
| **Free Tier Preview Slicing**| Free and lower-tier users viewing locked higher-tier documents receive first 7 pages preview cap; authorized tier documents have full unlimited pages | `access-service/.../AccessController.java`, `content-service/.../ResourceController.java` | `serveFile`, `check` | None (in-memory PDFBox clone) | Slices PDF in-memory for preview or serves authorized full document. |
| **Direct Download Entitlement**| Direct PDF downloads require Researcher Pro or higher (Tier >= 3) | `access-service/.../AccessController.java` | `check` (`permission=DOWNLOAD`) | Evaluates active plan tier | Blocks download button for Free, Student Basic, and Student Plus. |
| **Student Basic Plan** | ₹99/mo (Tier 1) | `subscription-service/.../DbInitializer.java` | `initPlans` | `plans.price_paise = 9900` | Grants unlimited online reading of textbooks and journals. |
| **Student Plus Plan** | ₹199/mo (Tier 2) | `subscription-service/.../DbInitializer.java` | `initPlans` | `plans.price_paise = 19900` | Grants complete catalog reading, offline browser cache, and advanced filtering. |
| **PhD Researcher Plan** | ₹499/mo (Tier 3) | `subscription-service/.../DbInitializer.java` | `initPlans` | `plans.price_paise = 49900` | Grants full research access, citation exports, and authorized document downloads. |
| **University Plan** | ₹1,00,000/yr (Tier 4) | `subscription-service/.../DbInitializer.java` | `initPlans` | `plans.price_paise = 10000000` | Institutional campus-wide seats and bulk student provisioning. |
| **Enterprise Plan** | ₹3,00,000 - ₹5,00,000/yr (Tier 5) | `subscription-service/.../DbInitializer.java` | `initPlans` | `plans.price_paise = 30000000` | Custom institutional SLA, dedicated support, and campus SSO integration. |
| **Payment UPI Routing** | UPI Direct VPA `zyndex@icici` | `subscription-service/.../PaymentService.java` | `createCheckoutSession` | `payments.status = 'PAYMENT_INITIATED'` | Generates compliant UPI QR code and deep intent links. |
| **UTR Review Hold** | Submission of 12-digit bank reference | `subscription-service/.../PaymentService.java` | `submitUtrForReview` | `payments.status = 'REVIEW_REQUIRED'` | Puts subscription on hold; alerts admins via email; shows In Hold badge. |
| **Admin Payment Confirmation**| Admin manual approval in dashboard | `subscription-service/.../PaymentService.java` | `verifyAdminPayment` (`action=CONFIRM`) | `payments.status = 'SUCCESS'`, updates `subscriptions` | Activates membership, updates access service, sends upgrade email and invoice. |
| **Inter-Service Isolation**| Direct service calls must provide `X-Gateway-Secret` | `*/.../GatewaySecretFilter.java` | `doFilter` | None | Blocks direct unauthorized port calls with HTTP 403 Forbidden. |
| **Client Header Stripping**| Gateway purges client `X-User-*` headers | `api-gateway/.../JwtValidationFilter.java` | `filter` | None | Prevents identity spoofing; identity populated from the authenticated authority after token validation. |
| **Feedback Email Audit Loop**| Admin response or reaction to user feedback in admin console | `content-service/.../FeedbackController.java` & `ContactEmailService.java` | `respond` / `sendFeedbackResponseEmail` | Updates `feedback.admin_response`, `feedback.responded_at` | Automatically emails user their review details, rating, time, and the administrator's response comment. |
| **Self-Service Account Deletion**| Explicit multi-step reason capture + 120s OTP verification + `CONFIRM` challenge phrase | `auth-service/.../UserController.java`, `DeleteAccountModal.jsx` | `deleteAccount` | Deletes user from `users`, cascades to related profile records | Deletes user, sends farewell email, and alerts platform maintainer (`Bhaanugali@gmail.com`). |
| **Recognized Device Sessions** | Multi-device tracking with IP detection, login time, and independent revocation | `auth-service/.../UserController.java`, `UserProfile.jsx` | `getActiveSessions`, `revokeDeviceSession` | `trusted_devices` table | Displays active device vs all other browsers/devices; allows individual logout or global revoke. |
| **24-Hour Trusted Device Renewal** | Checkbox on OTP verification grants 24h OTP bypass until midnight IST | `auth-service/.../MidnightDailySessionScheduler.java`, `AuthController.java` | `executeMidnightDailyReset`, `trustDevice` | Sets `trusted_devices.is_trusted = FALSE` at 00:00 IST | Forces daily OTP verification re-check at midnight IST while retaining 30-day device audit trail. |
| **Plan Hierarchy & Icon Badges** | Unique geometric badge beside brand text: ○ (Basic), ⬦ (Plus), ✦ (PhD), ⬢ (Univ), ∞ (Enterprise) | `UserLayout.jsx`, `Pricing.jsx` | Dynamic Badge Renderer | Evaluates `user.subscriptionPlan` | Displays plan rank visually with locked upgrades until active subscription lapses. |
| **Dedicated Multi-Segment Checkout** | Protected URL `/Zyndex/User/.../Billing/:amount/Payment/:orderId/UTR/*` | `PaymentPage.jsx`, `routes.jsx` | Dedicated Payment Lifecycle | `payments` status transitions | Clean UI with 5-min QR clock, 10-min UTR expiry, anti-tamper session checks, and direct status indicators. |
| **Platform Maintenance Mode** | Primary Admin triggers 15-minute preparation window | `auth-service/.../UserController.java`, `MaintenanceCountdownBar.jsx` | `toggleMaintenanceMode`, `finalizeMaintenanceActive` | `system_settings.MAINTENANCE_MODE`, `MAINTENANCE_SCHEDULED_AT` | Broadcasts 15-min warning email; displays 10s auto-closing popup & top-right countdown for scholars; displays sidebar bottom countdown for admins; revokes active sessions upon expiry; handles early cancellation notices. |
| **Cross-Schema Production Audit Persistence**| External microservice audit logging in multi-schema MySQL environments | `access-service`, `content-service`, `subscription-service`, `usage-service` | `*AuditLoggingFilter.java`, `application.yml` | Inserts into `${AUTH_DB_NAME:zyndex_auth}.system_logs` | Ensures audit logs survive server restarts and production cloud deployments. |
| **Granular UI Interaction Audit Logging**| Captures micro-interactions (tab navigations, modal views, searches, data downloads) | `src/app/layouts/AdminLayout.jsx` | `recordInteraction` | Writes to `system_logs` with level `INFO` | Provides complete behavioral trace for administrative compliance. |
| **Clean Export UI Standards**| Data table CSV exports use minimal `<Download />` icon controls with millisecond timestamps | `UserAccessManagement.jsx`, `ResourceManagement.jsx`, `AdminPayments.jsx` | `handleExportCsv` | Client-side file generation | Eliminates visual button clutter while maintaining ISO 8601 UTC/IST timestamped export artifacts. |
| **Strict Document DRM & Download Elimination** | Complete removal of offline file downloads for users and regular admins | `access-service/.../AccessController.java`, `content-service/.../ResourceController.java` | `check`, `download`, `createDownloadToken` | None | Blocks direct file downloads across users and regular admins. Ensures academic documents remain in-browser with secure streaming previews and watermarks. |
| **Bidirectional Role Switching & Portal Stability** | Admin-to-User and User-to-Admin transitions increment session token version | `auth-service/.../UserController.java`, `AuthContext.jsx`, `redirectHelper.js` | `update`, `updateRole`, `resolveAuthRedirectPath` | Updates `users.session_token_version`, `users.role` | Immediately invalidates stale tokens holding obsolete roles. Clears cached redirect intents to prevent login bouncing loops and renders the designated portal smoothly. |
| **Accurate Administrative Termination Modal** | Administrative force-logout surfaces dedicated Session Terminated modal with reason | `auth-service/.../AuthSupport.java`, `src/services/api/apiClient.js`, `SessionTimeoutModal.jsx` | `requireUser`, `apiClient.interceptors`, `SessionTimeoutModal` | Queries `users.is_terminated` | Dispatches `zyndex:session-expired` on HTTP 403 Forbidden with exact reason string instead of throwing unhandled 404 route errors to ErrorBoundary. |
| **Verified Bank Reconciliation** | Valid unique UTR creates a pending review, not a paid entitlement | `subscription-service/.../PaymentService.java` | `submitUtrForReview` | Payment and UTR claim records | Paid entitlement changes only upon verified approval. |
| **Single-Rail Active UPI Gateway** | Direct merchant UPI QR is the only active payment method; Cards, Net Banking, and Wallets are guarded | `PaymentPage.jsx`, `PaymentService.java` | `confirmSimulatedPayment`, `PaymentPage` | Prevents fake/simulated auto-settlement | Non-UPI gateways display accessible "Coming Soon" indicators, ensuring zero unverified payment activations across endpoints. |
| **Persistent PDF Reader Zoom Across Pages** | Adjusting scale locks zoom magnification across page turns | `ResourceDetail.jsx`, `ResourceManagement.jsx` | `updatePdfScale`, `userHasCustomScaleRef` | Client-side viewer state | Prevents zoom from resetting on page turn, thumbnail click, or outline navigation; includes dedicated Reset Zoom control. |
| **Browser-Style Focal Point Zoom & Gestures** | Laptop trackpad pinch (Ctrl+Wheel) and mobile 2-finger pinch zoom around cursor/fingers; swipe page turns | `ResourceDetail.jsx`, `ResourceManagement.jsx` | `handleWheel`, `handleTouchStart`, `handleTouchMove`, `handleTouchEnd` | Client-side viewer state | Centers zoom directly on pointed paragraph or diagram without jumping, and supports horizontal swipe page flips. |
| **Unified Custom Modal Dialog Framework** | Replaced all native browser `window.alert` and `window.confirm` with in-app popups | `DialogContext.jsx`, `RootLayout.jsx`, all portal pages | `useDialog()`, `showDialog`, `confirmDialog` | Client-side modal state | Eliminates ugly browser URL dialogs (`http://... says OK/Cancel`) and URL spoofing risks, providing accessible, styled dialogs. |
| **Responsive HTML Email Templates** | Converted plain text system emails to responsive, branded HTML templates | `subscription-service/.../PaymentService.java` | `sendAdminHoldNotificationEmail`, `sendPaymentStatusNotificationEmail` | None | Delivers modern, professional transactional emails with clear order summaries, status badges, and action buttons. |

---

## 6. Complete Codebase Directory & File Reference

This section provides an exhaustive catalog of every application directory and file across the entire Zyndex repository.

```
d:\Zyndex\
│
├── .env                                       # Local environment variable configuration
├── .env.example                               # Production environment variable reference template
├── .gitignore                                 # Git ignore patterns (node_modules, target, dist, .vscode)
├── index.html                                 # Single-page application root HTML5 template
├── netlify.toml                               # Netlify deployment and SPA rewrite configuration
├── package.json                               # Frontend dependency manifest & multi-service startup scripts
├── package-lock.json                          # Deterministic npm dependency lockfile
├── pom.xml                                    # Root parent Maven project descriptor managing all 7 modules
├── mvnw                                       # Unix Maven wrapper shell script
├── mvnw.cmd                                   # Windows Maven wrapper batch script
├── tailwind.config.js                         # Tailwind CSS theme configuration and design tokens
├── postcss.config.js                          # PostCSS configuration pipeline
├── vite.config.js                             # Vite bundler configuration & local reverse-proxy rules
├── start-all.js                               # Node.js concurrent cross-platform microservice orchestrator
├── README.md                                  # Complete, authoritative project documentation
│
├── api-gateway/                               # Spring Cloud Gateway Reverse Proxy (Port 8080)
│   ├── pom.xml                                # Gateway dependencies (Spring Cloud Gateway, Eureka Client, JJWT)
│   └── src/main/
│       ├── java/com/zyndex/gateway/
│       │   ├── ApiGatewayApplication.java     # Gateway bootstrap class with @SpringBootApplication
│       │   └── JwtValidationFilter.java       # Global reactive filter: JWT validation, claim extraction & secret signing
│       └── resources/
│           └── application.yml                # Dynamic route predicates, CORS origins, and Eureka client setup
│
├── eureka-server/                             # Netflix Eureka Service Discovery Server (Port 8761)
│   ├── pom.xml                                # Eureka Server dependencies
│   └── src/main/
│       ├── java/com/zyndex/eureka/
│       │   └── EurekaServerApplication.java   # Discovery bootstrap class with @EnableEurekaServer
│       └── resources/
│           └── application.yml                # Standalone Eureka server configuration
│
├── auth-service/                              # Authentication, Identity & User Microservice (Port 8081)
│   ├── pom.xml                                # Auth dependencies (Spring Web, Security, JDBC, Mail, MySQL, JJWT)
│   └── src/main/
│       ├── java/com/zyndex/auth/
│       │   ├── AuthApplication.java           # Auth microservice bootstrap class
│       │   ├── AuthController.java            # Endpoints: /api/auth/register, /login, /check-login, /account-details
│       │   ├── OtpController.java             # Endpoints: /api/send-otp, /api/verify-otp (4-digit numeric OTPs with 120s TTL)
│       │   ├── UserController.java            # Endpoints: /api/users (user profiles, password reset, account updates)
│       │   ├── LogController.java             # Endpoints: /api/logs (telemetry log queries and system event creation)
│       │   ├── AccountEmailService.java       # SMTP email sender (signup confirmation, upgrade alerts, invoices)
│       │   ├── AuthSupport.java               # JWT signing, claims extraction, password rules & university validation
│       │   ├── SecurityConfig.java            # Spring Security 7.2.1 filter chain, CORS configuration & BCrypt encoder
│       │   ├── GatewaySecretFilter.java       # Inter-service security filter checking X-Gateway-Secret
│       │   ├── DbInitializer.java             # Automatic DDL initialization for users, otps, system_logs tables
│       │   ├── SqlSupport.java                # Reusable SQL pagination and string sanitization helpers
│       │   ├── ApiException.java              # Standard domain exception class with HTTP status mapping
│       │   ├── GlobalExceptionHandler.java    # Spring @ControllerAdvice serializing domain errors into JSON
│       │   └── AppProperties.java             # Spring @ConfigurationProperties mapping application.yml keys
│       └── resources/
│           └── application.yml                # Database credentials, JWT secret, SMTP configuration & Eureka setup
│
├── content-service/                           # Academic Content & Catalog Microservice (Port 8082)
│   ├── pom.xml                                # Content dependencies (Spring Web, JDBC, MySQL, Apache PDFBox)
│   └── src/
│       ├── main/java/com/zyndex/content/
│       │   ├── ContentApplication.java        # Content microservice bootstrap class
│       │   ├── ResourceController.java        # Endpoints: /api/resources (search, catalog, PDF preview slicing, uploads)
│       │   ├── UserContentController.java     # Endpoints: /api/users/favorites, /downloads, /recent-views
│       │   ├── FeedbackController.java        # Endpoints: /api/feedback (student ratings, reviews & admin feedback)
│       │   ├── GatewaySecretFilter.java       # Inter-service security filter checking X-Gateway-Secret
│       │   ├── DbInitializer.java             # DDL initialization for resources, feedback, user_favorites, download_tokens
│       │   ├── SqlSupport.java                # Reusable SQL pagination, category mapping & type parsing
│       │   ├── ApiException.java              # Standard domain exception class
│       │   ├── GlobalExceptionHandler.java    # Controller advice formatting JSON error responses
│       │   └── AppProperties.java             # Upload folder path configuration and property bindings
│       ├── main/resources/
│       │   └── application.yml                # Database setup, unconstrained multipart uploads (no file size limit) & Eureka setup
│       └── test/java/com/zyndex/content/
│           └── ContentIntegrationTest.java    # Integration test suite validating catalog search and resource endpoints
│
├── access-service/                            # Entitlement & Access Control Microservice (Port 8083)
│   ├── pom.xml                                # Access dependencies (Spring Web, JDBC, MySQL, Eureka Client)
│   └── src/
│       ├── main/java/com/zyndex/access/
│       │   ├── AccessApplication.java         # Access microservice bootstrap class
│       │   ├── AccessController.java          # Endpoints: /api/access/check, /subscribe, /entitlements/user/{userId}
│       │   ├── GatewaySecretFilter.java       # Inter-service security filter checking X-Gateway-Secret
│       │   ├── DbInitializer.java             # DDL initialization for access_entitlements and access_rules tables
│       │   ├── ApiException.java              # Standard domain exception class
│       │   └── GlobalExceptionHandler.java    # Controller advice formatting JSON error responses
│       ├── main/resources/
│       │   └── application.yml                # Database setup (zyndex_access) and Eureka client settings
│       └── test/java/com/zyndex/access/
│           └── AccessControllerTest.java      # Unit test suite verifying tier ceilings and daily reading limits
│
├── usage-service/                             # Telemetry, Duration & Active Sessions Microservice (Port 8084)
│   ├── pom.xml                                # Usage dependencies (Spring Web, JDBC, MySQL, Eureka Client)
│   └── src/
│       ├── main/java/com/zyndex/usage/
│       │   ├── UsageApplication.java          # Usage microservice bootstrap class
│       │   ├── UsageController.java           # Endpoints: /api/usage/events, /records, /engagement/analytics, /history/live
│       │   ├── GatewaySecretFilter.java       # Inter-service security filter checking X-Gateway-Secret
│       │   ├── DbInitializer.java             # DDL initialization for usages, downloads, resource_views tables
│       │   ├── ApiException.java              # Standard domain exception class
│       │   └── GlobalExceptionHandler.java    # Controller advice formatting JSON error responses
│       ├── main/resources/
│       │   └── application.yml                # Database setup (zyndex_usage) and Eureka client settings
│       └── test/java/com/zyndex/usage/
│           └── UsageControllerTest.java       # Unit test suite verifying reading duration logging & analytics
│
├── subscription-service/                      # Billing, UPI QR & Admin Verification Microservice (Port 8085)
│   ├── pom.xml                                # Subscription dependencies (Spring Web, JDBC, MySQL, Mail, Eureka)
│   └── src/
│       ├── main/java/com/zyndex/subscription/
│       │   ├── SubscriptionApplication.java   # Subscription microservice bootstrap class
│       │   ├── SubscriptionController.java    # Endpoints: /api/subscriptions/plans, /me, /admin/sync
│       │   ├── PaymentService.java            # Core service: UPI QR generation, UTR hold, admin verify, webhooks, audit
│       │   ├── PaymentController.java         # Endpoints: /api/payments/checkout, /submit-utr, /status, /admin/all, /verify
│       │   ├── WebhookController.java         # Endpoints: /api/webhooks, /api/payments/webhook, /api/subscriptions/webhook
│       │   ├── PaymentStatus.java             # Enum defining transaction states: INITIATED, REVIEW_REQUIRED, SUCCESS, etc.
│       │   ├── GatewaySecretFilter.java       # Inter-service security filter checking X-Gateway-Secret
│       │   ├── DbInitializer.java             # DDL initialization for plans, subscriptions, payments, payment_audit_logs
│       │   ├── ApiException.java              # Standard domain exception class
│       │   └── GlobalExceptionHandler.java    # Controller advice formatting JSON error responses
│       ├── main/resources/
│       │   └── application.yml                # Database setup, receiver UPI ID, admin alert emails & plans catalog
│       └── test/java/com/zyndex/subscription/
│           └── SubscriptionIntegrationTest.java # Integration test suite validating checkout and UTR transitions
│
├── backend/                                   # Backend Static File & Upload Storage
│   └── uploads/                               # Secure directory containing uploaded PDFs, journals, and syllabus files
│
└── src/                                       # Single-Page Frontend Application (Pure React JSX + JavaScript)
    ├── main.jsx                               # Application bootstrap rendering router inside React.StrictMode
    ├── styles/                                # Global stylesheets and font configurations
    │   └── theme.css                          # Custom CSS variables, scrollbar styling, and glassmorphism utilities
    ├── utils/                                 # Frontend helper libraries
    │   ├── invoiceGenerator.js                # Multi-page printable GST tax invoice generator with Indian Rupee formatting
    │   └── redirectHelper.js                  # State recovery utilities for redirecting users back after login
    ├── services/                              # API Integration Layer
    │   ├── api/
    │   │   ├── apiClient.js                   # Axios HTTP client with Bearer token interceptor and 401 error handler
    │   │   ├── authService.js                 # Authentication calls: login, register, OTP verification, account details
    │   │   ├── resourceService.js             # Catalog search, resource details, PDF download tokens, file uploads
    │   │   ├── subscriptionService.js         # UPI checkout, UTR submission, payment polling, admin verification
    │   │   ├── userService.js                 # User profile management, favorites list, recent views, password resets
    │   │   ├── logService.js                  # System audit log queries and live telemetry fetching
    │   │   └── feedbackService.js             # Student ratings, reviews, and admin feedback management
    │   └── email/                             # Client-side email template helpers
    ├── app/
    │   ├── App.jsx                            # Root component wrapping RouterProvider
    │   ├── routes.jsx                         # Complete React Router v7 configuration with route guards
    │   ├── context/
    │   │   └── AuthContext.jsx                # Global React context managing auth_token, user profile, and login/logout
    │   ├── components/                        # Shared UI Components
    │   │   ├── RootLayout.jsx                 # Top-level shell with global navigation and footer
    │   │   ├── PublicLayout.jsx               # Navigation shell for unauthenticated visitors
    │   │   ├── UserLayout.jsx                 # Authenticated student layout with user top navbar, search bar, plan badges & top-right Back button
    │   │   ├── AdminLayout.jsx                # Administrator shell with admin sidebar, header, and breadcrumbs
    │   │   ├── ProtectedRoute.jsx             # Role-based route guard enforcing USER or ADMIN authentication
    │   │   ├── PageTransitionWrapper.jsx      # Framer Motion animated route transition wrapper
    │   │   ├── ErrorBoundary.jsx              # Global React error boundary catching unhandled rendering exceptions
    │   │   ├── InvoiceModal.jsx               # Modal dialog rendering interactive GST tax invoice with 1-click print/download
    │   │   ├── SessionTimeoutModal.jsx        # Inactivity (2 hr 30 min) and involuntary session superseding notification modal with 15s auto-countdown
    │   │   ├── SessionWarningModal.jsx        # 30-minute advance inactivity warning dialog prompted at 2 hours idle
    │   │   ├── DeleteAccountModal.jsx         # Multi-step permanent account self-deletion dialog with reason capture and OTP challenge
    │   │   ├── Navbar.jsx                     # Global top navigation bar with quick links, mobile hamburger menu, and auth action buttons
    │   │   └── Footer.jsx                     # Academic branding, copyright, policy links, and status indicator
    │   └── pages/                             # Application View Pages
    │       ├── Login.jsx                      # Unified sign-in and registration portal with role selection
    │       ├── ForgotPassword.jsx             # Password reset flow via OTP email verification
    │       ├── MailOtpVerification.jsx        # 4-digit email OTP verification screen with geometric formation animation & 24h device trust selection
    │       ├── MaintenanceCountdownBar.jsx    # Real-time sticky 15-minute maintenance countdown timer bar
    │       ├── AdminRequest.jsx               # Faculty and staff administrative access request application
    │       ├── UserAuthenticator.jsx          # Student multi-factor verification intermediate screen
    │       ├── AdminAuthenticator.jsx         # Administrator multi-factor verification intermediate screen
    │       ├── Pricing.jsx                    # Comprehensive pricing matrix with locked-plan protection and multi-plan selection
    │       ├── PaymentPage.jsx                # Dedicated full-page checkout: live clock hands, 5-min QR window, 10-min UTR window & anti-tamper order verification
    │       ├── InvoiceViewPage.jsx            # Standalone browser-authenticated printable invoice page with 60-second unauthenticated redirect
    │       ├── Browse.jsx                     # Filterable academic catalog with level, department, and format filters
    │       ├── BrowseCategory.jsx             # Category-specific textbook and journal listing
    │       ├── About.jsx                      # Institutional background, mission statement, and governance overview
    │       ├── Contact.jsx                    # Student support inquiry form and administrative contact details
    │       ├── HelpCenter.jsx                 # Comprehensive platform documentation, guidebooks, and FAQ search
    │       ├── FAQ.jsx                        # Frequently asked questions covering access limits, subscriptions, and formats
    │       ├── Privacy.jsx                    # Academic privacy policy and student data governance disclosures
    │       ├── Terms.jsx                      # Terms of service, copyright policy, and fair use guidelines
    │       ├── admin/                         # Administrator View Pages
    │       │   ├── AdminDashboard.jsx         # Executive dashboard: catalog metrics, user counts, and revenue summaries
    │       │   ├── AdminPayments.jsx          # Live payments portal: 6s auto-polling, UTR review, verify/decline & Excel export
    │       │   ├── AdminLogs.jsx              # Live telemetry logs: Recharts pie/bar charts, active sessions, duration
    │       │   ├── AdminProfile.jsx           # Administrator account settings, security keys, and profile editing
    │       │   ├── ResourceManagement.jsx     # Content catalog management: edit metadata, change tiers, delete resources
    │       │   ├── UploadResource.jsx         # Resource upload portal with PDF file picker and required tier selector
    │       │   ├── UserAccessManagement.jsx   # User directory: manual plan assignment, status toggling, and role changes
    │       │   └── FeedbackReview.jsx         # Student reviews, resource ratings, and feedback moderation
    │       └── user/                          # Student View Pages
    │           ├── UserHome.jsx               # Student home dashboard: recently viewed textbooks, trending, recommendations
    │           ├── ResourceDetail.jsx         # Textbook view: PDF reader with PDFBox slice preview, rating, duration logging
    │           ├── SearchResults.jsx          # Search result view with keyword highlighting and multi-criteria filters
    │           └── UserProfile.jsx            # Account settings, reading history, saved favorites, and billing overview
```

---

## 7. Complete Microservices System Architecture

Zyndex implements a hardened, poly-service microservices architecture. Communication between the frontend single-page application and backend microservices is mediated entirely through the **Spring Cloud Gateway**.

```
                               ┌───────────────────────────────────────────────┐
                               │             Client Web Browser                │
                               │      (React 18 + Vite SPA on Port 5173)       │
                               └───────────────────────┬───────────────────────┘
                                                       │ HTTP / REST
                                                       ▼
                               ┌───────────────────────────────────────────────┐
                               │           API Gateway (Port 8080)             │
                               │        JwtValidationFilter (Order -1)         │
                               │  - Strips Client Spoofed Identity Headers     │
                               │  - Validates Bearer JWT Token Signature       │
                               │  - Injects X-User-Id, X-User-Role, X-User-Name│
                               │  - Injects Cryptographic X-Gateway-Secret     │
                               └───────┬───────────────────────────────┬───────┘
                                       │                               │
                ┌──────────────────────┴───────────┐                   │ Service Registry
                ▼ lb://<SERVICE_NAME>              ▼                   ▼
    ┌───────────────────────┐            ┌───────────────────┐   ┌───────────────────────┐
    │  Netflix Eureka Server│◄───────────┤   auth-service    │   │ subscription-service  │
    │      (Port 8761)      │ Heartbeats │    (Port 8081)    │   │      (Port 8085)      │
    └───────────────────────┘            └─────────┬─────────┘   └───────────┬───────────┘
                                                   │                         │
        ┌──────────────────────┬───────────────────┼─────────────────────────┤
        ▼                      ▼                   ▼                         ▼
┌──────────────┐       ┌──────────────┐    ┌──────────────┐          ┌──────────────┐
│content-serv. │       │access-service│    │usage-service │          │ MySQL Server │
│ (Port 8082)  │       │ (Port 8083)  │    │ (Port 8084)  │          │ (Port 3306)  │
└──────┬───────┘       └──────┬───────┘    └──────┬───────┘          └──────┬───────┘
       │                      │                   │                         │
       ▼                      ▼                   ▼                         ▼
┌──────────────┐       ┌──────────────┐    ┌──────────────┐          ┌──────────────┐
│zyndex_content│       │zyndex_access │    │ zyndex_usage │          │zyndex_subscr.│
└──────────────┘       └──────────────┘    └──────────────┘          └──────────────┘
```

### 7.1 Microservice Profiles & Responsibilities

#### 1. Eureka Discovery Server (`eureka-server`)

- **Port**: `8761`

- **Responsibility**: Centralized service registry. Maintains live heartbeats of all active microservices.

- **Key Bootstrap Class**: `com.zyndex.eureka.EurekaServerApplication`

- **Startup**: `cd eureka-server && ..\mvnw.cmd spring-boot:run`

- **Dashboard**: `http://localhost:8761/`

#### 2. API Gateway (`api-gateway`)

- **Port**: `8080`

- **Responsibility**: Edge reverse proxy. Performs reactive token verification, strips incoming spoofed security headers, injects authenticated user claims (`X-User-Id`, `X-User-Role`, `X-User-Email`), attaches `X-Gateway-Secret`, and routes requests to downstream services via Eureka load balancing (`lb://`).

- **Key Classes**:

  - `com.zyndex.gateway.ApiGatewayApplication`: Reactive Gateway startup.

  - `com.zyndex.gateway.JwtValidationFilter`: Global filter executing at priority order `-1`.

#### 3. Auth Service (`auth-service`)

- **Port**: `8081` | **Database**: `zyndex_auth`

- **Responsibility**: User registration, credential verification, BCrypt password hashing, 4-digit email OTP generation and validation (120-second TTL), account profile management, system log tracking, and JWT issuance (150-minute validity).

- **Key Classes**:

  - `AuthController.java`: Core login, registration, and credential verification endpoints.

  - `OtpController.java`: Endpoints `/api/send-otp` and `/api/verify-otp`.

  - `AccountEmailService.java`: Asynchronous HTML email dispatcher via SMTP.

  - `AuthSupport.java`: Token signing, password strength validation, and external university verification.

#### 4. Content Service (`content-service`)

- **Port**: `8082` | **Database**: `zyndex_content`

- **Responsibility**: Academic catalog search, category filtering, resource metadata management, PDF file upload handling, short-lived download token generation, student ratings/feedback, and in-memory PDF slicing via Apache PDFBox for free preview limits.

- **Key Classes**:

  - `ResourceController.java`: Catalog search, upload, and `/api/resources/{id}/file` streaming.

  - `UserContentController.java`: Endpoints managing student favorites, recent views, and downloads.

  - `FeedbackController.java`: Endpoints managing ratings and resource reviews.

#### 5. Access Service (`access-service`)

- **Port**: `8083` | **Database**: `zyndex_access`

- **Responsibility**: Entitlement engine and digital rights authorization. Evaluates whether a student’s subscription tier permits reading a specific document, enforces page preview limits, and checks daily reading volume against `usage-service`.

- **Key Classes**:

  - `AccessController.java`: Endpoints `/api/access/check`, `/subscribe`, `/entitlements/user/{userId}`.

#### 6. Usage Service (`usage-service`)

- **Port**: `8084` | **Database**: `zyndex_usage`

- **Responsibility**: Student telemetry tracking, reading duration accumulation, active session monitoring (users active within 15 minutes), and live reading history cross-joins.

- **Key Classes**:

  - `UsageController.java`: Endpoints `/api/usage/events`, `/records`, `/engagement/analytics`, `/history/live`.

#### 7. Subscription Service (`subscription-service`)

- **Port**: `8085` | **Database**: `zyndex_subscription`

- **Responsibility**: Membership tier plans, UPI QR checkout initiation, 180s/300s session expiry checking, 12-digit UTR submission with administrative hold (`REVIEW_REQUIRED`), manual confirmation/rejection, invoice dispatch, and webhook event handling.

- **Key Classes**:

  - `SubscriptionController.java`: Endpoints `/api/subscriptions/plans`, `/me`, `/admin/sync`.

  - `PaymentService.java`: Comprehensive payment lifecycle, audit logging, and email dispatch.

  - `PaymentController.java`: Endpoints `/api/payments/checkout`, `/submit-utr`, `/status`, `/admin/all`, `/verify`.

  - `WebhookController.java`: Webhook simulator and event handler with delivery deduplication.

---

## 8. Frontend Architecture & Page-by-Page Reference

The Zyndex frontend is architected as a **Comprehensive Multi-Page Platform & Multi-Portal Academic Web Application**, engineered on top of a modern **Single-Page Application (SPA)** client-side routing runtime. It is built using **React 18.3.1**, **Vite 6.4.6**, **Tailwind CSS**, **Framer Motion**, and **Recharts**.

### 8.1 🎨 The Design-to-Code Philosophy: From Ideation to Figma to Production

The user interface of Zyndex was not assembled haphazardly through component libraries; it was engineered through a deliberate, three-stage design methodology prioritizing academic immersion, cognitive ergonomics, and zero-distraction research:

#### 1. Core Problem Discovery & Hand-Crafted Ideation

Before writing a single line of frontend code, intensive workflow mapping and hand-crafted sketches were drafted to eliminate the real-world friction scholars and administrators experience daily:
- **Academic Content Discovery**: Solving fragmented searching across 10 subject disciplines (AI, ML, Physics, Economics, etc.) with unified multi-category indexing.

- **Copyright & Tier Ambiguity**: Eliminating user confusion between full textbook downloads versus 10-page preview slices through prominent visual tier badges and clear entitlement dialogs.

- **Frictionless Payment Reconciliation**: Eliminating payment drops caused by banking e-mandates by mapping out intuitive UPI QR settlement, real-time 12-digit UTR input, and an interactive 2-minute verification hold modal.

#### 2. Systematization with the Figma Design System

Once user journeys and state transitions were mapped, **Figma** served as the visual engine to establish an enterprise-scale design system:
- **Design Tokens**: Standardized dimensional scales (4px grid increments), elevation shadows, card border radii, and typographic rhythm across all screens.

- **High-Contrast Academic Color Palette**: Deep Academic Slate (`#0f172a`, `#1e293b`), Scholar Amber (`#ea580c`, `#c2410c`), and Emerald Verification (`#10b981`), engineered to prevent eye strain during extended reading while meeting WCAG 2.1 AA (4.5:1+) accessibility contrast standards.

- **High-Fidelity Interactive Prototyping**: Complete prototypes of the 10-category student learning catalog, embedded PDF reader canvas, telemetry telemetry cards, and multi-column administrator audit trail matrices were tested and refined directly in Figma before frontend implementation.

#### 3. Deterministic Translation into Production Code

The Figma tokens and component architectures were translated directly into **Tailwind CSS** utility classes and modular React components:
- **Pixel-Perfect Parity**: Guarantees that layouts in the browser reflect Figma wireframes with 100% fidelity.

- **Fluid Micro-Interactions**: Real-time reading telemetry heartbeats, dynamic OTP countdown rings, and smooth modal focus traps built with **Framer Motion** match the exact animation curves prototyped in Figma.

- **Multi-Portal Uniformity**: Ensures a cohesive, premium design language shared across Student Reading Portals and Enterprise Administrative Consoles.

### 8.2 Architecture & State Management

- **HTTP Client**: Implemented in [`src/services/api/apiClient.js`](file:///d:/Zyndex/src/services/api/apiClient.js) using an Axios instance with a 30-second timeout. Intercepts outgoing requests to attach `Authorization: Bearer <auth_token>` from `localStorage` and automatically handles multipart headers for `FormData` file uploads.

- **Authentication State**: Managed via [`src/app/context/AuthContext.jsx`](file:///d:/Zyndex/src/app/context/AuthContext.jsx). Exposes `user`, `token`, `login()`, `logout()`, `refreshUser()`, and `isAuthenticated`.

- **Routing & Guards**: Managed in [`src/app/routes.jsx`](file:///d:/Zyndex/src/app/routes.jsx) using React Router v7. Route protection is enforced via [`src/app/components/ProtectedRoute.jsx`](file:///d:/Zyndex/src/app/components/ProtectedRoute.jsx), redirecting unauthenticated users to `/Zyndex/User/Log-In` or denying non-admin accounts access to administrative screens.

### 8.3 Complete Page Catalog & Route Directory

The table below catalogs all public, student, and administrator pages across Zyndex, including route paths, access control tiers, and core functionality:

| Page Component | Route Path | Access Level | Primary Purpose & Key Features |
| :--- | :--- | :--- | :--- |
| **`Login.jsx`** | `/Zyndex/User/Log-In`<br>`/Zyndex/Admin/Log-In` | Public | Dual-tab login & registration portal with role selector (`STUDENT` or `ADMIN`), password reveal toggle, dynamic 24h trusted device bypass, visual canvas CAPTCHA, and error handling. |
| **`MailOtpVerification.jsx`** | `/Zyndex/User/Mail-OTP-Verification` | Public | Accepts and verifies the 4-digit numeric OTP dispatched via SMTP (strict 120s TTL expiry) before activating and creating the user account. |
| **`ForgotPassword.jsx`** | `/Zyndex/Auth/Forgot-Password` | Public | Self-service password recovery workflow: verifies registered email, dispatches security OTP, and allows setting a new hardened password. |
| **`AdminRequest.jsx`** | `/Zyndex/Admin/Sign-Up` | Public | Faculty application portal for requesting institutional administrator privileges, submitted for Main Admin review. |
| **`Pricing.jsx`** | `/Zyndex/About/Pricing`<br>`/Zyndex/User/:name/:email/Profile/Billing/Pricing` | Public / Student | Full pricing comparison table (Free, Basic, Plus, Pro, University, Enterprise), UPI QR checkout modal, 180s/300s countdown timer, and 12-digit UTR input form. |
| **`Browse.jsx`** | `/Zyndex/Resources/Browse` | Public / Student | Academic catalog with live search, department filters, semester dropdowns, and format badges (`PDF`, `EPUB`, `ARTICLE`). |
| **`BrowseCategory.jsx`** | `/Zyndex/Browse-Category/:category` | Public / Student | Filtered discipline view displaying textbooks and journals specific to an academic category (Artificial Intelligence, Machine Learning, Computer Science, Physics, Economics, etc.). |
| **`UserHome.jsx`** | `/Zyndex/User/:name/:email/Home` | Student (`user`) | Personalized student dashboard featuring recommended textbooks, recently opened documents, and live reading statistics. |
| **`ResourceDetail.jsx`** | `/Zyndex/User/:name/:email/Resource/:id` | Student (`user`) | Comprehensive textbook view: interactive PDF reader with High-DPI canvas scaling, dedicated fullscreen toggle, left-side page navigator with thumbnail scrolling and Table of Contents bookmarks, unlimited 90° clockwise/counter-clockwise page rotation, Single Page vs. Two-Page book view spread, top-to-bottom Fit-to-Page and Fit-to-Width modes, 15s active engagement telemetry tracking, and feedback submission featuring an explicit **Anonymous Feedback Toggle** (conceals identity as *Anonymous Reader* across admin portal). |
| **`SearchResults.jsx`** | `/Zyndex/User/:name/:email/Search` | Student (`user`) | Keyword search results with matched term highlighting, category grouping, and relevance sorting options. |
| **`UserProfile.jsx`** | `/Zyndex/User/:name/:email/Profile` | Student (`user`) | Profile settings, password management, active trusted devices table, saved favorites list, download history, and active subscription details with GST tax invoice viewer. |
| **`AdminDashboard.jsx`** | `/Zyndex/Admin/:name/:email/Dashboard` | Admin (`admin`) | High-level metrics: total catalog items, registered students, active subscriptions, revenue, and recent audit logs. |
| **`AdminPayments.jsx`** | `/Zyndex/Admin/:name/:email/Payments` | Admin (`admin`) | Live payments portal: 6-second auto-polling, distinct user columns, UTR review hold, modal for *Confirm & Verify* or *Decline*, and 1-click Excel export. |
| **`AdminLogs.jsx`** | `/Zyndex/Admin/:name/:email/Logs` | Admin (`admin`) | Real-time enterprise audit and telemetry hub structured into 3 distinct operational categories: (1) **Reading History & Engagement Analytics** with clustered sessions, reading time in hrs/mins/sec, and Recharts graphs; (2) **Microservice & Audit Logs** capturing operational events across all Spring Boot microservices with zero delay; (3) **Admin Action Logs** capturing an inspection trail of every administrator login step, credential submission, captcha verification, and catalog modification with exact seconds-accurate timestamps. Includes interactive hardware telemetry popups for Cloud VM State, CPU & Load, JVM Memory, and Storage. |
| **`ResourceManagement.jsx`**| `/Zyndex/Admin/:name/:email/Resource-Management`| Admin (`admin`)| Catalog administration: edit textbook metadata, update required subscription tier, replace PDF files, or delete resources. Features live sorting/filtering controls, auto-closing upload modal, and live clickable Cloud Storage Manager popup. |
| **`UploadResource.jsx`** | `/Zyndex/Admin/:name/:email/Upload-Resource` | Admin (`admin`) | Document upload interface: file selector (PDF, EPUB, DOCX), title, author, department, and required tier selection with asynchronous compression. |
| **`UserAccessManagement.jsx`**| `/Zyndex/Admin/:name/:email/User-Access` | Primary Admin | User administration directory: view all registered students, toggle account status, assign custom subscription tiers, terminate active sessions remotely, and edit roles. |
| **`FeedbackReview.jsx`** | `/Zyndex/Admin/:name/:email/Feedback-Review` | Admin (`admin`) | Moderation portal for student reviews, ratings, and user-submitted feedback with email reply integration. |

### 8.4 React Component Hierarchy & Route Dependency Graph

```mermaid
graph TD
    App[App.jsx / RouterProvider] --> RootLayout[RootLayout.jsx]
    RootLayout --> Nav[Navbar.jsx]
    RootLayout --> MainOutlet[<Outlet />]
    RootLayout --> Foot[Footer.jsx]
    
    MainOutlet --> TransitionWrapper[PageTransitionWrapper]
    
    TransitionWrapper --> Login[Login.jsx]
    TransitionWrapper --> Pricing[Pricing.jsx]
    TransitionWrapper --> Browse[Browse.jsx]
    TransitionWrapper --> UserHome[UserHome.jsx]
    TransitionWrapper --> ResourceDetail[ResourceDetail.jsx]
    TransitionWrapper --> AdminDashboard[AdminDashboard.jsx]
    TransitionWrapper --> AdminPayments[AdminPayments.jsx]
    TransitionWrapper --> AdminLogs[AdminLogs.jsx]
    TransitionWrapper --> FeedbackReview[FeedbackReview.jsx]
    TransitionWrapper --> ResourceManagement[ResourceManagement.jsx]
    TransitionWrapper --> UploadResource[UploadResource.jsx]
    
    Login --> OtpModal[MailOtpVerification.jsx]
    Pricing --> UpiCheckoutModal[UPI Payment QR & UTR Modal]
    AdminPayments --> PaymentFilterBar[Status Filters & Table]
    AdminPayments --> ConfirmVerifyModal[Manual UTR Verification Action]
    AdminLogs --> TelemetryCharts[Recharts Engagement Analytics]
    AdminLogs --> LiveReadingTable[Live Telemetry Audit Logs]
    ResourceDetail --> PdfViewer[In-Memory PDF Viewer / Sliced Preview]
    ResourceDetail --> ReadingTimer[Heartbeat Duration Tracker]
```

---

## 9. Security, Authentication & JWT Traceability

Zyndex implements defense-in-depth with signed JWTs, BCrypt password hashing, second-factor proof enforcement, current session validation, and authenticated internal service calls. Resource retrieval and payment entitlement changes use server-side authorization. These controls require a properly configured deployment; local regression results are not a production security certification.

```mermaid
sequenceDiagram
    autonumber
    actor User as Student Browser
    participant GW as API Gateway (8080)
    participant Auth as Auth Service (8081)
    participant DB as MySQL (zyndex_auth)
    participant Mail as AccountEmailService

    User->>Auth: POST /api/send-otp {"email": "student@univ.edu"}
    Auth->>DB: INSERT into otps (email, code, expires_at)
    Auth->>Mail: Send 4-digit numeric OTP via SMTP (120-second validity)
    User->>Auth: POST /api/verify-otp (email, 4-digit OTP, purpose)
    Auth->>Auth: Validate code and issue single-use scoped proof
    User->>Auth: POST /api/auth/register (name, email, password, userType, otpProof)
    Auth->>DB: INSERT into users (BCrypt password hash)
    
    User->>Auth: POST /api/auth/login (email, password, loginProof or trusted device)
    Auth->>DB: SELECT user by email
    Auth->>Auth: Verify password and consume second-factor proof or trusted device
    Auth->>Auth: AuthSupport.signToken(user)
    Auth-->>User: Return 200 OK with Bearer Token & UserProfile

    Note over User,GW: Subsequent Authenticated Requests
    User->>GW: GET /api/subscriptions/me (Authorization: Bearer <JWT>)
    GW->>GW: JwtValidationFilter: verify signature & expiration
    GW->>Auth: Verify live account, role and session version
    GW->>GW: Mutate request: inject X-User-Id, X-User-Role, X-Gateway-Secret
    GW->>Auth: Forward to downstream microservice
    Auth-->>User: 200 OK with requested domain payload
```

### Security verification snapshot

The current source review covers 11 REST controllers and 8 frontend API modules. The latest local gateway tests and downstream HTTP perimeter tests exercised 117 distinct controller method/path mappings with both missing and forged service credentials. All seven backend modules package successfully with the supported Spring Boot 4.2.1 / Spring Cloud 2026.0.1 release train. The final cross-module focused Maven run passed 61 tests, followed by two additional free-quota regression checks and successful access-service packaging. An earlier full packaging pass included seven H2-backed integration tests. The latest checks cover OTP, password, logout/session revocation, terminated accounts, signed JWT format, service authentication, resource entitlements, PDF previews, and payment reconciliation. A runtime dependency re-scan covered 181 Maven coordinates; the JJWT library remains on the latest available version with strict application-side signed-token format and compression controls. Frontend production dependency audit previously reported zero known vulnerabilities. These are not substitutes for full production integration or security certification.

Free reading quota checks deny access temporarily if usage verification is unavailable. Login-attempt throttling is per auth-service instance; distributed deployments require shared throttling and appropriate trusted proxy configuration. Before release, validate MySQL database migrations, cross-service paths, secrets, HTTPS, and real staging API workflows. The MySQL-backed end-to-end environment could not be started in the isolated test sandbox. Automatic Git-based build settings are disabled at repository level; confirm hosting integrations separately.

### 9.1 Security Operation Code Traceability Table

| Security Concern | Exact File Path | Class / Method | Operational Responsibility |
| :--- | :--- | :--- | :--- |
| **JWT Generation & Signing** | `auth-service/.../com/zyndex/auth/AuthSupport.java` | `AuthSupport.signToken(Map user)` | Constructs token with subject (`id`), role, email, name, 150-minute expiration, and HMAC signature. |
| **Edge JWT Validation** | `api-gateway/.../com/zyndex/gateway/JwtValidationFilter.java` | `JwtValidationFilter.filter(...)` | Validates the bounded, signed and uncompressed Bearer token, then verifies current account status, role and session version before forwarding. |
| **Spoofed Header Stripping**| `api-gateway/.../JwtValidationFilter.java` | `JwtValidationFilter.filter(...)` | Strips client-supplied `X-User-Id`, `X-User-Role`, and `X-User-Email` headers to prevent header injection attacks. |
| **Gateway Secret Signing** | `api-gateway/.../JwtValidationFilter.java` | `JwtValidationFilter.filter(...)` | Injects `X-Gateway-Secret` header into all downstream forwarded requests. |
| **Inter-Service Secret Check**| `*/.../com/zyndex/*/GatewaySecretFilter.java` | `GatewaySecretFilter.doFilter(...)` | Enforces `X-Gateway-Secret` on all downstream microservices to block direct port access. |
| **Password Hashing** | `auth-service/.../com/zyndex/auth/AuthSupport.java` | `AuthSupport.passwordEncoder` | Standard BCryptPasswordEncoder(10) utilized during registration and password resets. |
| **Password Strength Rules** | `auth-service/.../AuthSupport.java` | `AuthSupport.validatePasswordStrength` | Enforces minimum 8 characters, maximum 72 UTF-8 bytes, at least one uppercase letter, one digit, and one special character. |
| **Public Route Whitelist** | `api-gateway/.../JwtValidationFilter.java` | `PUBLIC_PATHS` | Allows explicitly enumerated public endpoints; resource file and internal endpoints are not generally public. |
| **Frontend Token Injection**| `src/services/api/apiClient.js` | `apiClient.interceptors.request` | Intercepts all outgoing Axios HTTP calls and appends `Authorization: Bearer <auth_token>`. |
| **Frontend Route Guards** | `src/app/components/ProtectedRoute.jsx` | `ProtectedRoute({ children, role })` | Evaluates user state from `AuthContext`; redirects unauthenticated sessions to login or blocks unauthorized roles. |
| **Concurrent Multi-Device Sessions** | `auth-service/.../AuthController.java` & `UserController.java` | `AuthController.login(...)` & `UserController.getActiveSessions(...)` | Preserves active concurrent logins across multiple devices (e.g. mobile and desktop) without premature session invalidation while maintaining individual device tokens and 24-hour midnight resets. |

---

## 10. Comprehensive REST API Reference

All client-facing requests route through the **API Gateway** on port `8080`.

### 10.1 Authentication & User Microservice (`auth-service` : 8081)

| HTTP Method | Endpoint (via Gateway) | Auth Required | Request Body / Params | Response Payload | Description |
| :--- | :--- | :--- | :--- | :--- | :--- |
| `POST` | `/api/send-otp` | Public | `{"email": "student@univ.edu"}` | `{"message": "Verification code sent.", "expiresInSeconds": 120}` | Dispatches a 4-digit numeric OTP via SMTP with 120s TTL. |
| `POST` | `/api/verify-otp` | Public | `{"email": "...", "otp": "1234"}` | `{"message": "OTP verified successfully."}` | Validates 4-digit OTP prior to account registration or login. |
| `POST` | `/api/auth/register` | Public | `{"name": "...", "email": "...", "password": "...", "userType": "Student"}` | `{"message": "...", "user": {...}}` | Creates a new student account and sends welcome email. |
| `POST` | `/api/auth/login` | Public | `{"email": "...", "password": "...", "role": "user", "deviceToken": "...", "loginProof": "...", "browser": "...", "os": "..."}` | `{"token": "ey...", "user": {...}}` | Authenticates credentials and verifies second factor, records device session, and returns JWT. Preview mode issues no JWT. |
| `POST` | `/api/auth/check-login` | Public | `{"email": "...", "password": "...", "role": "user"}` | `{"message": "Credentials verified.", "user": {...}}` | Pre-validates credentials without issuing session token. |
| `POST` | `/api/auth/check-trusted-device` | Public | `{"email": "...", "deviceToken": "..."}` | `{"trusted": true/false}` | Evaluates if device was trusted today prior to midnight IST. |
| `POST` | `/api/auth/trust-device` | Public | `{"email": "...", "deviceToken": "...", "deviceName": "...", "browser": "...", "os": "...", "isTrusted": true}` | `{"message": "...", "expiresAt": "..."}` | Records or updates device login session and trust status. |
| `POST` | `/api/auth/untrust-device` | Public | `{"email": "...", "deviceToken": "..."}` | `{"message": "Device trust removed successfully."}` | Clears 24-hour OTP bypass for the specified device token. |
| `GET` | `/api/auth/account-details` | Public | Query: `email`, `role` | `{"fullName": "...", "email": "..."}` | Retrieves public profile name for password reset UI. |
| `GET` | `/api/users/profile` | Student (`user`) | None | `{"id": 1, "name": "...", "email": "...", "subscriptionPlan": "STUDENT_PLUS"}` | Returns the authenticated student profile with active plan. |
| `GET` | `/api/users/sessions` | Student (`user`) | None | `{"currentIp": "...", "devices": [...]}` | Retrieves account-owned device sessions, including a current-device indicator but no reusable device credential. |
| `POST` | `/api/users/sessions/revoke-others` | Student (`user`) | `{"currentDeviceToken": "..."}` | `{"message": "...", "token": "..."}` | Invalidates other active device sessions and re-issues current JWT. |
| `DELETE` | `/api/users/sessions/devices/{deviceId}` | Student (`user`) | Path: `deviceId` | `{"message": "...", "success": true}` | Terminates and removes a specific recognized device login session. |
| `GET` | `/api/logs` | Admin (`admin`)| Query: `page`, `size`, `service`, `level`, `search` | `{"logs": [...], "total": 100, "stats": {...}}` | Paginated system audit logs with level counts. |

### 10.2 Content & Catalog Microservice (`content-service` : 8082)

| HTTP Method | Endpoint (via Gateway) | Auth Required | Request Body / Params | Response Payload | Description |
| :--- | :--- | :--- | :--- | :--- | :--- |
| `GET` | `/api/resources` | Public | Query: `page`, `size`, `search`, `category`, `type` | `{"resources": [...], "totalElements": 50}` | Paginated catalog search with multi-criteria filters. |
| `GET` | `/api/resources/{id}` | Public | Path: `id` | `{"id": 10, "title": "...", "category": "...", "rating": 4.8}` | Resource metadata and details. |
| `GET` | `/api/resources/categories` | Public | None | `[{"name": "Computer Science", "count": 12}, ...]` | Category distribution across the catalog. |
| `GET` | `/api/resources/{id}/file` | Student (`user`) | Query: `token` (optional short-lived UUID token) | Binary Stream (`application/pdf`) | Streams document; slices to 10 pages for free tier. |
| `POST` | `/api/resources/{id}/download-token` | Authenticated | None | 403 Forbidden | Direct downloads are disabled; use the authorized online reader. |
| `POST` | `/api/resources/{id}/track-duration` | Student (`user`) | `{"duration": 15}` | `{"message": "Reading duration tracked."}` | Dispatches reader interval heartbeat duration. |
| `POST` | `/api/resources` | Admin (`admin`)| Multipart form: `file`, `title`, `category`, `requiredPlan` | `{"message": "...", "resourceId": 25}` | Uploads PDF textbook and creates catalog record. |
| `PUT` | `/api/resources/{id}` | Admin (`admin`)| Multipart form / Query params | `{"message": "Resource updated successfully."}` | Updates resource metadata or replaces document file. |
| `DELETE`| `/api/resources/{id}` | Admin (`admin`)| Path: `id` | `{"message": "Resource deleted successfully."}` | Removes resource from catalog and database. |

### 10.3 Access & Entitlements Microservice (`access-service` : 8083)

| HTTP Method | Endpoint (via Gateway) | Auth Required | Request Body / Params | Response Payload | Description |
| :--- | :--- | :--- | :--- | :--- | :--- |
| `GET` | `/api/access/check` | Student (`user`) | Query: `userId`, `resourceId`, `permission`, `requiredPlan` | `{"authorized": true, "pageLimit": 10}` | Evaluates student tier vs resource requirements. |
| `POST` | `/api/access/subscribe` | Internal Service | `{"userId": 5, "plan": "STUDENT_PLUS", "durationDays": 30}` | `{"message": "Subscription updated."}` | Internal hook syncing upgraded entitlements. |
| `GET` | `/api/access/entitlements/user/{userId}`| Internal Service | Path: `userId` | `[{"id": 1, "resource_id": 0, "permission": "STUDENT_PLUS", ...}]` | Fetches active plan entitlements for user sanitization. |

### 10.4 Telemetry & Usage Microservice (`usage-service` : 8084)

| HTTP Method | Endpoint (via Gateway) | Auth Required | Request Body / Params | Response Payload | Description |
| :--- | :--- | :--- | :--- | :--- | :--- |
| `POST` | `/api/usage/events` | Student (`user`) | `{"userId": 5, "resourceId": 10, "eventType": "VIEW"}` | `{"message": "Usage event logged."}` | Logs reading view event or download action. |
| `POST` | `/api/usage/records` | Student (`user`) | `{"userId": 5, "contentId": 10, "duration": 1}` | `{"message": "Reading duration logged."}` | Increments accumulated reading duration minutes. |
| `GET` | `/api/usage/engagement/analytics`| Admin (`admin`)| None | `{"totalReadingMinutes": 4820, "activeSessionsNow": 3, "trendData": [...]}` | Live analytics: reading time, active users, hourly trend. |
| `GET` | `/api/usage/history/live` | Admin (`admin`)| Query: `page`, `size` | `{"records": [...], "total": 150}` | Live reading history cross-joining users, content, access. |

### 10.5 Subscription & Payment Microservice (`subscription-service` : 8085)

| HTTP Method | Endpoint (via Gateway) | Auth Required | Request Body / Params | Response Payload | Description |
| :--- | :--- | :--- | :--- | :--- | :--- |
| `GET` | `/api/subscriptions/plans` | Public | None | `[{"id": "STUDENT_BASIC", "price_paise": 9900, ...}]` | Catalog of active subscription plans. |
| `GET` | `/api/subscriptions/me` | Student (`user`) | None | `{"id": "SUB_...", "plan_id": "STUDENT_PLUS", "status": "ACTIVE"}` | Returns active subscription and expiry date. |
| `POST` | `/api/payments/checkout` | Student (`user`) | `{"planId": "STUDENT_PLUS", "paymentMethod": "UPI"}` | `{"paymentId": "PAY_...", "qrUrl": "...", "upiUri": "...", "timeLeft": 300}` | Initiates direct UPI checkout and dynamic QR code. |
| `POST` | `/api/payments/submit-utr` | Student (`user`) | `{"paymentId": "PAY_...", "utrNumber": "430291847102"}`| `{"status": "REVIEW_REQUIRED", "message": "..."}` | Submits 12-digit UTR, sets hold, and alerts admin. |
| `GET` | `/api/payments/status/{paymentId}` | Student (`user`) | Path: `paymentId` | `{"status": "REVIEW_REQUIRED", "utr": "430291847102"}` | Polls transaction verification status. |
| `GET` | `/api/payments/admin/all` | Admin (`admin`)| None | `[{"id": "PAY_...", "user_name": "...", "user_email": "...", "utr": "...", "status": "REVIEW_REQUIRED"}]` | Live payment table with user names & emails. |
| `POST` | `/api/payments/admin/verify` | Admin (`admin`)| `{"paymentId": "PAY_...", "action": "CONFIRM", "adminUtr": "...", "note": "..."}` | `{"status": "SUCCESS", "message": "..."}` | Confirms payment, activates subscription, sends invoice. |
| `POST` | `/api/webhooks` | Public (Webhook) | Webhook payload body with transaction data | `{"received": true, "status": "SUCCESS"}` | Authoritative webhook receiver with deduplication. |

---

## 11. Database Architecture, Schemas & Mermaid ER Diagrams

Zyndex enforces a strict **Database-per-Service** architectural pattern. Each microservice connects to an isolated schema on MySQL 8.x.

```mermaid
erDiagram
    %% zyndex_auth Schema
    USERS ||--o{ OTPS : receives
    USERS ||--o{ SYSTEM_LOGS : generates
    USERS {
        bigint id PK
        varchar email UK
        varchar password
        varchar username
        varchar role
        varchar user_type
        varchar profession
        varchar college_name
        varchar university_name
        boolean active
        datetime last_active_at
        datetime created_at
    }
    OTPS {
        bigint id PK
        varchar email
        varchar code
        datetime expires_at
        boolean verified
    }
    SYSTEM_LOGS {
        bigint id PK
        datetime timestamp
        varchar service
        varchar level
        varchar action
        varchar actor_email
        text details
        varchar status
    }

    %% zyndex_content Schema
    RESOURCES ||--o{ FEEDBACK : receives
    RESOURCES ||--o{ DOWNLOAD_TOKENS : creates
    RESOURCES {
        bigint id PK
        varchar title
        varchar author
        varchar category
        varchar type
        varchar required_plan
        varchar file_url
        int downloads_count
        double rating
        datetime created_at
    }
    FEEDBACK {
        bigint id PK
        bigint resource_id FK
        bigint user_id
        int rating
        text comment
        datetime created_at
    }
    DOWNLOAD_TOKENS {
        varchar token PK
        bigint resource_id FK
        bigint user_id
        varchar role
        datetime created_at
    }

    %% zyndex_access Schema
    ACCESS_ENTITLEMENTS {
        bigint id PK
        bigint user_id
        bigint resource_id
        varchar permission
        varchar status
        datetime expires_at
    }

    %% zyndex_usage Schema
    USAGES {
        bigint usage_id PK
        bigint user_id
        bigint content_id
        int duration
        datetime created_at
    }
    DOWNLOADS {
        bigint id PK
        bigint resource_id
        bigint user_id
        datetime downloaded_at
    }
    RESOURCE_VIEWS {
        bigint id PK
        bigint resource_id
        bigint user_id
        datetime viewed_at
    }

    %% zyndex_subscription Schema
    PLANS ||--o{ SUBSCRIPTIONS : governs
    PAYMENTS ||--o{ PAYMENT_AUDIT_LOGS : records
    PLANS {
        varchar id PK
        varchar name
        bigint price_paise
        varchar currency
        varchar billing_interval
        boolean active
    }
    SUBSCRIPTIONS {
        varchar id PK
        bigint user_id
        varchar plan_id FK
        varchar status
        datetime start_date
        datetime end_date
        boolean auto_renew
    }
    PAYMENTS {
        varchar id PK
        varchar order_id UK
        bigint user_id
        varchar plan_id
        varchar previous_plan
        bigint amount_paise
        varchar currency
        varchar utr
        varchar status
        varchar review_reason
        boolean receipt_email_sent
        datetime created_at
        datetime paid_at
    }
    PAYMENT_AUDIT_LOGS {
        bigint id PK
        varchar payment_id FK
        varchar order_id
        bigint user_id
        varchar event_type
        varchar from_status
        varchar to_status
        varchar utr
        text details
        datetime created_at
    }
```

### 11.1 Schema Data Dictionaries

#### 1. Schema: `zyndex_auth`

- **`users`**:
  - `id` (BIGINT, PK, AUTO_INCREMENT)
  - `email` (VARCHAR(255), Unique, Not Null)
  - `password` (VARCHAR(255), Not Null) - BCrypt hash
  - `username` (VARCHAR(255), Not Null) - Full Name

  - `role` (VARCHAR(50), Default `'STUDENT'`) - Values: `'STUDENT'`, `'ADMIN'`

  - `user_type` (VARCHAR(100), Default `'Other'`) - e.g. `'Student'`, `'Faculty'`, `'Researcher'`

  - `profession` (VARCHAR(255), Nullable)
  - `college_name` (VARCHAR(255), Nullable)
  - `university_name` (VARCHAR(255), Nullable)
  - `active` (BOOLEAN, Default `TRUE`)

  - `last_active_at` (DATETIME, Nullable) - Heartbeat updated upon login and active reading

  - `created_at` (DATETIME, Default `CURRENT_TIMESTAMP`)
- **`otps`**:
  - `id` (BIGINT, PK, AUTO_INCREMENT)
  - `email` (VARCHAR(255), Not Null)

  - `code` (VARCHAR(10), Not Null) - 4-digit numeric OTP (120-second TTL)

  - `expires_at` (DATETIME, Not Null) - 10-minute expiry
  - `verified` (BOOLEAN, Default `FALSE`)
- **`system_logs`**:
  - `id` (BIGINT, PK, AUTO_INCREMENT)
  - `timestamp` (DATETIME, Default `CURRENT_TIMESTAMP`)
  - `service` (VARCHAR(50), Not Null)

  - `level` (VARCHAR(20), Default `'INFO'`) - Values: `'INFO'`, `'WARN'`, `'ERROR'`, `'SUCCESS'`

  - `action` (VARCHAR(100), Not Null)
  - `actor_email` (VARCHAR(255), Nullable)
  - `details` (TEXT, Nullable)
  - `ip_address` (VARCHAR(50), Nullable)
  - `status` (VARCHAR(50), Default `'SUCCESS'`)
- **`trusted_devices`**:
  - `id` (BIGINT, PK, AUTO_INCREMENT)
  - `user_id` (BIGINT, Not Null)
  - `email` (VARCHAR(190), Not Null)

  - `device_token` (VARCHAR(255), Not Null) - Unique browser/hardware UUID

  - `device_name` (VARCHAR(120), Nullable) - e.g., 'Chrome on Windows', 'Mobile Web'

  - `browser` (VARCHAR(80), Nullable) - Detected browser family

  - `operating_system` (VARCHAR(80), Nullable) - Detected platform (Windows, macOS, Android, iOS)

  - `ip_address` (VARCHAR(80), Nullable) - Network client IP from request headers

  - `is_trusted` (BOOLEAN, Default `TRUE`) - Active 24-hour OTP bypass validity

  - `trusted_at` (DATETIME(6), Default `CURRENT_TIMESTAMP(6)`) - Login registration timestamp

  - `expires_at` (DATETIME(6), Not Null) - Expiry boundary (midnight IST for trust, 30 days retention for active sessions)

#### 2. Schema: `zyndex_content`

- **`resources`**:
  - `id` (BIGINT, PK, AUTO_INCREMENT)
  - `title` (VARCHAR(255), Not Null)
  - `author` (VARCHAR(255), Not Null)
  - `category` (VARCHAR(100), Not Null)

  - `type` (VARCHAR(50), Not Null) - e.g. `'PDF'`, `'EPUB'`, `'ARTICLE'`

  - `required_plan` (VARCHAR(50), Default `'FREE'`) - `'FREE'`, `'STUDENT_BASIC'`, `'STUDENT_PLUS'`, `'RESEARCHER_PRO'`

  - `file_url` (VARCHAR(500), Nullable) - Filesystem path under `backend/uploads/`

  - `downloads_count` (INT, Default 0)
  - `rating` (DOUBLE, Default 0.0)
  - `approved` (INT, Default 1)
  - `uploaded_by` (BIGINT, Not Null)
  - `created_at` (DATETIME, Default `CURRENT_TIMESTAMP`)
- **`download_tokens`**:
  - `token` (VARCHAR(100), PK) - UUID token
  - `resource_id` (BIGINT, Not Null)
  - `user_id` (BIGINT, Not Null)
  - `role` (VARCHAR(50), Not Null)

  - `created_at` (DATETIME, Default `CURRENT_TIMESTAMP`) - 60-second validity

- **`feedback`**:
  - `id` (BIGINT, PK, AUTO_INCREMENT)
  - `resource_id` (BIGINT, Not Null)
  - `user_id` (BIGINT, Not Null)
  - `rating` (INT, Not Null) - 1 to 5 scale
  - `comment` (TEXT, Nullable)

  - `admin_response` (TEXT, Nullable) - Reaction / comment provided by administrator

  - `responded_at` (DATETIME(6), Nullable) - Timestamp when admin response was recorded and emailed

  - `created_at` (DATETIME, Default `CURRENT_TIMESTAMP`)

#### 3. Schema: `zyndex_access`

- **`access_entitlements`**:
  - `id` (BIGINT, PK, AUTO_INCREMENT)
  - `user_id` (BIGINT, Not Null)

  - `resource_id` (BIGINT, Default 0) - `0` represents a global subscription entitlement

  - `permission` (VARCHAR(50), Not Null) - Stores plan code e.g. `'STUDENT_PLUS'` or `'READ'`

  - `status` (VARCHAR(20), Default `'ACTIVE'`) - Values: `'ACTIVE'`, `'REVOKED'`, `'EXPIRED'`

  - `expires_at` (DATETIME, Nullable)

#### 4. Schema: `zyndex_usage`

- **`usages`**:
  - `usage_id` (BIGINT, PK, AUTO_INCREMENT)
  - `user_id` (BIGINT, Not Null)
  - `content_id` (BIGINT, Not Null)

  - `duration` (INT, Default 0) - Accumulated reading duration in minutes

  - `created_at` (DATETIME, Default `CURRENT_TIMESTAMP`)
- **`downloads`**:
  - `id` (BIGINT, PK, AUTO_INCREMENT)
  - `resource_id` (BIGINT, Not Null)
  - `user_id` (BIGINT, Not Null)
  - `downloaded_at` (DATETIME, Default `CURRENT_TIMESTAMP`)
- **`resource_views`**:
  - `id` (BIGINT, PK, AUTO_INCREMENT)
  - `resource_id` (BIGINT, Not Null)
  - `user_id` (BIGINT, Not Null)
  - `viewed_at` (DATETIME, Default `CURRENT_TIMESTAMP`)

#### 5. Schema: `zyndex_subscription`

- **`plans`**:

  - `id` (VARCHAR(50), PK) - `'FREE'`, `'STUDENT_BASIC'`, `'STUDENT_PLUS'`, `'RESEARCHER_PRO'`, `'UNIVERSITY'`, `'ENTERPRISE'`

  - `name` (VARCHAR(100), Not Null)

  - `price_paise` (BIGINT, Not Null) - e.g. `19900` for ₹199.00

  - `currency` (VARCHAR(10), Default `'INR'`)
  - `billing_interval` (VARCHAR(20), Default `'MONTH'`)
  - `active` (BOOLEAN, Default `TRUE`)
- **`subscriptions`**:
  - `id` (VARCHAR(64), PK) - e.g. `'SUB_...'`
  - `user_id` (BIGINT, Not Null)
  - `plan_id` (VARCHAR(50), Not Null)

  - `status` (VARCHAR(20), Default `'ACTIVE'`) - Values: `'ACTIVE'`, `'CANCELLED'`, `'EXPIRED'`, `'REVOKED'`

  - `start_date` (DATETIME, Not Null)
  - `end_date` (DATETIME, Not Null)
  - `auto_renew` (BOOLEAN, Default `TRUE`)
- **`payments`**:
  - `id` (VARCHAR(64), PK) - e.g. `'PAY_...'`

  - `order_id` (VARCHAR(64), Unique, Not Null) - e.g. `'ORD_...'`

  - `user_id` (BIGINT, Not Null)
  - `plan_id` (VARCHAR(50), Not Null)
  - `previous_plan` (VARCHAR(50), Nullable)
  - `amount_paise` (BIGINT, Not Null)
  - `currency` (VARCHAR(10), Default `'INR'`)
  - `payment_method` (VARCHAR(50), Default `'UPI'`)
  - `gateway` (VARCHAR(50), Default `'UPI_DIRECT'`)

  - `utr` (VARCHAR(50), Nullable) - 12-digit UPI reference number

  - `status` (VARCHAR(30), Default `'PAYMENT_INITIATED'`) - Values: `'PAYMENT_INITIATED'`, `'REVIEW_REQUIRED'`, `'SUCCESS'`, `'FAILED'`, `'EXPIRED'`, `'CANCELLED'`

  - `review_reason` (TEXT, Nullable)
  - `failure_reason` (TEXT, Nullable)
  - `receipt_email_sent` (BOOLEAN, Default `FALSE`)
  - `created_at` (DATETIME(6), Default `CURRENT_TIMESTAMP(6)`)
  - `paid_at` (DATETIME(6), Nullable)
  - `expires_at` (DATETIME, Nullable)
- **`payment_audit_logs`**:
  - `id` (BIGINT, PK, AUTO_INCREMENT)
  - `payment_id` (VARCHAR(64), Not Null)
  - `order_id` (VARCHAR(64), Nullable)
  - `user_id` (BIGINT, Nullable)
  - `event_type` (VARCHAR(50), Not Null)
  - `from_status` (VARCHAR(30), Nullable)
  - `to_status` (VARCHAR(30), Nullable)
  - `utr` (VARCHAR(50), Nullable)
  - `details` (TEXT, Nullable)
  - `created_at` (DATETIME(6), Default `CURRENT_TIMESTAMP(6)`)
- **`payment_webhook_deliveries`**:

  - `delivery_id` (VARCHAR(100), PK) - Deduplication identifier

  - `payment_id` (VARCHAR(64), Nullable)
  - `order_id` (VARCHAR(64), Nullable)
  - `event_type` (VARCHAR(50), Not Null)
  - `signature_verified` (BOOLEAN, Default `TRUE`)
  - `payload` (TEXT, Not Null)
  - `status` (VARCHAR(50), Not Null)

  - `processed_at` (DATETIME(6), Default `CURRENT_TIMESTAMP(6)`)

---

## 12. Payment Gateway & Subscription Architecture

The payment architecture is built for the Indian academic market, eliminating dependencies on third-party proprietary payment gateways in favor of a direct **UPI QR Code** protocol and **UTR reconciliation pipeline**.

```mermaid
stateDiagram-v2
    [*] --> PAYMENT_INITIATED: Student clicks 'Upgrade Plan' & generates QR
    PAYMENT_INITIATED --> REVIEW_REQUIRED: Student pays via UPI app & submits 12-digit UTR
    PAYMENT_INITIATED --> EXPIRED: Session timer (180s/300s) elapses without UTR
    PAYMENT_INITIATED --> CANCELLED: Student clicks 'Cancel Payment'
    
    REVIEW_REQUIRED --> SUCCESS: Admin verifies UTR in Portal & clicks 'Confirm'
    REVIEW_REQUIRED --> FAILED: Admin declines due to invalid or mismatched UTR
    
    state SUCCESS {
        [*] --> ActivateSubscription: Update zyndex_subscription.subscriptions
        ActivateSubscription --> SyncAccessTier: REST POST to access-service /subscribe
        SyncAccessTier --> SendInvoiceEmail: AccountEmailService dispatches PDF invoice
    }
    
    SUCCESS --> [*]
    FAILED --> [*]
    EXPIRED --> [*]
    CANCELLED --> [*]
```

### 12.1 Step-by-Step Payment Lifecycle & Source Locations

1. **Checkout Initiation & Plan Restriction**:

   - In [`src/app/pages/Pricing.jsx`](file:///d:/Zyndex/src/app/pages/Pricing.jsx), plans are presented with full feature lists:

     - Free / Demo (₹0)
     - Student Basic (₹99/mo) &bull; Symbol `○`
     - Student Plus (₹199/mo) &bull; Symbol `⬦`
     - PhD Researcher (₹499/mo) &bull; Symbol `✦`
     - University Campus (₹1,00,000/yr) &bull; Symbol `⬢`
     - Enterprise Institution (₹3,00,000/yr) &bull; Symbol `∞`

   - **Active Plan Lock**: If a user is on an active plan, other plan checkout actions are locked with clear guidance until the current plan tenure finishes.

   - When a user chooses a valid plan, a new payment order is generated and the client navigates to the dedicated full-page payment portal:
     `/Zyndex/User/:name/:email/Profile/Billing/:amount/Payment/:orderId/:::::::::`
2. **Dedicated Payment Portal & QR Window**:

   - Hosted in [`src/app/pages/PaymentPage.jsx`](file:///d:/Zyndex/src/app/pages/PaymentPage.jsx) under brand header *"Zyndex Educational Excellence"*.

   - All standard navigation links and footers are cleanly isolated.

   - Left card displays the high-resolution UPI QR code generated from direct UPI URI:
     `upi://pay?pa=zyndex@icici&pn=Zyndex%20Educational%20Excellence&am=199.00&tr=ORD_...`
   - Right card displays a live, running **analog circular clock** with moving minute and second hands alongside a synchronous 5-minute digital countdown.

   - If user clicks **Cancel Payment**, the payment status updates to `CANCELLED` and remains visible in audit records.

3. **UTR Submission Window & Bank Verification**:

   - When user clicks **I Have Paid**, the app transitions to the dedicated UTR submission URL:
     `/Zyndex/User/:name/:email/Profile/Billing/:amount/Payment/:orderId/UTR/:::::::::`
   - A 10-minute validity timer is initiated.
   - User enters their 12-digit bank reference UTR number.
   - Client dispatches `POST /api/payments/submit-utr`. Status transitions to **`REVIEW_REQUIRED`** (**In Hold**).
   - **Verified Paid Access**: A valid, unique 12-digit UTR is recorded for administrator reconciliation. Paid access changes only after bank verification and approval; existing verified entitlements are preserved.
   - Asynchronously triggers instant notification email to `Bhaanugali@gmail.com` with formatted HTML order and audit details.
   - If someone copies and pastes the payment URL after completion or cancellation, anti-tamper security renders the final order details rather than re-initiating the checkout session.
   - **Active Payment Method Policy**: UPI QR is the actively supported payment method. Other payment tabs (Credit/Debit Cards, Net Banking, and Digital Wallets) are guarded under "Coming Soon" with unverified simulated payments strictly disabled.

4. **Live Administrative Reconciliation**:

   - In [`src/app/pages/admin/AdminPayments.jsx`](file:///d:/Zyndex/src/app/pages/admin/AdminPayments.jsx), the dashboard polls transactions every 6 seconds.

   - Standardized status colors:
     - 🟢 **Success**: Green badge
     - 🔵 **Initiated**: Blue badge
     - 🟡 **In Hold / Review Required**: Yellow badge
     - 🔴 **Cancelled / Declined**: Red badge
     - ⚪ **Expired**: Dark grey badge

   - If an order was cancelled at the QR stage without UTR, admins see a view-only eye icon with transaction metadata.

   - When a valid UTR is submitted, admins see direct **Confirm & Verify** and **Decline** buttons. Declining prompts the administrator for mandatory comment reasons, which are emailed to the user with full timestamps.

5. **Browser-Locked Tax Invoices**:

   - Hosted at `/Zyndex/Invoice/:paymentId` and `/Zyndex/User/.../Profile/Billing/Invoice/:paymentId`.

   - Accessible only if the user is actively logged into the matching account on that browser session. If unauthenticated, the user is warned and safely redirected to `/Zyndex/User/Log-In` after 60 seconds.

---

## 13. Pin-to-Pin Practical Debugging Handbook

This incident response guide provides actionable instructions for resolving common production and development issues.

| Symptom / Error | Primary File to Inspect | Class / Method | Logs to Examine | Likely Root Cause | Immediate Actionable Remediation |
| :--- | :--- | :--- | :--- | :--- | :--- |
| **Port already in use** | `*/src/main/resources/application.yml` | Application Bootstrap | Startup stacktrace: `Port 8080 was already in use` | Previous Java process or orphaned node service holding port | In PowerShell, run `netstat -ano \| findstr :<PORT>`. Identify PID and kill with `taskkill /F /PID <PID>`. |
| **Eureka registration failure** | `*/src/main/resources/application.yml` | `EurekaClientConfigBean` | Service log: `DiscoveryClient - registration failed` | Microservice launched before `eureka-server` finished bootstrapping on 8761 | Start `eureka-server` first and wait for `Started EurekaServerApplication`. Downstream services will auto-retry. |
| **401 Unauthorized on API requests**| `api-gateway/.../JwtValidationFilter.java` | `JwtValidationFilter.filter` | Gateway log: `ExpiredJwtException` or `SignatureException` | Token expired (150-minute validity exceeded) or `JWT_SECRET` mismatch between Gateway and Auth service | Verify both services receive the same configured `JWT_SECRET` environment variable. Log in again from `/Zyndex/User/Log-In`. |
| **403 Forbidden on Admin screens** | `api-gateway/.../JwtValidationFilter.java` | `JwtValidationFilter.filter` | Gateway log: `Role mismatch: Expected ADMIN but got USER` | Student account attempting to access `/Zyndex/Admin/**` routes | Use the authorized administrator account provisioning workflow; do not change database roles to bypass authorization. |
| **Direct service port call returns 403**| `*/.../GatewaySecretFilter.java` | `GatewaySecretFilter.doFilter` | Service log: `Missing or invalid X-Gateway-Secret` | Calling microservice directly (e.g. `http://localhost:8081/api/...`) without going through Gateway | Route client traffic through API Gateway on port `8080`. When testing via Postman, pass header `X-Gateway-Secret: zyndex-gateway-secret-123`. |
| **Payment stuck in In Hold (`REVIEW_REQUIRED`)** | `subscription-service/.../PaymentService.java`| `PaymentService.verifyAdminPayment` | `payment_audit_logs: UTR_SUBMITTED_HOLD` | Normal operational workflow: student submitted UTR; awaiting admin verification | Log into `/Zyndex/Admin/.../Payments`, locate the order, verify the 12-digit UTR against bank statement, and click **Confirm & Verify**. |
| **OTP email not received** | `auth-service/.../AccountEmailService.java` | `AccountEmailService.sendSignupConfirmationEmail` | `MailSendException: Authentication failed` | Invalid Gmail SMTP App Password or missing `OTP_SMTP_PASS` in `.env` | Generate a 16-character App Password under Google Account Security and configure `OTP_SMTP_USER` and `OTP_SMTP_PASS`. |
| **PDF upload fails** | `content-service/.../ResourceController.java` | `ResourceController.upload` | `IOException` | `backend/uploads/` directory does not exist or lacks write permissions | Ensure directory `backend/uploads/` exists and has proper filesystem write permissions. Storage limits are configured with no ceiling (`max-file-size: -1`). |
| **Admin Logs displays 0 reading minutes**| `usage-service/.../UsageController.java` | `UsageController.logDuration` | `usage-service` console log | Student closed reader before 15s interval heartbeat or user not logged in | Ensure the reader window remains open for >15 seconds. Check Network tab for successful `POST /api/usage/records` 200 OK responses. |

### 13.1 Running a Single Microservice in Debug Mode

1. Open the service bootstrap class (e.g., `subscription-service/src/main/java/com/zyndex/subscription/SubscriptionApplication.java`) in VS Code or IntelliJ.

2. Set a breakpoint on the target line (e.g. `PaymentService.java` line 872).

3. Click **Debug** above `main()`.

4. Trigger the endpoint through API Gateway (`http://localhost:8080/api/payments/...`). The debugger will pause at your breakpoint, allowing full variable and stack inspection.

---

## 14. Installation, Setup & Local Execution Guide

### 14.1 System Prerequisites

- **Operating System**: Windows 10/11, macOS, or Linux

- **Java Development Kit (JDK)**: OpenJDK 21 LTS installed and set on environment `PATH`

- **Node.js**: Version 18.x or 20.x LTS with `npm` 9.x+

- **MySQL Database Server**: Version 8.0 or 8.4 running on port `3306`

### 14.2 Step 1: Initialize MySQL Databases

Connect to MySQL using MySQL Workbench, DBeaver, or the CLI client and execute:

```sql
CREATE DATABASE IF NOT EXISTS zyndex_auth CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE DATABASE IF NOT EXISTS zyndex_content CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE DATABASE IF NOT EXISTS zyndex_access CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE DATABASE IF NOT EXISTS zyndex_usage CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE DATABASE IF NOT EXISTS zyndex_subscription CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```

*(Note: Table creation is automated. When each microservice boots, its `DbInitializer.java` component automatically executes idempotent `CREATE TABLE IF NOT EXISTS` DDL scripts).*

### 14.3 Step 2: Configure Environment Variables

Copy `.env.example` to `.env` in the repository root:

```powershell
Copy-Item .env.example .env
```

Ensure the following variables are defined:

```properties
DB_HOST=localhost
DB_PORT=3306
DB_USER=root
DB_PASSWORD=<YOUR_MYSQL_PASSWORD>
JWT_SECRET=<generate-a-unique-random-secret-at-least-32-bytes>
GATEWAY_SECRET=<generate-a-separate-random-secret-at-least-32-bytes>
OTP_SMTP_HOST=smtp.gmail.com
OTP_SMTP_PORT=587
OTP_SMTP_USER=<YOUR_GMAIL_ADDRESS>
OTP_SMTP_PASS=<YOUR_GMAIL_16_CHAR_APP_PASSWORD>
RECEIVER_UPI_ID=<YOUR_CONFIGURED_UPI_ID>
```

Use distinct random values of at least 32 bytes for JWT and gateway credentials; keep them out of Git. The local all-services launcher generates ephemeral values if absent; direct launches and integration tests need the environment configured. Production services should be upgraded together. External resource retrieval is disabled unless exact approved HTTPS hosts are configured via `RESOURCE_EXTERNAL_HOSTS`.

### 14.4 Step 3: Compile Backend Microservices

Using Windows PowerShell from the project root directory:

```powershell
# Set JAVA_HOME to JDK 21 if not globally configured
$env:JAVA_HOME = "C:\Users\DELL\.vscode\extensions\redhat.java-1.56.0-win32-x64\jre\21.0.12.1-win32-x86_64"

# Compile all 7 Maven microservices
.\mvnw.cmd clean test-compile
```

### 14.5 Step 4: Install Frontend Dependencies

```powershell
npm install
```

### 14.6 Step 5: Start All Services & Frontend Concurrently

Execute the master startup command:

```powershell
npm run dev:all
```

#### Starting Services Individually in Separate Terminals

1. **Eureka Server** (Tab 1): `cd eureka-server && ..\mvnw.cmd spring-boot:run`

2. **API Gateway** (Tab 2): `cd api-gateway && ..\mvnw.cmd spring-boot:run`

3. **Auth Service** (Tab 3): `cd auth-service && ..\mvnw.cmd spring-boot:run`

4. **Content Service** (Tab 4): `cd content-service && ..\mvnw.cmd spring-boot:run`

5. **Access Service** (Tab 5): `cd access-service && ..\mvnw.cmd spring-boot:run`

6. **Usage Service** (Tab 6): `cd usage-service && ..\mvnw.cmd spring-boot:run`

7. **Subscription Service** (Tab 7): `cd subscription-service && ..\mvnw.cmd spring-boot:run`

8. **Frontend Web App** (Tab 8): `npm run dev`

### 14.7 Verified Application URLs

- **Web Application Entry Point**: `http://localhost:5173`

- **Student Login**: `http://localhost:5173/Zyndex/User/Log-In`

- **Admin Login**: `http://localhost:5173/Zyndex/Admin/Log-In`

- **Pricing & Checkout**: `http://localhost:5173/Zyndex/About/Pricing`

- **API Gateway Root**: `http://localhost:8080`
- **Eureka Discovery Console**: `http://localhost:8761`

---

## 15. Testing Documentation & Verification Suites

The codebase includes automated test suites covering inter-service security, catalog search, access tier validation, and subscription status transitions.

| Test Suite File | Component | Test Type | Execution Command | Target Coverage |
| :--- | :--- | :--- | :--- | :--- |
| `ContentIntegrationTest.java` | `content-service` | Integration | `.\mvnw.cmd test -Dtest=ContentIntegrationTest` | Catalog search, category grouping, resource metadata |
| `AccessControllerTest.java` | `access-service` | Unit / MockMvc | `.\mvnw.cmd test -Dtest=AccessControllerTest` | Tier ceiling rules, page preview limits, download gating |
| `UsageControllerTest.java` | `usage-service` | Unit / MockMvc | `.\mvnw.cmd test -Dtest=UsageControllerTest` | Telemetry heartbeat ingestion, active session serialization |
| `SubscriptionIntegrationTest.java`| `subscription-service`| Integration | `.\mvnw.cmd test -Dtest=SubscriptionIntegrationTest` | Checkout initiation, UTR submission, status transitions |

### Running All Automated Tests

```powershell
.\mvnw.cmd test
```

---

## 16. Deployment, Production Readiness & Known Risks

### 16.1 Production Infrastructure Architecture: Oracle Cloud Infrastructure (OCI)

Zyndex is deployed in production on a dedicated **Oracle Cloud Infrastructure (OCI)** Compute Virtual Machine running Ubuntu Linux (x86_64). The host node runs an isolated multi-container mesh orchestrated via Docker Compose, fronted by an Nginx reverse proxy on port 80.

| Infrastructure Parameter | Production Specification | Architectural Function |
| :--- | :--- | :--- |
| **Cloud Provider** | Oracle Cloud Infrastructure (OCI) | Enterprise tier hosting compute, storage, and networking |
| **Compute Instance Type** | Dedicated Virtual Machine (VM.Standard) | 4 OCPUs (8 vCPUs), 24 GB RAM hardware capacity |
| **Operating System** | Ubuntu 24.04 LTS (x86_64) | Production hardened Linux kernel with systemd process supervision |
| **Container Runtime** | Docker Engine 27.x & Docker Compose | Multi-container isolation for 9 microservice instances |
| **Reverse Proxy / Edge Ingress** | Nginx Alpine (`zyndex-web`) | Port 80 ingress, static SPA bundle delivery, gzip compression, `/api/*` reverse proxy |
| **Internal Gateway** | Spring Cloud Gateway (`zyndex-gateway`) | Port 8080 non-blocking Netty routing, JWT cryptographic validation, rate-limiting |
| **Service Discovery** | Netflix Eureka Server (`zyndex-eureka`) | Port 8761 internal heartbeat registry and dynamic service lookup |
| **Relational Database** | MySQL 8.4 LTS (`zyndex-mysql`) | Port 3306 transactional storage with InnoDB persistent volume mapping |
| **Storage Capacity** | 44.07 GB NVMe Root Volume | ~9.16 GB OS/Docker baseline, 34.91 GB dedicated free store for user uploads |

### 16.2 Production Container Mesh Topology

```
                     Internet / Scholar Traffic
                                 │
                                 ▼
                     ┌───────────────────────┐
                     │   Oracle Cloud VM     │
                     │  Public IP: :80       │
                     └───────────┬───────────┘
                                 │
                   ┌─────────────┴─────────────┐
                   │  zyndex-web (Nginx :80)   │
                   │  - SPA Static Distribution│
                   │  - Ingress API Proxy      │
                   └─────────────┬─────────────┘
                                 │ /api/*
                                 ▼
                   ┌───────────────────────────┐
                   │ zyndex-gateway (:8080)    │
                   │ - Spring Cloud Gateway    │
                   │ - JWT Auth Verification   │
                   └─────────────┬─────────────┘
                                 │
         ┌──────────────┬────────┼──────────────┬──────────────┐
         ▼              ▼        ▼              ▼              ▼
   ┌───────────┐  ┌───────────┐ ┌───────────┐  ┌───────────┐ ┌───────────┐
   │auth-serv. │  │content-s. │ │access-s.  │  │usage-serv.│ │subscr-s.  │
   │  (:8081)  │  │  (:8082)  │ │  (:8083)  │  │  (:8084)  │ │  (:8085)  │
   └─────┬─────┘  └─────┬─────┘ └─────┬─────┘  └─────┬─────┘ └─────┬─────┘
         │              │             │              │             │
         └──────────────┼─────────────┼──────────────┼─────────────┘
                        │             │              │
                        ▼             ▼              ▼
               ┌───────────────────────────────────────────┐
               │         zyndex-eureka (:8761)             │
               │   Service Discovery & Mesh Heartbeats     │
               └───────────────────────────────────────────┘
                        │
                        ▼
               ┌───────────────────────────────────────────┐
               │          zyndex-mysql (:3306)             │
               │  MySQL 8.4 LTS Multi-Schema InnoDB Store  │
               └───────────────────────────────────────────┘
```

### 16.3 Production Deployment Workflow

Production builds and updates are deployed using the automated deployment script (`deploy-oracle.sh`) and Docker Compose:

1. **Step 1: Frontend Asset Compilation**:
   ```bash
   npm run build
   ```
2. **Step 2: Microservice Compilation**:
   Each Spring Boot microservice is packaged into an executable JAR using Java 21:
   ```bash
   mvn clean package -DskipTests
   ```
3. **Step 3: Container Mesh Orchestration**:
   ```bash
   docker compose -f docker-compose.prod.yml up -d --build
   ```

### 16.4 Production Readiness Checklist

- [x] **0 Compilation / Build Errors**: All 7 Java microservices compile cleanly with OpenJDK 21; Vite bundle builds in under 13 seconds.

- [x] **Zero TypeScript Overhead**: Frontend is written in pure React JavaScript/JSX with Tailwind CSS, eliminating transpilation type mismatches.

- [x] **Database Schemas Isolated**: Complete schema isolation across `zyndex_auth`, `zyndex_content`, `zyndex_access`, `zyndex_usage`, and `zyndex_subscription`.

- [x] **Zero Mock Data in Production**: All payment transactions, telemetry logs, and catalog items query live MySQL databases.

- [x] **Inter-Service Security**: Downstream services reject requests missing `X-Gateway-Secret`.

- [x] **Cloud VM Infrastructure Live**: 24/7 dedicated hosting on Oracle Cloud Infrastructure Compute node.

- [ ] **Object Storage Integration**: Content files currently persist on local filesystem (`backend/uploads/`). For multi-node containerized deployment, configure an S3-compatible object storage bucket.

- [ ] **Automated Bank SMS / Webhook Observer**: UTR verification currently requires manual admin approval via `/Zyndex/Admin/.../Payments`. Automated matching against live bank webhooks remains a planned enhancement.

---

## 17. Quantitative Codebase Statistics & Metrics

### 17.1 Measurement Methodology

Current tracked application source, configuration, tests and documentation (including new security files) were counted by extension. Generated output, dependencies, Git internals, and this README itself are excluded to prevent self-referential statistics. Lines are physical lines, words are whitespace-delimited tokens, and characters are decoded text characters, not bytes.

### 17.2 Codebase Summary

| Metric | Quantity |
| :--- | ---: |
| **Files** | 253 |
| **Physical lines** | 62,233 |
| **Whitespace-delimited words** | 226,176 |
| **Text characters** | 3,401,882 |
| **Directories** | 108 |

### 17.3 Breakdown by File Extension

| Extension | Files | Lines | Words | Characters |
| :--- | ---: | ---: | ---: | ---: |
| `.css` | 5 | 909 | 2,053 | 20,333 |
| `.html` | 1 | 30 | 68 | 883 |
| `.java` | 96 | 13,009 | 53,881 | 683,598 |
| `.js` | 22 | 5,242 | 23,755 | 784,406 |
| `.json` | 3 | 6,140 | 11,733 | 183,169 |
| `.jsx` | 100 | 35,008 | 127,769 | 1,647,393 |
| `.md` | 5 | 535 | 4,274 | 34,078 |
| `.xml` | 8 | 564 | 610 | 20,814 |
| `.yml / .yaml` | 13 | 796 | 2,033 | 27,208 |
| **Total** | 253 | 62,233 | 226,176 | 3,401,882 |

### 17.4 Academic Catalog Categories & Curated Disciplines

Zyndex organizes learning resources across the 10 authentic academic subject categories defined in the platform:
- **Artificial Intelligence**: Foundational neural networks, autonomous agents, prompt engineering, and intelligent systems.

- **Machine Learning**: Predictive algorithms, deep learning architectures, statistical learning models, and classification.

- **Computer Science**: Computational theory, data structures, algorithms, operating systems, and distributed system architectures.

- **Physics**: Classical mechanics, quantum physics, thermodynamics, electromagnetism, and modern optics.

- **Chemistry**: Organic synthesis, inorganic reactions, physical chemistry, chemical kinetics, and spectroscopy.

- **Mathematics**: Linear algebra, multivariable calculus, discrete mathematics, probability, statistics, and differential equations.

- **Economics**: Microeconomics, macroeconomics, fiscal policy, financial markets, econometrics, and behavioral economics.

- **History**: World history, ancient civilizations, political revolutions, historiography, and modern global developments.

- **Literature**: Classical texts, literary analysis, world poetry, comparative linguistics, and critical prose.

- **Biology**: Cellular biology, molecular genetics, evolutionary biology, physiology, biochemistry, and microbiology.

---

## 18. Comprehensive Glossary of Technical Concepts & Expanded Acronyms

To assist open-source contributors, university faculty, scholars, and technical auditors, all technical acronyms, design paradigms, and architectural terms used throughout Zyndex are formally expanded and defined below:

### 18.1 Frontend & Application Layer Acronyms

- **SPA (Single-Page Application)**: An application rendering paradigm where the master HTML shell (`index.html`) is delivered once. As scholars navigate between distinct views (such as the 10-category catalog, dynamic PDF reader, or administrative analytics consoles), client-side routing dynamically renders components without requiring a full reload without triggering full browser reloads or blank white screens.

- **UI (User Interface)**: The visual, interactive presentation layer (buttons, menus, cards, forms, color palettes, and typography) that scholars and administrators see and interact with on screen.

- **UX (User Experience)**: The overarching holistic feel, ergonomics, efficiency, and cognitive ease of navigating through the platform, ensuring low friction and zero distraction during academic research.

- **JSX (JavaScript XML)**: A syntax extension for JavaScript that allows developers to write HTML-like markup directly within React component code, combined with dynamic logic.

- **DOM (Document Object Model)**: The tree-structured in-memory representation of a webpage constructed by the browser, manipulated dynamically by React's Virtual DOM reconciliation engine.

- **ARIA (Accessible Rich Internet Applications)**: A set of accessibility attributes and roles defined by the W3C that supplement HTML to ensure screen readers (such as NVDA, JAWS, and VoiceOver) accurately interpret custom UI components.

- **WCAG (Web Content Accessibility Guidelines)**: Global accessibility benchmarks published by the W3C. Zyndex conforms to **WCAG 2.1 Level AA**, maintaining a minimum 4.5:1 text-to-background contrast ratio and comprehensive keyboard navigability.

- **CSS (Cascading Style Sheets)**: The stylesheet language used to format visual presentations. Zyndex utilizes **Tailwind CSS**, a utility-first styling engine with customized tokenized design palettes.

### 18.2 Backend & Distributed Architecture Acronyms

- **API (Application Programming Interface)**: A formal set of HTTP REST endpoints, data protocols, and JSON schemas through which the frontend web client communicates with backend microservices.

- **REST (Representational State Transfer)**: A stateless, resource-oriented architectural style for distributed web services utilizing standard HTTP verbs (`GET`, `POST`, `PUT`, `DELETE`, `PATCH`).

- **JWT (JSON Web Token)**: An open standard (RFC 7519) compact, URL-safe security token. Signed with HMAC-SHA256, it encapsulates user identity, email, and role claims statelessly without requiring server-side session memory.

- **HMAC (Hash-based Message Authentication Code)**: A cryptographic authentication mechanism combining a cryptographic hash function (SHA-256) with a secret signing key to ensure data integrity and authenticity.

- **RBAC (Role-Based Access Control)**: An enterprise security approach that restricts endpoint access based on assigned user privileges (`STUDENT` vs `REGULAR_ADMIN` vs `MAIN_ADMIN`).

- **OTP (One-Time Password)**: A 4-digit temporary cryptographic verification code generated via `java.security.SecureRandom` and dispatched through TLS-encrypted email relays with a strict 120-second validity window.

- **TTL (Time-To-Live)**: The exact lifespan or expiration window assigned to temporary data payloads, such as the 120-second expiration on email verification OTPs and 2-minute UPI payment hold windows.

- **CORS (Cross-Origin Resource Sharing)**: A browser security mechanism controlled via HTTP headers that dictates whether client scripts hosted on one origin (`https://zyndex.netlify.app`) can access resources on a separate backend origin (`http://92.5.166.34:8080`).

- **LOC (Lines of Code)**: The quantitative count of newline-delimited source code lines across all application-owned files, used for codebase benchmarking and complexity analysis.

### 18.3 Networking, Database & Protocol Acronyms

- **HTTP / HTTPS (Hypertext Transfer Protocol / Secure)**: The foundational application-level communication protocols used for transmitting distributed hypermedia over the web, secured via TLS encryption.

- **TLS / SSL (Transport Layer Security / Secure Sockets Layer)**: Cryptographic network protocols designed to provide end-to-end communication security and confidentiality over the internet.

- **SMTP (Simple Mail Transfer Protocol)**: The standard push protocol used for transmitting outgoing email messages from the backend authentication service to the recipient's mail provider.

- **JDBC (Java Database Connectivity)**: An industry-standard Java API that enables microservices to execute SQL queries, manage database transactions, and map result sets from relational database engines (MySQL).

- **SQL (Structured Query Language)**: The standardized domain-specific language used for querying, managing, and manipulating structured relational data within MySQL.

- **DDL (Data Definition Language)**: A subset of SQL statements (`CREATE TABLE`, `ALTER TABLE`, `DROP TABLE`) used to define and modify database structures and table schemas.

- **ACID (Atomicity, Consistency, Isolation, Durability)**: A suite of standard database properties that guarantee reliable processing of financial and administrative transactions within MySQL.

- **UTR (Unique Transaction Reference)**: A 12-digit numeric reference code issued by Indian commercial banks upon completing a UPI transaction, used by Zyndex for manual and automated payment reconciliation.

- **UPI (Unified Payments Interface)**: An instant, real-time payment system developed by the National Payments Corporation of India (NPCI) enabling peer-to-peer and merchant mobile checkout.

- **QR Code (Quick Response Code)**: A two-dimensional matrix barcode containing encoded payment metadata (`upi://pay?pa=...`), scanned by mobile camera applications for instantaneous checkout settlement.

---

## 19. Developer Quick Navigation Index

| I want to... | Inspect / Modify This File | Key Class / Method |
| :--- | :--- | :--- |
| **Find or modify JWT generation** | `auth-service/src/main/java/com/zyndex/auth/AuthSupport.java` | `AuthSupport.signToken` |
| **Modify API Gateway routing rules** | `api-gateway/src/main/resources/application.yml` | `spring.cloud.gateway.routes` |
| **Inspect Gateway JWT validation** | `api-gateway/src/main/java/com/zyndex/gateway/JwtValidationFilter.java` | `JwtValidationFilter.filter` |
| **Change user password hashing rules** | `auth-service/src/main/java/com/zyndex/auth/AuthSupport.java` | `AuthSupport.validatePasswordStrength` |
| **Modify UPI payment receiver ID** | `subscription-service/src/main/resources/application.yml` | `zyndex.receiver-upi-id` |
| **Inspect checkout QR & countdown UI** | `src/app/pages/Pricing.jsx` | `Pricing` component |
| **Inspect admin payment verification** | `subscription-service/src/main/java/com/zyndex/subscription/PaymentService.java` | `PaymentService.verifyAdminPayment` |
| **Modify printable GST tax invoice** | `src/app/components/InvoiceModal.jsx` & `src/utils/invoiceGenerator.js` | `InvoiceModal` & `generateSingleInvoiceHtml` |
| **Adjust reading duration tracking** | `usage-service/src/main/java/com/zyndex/usage/UsageController.java` | `UsageController.logDuration` |
| **Inspect live telemetry charts UI** | `src/app/pages/admin/AdminLogs.jsx` | `AdminLogs` component |
| **Add a database table or column** | Microservice `DbInitializer.java` (e.g. `subscription-service/.../DbInitializer.java`) | `DbInitializer.initializeTables` |
| **Change frontend API client headers** | `src/services/api/apiClient.js` | `apiClient.interceptors.request` |
| **Run the complete platform locally**| Root project directory | `npm run dev:all` |
| **Compile all Java microservices** | Root project directory | `.\mvnw.cmd clean test-compile` |

---

## 20. Comprehensive Explanation of Technologies & Concepts Used in the Platform

To make Zyndex easily understandable for students, educators, developers, researchers, and non-technical stakeholders alike, this section breaks down every major technology, architectural concept, and underlying mechanism powering the platform. Each topic is explained in plain, intuitive English using real-world analogies followed by how it is specifically applied within Zyndex.

---

### 20.1 Single-Page Application (SPA) vs. Multi-Page Experience

- **Real-World Analogy**: Think of a traditional multi-page website like ordering a brand new physical book every single time you want to read the next chapter—the postal service has to deliver a whole new cover, spine, and packaging each time (a full screen flash and page reload). An SPA is like having a digital e-reader tablet already sitting in your hands: the physical device and glass screen stay right where they are, and turning the page simply repaints the text in a fraction of a second.

- **How It Works in Plain English**: A Single-Page Application does **not** mean that Zyndex is a website with only one page. Zyndex is a massive, multi-page academic library platform featuring more than 20 distinct screens (User Home, Academic Catalog, PDF Document Reader, Pricing Plans, Payment Checkout, Administrative Telemetry Hubs, and User Management). 

- **Application in Zyndex**: When a user first opens `https://zyndex.netlify.app`, their web browser downloads the core application frame (`index.html`), stylesheet themes, and the React script bundle once. From that moment onward, when a student clicks from their Home screen to view an Artificial Intelligence textbook or an administrator navigates to the live payment approval console, the client-side router (`react-router-dom`) swaps the content on screen client-side. No full page reloads occur, no white screens flash, and the user enjoys a smooth, desktop-like app experience while the browser URL bar updates naturally and allows direct bookmarking and link sharing.

---

### 20.2 Cloud Virtual Machine (Cloud VM) & Virtualized Compute

- **Real-World Analogy**: Imagine a massive high-rise apartment building. Instead of every tenant having to construct their own physical foundation, roof, and brick walls on a separate plot of land, the building is carved up into independent, secure apartments. Each apartment has its own locked front door, dedicated rooms, electricity meters, and plumbing, completely isolated from its neighbors.

- **How It Works in Plain English**: A Cloud Virtual Machine (Cloud VM) is a software-defined computer that runs inside a large physical data center server owned by cloud infrastructure providers. It behaves exactly like a standalone physical desktop or server running Linux (Ubuntu), with its own dedicated virtual processor cores (vCPUs), system RAM, virtual hard drives (NVMe/SSD storage), and public IP address.

- **Application in Zyndex**: Zyndex’s backend microservices and databases run on a dedicated Linux Cloud Virtual Machine instance (accessible at `92.5.166.34`). The VM provides an isolated, reliable environment where all 7 Spring Boot microservices, the Eureka discovery service, and MySQL database engines run continuously 24 hours a day, 7 days a week, processing student reading requests, executing security checks, and tracking telemetry without requiring local developer hardware to be kept powered on.

---

### 20.3 Microservices Architecture: Decentralized Modular Services

- **Real-World Analogy**: In a small bakery run by one person (a "monolith"), that single baker must take customer orders, bake breads, frost cakes, ring up cash registers, wash dishes, and sweep floors. If the baker gets sick or overwhelmed at the cash register, the entire bakery shuts down. In a modern corporate hospital (a "microservices" system), specialized departments operate independently: radiology handles scans, the pharmacy dispenses medicine, billing prints invoices, and surgery performs operations. If billing experiences a printer jam, surgeons can still save lives uninterrupted.

- **How It Works in Plain English**: Instead of building one enormous, tangled computer program where a single coding mistake could crash the entire application, microservices divide the software into separate, self-contained mini-applications. Each service owns its own specific business responsibility and communicates with other services over standardized web calls (HTTP REST).

- **Application in Zyndex**: Zyndex is split across 7 specialized microservices:

  1. **`auth-service` (Port 8081)**: Manages student and faculty identities, registration, password cryptography, and OTP email dispatch.

  2. **`content-service` (Port 8082)**: Manages academic textbooks, research papers, category directories, metadata, and PDF storage.

  3. **`access-service` (Port 8083)**: Evaluates user entitlements, verifying whether a student is allowed to read or download a document based on their subscription tier.

  4. **`usage-service` (Port 8084)**: Collects reading duration heartbeats, logs session history, and records telemetry.

  5. **`subscription-service` (Port 8085)**: Manages subscription tiers, handles UPI checkout QR codes, records 12-digit bank UTR numbers, and produces GST tax invoices.

  6. **`discovery-service` (Port 8761)**: Acts as the automated telephone directory (Netflix Eureka) connecting all services together.

  7. **`api-gateway` (Port 8080)**: Serves as the single secure front entrance for all user web traffic.

---

### 20.4 API Gateway: The Security Perimeter & Reverse Proxy

- **Real-World Analogy**: Think of an international airport security checkpoint. Passengers are not allowed to wander freely onto the tarmac or knock directly on the cockpit doors of parked airplanes. Everyone must enter through the main terminal lobby, pass through security scanning gates, verify their boarding passes and passports, and then be directed to their specific boarding gate.

- **How It Works in Plain English**: An API Gateway is a specialized reverse proxy server that sits between the outside internet (users' phones and laptops) and the internal backend services. It acts as the single public entry point (`http://92.5.166.34:8080`). All requests pass through it first, allowing the gateway to verify authentication, block unauthorized intruders, enforce rate limits, and securely route requests to the correct internal microservice.

- **Application in Zyndex**: Zyndex uses **Spring Cloud Gateway**. When a scholar requests a textbook, their browser sends a request to the Gateway on Port 8080. The gateway's `JwtValidationFilter` inspects the user's digital security token, extracts their user identity and role (`STUDENT` vs `ADMIN`), stamps an internal cryptographic secret (`X-Gateway-Secret`), and forwards the clean request to `content-service` on Port 8082. Downstream microservices reject any traffic that attempts to bypass the gateway.

---

### 20.5 Non-Blocking Reactive Event Loops (Project Reactor & Netty)

- **Real-World Analogy**: Imagine a traditional restaurant where each waiter is assigned to one customer. The waiter takes the order, walks to the kitchen, and stands completely motionless waiting 20 minutes for the chef to cook before carrying the plate to the table. That restaurant needs 100 waiters for 100 customers! A reactive restaurant works like a busy coffee shop with a single barista: the barista takes your order, gives you a numbered receipt, immediately takes the next person's order, and calls out order numbers as coffees finish brewing.

- **How It Works in Plain English**: Traditional web servers use a "thread-per-request" model where a thread sits idle and frozen while waiting for a database query or network response to complete. Reactive programming uses a non-blocking event-driven loop. A small handful of worker threads manage thousands of active network connections simultaneously, switching tasks whenever data is waiting to be processed.

- **Application in Zyndex**: Zyndex’s API Gateway is powered by **Netty** and **Spring WebFlux / Project Reactor**. Because it does not block threads during network I/O, the gateway can handle thousands of concurrent student requests, continuous telemetry updates, and payment polls with minimal CPU and memory consumption.

---

### 20.6 Dynamic Service Discovery: Netflix Eureka

- **Real-World Analogy**: Imagine an emergency dispatch center. When police cars, ambulances, and fire trucks start their shifts, they don't have hardcoded street corners assigned forever; they radio in to the central dispatcher: *"Ambulance 4 is online at Sector 9."* When a 911 call comes in, the dispatcher consults the live board and routes the call to the nearest available unit.

- **How It Works in Plain English**: In distributed cloud systems, services are frequently restarted, updated, or moved to different network ports. Hardcoding IP addresses and port numbers into application code causes systems to break whenever an address changes. A Service Registry is a live directory where services register themselves automatically when they start up.

- **Application in Zyndex**: Zyndex uses **Netflix Eureka (Port 8761)**. When `auth-service` boots up, it broadcasts a registration signal to Eureka. When the API Gateway needs to send a login request to `auth-service`, it asks Eureka for the live address. Microservices send heartbeat signals every 30 seconds to confirm they are healthy; if a service stops responding, Eureka automatically removes it from the directory so traffic is not routed to a dead node.

---

### 20.7 In-Memory PDF Slicing & Digital Rights Management (Apache PDFBox)

- **Real-World Analogy**: Imagine visiting a museum archive that holds rare, multi-million-dollar historical manuscripts. The archivists do not hand you the complete original 800-page book to take home. Instead, they produce a high-resolution photocopy of just the first 10 preview pages, bind them in a temporary booklet, and let you inspect them in the viewing gallery. The remaining 790 pages never leave the vault.

- **How It Works in Plain English**: Digital Rights Management (DRM) protects academic authors and publishers from unauthorized book piracy and redistribution. Traditional websites often hide pages using frontend CSS tricks (like blurring pages or hiding them with Javascript), but tech-savvy users can easily open the browser developer tools and download the full PDF. True security requires server-side slicing.

- **Application in Zyndex**: Zyndex integrates **Apache PDFBox 3.0** inside `content-service`. When a free-tier student opens an academic textbook that requires a paid subscription, the server reads the source document, creates an in-memory document clone in Java heap RAM, extracts strictly the first 10 pages, and streams only those 10 pages over HTTP. The remaining pages are never transmitted across the network, making it physically impossible for unauthorized users to rip full textbooks from browser network logs.

---

### 20.8 Stateless Authentication: JSON Web Tokens (JWT) & JJWT

- **Real-World Analogy**: Think of a wristband issued at an international music festival. Once the box office verifies your ID and ticket, they fasten a tamper-proof wristband with a holographic seal around your wrist. From that moment on, security guards at all 10 concert stages simply look at your wristband and holographic seal to let you through. They don't have to call the main ticket booth or search through a central filing cabinet of 50,000 attendee records every single time you enter a tent.

- **How It Works in Plain English**: In traditional web systems, the server saves every logged-in user in its own memory or database (a "session"). As user volume scales into tens of thousands, server memory fills up. Stateless authentication replaces server-stored sessions with a digitally signed cryptographic token (a JSON Web Token). The token contains the user's ID, role, and expiration timestamp. Because it is signed with a secret key known only to the backend, the server can instantly verify that the token is authentic without checking a database.

- **Application in Zyndex**: Zyndex uses **JJWT (Java JWT)** with the **HMAC-SHA256** cryptographic algorithm. Upon successful login, `auth-service` generates a signed token and delivers it to the browser. Every subsequent request includes this token in the `Authorization: Bearer <token>` header. The API Gateway validates the token signature and current session state before permitting authorized requests to pass through.

---

### 20.9 Multi-Device Session Invalidation & Token Versioning

- **Real-World Analogy**: Imagine checking into a luxury hotel and receiving a plastic keycard for Room 402. If you lose your card or believe someone made a copy, you visit the front desk. The clerk issues you a new card programmed with "Key Version 2". The door lock on Room 402 now recognizes Version 2, and the old Version 1 card immediately stops working anywhere in the hotel.

- **How It Works in Plain English**: Because JWT tokens are stateless, revoking access before a token naturally expires is a classic computer science challenge. Token versioning solves this by attaching an integer version counter (`session_token_version`) to the user's database profile and embedding that same version number inside each newly issued JWT.

- **Application in Zyndex**: In Zyndex’s security and active devices management console (`/Zyndex/User/.../Profile`), a student can review all active devices currently logged into their account. If they click **"Log Out Other Devices"**, `auth-service` increments the database counter (`session_token_version = session_token_version + 1`) and issues a new token to the current browser. When the other phone or laptop attempts its next action, the gateway checks its token version, detects that it is outdated, returns an HTTP 401 Unauthorized status, and displays a session termination modal that automatically logs the unauthorized device out.

---

### 20.10 Password Security: Cryptographic BCrypt Hashing with Adaptive Salt

- **Real-World Analogy**: Imagine putting an important document into an industrial blender. You can easily blend an apple and strawberry into a smoothie in 5 seconds, but no human on earth can un-blend the smoothie and reconstruct the original fresh fruit piece by piece. Furthermore, adding a unique pinch of salt to every smoothie guarantees that even two smoothies made from the same fruit taste distinctly different.

- **How It Works in Plain English**: Plaintext passwords must never be stored in a database. Hashing is a one-way mathematical function that converts any password into a fixed-length scramble of letters and numbers. A "salt" is a randomly generated secret string added to the password before hashing, which prevents attackers from using precomputed lookup tables (Rainbow Tables) to reverse-engineer common passwords.

- **Application in Zyndex**: Zyndex uses **Spring Security’s BCryptPasswordEncoder** with an adaptive work factor of 10 rounds (`2^10 = 1024` key expansion iterations). When a student creates an account with password `Password123!`, Zyndex converts it into a 60-character cryptographic hash like `$2a$10$wT7R...`. Even if an unauthorized party were to gain raw access to the database, they could never read or decode the original passwords.

---

### 20.11 Email Verification & Cryptographic OTPs via SMTP Relays

- **Real-World Analogy**: When setting up a secure bank locker, the bank manager sends an SMS or email with a 4-digit code that is valid for only 2 minutes. If you enter the code immediately, the locker unlocks. If you wait 2 minutes and 1 second, the code disintegrates and becomes useless paper.

- **How It Works in Plain English**: One-Time Passwords (OTPs) provide out-of-band verification to guarantee that a user genuinely owns the email address they registered with. The code is generated using cryptographically secure random number generators and stored temporarily with a strict Time-To-Live (TTL) expiration window.

- **Application in Zyndex**: Zyndex’s `auth-service` utilizes Java’s `java.security.SecureRandom` to generate a 4-digit numeric verification OTP. The code is stored in an in-memory concurrent map with a strict 120-second countdown timer. Simultaneously, the server dispatches a formatted HTML verification email to the user's inbox through an SMTP mail relay. If the scholar inputs the matching 4 digits within 120 seconds, their account is verified; if the timer expires or if 5 incorrect guesses are made, the code is purged instantly to prevent brute-force attacks.

---

### 20.12 Unified Payments Interface (UPI) QR Intent & Manual Bank UTR Reconciliation

- **Real-World Analogy**: When buying coffee at a local market in India, you scan the merchant's QR code with your mobile banking app (Google Pay, PhonePe, or Paytm) and confirm payment. The bank sends you a confirmation receipt containing a 12-digit reference number. You show that 12-digit number to the cashier, who verifies the settlement against their register and hands you your order.

- **How It Works in Plain English**: The Unified Payments Interface (UPI) is a real-time instant payment protocol developed by the National Payments Corporation of India (NPCI). Instead of requiring users to enter sensitive 16-digit credit card numbers, CVVs, and expiry dates, UPI encodes transaction details into a standardized URI (`upi://pay?pa=...&am=199&cu=INR`). The customer’s bank issues a unique 12-digit numeric audit code called a Unique Transaction Reference (UTR) for every completed transfer.

- **Application in Zyndex**: When a scholar upgrades to **Student Plus** or **PhD Researcher**, Zyndex generates a dynamic checkout session with an authentic UPI QR code, displayed alongside an analog clock with moving hour/minute/second hands and a digital countdown timer (5 minutes for QR scanning, 10 minutes for UTR entry). The student completes payment in their mobile banking app, enters the 12-digit bank UTR reference into Zyndex, and clicks **"Verify Payment"**. The transaction enters a `REVIEW_REQUIRED` state and appears on the administrator's live payment ledger (`/Zyndex/Admin/.../Payments`). The admin verifies the settlement in their commercial banking portal and clicks **"Confirm & Verify"**, instantly upgrading the student's access tier, provisioning their subscription in `access-service`, dispatching an upgrade confirmation email, and generating a printable GST Tax Invoice.

---

### 20.13 High-Frequency Client Telemetry & Analytics Heartbeats

- **Real-World Analogy**: Think of a modern fitness smartwatch. It doesn't only record that you started running at 8:00 AM and finished at 9:00 AM; every few seconds, it pulses an optical sensor to measure your heart rate, pace, and oxygen levels, compiling a smooth real-time performance graph of your entire workout.

- **How It Works in Plain English**: In an educational platform, merely knowing that a student clicked "Open" on a textbook does not tell instructors or administrators if the student actually read the book or closed the tab after 5 seconds. Telemetry heartbeats are lightweight background network pings sent by the web browser at regular intervals while a student is actively reading.

- **Application in Zyndex**: When a reader opens a textbook in Zyndex's interactive PDF viewer, an active reading timer begins. Every 15 seconds, the browser dispatches a silent background heartbeat to `usage-service` (`POST /api/usage/duration`). The backend logs the active engagement seconds, correlates reading history by subject category, and pushes the data to the administrative telemetry hub (`AdminLogs.jsx`). Administrators can view real-time **Recharts** visualizations displaying total reading hours, minutes, and seconds broken down across academic disciplines (AI, Physics, Economics, etc.).

---

### 20.14 Relational Database Schemas & ACID Transaction Boundaries

- **Real-World Analogy**: Imagine buying a house. You cannot transfer ownership of the deed if the buyer's check bounces, and the bank cannot wire the funds if the seller refuses to sign the contract. The entire purchase must succeed together as one indivisible unit, or the entire transaction is rolled back and canceled so neither party loses money.

- **How It Works in Plain English**: A Relational Database Management System (RDBMS) organizes information into structured tables with rows and columns, linked together by foreign keys. ACID is an acronym representing the four non-negotiable guarantees of reliable data processing:

  - **Atomicity**: Either all operations in a transaction succeed, or none of them do (no half-saved records).

  - **Consistency**: Data must always obey defined business rules, foreign keys, and unique constraints.

  - **Isolation**: Concurrent transactions running at the exact same moment do not interfere with or corrupt each other.

  - **Durability**: Once a transaction is committed, the data is permanently written to physical disk and will survive power failures.

- **Application in Zyndex**: Zyndex uses **MySQL 8.4 LTS** with the **InnoDB storage engine**. Each microservice connects to its own isolated database schema (`zyndex_auth`, `zyndex_content`, `zyndex_access`, `zyndex_usage`, and `zyndex_subscription`). When an administrator approves a subscription payment, `subscription-service` wraps the operation in an ACID transaction boundary: it marks the payment as `SUCCESS`, revokes old subscriptions, inserts the new active plan, calls `access-service` to grant entitlements, and logs an audit record. If any step fails, the entire transaction is cleanly rolled back to prevent inconsistent financial state.

---

### 20.15 High-Performance Database Connection Pooling (HikariCP)

- **Real-World Analogy**: Imagine an airport taxi stand. If every incoming passenger had to wait for a brand new taxi to be manufactured at a car factory, delivered, registered, and fueled before getting a ride, the airport would be in complete gridlock. Instead, a fleet of 10 ready-to-drive taxis sits running in the taxi queue; a passenger hops in, takes their ride, and the taxi returns to the queue ready for the next person.

- **How It Works in Plain English**: Establishing a brand new network connection to a database is an expensive computing operation that involves TCP handshakes, authentication, SSL negotiation, and memory allocation. A connection pool creates and maintains a warm pool of active database connections in memory, loaning them out to application threads for milliseconds and reclaiming them the moment a query completes.

- **Application in Zyndex**: Each Spring Boot microservice uses **HikariCP**, the fastest and most lightweight connection pooling library in the Java ecosystem. Microservices execute queries in single-digit milliseconds without overwhelming MySQL with hundreds of short-lived connection requests.

---

### 20.16 Zero-Trust Inter-Service Perimeter Security (`X-Gateway-Secret`)

- **Real-World Analogy**: Imagine an intelligence agency building where diplomats and visitors are only permitted into the ground-floor reception area. To enter the high-security subterranean offices where sensitive operations occur, staff members must wear a coded badge with a secret daily frequency signature that only the security desk can imprint. Anyone walking through an internal corridor without that specific signature is immediately apprehended.

- **How It Works in Plain English**: In a microservice ecosystem, internal services (like `content-service` or `subscription-service`) should never be directly accessible from the outside internet. Even if an attacker learns the internal port number of a microservice, the service should reject requests that did not originate from the trusted API Gateway.

- **Application in Zyndex**: Zyndex enforces an internal cryptographic header secret: `X-Gateway-Secret`. When incoming web traffic arrives at the API Gateway, the gateway validates the user's credentials and injects this internal secret header before forwarding the request downstream. Every microservice includes an interceptor that validates this header; any direct request sent straight to port 8081, 8082, 8083, 8084, or 8085 without the gateway secret is immediately rejected with an HTTP 403 Forbidden status.

---

### 20.17 Responsive Component Design & Utility-First Styling (Tailwind CSS)

- **Real-World Analogy**: Traditional custom CSS is like hiring a tailor to hand-sew every single shirt, pants, and button from scratch for every customer—it is slow, difficult to maintain consistently, and creates massive wardrobes of duplicate cloth. Tailwind CSS is like having an organized modular box of standardized, high-quality precision Lego bricks (e.g., standard lengths, snap connectors, and colors) that can be assembled instantly into any structure with guaranteed visual alignment.

- **How It Works in Plain English**: Instead of writing thousands of lines of custom CSS stylesheets with arbitrary pixel values and inconsistent colors, utility-first CSS provides a standardized dictionary of pre-configured design classes (such as `p-4` for padding, `rounded-xl` for border radius, and `text-sm` for font size). These classes are applied directly inside React JSX markup.

- **Application in Zyndex**: Zyndex’s entire visual interface is styled using **Tailwind CSS**. Its color palette features deep academic hues engineered for visual comfort during extended reading sessions: Deep Slate (`#0f172a`), Scholar Amber (`#ea580c`), and Emerald Verification (`#10b981`). Furthermore, Tailwind’s responsive prefixes (`sm:`, `md:`, `lg:`, `xl:`) ensure that catalog cards, reader canvases, and administrative payment tables scale seamlessly from mobile smartphones to ultra-wide desktop monitors without horizontal overflow or broken layouts.

---

### 20.18 Accessibility Standards Compliance (WCAG 2.1 AA & ARIA)

- **Real-World Analogy**: When an architect designs a university lecture hall, they do not only build stairs; they include wheelchair ramps, tactile paving for visual impairments, high-contrast door signs, and audio induction loops for hearing aids. This ensures that every scholar, regardless of physical ability, has equal access to knowledge.

- **How It Works in Plain English**: Web accessibility ensures that digital platforms can be navigated, understood, and operated by people with disabilities, including those who rely on screen reader software (such as NVDA, JAWS, or VoiceOver) or keyboard-only navigation. The Web Content Accessibility Guidelines (WCAG) 2.1 Level AA are the global international standard for web accessibility.

- **Application in Zyndex**: Zyndex conforms to **WCAG 2.1 Level AA** standards across all public, student, and administrator interfaces. The platform maintains a strict minimum **4.5:1 color contrast ratio** between text and background elements, provides comprehensive ARIA labels (`aria-label`, `aria-expanded`, `role="dialog"`) on interactive controls, implements visible focus rings for keyboard tab traversal, and features an accessible PDF document reader that allows scholars with assistive technologies to comfortably navigate literature.

---

### 20.19 Interactive Data Visualization with SVG Primitives (Recharts)

- **Real-World Analogy**: Looking at a raw spreadsheet containing 10,000 rows of numbers is like staring at static on an old television—it is exhausting and impossible to spot trends. A weather forecast map translates those millions of air pressure and temperature readings into intuitive blue rain clouds and orange sun icons that anyone can understand in two seconds.

- **How It Works in Plain English**: Rather than forcing platform administrators to read through endless raw database rows of reading times, data visualization engines calculate mathematical coordinates and generate responsive, interactive Scalable Vector Graphics (SVG) directly inside the browser.

- **Application in Zyndex**: Zyndex embeds **Recharts** inside the administrative telemetry hub (`AdminLogs.jsx`). Reading durations and session frequency counts are compiled into interactive Area Charts, Bar Charts, and Category Donut Gauges. Administrators can hover over any chart node to inspect tooltips showing exact student counts, reading durations in hours and minutes, and historical engagement trends across academic subjects without writing complex SQL queries.

---

### 20.20 Lightning-Fast Frontend Compilation & Development (Vite 6)

- **Real-World Analogy**: Older web development tools worked like printing an entire newspaper daily—even if a journalist changed a single comma in an article, the factory had to stop, re-ink the printing press, and reprint all 100 pages from scratch. Modern Vite works like a digital news ticker: only the specific sentence that changed is refreshed on screen in milliseconds without reprinting the rest of the newspaper.

- **How It Works in Plain English**: Traditional web bundlers (like Webpack) bundle every JavaScript file into a massive file before running. Vite leverages native browser ES Modules (ESM) to serve source files on-demand during development and utilizes **Rollup** and **esbuild** for high-speed production bundling.

- **Application in Zyndex**: Zyndex uses **Vite 6** to build its 99 React components and application utilities. Vite supports local development, and Hot Module Replacement (HMR) updates components on the developer screen instantaneously upon saving. Production builds are generated with Vite; timing depends on the environment.

---

### 20.21 Zero-Trust Client-Side Input Sanitization (DOMPurify)

- **Real-World Analogy**: Think of a bank teller counter equipped with bulletproof glass and a secure pass-through tray. Before any package or document submitted by a customer is brought into the bank vault, it passes through an automated scanner that removes and incinerates any hidden blades, toxins, or explosives, ensuring only safe paper enters the building.

- **How It Works in Plain English**: Cross-Site Scripting (XSS) is a severe web vulnerability where malicious users submit hidden `<script>` tags or malicious HTML into text boxes (such as book feedback or profile bios). If a website renders this text without cleaning it, the malicious script executes inside other users' browsers, potentially stealing their private login tokens. DOMPurify scans HTML strings and strips away dangerous tags, script attributes, and JavaScript URLs.

- **Application in Zyndex**: In `FeedbackReview.jsx` and `ResourceDetail.jsx`, students submit reviews, suggestions, and feedback. Zyndex runs all user-generated text through **DOMPurify** before rendering reviews in the administrative moderation portal or displaying system notices, ensuring no unauthorized script execution can compromise user accounts.

---

### 20.22 In-Browser Hardware-Accelerated PDF Rendering (PDF.js / `pdfjs-dist`)

- **Real-World Analogy**: Rather than forcing a student to install a bulky, proprietary 500-megabyte PDF viewer software program on their laptop just to read a class chapter, the digital library embeds a lightweight, high-resolution optical microscope directly into their browser window, rendering text crisp and clear on any screen size.

- **How It Works in Plain English**: Developed by Mozilla, PDF.js is a community-standard JavaScript library that parses and renders Portable Document Format (PDF) files directly onto HTML5 `<canvas>` elements inside the web browser without requiring external plugins or Adobe Acrobat installations.

- **Application in Zyndex**: Zyndex incorporates `pdfjs-dist` inside the student and admin reading canvases (`ResourceDetail.jsx` and `ResourceManagement.jsx`). When `content-service` streams an authorized textbook stream or preview slice, `pdfjs-dist` dynamically renders the pages with vector-sharp High-DPI (`window.devicePixelRatio`) font rendering. The viewer features:
  - **Persistent Zoom Locked Across Pages**: Custom zoom levels set by scholars or admins persist across all page transitions and thumbnail jumps without resetting to default fit scale.
  - **Browser-Style Focal Point Zoom**: Laptop trackpad pinches (`wheel` with `ctrlKey`) and mobile two-finger touches zoom directly centered around the cursor or finger focal coordinate, keeping targeted equations, code blocks, and diagrams in steady view.
  - **Mobile Touch Gestures**: Smooth horizontal swipe left and right page turns with swipe thresholds for intuitive reading on touchscreens and smartphones.
  - **Extended Canvas Controls**: Dedicated full-screen mode, an interactive left navigation sidebar supporting scrollable page thumbnails and Table of Contents (TOC) bookmarks, continuous unlimited page rotation (both clockwise and counter-clockwise with rotation angle badges), Single-Page and Two-Page (physical open book) spreads, and Fit-to-Page and Fit-to-Width viewport sizing.

---

### 20.23 Enterprise Operational Liveness & Health Probes (Spring Boot Actuator)

- **Real-World Analogy**: Modern passenger aircraft are equipped with thousands of internal avionics sensors continuously checking engine temperature, fuel line pressure, and wing flap hydraulics. The flight computer doesn't wait for an engine to sputter mid-flight; it displays continuous green status lights on the cockpit dashboard to guarantee that every system is operating within safe parameters.

- **How It Works in Plain English**: In distributed enterprise architectures, operations engineers and automated orchestration tools need a standardized way to check if a service is healthy, alive, and ready to receive traffic. Spring Boot Actuator provides built-in production-ready endpoints (`/actuator/health`, `/actuator/metrics`, `/actuator/info`) that expose system telemetry without writing custom monitoring code.

- **Application in Zyndex**: Each of Zyndex's Spring Boot microservices includes `spring-boot-starter-actuator`. The Eureka service mesh continuously pings these health endpoints to verify service responsiveness. Furthermore, cloud monitoring dashboards query Actuator metrics to track JVM heap utilization, active thread counts, and HTTP throughput in real time.

---

### 20.24 Centralized HTTP Interceptor Pipelines (Axios Interceptors)

- **Real-World Analogy**: Imagine an executive courier service where every outgoing letter must have the company's official wax seal and security clearance stamp pressed onto the envelope before leaving the mailroom, and every returning delivery must be inspected by security for expired visitor passes before delivery to the desk. Instead of having every employee manually stamp their own letters, the central mailroom clerk handles it automatically for all outbound mail.

- **How It Works in Plain English**: When a frontend web application communicates with backend APIs, developers should not manually paste authentication headers into every single button click or network fetch across 99 different components. An HTTP Interceptor is a centralized pipeline that automatically catches outgoing requests and incoming responses to apply global logic.

- **Application in Zyndex**: Implemented in [`src/services/api/apiClient.js`](file:///d:/Zyndex/src/services/api/apiClient.js), Zyndex configures Axios request interceptors that automatically pull the active JWT from `localStorage` and attach the `Authorization: Bearer <token>` header to all outgoing requests. Additionally, response interceptors catch any incoming HTTP 401 Unauthorized errors (such as an expired session or account invalidation) and trigger automated logout and navigation redirects across the entire application without repetitive component-level code.

---

### 20.25 Declarative Server-Side Request Validation (Jakarta Bean Validation)

- **Real-World Analogy**: When submitting a passport application at a government consulate, the intake clerk will not forward your paperwork to the national security vault if you left your date of birth blank, provided an invalid 3-digit phone number, or wrote a fake name. The application is rejected at the front desk immediately, saving valuable investigative resources.

- **How It Works in Plain English**: Web applications must never assume that incoming data is clean or valid. Jakarta Bean Validation provides standardized declarative annotations (such as `@NotNull`, `@NotBlank`, `@Email`, `@Size(min=8)`) attached directly to Java Data Transfer Objects (DTOs). When a request hits a controller annotated with `@Valid`, Spring automatically inspects the payload and rejects malformed inputs before database logic executes.

- **Application in Zyndex**: In `auth-service`, `subscription-service`, and `content-service`, incoming JSON bodies—such as user registration requests, OTP submissions, and UTR payment references—are validated with Bean Validation. If an invalid email format or empty UTR is submitted, Spring halts execution immediately and returns a clean, structured HTTP 400 Bad Request error.

---

### 20.26 Cross-Origin Security Perimeter (CORS Architecture)

- **Real-World Analogy**: Imagine a prestigious university library that issues digital passes exclusively to its registered students on the official campus portal. If an unauthorized third-party commercial website tries to create an iframe window and steal the university's private book repository to show on their own ad-supported site, the university security guard inspects the calling website's address and firmly slams the digital shutter closed.

- **How It Works in Plain English**: Cross-Origin Resource Sharing (CORS) is a browser security protocol enforced by web browsers. By default, browsers prevent scripts running on one origin (e.g., `https://zyndex.netlify.app`) from sending requests to a completely different backend domain or IP address (e.g., `http://92.5.166.34:8080`) unless the backend explicitly responds with permission headers (`Access-Control-Allow-Origin`).

- **Application in Zyndex**: Zyndex’s API Gateway configures a unified CORS filter. It permits authenticated requests originating from the trusted Netlify frontend domain and local development ports (`http://localhost:5173`), while strictly denying unauthorized external origins from accessing internal student data or payment channels.

---

### 20.27 Declarative Animation & Physics-Based Micro-Interactions (Framer Motion)

- **Real-World Analogy**: In a well-crafted physical luxury watch, opening the caseback or winding the crown provides smooth, dampened mechanical feedback rather than a jarring, abrupt snap. Similarly, modern software feels intuitive and trustworthy when visual elements glide gracefully into place rather than popping in and out like a glitch.

- **How It Works in Plain English**: Framer Motion is a production-grade animation library for React that simplifies building fluid micro-interactions, layout transitions, and gesture controls using declarative spring physics rather than rigid, hardcoded CSS keyframe timers.

- **Application in Zyndex**: Throughout the Zyndex interface, Framer Motion animates modal dialog popups, page transition crossfades (`PageTransitionWrapper`), interactive reading progress bars, and OTP countdown rings. These micro-interactions mirror the exact animation curves and timing tokens originally prototyped in the Figma design system.

---

### 20.28 Accessible Headless Component Primitives (Radix UI)

- **Real-World Analogy**: Think of high-end architectural door hinges and mortise locks. They do not dictate what wood or color the door must be—you can paint the door royal navy or academic gold—but the internal mechanical hinge guarantees that the door swings smoothly, latches securely, and meets all municipal commercial fire exit safety codes.

- **How It Works in Plain English**: "Headless" UI libraries provide complete interactive logic, focus traps, keyboard accessibility, and ARIA state management without imposing any visual styling. This allows developers to style components freely with Tailwind CSS while guaranteeing 100% compliance with screen readers and assistive technologies.

- **Application in Zyndex**: Zyndex utilizes Radix UI primitives for dialog modals, dropdown menus, context menus, tooltips, accordions, and tabs across both the student reader and administrator dashboards. When an administrator opens the payment verification modal, Radix UI automatically traps keyboard focus inside the modal, sets `aria-modal="true"`, and restores focus to the trigger button when dismissed.

---

### 20.29 Real-Time Non-Intrusive Notification Engine (Sonner)

- **Real-World Analogy**: In an automobile, when you turn on the high beams or engage cruise control, a subtle, clean indicator light illuminates on the dashboard edge without blocking the windshield or distracting the driver from the road ahead.

- **How It Works in Plain English**: Traditional browser alert dialogs (`window.alert()`) freeze the browser, interrupt user reading, and provide a jarring user experience. Modern toast notification engines render non-intrusive, stackable status cards that slide into the corner of the screen and automatically fade away after a few seconds.

- **Application in Zyndex**: Zyndex incorporates **Sonner** to provide instant, polished feedback across all actions: confirming when a 12-digit UTR is submitted for review, alerting scholars when an OTP countdown is nearing expiration, and confirming successful textbook uploads or metadata edits.

---

### 20.30 Visual Anti-Automation Defense: Canvas Dynamic CAPTCHA

- **Real-World Analogy**: At the entrance of an exclusive scholarly society, the security officer asks visitors to read a handwritten signature code scrawled on a textured slate chalkboard. A human eye can effortlessly decipher the letters despite chalk dust and irregular angles, but an automated robotic camera without human context cannot read the text.

- **How It Works in Plain English**: Automated credential stuffing bots frequently attempt to guess administrator passwords by bombarding login forms with thousands of stolen credential pairs per minute. A Completely Automated Public Turing test to tell Computers and Humans Apart (CAPTCHA) presents a visual puzzle that is trivial for humans to solve but computationally difficult for bots to automate.

- **Application in Zyndex**: In the administrative login portal (`Login.jsx`), Zyndex renders an in-browser HTML5 Canvas CAPTCHA. It generates randomized alphanumeric strings distorted with mathematical trigonometric wave curves, random color variations, and intersecting noise lines. The challenge is generated client-side without sending user tracking data to external third-party ad networks (unlike Google reCAPTCHA), preserving strict student privacy while defending admin endpoints against brute-force attacks.

---

### 20.31 Scalable SVG Vector Iconography System (Lucide React)

- **Real-World Analogy**: International road signs (like Stop, Yield, or Speed Limit signs) use standardized, universal geometric symbols rather than complex written essays. A driver can instantly recognize a sign from 500 feet away regardless of the language they speak.

- **How It Works in Plain English**: Vector icons are drawn using mathematical coordinate lines (Scalable Vector Graphics) rather than fixed pixel grids (PNGs or JPEGs). This guarantees that an icon remains razor-sharp and crystal clear whether displayed as a tiny 16-pixel badge on a smartphone or a massive 128-pixel emblem on a 4K desktop monitor, while maintaining an exceptionally tiny file footprint.

- **Application in Zyndex**: Zyndex incorporates **Lucide React** to provide consistent visual iconography across the entire user experience: academic subject icons (Atom for Physics, Brain for AI, TrendingUp for Economics), document format badges (FileText for PDFs, BookOpen for EPUBs), payment status indicators (CheckCircle2 for verified, Clock for pending review), and administrative action toggles.

---

### 20.32 Automated Financial Ledger & Telemetry Export (Apache POI & Excel)

- **Real-World Analogy**: At the close of each academic term, a university registrar or bursar must present financial audit ledgers to university trustees and chartered accountants. Instead of manually retyping thousands of student transaction records by hand, the head librarian pushes one button, and an official, pre-formatted multi-column financial spreadsheet workbook is produced instantly.

- **How It Works in Plain English**: While web applications display data cleanly in interactive HTML tables, financial accountants and institutional auditors require standardized spreadsheet formats (`.xlsx` or `.csv`) that can be opened in Microsoft Excel, Google Sheets, or institutional ERP accounting software for formula auditing and tax compliance.

- **Application in Zyndex**: In the live payments administration portal (`AdminPayments.jsx`), Zyndex provides a **1-Click Excel Export** feature. When clicked, the platform extracts the active payment transactions, formats user identities, plans, amounts in rupees, 12-digit bank UTR numbers, payment statuses, and verification timestamps into clean tabular spreadsheets ready for institutional accounting, tax reconciliation, and audit archiving.

---

### 20.33 Enterprise Cloud Hosting: Oracle Cloud Infrastructure (OCI)

- **Real-World Analogy**: Imagine renting a dedicated, private research facility inside a massive, state-of-the-art academic technology park. The park management provides uninterruptible electricity, physical security, cooling systems, and high-speed fiber-optic data highways directly to the campus, allowing the researchers to focus entirely on running their laboratory instruments without having to maintain the physical building itself.

- **How It Works in Plain English**: Oracle Cloud Infrastructure (OCI) is an enterprise cloud computing platform that provides scalable compute servers, high-speed software-defined networking, NVMe block storage, and managed databases across global cloud data centers. Rather than running a server in a local computer lab where power outages or internet drops could take the platform offline, OCI guarantees high availability, enterprise-grade uptime, and dedicated physical hardware resources.

- **Application in Zyndex**: Zyndex utilizes Oracle Cloud Infrastructure as its primary production hosting environment. All backend services, the API Gateway, discovery registry, student reading telemetry, and the MySQL transactional database run 24/7 on OCI, providing reliable, secure access for students and administrators worldwide.

---

### 20.34 Cloud Virtualization: Oracle Cloud Virtual Machine (OCI Compute VM)

- **Real-World Analogy**: Think of a large physical office building that is divided into independent, soundproof corporate suites. Each suite has its own private key, its own dedicated electrical breaker, and its own climate controls. Even though multiple suites share the building structure, what happens inside one suite never interferes with or overheats another.

- **How It Works in Plain English**: A Virtual Machine (VM) is an isolated software computer that runs on top of physical server hardware via a hypervisor. It functions exactly like a physical computer: it has its own dedicated operating system (Ubuntu Linux), dedicated processor cores (OCPUs / vCPUs), dedicated RAM (Random Access Memory), and its own virtual storage drive. If software inside the VM needs to restart, it reboots independently without affecting any other systems on the physical machine.

- **Application in Zyndex**: The Zyndex backend runs inside an OCI Compute Virtual Machine configured with 4 dedicated compute cores and 24 GB of RAM. The VM provides an isolated, consistent Linux environment where all 9 production containers run safely with guaranteed CPU scheduling and memory allocation.

---

### 20.35 Dedicated Compute Instance: Oracle Compute Instance

- **Real-World Analogy**: In a high-traffic university library, having a dedicated research workstation reserved exclusively for student catalog lookups ensures that catalog searches remain lightning-fast, regardless of how many other students are browsing the book aisles.

- **How It Works in Plain English**: In cloud computing, an "instance" is the specific, running deployment of a virtual server created from a selected hardware profile (shape) and operating system image. It possesses a unique cloud instance ID, private and public IP addresses, dedicated memory, and assigned network interfaces. Developers can remotely connect to the instance via secure cryptographic shell (SSH) keys to configure software, deploy containers, inspect system logs, and monitor hardware load in real time.

- **Application in Zyndex**: The Zyndex Oracle Compute Instance acts as the central execution host for the entire platform. It hosts the Docker daemon running the 9 containers:
  1. `zyndex-web`: Nginx edge reverse proxy on port 80.
  2. `zyndex-gateway`: Spring Cloud Gateway on port 8080.
  3. `zyndex-eureka`: Service discovery registry on port 8761.
  4. `zyndex-auth`: Identity, session token, and security engine on port 8081.
  5. `zyndex-content`: Catalog, metadata, and PDF storage engine on port 8082.
  6. `zyndex-access`: Reader entitlement verification on port 8083.
  7. `zyndex-usage`: Real-time reading telemetry and engagement aggregator on port 8084.
  8. `zyndex-subscription`: Membership tier and payment verification on port 8085.
  9. `zyndex-mysql`: MySQL 8.4 LTS relational database on port 3306.

---

*This document serves as the central technical knowledge base for Zyndex. For infrastructure escalations or credential provisioning, contact the Zyndex Engineering team.*
