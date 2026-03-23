[← back to main doc](./Architecture.md)

# _Cash Flow's Architecture_ <br> **Architecture Decision Records**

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

**Why:** Prevent inconsistencies caused by duplicated event deliveries (e.g. retries)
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
