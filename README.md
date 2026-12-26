# Nexora 🚀

### Multi-Tenant, Event-Driven Notification Platform

**One platform. Multiple businesses. Reliable communication.**

🚧 **Status: Under Active Development**

Nexora is a Java-based notification platform designed to provide businesses with a centralized API to submit, manage, and track notifications.

The project is being developed with a focus on backend engineering, REST API design, database persistence, event-driven architecture, and reliable notification processing.

## 🎯 Problem Statement

Applications need to send notifications for events such as:

- Order confirmations
- Payment updates
- Account activity
- Shipping notifications
- Service alerts

Nexora aims to centralize this functionality behind a unified API, reducing duplicated notification infrastructure across applications.

## ✨ Implemented Features

- RESTful API development using Spring Boot.
- Notification creation and retrieval.
- MySQL database persistence using Spring Data JPA.
- Request validation, including email validation.
- Global exception handling with structured error responses.
- Notification lifecycle management:
  - `PENDING`
  - `PROCESSING`
  - `SENT`
  - `FAILED`
- Validation of allowed status transitions.
- Soft deletion through notification archiving.
- Exclusion of archived notifications from active listings.
- Pagination and newest-first sorting.
- Unit tests and integration tests.

## 🏗️ Architecture

Current implementation:

```text
Client Application
       |
       v
   Nexora REST API
       |
       v
 Request Validation
       |
       v
Notification Controller
       |
       v
 Notification Service
       |
       v
Notification Repository
       |
       v
     MySQL
```

The architecture will evolve towards asynchronous, event-driven processing as additional components are implemented.

## 🛠️ Technology Stack

| Technology | Purpose |
|---|---|
| Java 21 | Backend development |
| Spring Boot | Application framework |
| Spring Web | REST API |
| Spring Data JPA | Persistence |
| Hibernate | ORM |
| MySQL | Relational database |
| Maven | Build management |
| JUnit 5 | Automated testing |
| Mockito | Unit testing |
| MockMvc | API integration testing |
| Apache Kafka | Planned event streaming |
| Docker | Planned containerization |

## 📡 API Reference

Base URL: `http://localhost:8080`

| Method | Endpoint | Description |
|---|---|---|
| GET | `/api/v1/health` | Health check |
| POST | `/api/v1/notifications` | Create notification |
| GET | `/api/v1/notifications/{id}` | Retrieve notification |
| GET | `/api/v1/notifications` | Retrieve active notifications |
| PATCH | `/api/v1/notifications/{id}/status` | Update notification status |
| DELETE | `/api/v1/notifications/{id}` | Archive notification |

### Create Notification

`POST /api/v1/notifications`

Request:

```json
{
  "recipient": "user@example.com",
  "message": "Your order has been shipped"
}
```

Response: `202 Accepted`

### Retrieve Notifications

`GET /api/v1/notifications?page=0&size=10`

Supports pagination and newest-first sorting.

### Update Notification Status

`PATCH /api/v1/notifications/1/status`

Request:

```json
{
  "status": "PROCESSING"
}
```

Only valid lifecycle transitions are accepted.

### Archive Notification

`DELETE /api/v1/notifications/1`

Archives the notification instead of permanently deleting its database record.

## 🧪 Automated Testing

The current test suite includes:

- Notification service unit tests.
- Notification controller integration tests.
- Request validation tests.
- Notification lifecycle validation tests.
- Archiving and pagination tests.

**Current verified test count: 16 passing tests.**

## 🚀 Getting Started

### Prerequisites

- Java 21 or later
- Maven
- MySQL 8 or later
- Git

### Clone the Repository

```bash
git clone https://github.com/MVenkataSushmitha/Nexora.git
cd Nexora
```

### Configure Database

Create a MySQL database:

```sql
CREATE DATABASE nexora;
```

Configure the following environment variables:

```text
DB_USERNAME=your_mysql_username
DB_PASSWORD=your_mysql_password
```

The local `application.properties` file is intentionally excluded from Git.

### Run the Application

```bash
mvn spring-boot:run
```

Application URL:

`http://localhost:8080`

Health check:

`http://localhost:8080/api/v1/health`

### Run Tests

```bash
mvn test
```

## 🗺️ Development Roadmap

- [x] Initialize Spring Boot application.
- [x] Implement health-check API.
- [x] Implement notification creation and retrieval.
- [x] Integrate MySQL persistence.
- [x] Implement global exception handling.
- [x] Implement notification lifecycle management.
- [x] Implement soft deletion and archiving.
- [x] Add pagination and sorting.
- [x] Add unit and integration tests.
- [ ] Integrate Apache Kafka.
- [ ] Implement asynchronous notification processing.
- [ ] Implement retry mechanisms and dead-letter queues.
- [ ] Introduce multi-tenant architecture.
- [ ] Add authentication and authorization.
- [ ] Implement idempotency and rate limiting.
- [ ] Add monitoring and observability.
- [ ] Containerize using Docker.
- [ ] Deploy to Microsoft Azure.
- [ ] Explore AI-powered notification capabilities.

## 👩‍💻 Author

**Miriyala Venkata Sushmitha**

Software Engineer | Java Backend Development | Distributed Systems | AI Engineering

- GitHub: [MVenkataSushmitha](https://github.com/MVenkataSushmitha)
- Project: [Nexora](https://github.com/MVenkataSushmitha/Nexora)

---

*Built incrementally with a focus on backend engineering, scalable architecture, and reliable software design.*
