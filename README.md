# 🏕️ CampWay – Backend API

> **Spring Boot 3.4 REST API** powering the CampWay outdoor adventure platform — handling authentication, equipment management, campsites, events, deliveries, payments, forums, and more.

---

## 📋 Table of Contents

- [About the Project](#about-the-project)
- [Tech Stack](#tech-stack)
- [Architecture Overview](#architecture-overview)
- [Domain Entities](#domain-entities)
- [API Endpoints](#api-endpoints)
- [Getting Started](#getting-started)
- [Environment Variables](#environment-variables)
- [Database](#database)
- [Security](#security)
- [API Documentation](#api-documentation)
- [Testing](#testing)
- [CI/CD Pipeline](#cicd-pipeline)

---

## About the Project

**CampWay Backend** is the REST API server for the CampWay outdoor activity platform. It exposes a comprehensive set of endpoints covering every aspect of the platform: user authentication with JWT, role-based access control, equipment rental & sales, campsite bookings, event management, delivery tracking, a forum with posts and comments, real-time messaging, and Stripe-ready payment processing.

The API is built with **Spring Boot 3.4**, runs on **port 9099**, and connects to a **MySQL** database (`CampwayDB`). It is fully documented via **Swagger / OpenAPI 3** and integrated into a **Jenkins CI/CD pipeline** with SonarQube quality gates.

---

## Tech Stack

| Layer | Technology |
|---|---|
| Framework | Spring Boot 3.4.4 |
| Language | Java 17 |
| Security | Spring Security 6 + JWT (jjwt 0.12.5) |
| Persistence | Spring Data JPA + Hibernate |
| Database | MySQL 8 (H2 for tests) |
| API Docs | SpringDoc OpenAPI 3 / Swagger UI |
| Email | Spring Mail (SMTP / Gmail) |
| Build | Maven |
| Code Quality | SonarQube + JaCoCo |
| CI/CD | Jenkins (Declarative Pipeline) |
| Utilities | Lombok, Bean Validation |
| Monitoring | Spring Boot Actuator |

---

## Architecture Overview

```
src/main/java/tn/esprit/projetpidev/
├── config/           # DataInitializer, OpenAPI config
├── controllers/      # REST controllers (22 controllers)
├── domain/           # JPA entities
│   ├── enums/        # Role, OrderStatus, DeliveryStatus, PaymentStatus…
│   └── userprofile/  # Role-specific profile entities
├── dto/              # Request/Response DTOs (per feature)
├── jwt/              # JWT filter, SecurityConfig, UserDetailsService
├── repositories/     # Spring Data JPA repositories
└── services/         # Business logic (interface + implementation)
```

The project follows a classic **Controller → Service → Repository** layered architecture with dedicated DTOs for each feature module.

---

## Domain Entities

| Entity | Description |
|---|---|
| `User` | Core user with role-based profile extension |
| `Equipment` | Gear items available for rent or sale |
| `EquipmentCategory` | Equipment classification |
| `Order` / `OrderItem` | Purchase and rental orders |
| `Delivery` / `DeliveryItem` | Delivery management and tracking |
| `DeliveryRating` | User ratings for deliveries |
| `Vehicle` | Delivery vehicles |
| `Event` / `EventBooking` | Outdoor events and attendee bookings |
| `Assignment` | Guide-to-trip assignments |
| `BlogPost` / `Comment` / `Like` | Forum / community content |
| `Groupe` | Discussion groups |
| `Message` | Direct messaging between users |
| `Payment` | Payment records |
| `Coupon` | Discount coupons |
| `Category` | Product/forum categories |
| `Review` | Equipment reviews |
| `Warehouse` | Storage locations for equipment |

**User Profiles (per role):**
`CamperProfile`, `GuideProfile`, `CoachProfile`, `ProviderProfile`, `CampsiteOwnerProfile`, `CampsiteManagerProfile`, `AgentProfile`, `EventOrganizerProfile`, `SponsorProfile`, `PartnerProfile`

---

## API Endpoints

| Controller | Base Path | Responsibility |
|---|---|---|
| `AuthController` | `/auth` | Register, login, password reset, profile management |
| `UserController` | `/users` | User CRUD |
| `EquipmentController` | `/equipment` | Gear listing, rent, buy, reviews |
| `EquipmentCategoryController` | `/equipment-categories` | Category management |
| `OrderController` | `/orders` | Order lifecycle |
| `OrderItemController` | `/order-items` | Order line items |
| `DeliveryController` | `/deliveries` | Delivery assignment & tracking |
| `DeliveryItemController` | `/delivery-items` | Items per delivery |
| `DeliveryRatingController` | `/delivery-ratings` | Rate deliveries |
| `VehicleController` | `/vehicles` | Fleet management |
| `EventController` | `/events` | Event CRUD & bookings |
| `AssignmentController` | `/assignments` | Guide assignments |
| `BlogPostController` | `/blog-posts` | Forum posts |
| `CommentController` | `/comments` | Post comments |
| `LikeController` | `/likes` | Like/unlike posts |
| `GroupeController` | `/groupes` | Discussion groups |
| `MessageController` | `/messages` | Direct messaging |
| `PaymentController` | `/payments` | Payment processing |
| `CouponController` | `/coupons` | Coupon management |
| `CategoryController` | `/categories` | Content categories |
| `ReviewController` | `/reviews` | Equipment reviews |

> Full interactive documentation available at `/swagger-ui.html` once the server is running.

---

## Getting Started

### Prerequisites

- **Java 17**
- **Maven 3.8+**
- **MySQL 8+**

### Clone & Build

```bash
git clone https://github.com/<your-org>/campway-backend.git
cd campway-backend

mvn clean install -DskipTests
```

### Run

```bash
mvn spring-boot:run
```

The API will be available at `http://localhost:9099`.

---

## Environment Variables

Configure these before running. You can pass them as environment variables or create a local `application-local.properties`:

| Variable | Description | Default |
|---|---|---|
| `DB_USERNAME` | MySQL username | `root` |
| `DB_PASSWORD` | MySQL password | *(empty)* |
| `JWT_SECRET` | JWT signing secret (min 32 chars) | `campway-dev-secret-key-must-be-32chars!` |
| `MAIL_USERNAME` | Gmail address for sending emails | *(empty)* |
| `MAIL_PASSWORD` | Gmail App Password | *(empty)* |

**Example (Linux/macOS):**
```bash
export DB_USERNAME=root
export DB_PASSWORD=yourpassword
export JWT_SECRET=my-super-secret-key-that-is-long-enough!
export MAIL_USERNAME=yourapp@gmail.com
export MAIL_PASSWORD=yourapppassword
```

---

## Database

- **Engine:** MySQL 8
- **Database name:** `CampwayDB` (auto-created on first start)
- **DDL mode:** `update` (Hibernate auto-updates schema)
- **Port:** `3306`

```sql
-- Manually create the database if needed
CREATE DATABASE CampwayDB CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```

A `DataInitializer` seeds initial data on startup (roles, default admin account, etc.).

---

## Security

- **Authentication:** JWT Bearer tokens (expiry: 24 hours)
- **Authorization:** Role-based (`@PreAuthorize`, method-level security)
- **CORS:** Configured for `http://localhost:4200` (Angular frontend)
- **Password encoding:** BCrypt
- **Public endpoints:** `/auth/login`, `/auth/register`, `/auth/forgot-password`, Swagger UI, Actuator health

---

## API Documentation

Swagger UI is available at:

```
http://localhost:9099/swagger-ui.html
```

OpenAPI JSON spec:

```
http://localhost:9099/api-docs
```

Features: try-it-out enabled, JWT authorization header persistence, method & tag sorting.

---

## Testing

```bash
# Run all unit tests
mvn test

# Run tests + generate JaCoCo coverage report
mvn verify

# Coverage report location
target/site/jacoco/index.html
```

Tests use an **H2 in-memory database** (auto-configured via `application-test.properties`).

---

## CI/CD Pipeline

A **Jenkinsfile** at the project root defines a full declarative pipeline:

| Stage | Action |
|---|---|
| Checkout | Pull from GitHub (`marketplace-and-delivery-modules` branch) |
| Compilation | `mvn clean compile -DskipTests` |
| Unit Tests | `mvn test` + JUnit XML report + JaCoCo archive |
| SonarQube Analysis | `mvn sonar:sonar` |
| Quality Gate | Waits for SonarQube pass/fail (2-minute timeout) |
| Package | `mvn package -DskipTests` → archives `.jar` artifact |

---

## License

This project is developed as part of an academic **PIDEV** (Projet Intégré de Développement) program at **ESPRIT**. All rights reserved to the contributing team.
