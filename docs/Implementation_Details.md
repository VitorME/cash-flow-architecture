[← back to main doc](./Architecture.md)

# _Cash Flow's Architecture_ <br> **Java Implementation Details**

**Style:**
Microservices + Event-Driven Architecture (EDA) + CQRS-inspired.

**Goal:**
Manage financial transactions and provide consolidated balance calculation.

**Core Use Case** _(End-to-End Flow)_
1. Client sends transactions → transaction-service
2. transaction-service persists transaction
3. transaction-service emits event (CREATED/UPDATED/DELETED)
4. consolidation-service receives event
5. consolidation-service updates snapshot (read model)
6. Client queries consolidated balance → consolidation-service
7. consolidation-service returns consolidated balance → Client
    - If open (current day): Aggregates balance from transactions
    - If closed (past days): Returns from pre-computed table (and also in-memory cache)
8. (Daily, after midnight) consolidation-service pre-computes past day


## Services

### transaction-service

**Responsibilities:**

* CRUD operations for transactions
* Emit transaction events
* Source of truth (write model)

**Key Components:**

* `DefaultTransactionService`
* `TransactionSimpleEventService`
* `TransactionRepository`
* `TransactionEventRepository`
* `TransactionNotifier` (HTTP integration through webhook)

**Behavior:**

* On CREATE → persist + emit `CREATED` event
* On UPDATE → persist + emit `UPDATED` event
* On DELETE → delete + emit `DELETED` event

### consolidation-service

**Responsibilities:**

* Maintain transaction snapshot
* Provide consolidated balance (read model)
* Event consumer

**Key Components:**

* `DefaultConsolidationService`
* `TransactionSnapshotRepository`
* `TransactionSnapshotMapper`

**Behavior:**

* Receives events from transaction-service
* Updates snapshot table (upsert by `txId`)
* Computes balance using stored snapshots


## Architecture Style

### Hexagonal Architecture (Ports & Adapters)

**Structure:**

```text
core/
  model/
  port/
  service/

application/
  service/
  mapper/
  adapter/

infrastructure/
  persistence/
  web/
  config/
```

**Principles:**

* Domain isolated from infrastructure
* Application orchestrates data and business logic
* Ports define contracts
* Adapters implement external concerns
* Infrastructure implement internal resources/capabilities

### CQRS (Simplified)

| Aspect      | Implementation        |
| ----------- | --------------------- |
| Command     | transaction-service   |
| Query       | consolidation-service |
| Read Model  | TransactionSnapshot   |
| Write Model | Transaction           |

### Event-Driven Architecture

**Event Model:**

```text
TransactionEvent:
- id
- status (PENDING, SENT, FAILED, DEAD)
- type (CREATED, UPDATED, DELETED)
- txId
- payload (description, type, amount, sentAt)
```

**Flow:**

```text
transaction-service → HTTP notifier (webhook) → consolidation-service
```


## Data Architecture

### transaction-service DB

* Stores `TransactionEntity`
* Stores `TransactionEventEntity` (event outbox pattern)

### consolidation-service DB

* Stores `TransactionSnapshotEntity` (acts as read model)
* Stores `ConsolidationEntity` (pre-computed past/immutable data)


## Outbox Pattern (Simplified)

* Events stored before sending
* Retry mechanism implemented
* Allows simplified event mechanism without broker setup overhead

**Retry Mechanism**

* Scheduled job (Spring's `@Scheduled`)
* Processes `PENDING` events
* Moves to:
  * `SENT` (success)
  * `FAILED` (timeout or error)


## Security Implementation

* Custom filter-based authentication (`FakeJwtAuthHandler`)
* Role extraction from JWT
* Role validation for secured endpoints
  * `TXN_VIEWER` role for transaction read-only operations
  * `TXN_EDITOR` role for transaction write operations
  * `DCB_VIEWER` role for consolidation read-only operations
* Public endpoints:
  * `/actuator/health`
  * `/swagger-ui/**`

> **NOTE:** Authentication is mocked, but integrated,
> due to time optimization.


## Infrastructure

### Containerization

* Multi-stage Docker build
* Base image: `eclipse-temurin:21-jre`
* Healthcheck via `/actuator/health`

### Docker Compose Orchestration

**Services:**
* transaction-service
* consolidation-service
* postgres (one per service)

**Networking:**
* Shared bridge network

**Volumes:**
* For database persistence only


## Testing Strategy

### Unit Tests

* Service focus (`DefaultTransactionService`, `TransactionSimpleEventService`)
* Including Mappers and business logic

### Integration Tests

* Service + repository interaction
* Event processing logic

> **NOTE:** Implementation accomplished by E2E,
>  due to time optimization.

### End-to-End Tests (E2E)

**Tool:** Bash script (`/scripts/integration-tests.sh`)

**Covers:**

```text
POST /transactions
→ event propagation
→ consolidation update
→ performance metrics: 5 requests/second, process within 200ms
GET /transactions
→ transactions proper retrieval
GET /consolidations
→ aggregation and return of daily consolidated balance so far
```

**Validations:**

* Total transaction sum
* Final consolidated balance
* Performance (≤ 2 seconds for batch of 10)

**Additional Features:**

* Dynamic data generation
* Domain-aware sum (DEBIT vs CREDIT)

## Final Consideration

This system demonstrates:

* Clean microservices architecture
* Event-driven communication
* CQRS separation
* Realistic resilience patterns (retry, outbox)
* Essential E2E validation with minimal tooling
