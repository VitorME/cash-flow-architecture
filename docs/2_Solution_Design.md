[← back to main doc](./Architecture.md)

# _Cash Flow's Architecture_ <br> **Solution Design**

## Capability Map

* Finance Management
    - Transaction Control
        - Record Transaction
    - Balance Consolidation
        - Calculate Daily Balance
        - Retrieve Daily Balance

![Arch_TO_BE](./assets/Capability_Map.png)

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


## High-Level Architecture (C4)

The System Design is split into 2 design for didactic purposes.
* Solution's High-Level Architecture (the base idea)
    - Presents the system design without considering technologies and implementations yet;
* System's Architecture TO BE (the real target)
    - Presents the system design with technologies and implementations considered;

![Arch_TO_BE](./assets/Solution_C4_L1.png)

![Arch_TO_BE](./assets/Solution_C4_L2.png)

To check the System Design see the section _System Design - Architecture TO BE_.
