[← back to main doc](./Architecture.md)

# _Cash Flow's Architecture_ <br> **System Design**

## Technologies & Implementation

The chosen technologies and implementation approach balance simplicity and architectural
soundness, enabling a working solution within the challenge constraints while maintaining
a clear path for future evolution.

### Microservices Approach

To ensure that transaction ingestion remains available even if balance consolidation fails, the system is split into two independent services:
* Transaction Control -> `transaction-service`
* Balance Consolidaiton -> `consolidation-service`

This separation allows:
- Independent deployment and scaling;
- Isolation of failures between critical (write) and non-critical (read) operations;

Each service owns its data, ensuring loose coupling and independent evolution.

This approach introduces additional complexity in communication and deployment, but is justified by the availability and scalability requirements.

Finally, it considers the requirements, specially the NFR ones, and also aiming
to achieve the "bonus requirement":

> **"Bonus Requirement":**
>
> ```
> O serviço de controle de lançamento não deve ficar indisponível se o sistema de consolidado diário cair.
> ```

### Reliable Event Notification Mechanism

A simplified transactional outbox mechanism is used to ensure reliable communication
between services without introducing a message broker. This approach enables decoupled
and resilient integration while keeping implementation complexity low.

Flow:
1. When a transaction is recorded, an event is persisted in a _Notification_ table (status: PENDING);
2. The system attempts to deliver the event via webhook;
3. Successful deliveries are marked as SENT;
4. Failed deliveries remain PENDING and are retried asynchronously;
5. After a maximum retry threshold, or unexpected errors, events are marked as FAILED to avoid infinite retries;

![Arch_TO_BE](./assets/Event_Sequence.png)

> **NOTE:** A message broker (e.g. Kafka, RabbitMQ) would be more robust, but
> was intentionally avoided to reduce implementation complexity.

> **NOTE:** A simple retry strategy was used. More advanced strategies (e.g.
> exponential backoff) could be introduced in future iterations.

### Target Infrastructure (Production-Oriented)

To fully support scalability, high availability, and resilience requirements,
the system is designed to run in a container orchestration environment such as Kubernetes.

**Failover Strategy**
* Periodic health checks (liveness and readiness probes);
* Automatic restart of unhealthy components;

**High Availability & Scalability**
* Multiple replicas per service;
* Horizontal scaling based on resource usage (CPU/memory);
* Load balancing across instances;

But due to the complexity and time frame of this challenge, a simplified approach
was choosed. Also, if considering the requirements must be strictly followed and
this is a test, they do not explicitly imply advanced infrastructure must be used,
therefore this movement could also be an over-engineering step.

However, the architecture is designed to be deployable in any container orchestrator,
such as Kubernetes, which can be brought as future evolution.

### Practical Implementation (Local Environment)

Due to time constraints, the system is deployed locally using Docker and Docker Compose.
This provides a lightweight orchestration approach suitable for development and demonstration purposes.

Key aspects:
- Multi-stage container builds (build + runtime separation);
- One container per service and per database;
- Shared network for service communication;
- Persistent volumes for database storage;

The project is structured as a mono-repository for simplicity.
In a production environment, each service would ideally have its own repository,
with optional separation of infrastructure (DevOps) configurations.

### Coding & Frameworks

The system is implemented using Java 21 and Spring Boot 3, chosen for reliability,
scalability, and familiarity.

A layered architecture inspired by Clean Architecture and Hexagonal principles
is applied to ensure separation of concerns and maintainability.

**Layers Overview:**
* Core
  - Domain models
  - Service and port definitions
* Application
  - Business logic orchestration
  - Service implementations
* Infrastructure
  - Persistence (PostgreSQL)
  - REST APIs
  - Configuration

Additionally:
- In-memory caching is used to optimize read performance for historical consolidated balances;
- Real-time data (current day) is not cached to ensure up-to-date responses;

### Tech Stack

| Category       | Item                    | Technology / Tool / Pattern                 |
| -------------- | ----------------------- | ------------------------------------------- |
| Architecture   | Structure               | Layered Architecture                        |
| Architecture   | Service Architecture    | Microservices                               |
| Architecture   | Integration Style       | Event-Driven (HTTP-based)                   |
| Architecture   | Data Access Pattern     | Read/Write Separation (CQRS-inspired)       |
| Application    | Backend Framework       | Java 21 + SpringBoot 3                      |
| Communication  | API Interface           | HTTP + REST                                 |
| Communication  | Integration             | REST Webhook + Sync & Async Notifications   |
| Communication  | Auth Patterns           | JWT, Spring Security                        |
| Persistence    | SQL Database            | Postgres 16                                 |
| Infrastructure | Container Provider      | Docker                                      |
| Infrastructure | Container Orchestrator  | Docker Compose                              |
| Infrastructure | Deploy Target           | Local only                                  |
| Infrastructure | Repository              | GitHub, Mono-Repo                           |


## Architecture TO BE (C4)

Considering the requirements, technical decisions and choosed technologies so far,
here goes the updated C4 Level 2 Diagram:

![Arch_TO_BE](./assets/Arch_TO_BE.png)
