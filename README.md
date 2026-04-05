# Billing Engine
A production-grade idempotent billing and payment engine built with Spring Boot 3.2.

## Tech Stack

- Java 17 + Spring Boot 3.2
- PostgreSQL (via JPA + Flyway)
- Redis (idempotency key storage)
- Apache Kafka (event streaming)
- Prometheus + Actuator (metrics)
- Swagger / OpenAPI (API docs)

## Getting Started

### Prerequisites

- Java 17+
- Maven 3.8+
- PostgreSQL, Redis, and Kafka running locally (or via Docker)

### Run with Docker (recommended)

```bash
docker compose up -d
```

### Run locally

```bash
cd billing-engine
mvn spring-boot:run
```

### API Docs

Once running, visit: [http://localhost:8080/swagger-ui.html](http://localhost:8080/swagger-ui.html)

### Metrics

Prometheus metrics exposed at: [http://localhost:8080/actuator/prometheus](http://localhost:8080/actuator/prometheus)

---

## API Overview

### Invoices

| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/v1/invoices` | Create invoice (idempotent) |
| GET | `/api/v1/invoices/{id}` | Get invoice by ID |
| GET | `/api/v1/invoices/customer/{customerId}` | Get invoices by customer |

### Payments

| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/v1/payments` | Process payment (idempotent) |
| GET | `/api/v1/payments/{id}` | Get payment by ID |

---

## Idempotency

Every `POST` request requires an `idempotencyKey` field. Duplicate requests with the same key return the original response without re-processing. Keys are stored in Redis with a 24-hour TTL (configurable via `billing.idempotency.ttl-seconds`).

## Kafka Events

| Topic | Trigger |
|-------|---------|
| `invoice.created` | New invoice created |
| `payment.processed` | Payment succeeded or failed |

## Configuration

Key properties in `application.yml`:

```yaml
billing:
  idempotency:
    ttl-seconds: 86400   # idempotency key TTL
  retry:
    max-attempts: 3
    backoff-ms: 1000
```

## Database Migrations

Managed by Flyway. Migration scripts live in `src/main/resources/db/migration/`.

## Payment Gateway

The `simulateGateway` method in `PaymentService` is a stub. Replace it with your actual gateway integration (Stripe, Braintree, etc.).
