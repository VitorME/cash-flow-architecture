
## TODO

- [x] Some unit testing at transaction-service
- [x] Docker Compose
- [ ] Swagger testing instructions
- [ ] Test Strategy/Plan
- [ ] Diagrams
- [ ] Desired TO-BE

## Context & Problem Statement

Solve an architecture challenge.
Propose an Architecture Solution with its implementation for the following scenarion:

Problem Statement (as original in PT-BR):
```
Um comerciante precisa controlar o seu fluxo de caixa diário com os lançamentos(débitos e créditos), também precisa de um relatório que disponibilize o saldo diário consolidado.
Requisitos de negócio
• Serviço que faça o controle de lançamentos
• Serviço do consolidado diário
```

Solution must also consider (as originally required in PT-BR):

```
Desenvolver uma arquitetura que integre processos e sistemas de forma eficiente, garantindo a entrega de valor para a organização. Isso inclui a definição de contextos, capacidades de negócio e domínios funcionais, escalabilidade das soluções para garantir alta disponibilidade, segurança e desempenho, a comunicação eficaz entre áreas e serviços, a seleção adequada de padrões arquiteturais, integração de tecnologias e frameworks, além de otimização de requisitos não-funcionais. Deve abranger a capacidade analítica, a visão sistêmica e a
habilidade de criar soluções flexíveis e reutilizáveis.

Requisitos obrigatórios
• Mapeamento de domínios funcionais e capacidades de negócio
• Refinamento do Levantamento de requisitos funcionais e não funcionais
• Desenho da solução completo (Arquitetura Alvo)
• Justificativa na decisão/escolha de ferramentas/tecnologias e de tipo de arquitetura
• Pode ser feito na linguagem que você domina
• Testes
• Readme com instruções claras de como a aplicação funciona, e como rodar localmente
• Hospedar em repositório publico (GitHub)
• Todas as documentações de projeto devem estar no repositório
Caso os requisitos técnicos obrigatórios não sejam minimamente atendidos, o teste será descartado.
```

> **NOTE:** EN-US was adopted as main language.
>
> Therefore the following translations were used:
>
> * `Transaction` for `Lançamentos`
> * `Consolidated Balance` or `Consolidation` for `Saldo Consolidado`


## Requirements

From _Context & Problem Statement_ the following requirements are inferred.

### Functional Requirements

**General**
* System must allow users to manage and visualize their daily cash flow through transactions and consolidated balances;
* User can register his banking transactions;
* User can see his Consolidated Balance daily;

**Banking Transactions**
* User can post single banking transactions to the system;
* A bank transaction has the following information
    - Unique identifier;
    - Type (Credit or Debit);
    - Description;
    - Value (currency by default assumed as BRL);
    - Date & time;

**Daily Consolidated Balance**
* User gets the consolidated balance for the current day;
* User gets consolidated balance for previous days;
* A concolidated balance must include
    - Unique identifier;
    - Date;
    - Final balance;
    - A list summarizing transactions with its Description, Value and Type;
* Concolidated balance's _Final balance_ is evaluated by the sum of all transactions of its date
    - Credit transactions have positive value, in terms of balance sum;
    - Debit transactions have negative value, in terms of balance sum;

### Non-Functional Requirements (NFRs)

**Data Integrity & Reliability**
* System must ensure financial data integrity (e.g., monetary values stored as cents to avoid floating-point issues);
* System must reliably persist transactions before any external communication;
* System must ensure reliable delivery of integration events, including retry mechanisms for failures;

**Consistency**
* System must support eventual consistency between distributed components;
* System must ensure consistency of consolidated balances based on transaction data;

**Performance**
* System should handle at least 5 requests per second;
* System requests should be processed within 200ms under normal conditions;
* System should optimize balance queries for fast retrieval;

**Scalability**
* System must support horizontal scalability;
* Services should be stateless to allow scaling and distribution;

**Resilience & Availability**
* System must ensure high availability and avoid single points of failure;
* Failures in one component (e.g., consolidation) must not impact critical operations (e.g., transaction recording);
* System must support retry mechanisms for transient failures;

**Maintainability**
* Codebase must be modular and easy to evolve;
* Architecture must support future feature expansion and scaling;
* System must be version-controlled;
* Automated tests should be included to validate critical flows;

