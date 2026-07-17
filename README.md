# Event Ledger

## Architecture overview

Event Ledger is a two-service Spring Boot 3 application:

- Gateway service: public entry point for event submission and lookup. It stores the original event record, validates requests, enforces idempotency, and calls the account service.
- Account service: internal service that maintains account balances and transaction history in its own embedded H2 database.

## Prerequisites

- Java 21
- Maven 3.9+
- Docker Compose (optional)

## Running locally

### With Docker Compose

```bash
docker compose up --build
```

The gateway is available at http://localhost:8080 and the account service at http://localhost:8081.

### Manually

```bash
mvn spring-boot:run -pl account-service
mvn spring-boot:run -pl gateway-service
```

## Running tests

```bash
mvn test
```

## Resilience choice

The gateway uses a timeout-aware HTTP call to the account service and returns a clear 503 when the dependency is unavailable. This avoids hanging requests while still allowing gateway-local queries to succeed.

## Key endpoints

- POST /events
- GET /events/{id}
- GET /events?account=...
- GET /health
- POST /accounts/{accountId}/transactions
- GET /accounts/{accountId}/balance
- GET /accounts/{accountId}
