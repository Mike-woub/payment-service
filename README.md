# Payment Platform

A backend payment platform built with **Java 21, Spring Boot, PostgreSQL, and Apache Kafka**, demonstrating reliable payment event processing through event-driven architecture and distributed systems design patterns.

The project focuses on building a reliable foundation for payment workflows, addressing challenges such as duplicate requests, asynchronous event delivery, transaction consistency, failure recovery, and idempotent message processing.

## Overview

Payment systems require more than simply creating and storing transactions. They must maintain consistency across services, handle unreliable communication, and ensure that repeated requests or message deliveries do not result in duplicate business operations.

This project explores these challenges through a modular backend architecture built around:

- **Idempotent payment creation** to prevent duplicate payment requests.
- **Transactional Outbox Pattern** to reliably publish database events to Kafka.
- **Event-driven communication** using Apache Kafka.
- **Inbox Pattern** to ensure idempotent consumer-side event processing.
- **Database-backed event tracking** for retries, processing status, and failure recovery.
- **Claim-based event processing** to coordinate concurrent workers.

## Architecture

The platform follows an event-driven architecture in which payment creation and asynchronous event processing are separated into distinct responsibilities.

```mermaid
flowchart TD
    A[Client] --> B[Payment API]
    B --> C[(PostgreSQL)]
    C --> D[Outbox Events]
    D --> E[Outbox Processing Worker]
    E --> F[Apache Kafka]
    F --> G[Payment Event Consumer]
    G --> H[Inbox Event Registration]
    H --> I[Idempotency and Claiming]
    I --> J[Payment Processing Service]
    J --> K[(Processing Records)]
    J --> L[Update Inbox Status]
```

### 1. Payment Creation

The payment API accepts payment requests and performs request-level idempotency checks.

Each request includes an idempotency key, allowing the application to identify previously submitted requests.

The application:

1. Validates the idempotency key.
2. Calculates a request hash.
3. Checks whether the same customer has previously submitted the request using that key.
4. Returns the existing payment if the request is identical.
5. Rejects reuse of the same key with a different request payload.
6. Creates the payment and corresponding outbox event within a single database transaction.

### 2. Transactional Outbox Pattern

The platform uses the Transactional Outbox Pattern to address the dual-write problem between a relational database and Kafka.

Instead of publishing directly to Kafka during payment creation, the application stores an event in an `outbox_events` table within the same transaction as the payment.

A scheduled worker subsequently:

- Retrieves eligible pending events.
- Claims events for processing.
- Publishes events to Kafka.
- Marks successfully published events as `PUBLISHED`.
- Records failures and schedules retries.

Claim tokens and expiring locks help coordinate processing across multiple workers.

### 3. Event-Driven Communication with Kafka

Apache Kafka provides asynchronous communication between payment creation and downstream processing.

Payment events are published to the `payment-events` topic.

The producer uses:

- Payment ID as the Kafka message key.
- Event ID as a Kafka message header.
- Event type as a Kafka message header.
- JSON as the event payload format.

This separates event identity, routing information, and business data while supporting event-level deduplication.

### 4. Consumer-Side Inbox Pattern

The consumer implements the Inbox Pattern to protect downstream processing against duplicate Kafka deliveries.

Incoming events are registered in an `inbox_events` table using their unique event IDs.

The inbox tracks:

| Field | Purpose |
|---|---|
| `event_id` | Unique event identifier |
| `event_type` | Type of event received |
| `aggregate_id` | Associated payment identifier |
| `status` | Current processing state |
| `attempts` | Number of processing attempts |
| `locked_until` | Claim expiration time |
| `claim_token` | Identifies the worker holding the claim |
| `last_error` | Records the latest processing failure |
| `received_at` | Event registration timestamp |
| `processed_at` | Successful processing timestamp |

Supported processing states:

- `RECEIVED`
- `PROCESSING`
- `PROCESSED`
- `FAILED`

The consumer uses atomic database operations to register and claim events, preventing multiple workers from independently claiming the same eligible event.

### 5. Payment Event Processing

After successfully claiming an event, the processing service executes a simulated downstream payment operation.

The simulated operation creates a payment processing record, while the inbox event is marked as `PROCESSED`.

Both database changes are committed within the same transaction.

If processing fails, the transaction rolls back and a separate failure-handling transaction records the failure, allowing the event to be retried.

The simulated processor provides a foundation for integrating an actual payment provider in a future iteration.

## Technology Stack

| Technology | Purpose |
|---|---|
| Java 21 | Primary programming language |
| Spring Boot | Backend application framework |
| Spring Data JPA | Database persistence |
| Spring Kafka | Kafka integration |
| Apache Kafka | Asynchronous event streaming |
| PostgreSQL | Relational database |
| Flyway | Database schema versioning and migrations |
| Maven | Dependency management and build automation |
| Docker | Containerization and local development |

## Engineering Concepts Demonstrated

This project explores several important backend engineering and distributed systems concepts:

- Layered backend architecture and separation of concerns.
- Dependency Injection and Spring application development.
- REST API development and request validation.
- API-level idempotency.
- Transaction management and database consistency.
- Transactional Outbox and Inbox Patterns.
- Event-driven architecture.
- Kafka producers, consumers, topics, partitions, and message keys.
- At-least-once message delivery and duplicate handling.
- Atomic database operations and concurrency control.
- Distributed worker coordination using expiring locks and claim tokens.
- Retry mechanisms and failure-state management.
- Database migrations with Flyway.
- Containerized application development with Docker.

## Project Status

**Core implementation completed — end-to-end verification in progress.**

The primary payment creation, event publishing, and consumer-side processing workflows have been implemented.

Remaining validation includes:

- End-to-end event delivery.
- Duplicate message handling.
- Transaction rollback scenarios.
- Concurrent event processing.
- Worker failure and expired-lock recovery.
- Retry and Dead Letter Topic behavior.

## Future Enhancements

Potential improvements include:

- Integration with an external payment provider.
- Configurable retry policies and exponential backoff.
- Kafka Dead Letter Topic (DLT) integration.
- Automated integration and concurrency testing.
- Monitoring, metrics, and distributed tracing.
- Event schema evolution and compatibility management.
- Production-grade deployment and orchestration.

## Running the Project

The project uses Java 21, Maven, PostgreSQL, and Apache Kafka.

Clone the repository:

```bash
git clone <repository-url>
cd <repository-directory>
```

Start the infrastructure using Docker Compose:

```bash
docker compose up -d
```

Build the applications:

```bash
mvn clean package
```

Configure the required database and Kafka connection properties, then start the Spring Boot applications.

> Refer to the application-specific configuration and Docker Compose files for the exact environment variables, service configuration, and startup requirements.

## About This Project

This project is part of my backend engineering portfolio, where I explore practical approaches to building reliable, maintainable, and scalable backend systems.

My focus is on understanding not only how to implement backend services, but also how to address the architectural challenges that emerge when multiple components communicate asynchronously and share responsibility for business operations.

**Core focus:** Java Backend Engineering | Spring Boot | Apache Kafka | Distributed Systems | Event-Driven Architecture