**Observability**
* System must provide logging for debugging and monitoring;
* System should support request tracing (e.g., correlation IDs);

**Security**
* System must ensure secure access through authentication and authorization;
* Access control should enforce different permission levels for read and write operations;
* System data must be protected from unauthorized access;

**Time Constraint (Challenge Context)**
* The solution must balance completeness and simplicity to be delivered within the defined time window;
* Any simplifications must be explicitly documented and justified;

---


## Capability Map

* Finance Management
    - Transaction Control
        - Record Transaction
    - Balance Consolidation
        - Calculate Daily Balance
        - Retrieve Daily Balance

> **TODO:** Insert Capability Map diagram.

From these capabilities, we can identify different data access patterns:
- Transaction Management -> write-heavy (ingestion and processing);
- Balance Management -> read-heavy (projection and aggregation);

## Technical Approach

The system is designed to balance simplicity and scalability, while ensuring modularity, maintainability, and evolution over time.
It supports horizontal scalability and high availability by avoiding single points of failure and decoupling critical components.
To achieve this, the following architectural approaches and patterns were applied.

### Domain Driven Design (DDD)

Business capabilities are translated into technical domains using a DDD-inspired approach.

Two main domains are identified:
* Transaction Management;
* Balance Consolidation Management;

These domains are logically separated and can evolve independently.

### Architecture Style

The system follows a microservices-based architecture, separating core domains into independent services:
- transaction-service → responsible for transaction ingestion and processing (write model);
- consolidation-service → responsible for balance aggregation and query operations (read model);

This separation ensures that transaction ingestion remains available even if consolidation processes are temporarily unavailable.

### Read/Write Responsibility Separation

The system applies a logical separation between write and read responsibilities:
* The transaction-service acts as the source of truth, handling all transaction write operations;
* The consolidation-service maintains a read-optimized view for balance queries;

This separation allows:
* Independent scaling of read and write workloads;
* Optimized query performance through pre-processed data (snapshots);
* Reduced coupling between transaction processing and reporting concerns;

This approach is inspired by CQRS principles, but implemented in a simplified and pragmatic way.

### Event-Driven Architecture (EDA)

An event-driven approach is used to decouple transaction processing from balance calculation.

When a transaction is recorded, a domain event is generated and delivered to the consolidation service.

To ensure reliability, a transactional outbox mechanism is applied:
* Events are persisted before being sent;
* Delivery is attempted via HTTP-based webhook;
* Failed deliveries are retried asynchronously;

This approach enables eventual consistency between services while maintaining system resilience without introducing the complexity of a message broker.

### Scope Simplifications

To fit the time constraints of the challenge, the following simplifications were applied:
* Single user context (no multi-tenancy);
* Backend-only implementation (no frontend);
* Simplified authentication mechanism (mocked JWT-based approach);

These decisions reduce implementation complexity while preserving the architectural structure for future evolution.

### Architectural Trade-offs

The chosen architecture introduces additional complexity compared to a monolithic approach, particularly around service communication and eventual consistency.
However, it provides better isolation, scalability, and resilience, especially ensuring that transaction ingestion is not impacted by failures in balance consolidation and vice-versa.


## Solution Base Design

The System Design is split into 2 design for didactic purposes.
* Solution Base Design (the base idea)
    - Presents the system design without considering technologies and implementations yet;
* System Design (the real TO BE)
    - Presents the system design with technologies and implementations considered;

> **TODO:** Insert C1 and C2 diagrams.

To check the System Design see the section _System Design - Architecture TO BE_.

---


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

> **NOTE:** A message broker (e.g., Kafka, RabbitMQ) would be more robust, but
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


## System Design - Architecture TO BE

Considering the requirements, technical decisions and choosed technologies so far,
here goes the updated C4 Level 2 Diagram:

> **TODO:** Insert Sys Design diagram.

---

## ADRs

## Architecture Decision Records (ADRs)

### ADR-001: Use Microservices Architecture

**Why:** Ensure separation between transaction processing (write) and balance queries (read), allowing independent scaling and preventing consolidation failures from impacting transaction ingestion
**Trade-off:** Increased complexity in communication, deployment, and data consistency (eventual consistency)

### ADR-002: Use Event-Driven Communication (HTTP-based)

**Why:** Decouple services and allow asynchronous processing of balance updates
**Trade-off:** Requires handling delivery failures and introduces eventual consistency

