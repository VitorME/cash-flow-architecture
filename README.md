# _Solution Architecture and Software Implementation for_ <br> **Cash Flow System**

Solution and implementation for a daily cash flow system.

A lightweight microservices system to manage transactions and provide consolidated balance.
Built using **Java + Spring Boot**, following **Hexagonal Architecture**, **Event-Driven principles**, and a **CQRS-inspired approach**.

This project demonstrates:
- Separation of **write (transactions)** and **read (balance)** concerns
- **Event-driven communication** between microservices, through REST webhook
- **Snapshot-based read model** for fast balance queries
- **Retry mechanism** for reliable event delivery
- **End-to-End test script** to validate the full business flow

Please check the >> **[Architecture Documentation](./docs/Architecture.md)** <<
for more about the solution and system design.

### Quick Execution & Test

If in a hurry:

Run
```bash
docker compose up --build
```

Test (e2e)
```bash
sh ./scripts/e2e-tests.sh
```

To more about it check the following topics.


## Software Components

This repository is organized with _mono-repo_ pattern having 2 projects for each
of the software services:

- **transaction-service**
  - Handles transaction CRUD
  - Emits events (CREATED, UPDATED, DELETED)

- **consolidation-service**
  - Maintains transaction snapshot
  - Provides consolidated balance (real-time aggregation and past pre-computing)

**Main Flow:**
```text
Client → transaction-service → event → consolidation-service → balance
```

## Requirements

Make sure you have installed (for running):
- **Docker** (>= 20.x)
- **Docker Compose** (>= 2.x)
- **bash**
- **jq** (for JSON parsing in test script)

Optional (for local development):
- Java 21
- Gradle


## How to Run

From the project root:

```bash
docker compose up --build
```

This will start:

* transaction-service → [http://localhost:8080](http://localhost:8080) -- 
[Transaction Swagger UI](http://localhost:8080/swagger-ui/index.html)
* consolidation-service → [http://localhost:8081](http://localhost:8081) --
[Consolidation Swagger UI](http://localhost:8080/swagger-ui/index.html)
* PostgreSQL databases (one per service)

> **Insight:** You can use Swagger UI to easily test the software.
> It allows you to know and perform any request into the system.
> Please ignore the Actuator endpoints mapped by swagger (it is Spring's set for monitoring).

> **NOTE:** System is missing payload model validation.

**Attention:**
Authentication is mocked via a fake JWT handler.
You can use the mocked JWT token as bellow:

```
eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJzdWIiOiJleGFtcGxlIiwicm9sZXMiOlsiVFhOX1ZJRVdFUiIsIlRYTl9FRElUT1IiLCJEQ0JfVklFV0VSIl19.AftJJF7k6xbXmBz-Qi-VxI27vsrMT_hYKfgbWBWiKjE
```

To fully stop use:

```bash
docker compose down
```

## How to Test (E2E)

Run the integration script:

```bash
sh ./scripts/e2e-tests.sh
```

What it does:
* Creates multiple transactions
* Validates transaction persistence
* Verifies event propagation
* Checks final consolidated balance
* Asserts correctness of the full flow and basic performance

### Other Test Methods

Besides the `scripts/2e2-tests.sh` and Swagger UI you can also use `curl`.

After running the system:

```bash
curl -X POST http://localhost:8080/transactions \
  -H "Authorization: Bearer <token>" \
  -H "Content-Type: application/json" \
  -d '{
    "description": "test",
    "type": "CREDIT",
    "amount": 100
  }'
```

Then:

```bash
curl http://localhost:8081/consolidations\
  -H "Authorization: Bearer <token>"
```

## How to Build

To build make sure you have a Java 21 JDK installed.
Then, use Gradle wrapper at the desired service folder (transaction-service, consolidation-service):

```bash
./gradlew clean build
```

Local container building and running:

```bash
# transaction-service
docker build -f Containerfile -t cash-flow/transaction-service .
docker run -p 8080:8080 cash-flow/transaction-service

# consolidation-service
docker build -f Containerfile -t cash-flow/consolidation-service .
docker run -p 8081:8081 cash-flow/consolidation-service
```


## Final Note

This project is designed to demonstrate practical and testable system design with
minimal tooling, therefore some simplifications were applied.
Remember: check the **[Architecture Documentation](./docs/Architecture.md)**.