### ADR-003: Use Transactional Outbox Pattern (Simplified)

**Why:** Ensure reliable event delivery by persisting events before attempting communication
**Trade-off:** Additional persistence layer and retry logic complexity

### ADR-004: Apply Read/Write Responsibility Separation (CQRS-inspired)

**Why:** Optimize performance by separating write operations (transactions) from read operations (consolidated balances)
**Trade-off:** Data duplication and eventual consistency between services

### ADR-005: Use Snapshot-Based Read Model

**Why:** Enable efficient balance queries without recalculating from all transactions
**Trade-off:** Requires synchronization logic and introduces data duplication

### ADR-006: Use Hybrid Consolidation Strategy

**Why:** Combine real-time accuracy (current day) with high-performance queries (historical data via pre-computation and caching)
**Trade-off:** Increased complexity due to dual processing paths

### ADR-007: Ensure Idempotent Event Processing

**Why:** Prevent inconsistencies caused by duplicated event deliveries (e.g., retries)
**Trade-off:** Additional logic required for upsert and deduplication

### ADR-008: Use Layered + Hexagonal Architecture

**Why:** Improve maintainability, testability, and separation of concerns
**Trade-off:** Additional structural complexity compared to simpler designs

### ADR-009: Use Simplified Infrastructure (Docker Compose)

**Why:** Enable fast local setup and delivery within the challenge time constraints
**Trade-off:** Does not fully support production-grade scalability, failover, and orchestration

### ADR-010: Design for Kubernetes-Oriented Deployment (Future)

**Why:** Ensure the system can support high availability, scaling, and resilience in a production environment
**Trade-off:** Not fully implemented due to time constraints

### ADR-011: Use Simplified Authentication (Mocked JWT)

**Why:** Provide basic security structure while reducing implementation complexity
**Trade-off:** Not production-ready; Will require integration with a real IAM solution

### ADR-012: Prioritize End-to-End Testing for Critical Flow

**Why:** Validate the complete business flow within limited time
**Trade-off:** Reduced coverage at unit and integration levels

---

## Final Notes

The architecture was designed to balance simplicity and scalability.

Although the problem domain is relatively simple, a microservices approach was chosen to:
- Ensure isolation between transaction processing and balance consolidation
- Guarantee that transaction ingestion remains available even if consolidation fails
- Demonstrate event-driven integration patterns

To reduce complexity:
- HTTP-based communication was used instead of a message broker
- A simplified transactional outbox pattern ensures reliability
- Authentication is mocked but structurally aligned with real-world solutions

This approach provides a solid foundation that can evolve into a more robust distributed system if required.

For the context of this test, there is a bigger focus at the technical aspects
than at feature/product ones (e.g. we could have explored more about data and format
of the reports returned);

## Desired and Recommended

Not included due to shorter time-frame, but highly recommended.

**Documentation**
* Complete C4 diagrams (specially levels 3 and 4)
* API Contracts (pre-defined OpenAPI 3.0)
* Data Model (ERD)
* Testing Strategy
* Production Deploy details and costs

**Technical**
* CI;
* Banking transaction deletion;
* Banking transaction batch operations;
* Integration and Load Tests;
* Data CQRS at consolidation-service
    - Closed days consolidated are pre-generated (e.g. every midnight) and peristed at MongoDB,
    later its reading is just retrieve the document without any processing;
* Usage of a Message Broker (or Log Stream) for events;
* Decoupled event logging database
    - Simplified: Async logging service also reading events and storing then at MongoDB;
    - Advanced: OpenTelemetry integration;
* Libs and Docker Images review (search for vulnerabilities and updates);

**Coding/Implementation**
* Better/improved architecture and patterns;
* Better data/request validation;
* Better errors/exception handling;
* Database migrations (e.g. liquibase);

## Upgrades to a _Very High Scalability Level_

* Transaction service with full CRUD endpoints;
* Frontend;
* Service level CQRS
    - Split services between API and worker;
* Improved observability with OTEL integration and Tracing;
* Decoupled memory cache (e.g. Redis);
* Kubernetes as container orchestrator;
* Transaction auditing through events recording
    - Basic: Async-logging of events at MongoDB;
    - Advanced: Event Sourcing through Kafka;
* Multi tenancy & multi-users;
* Transaction Idempotency;
