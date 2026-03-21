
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
> * `Banking Transaction` for `Lançamentos`
> * `Consolidated Balance` for `Saldo Consolidado`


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

* System must make sure Values (money values) are stored as cents, to avoid floating-point issues;
* System receives and stores all banking transactions safelly and reliably with their information as previous mentioned;

**Time Window Efficiency** _(Meta requirement about the challenge itself)_
* Assure the challange is delivered with quality within the delivery window;
    - Simplifications may be considered, but always recorded and justified;

**Scalability & Performance**
* System should handle at least 5 requests/sec;
* System requests must be processed within 200ms;

**Resilience & High Availability**
* System must ensure high availability with redundancy;
* System must ensure failover strategy;

**Maintainability**
* Code must be modular and easy to evolve;
* Architecture must support feature growth;
* Version control required;
* Unit tests required;

**Observability**
* System logging;

**Security**
* All data must be safe, isolated interms of infra, protected by firewall, accessible by trusted components;
* Authentication & Authorization for system usage;

---


## Capability Map

* Finance Management
    - Transaction Control
        - Record Transaction
    - Balance Consolidation
        - Calculate Daily Balance
        - Retrieve Daily Balance

> **TODO:** Insert Capability Map diagram.


## Technical Approach

The system is design to provide modularity, easy to scale, maintain and evolve.

It is also designed to support horizontal scalability and high availability,
avoiding single points of failure.

To achieve this, the following methods and patterns were applied.

### Domain Driven Design (DDD)

To translate business capabilities into technical components DDD will be applied.

The main DDD statement is: to split the system into business-domain components.

Two main domains are identified:
* Transaction Management;
* Balance & Consolidation Management;

These domains are logically separated and can evolve independently.
For this project, they will be implemented as modular components.

### Event-Driven Architecture (EDA)

To improve system integration, but also decoupling it withouth generating bottlenecks,
A very simplified EDA will be applied.
Specifically to decouple transaction processing from balance calculation.

When a transaction is recorded, a domain event will be generated and used to trigger
balance consolidation updates.

### Single Tenancy, Single User & Backend Only

Considering fit into the time frame, the system will be designed for a single user
context and without frontend to simplify the scope.


## Solution Base Design

The System Design is split into 2 design for didactic purposes.
* Solution Base Design (the base idea)
    - Presents the system design without considering technologies and implementations yet;
* System Design (the real TO BE)
    - Presents the system design with technologies and implementations considered;

> **TODO:** Insert C1 and C2 diagrams.

> **NOTE:** Please be aware the diagrams so far are presenting the domains,
> no assumption or decision about infrastructure (Monolith vs Microservices) yet,
> only highlighting the different domains identified and its own isolated datasets.

To check the System Design see the section _System Design - Architecture TO BE_.

---


## Technologies & Implementation

### Simplified Microservices Approach

Transaction service should not be unavailable if Consolidation fails, therefore
they must be different services with independent deploy: microservices.
This introduces additional complexity in deployment and communication, but is
justified by the need for service isolation and availability.

With this consideration, the capabilities are mapped into microservices as bellow:
* Transaction Control
    - Mapped into a `transaction-service`;
* Balance Consolidation
    - Mapped into a `consolidation-service`;

Also, each service owns its data, ensuring loose coupling and independent evolution.

### Simplified Notification Mechanism

"In-DB Notification + Basic Periodic Retry".
This ensures decoupled and resilient integration without increasing too much the
complexity to still well fit the time frame. Also mitigates the communication
complexity increased by the previous microservice decision.

> **NOTE:** A message broker would be a great solution here,
> but it was simplified to speed-up delivery.

This transactional notification mechanism is:
1. When a transaction is recorded, an event is persisted in a _Notification_ table (as pending);
2. The system attempts to deliver the event via webhook, using status to control state;
3. Failed deliveries remain pending and are retried asynchronously, to assure resilience;
4. Successfull deliveries are updated to sent at the _Notification_ table, avoind duplicates and inconsistencies;
5. After a max retry time pending deliveries will be moved to failed state to avoid infinite loops;

> **NOTE:** Exponential backoff would be the better then fixed periodically + max time,
> but it was simplified to speed-up delivery.

### Initially Desired Infrastructure

Failover, High Availabilty and Scalabilty would be achieved by the usage of Docker
as container provider and Kubernetes as container orchestrator according to the
strategies ahead:

**Failover Strategy**
* What
    - Periodic health checks;
    - Unhealthy components are removed and replaced by new healthy ones;
* How
    - Kubernetes liveness and readiness probes;
    - Automatic pod restart on failure;

**High Availabilty & Scalabilty Strategy**
* What
    - Minimun of 2 healthy replicas;
    - Scale horizontally when necessary;
        - Horizontal Scale triggered by memory and CPU constraints;
* How
    - Multiple replicas managed via deployments;
    - Load balancing via services;

But due to the complexity and time frame of this challenge, a simplified approach
was choosed. Also, if considering the requirements must be strictly followed and
this is a test, they do not explicitly imply advanced infrastructure must be used,
therefore this movement could also be an over-engineering step.

However, the architecture is designed to be deployable in any container orchestrator,
such as Kubernetes, which can be brought as future evolution.

### Practical Implemented Infrastructure

The implementation focused at local deployment, as explained at previous topic.

It uses Docker as container provider and Docker Compose as a simplified/demo
container orchtestrator.

As good practice, Docker build was implemented by a Containerfile to decouple it
from Docker, and split in 2 stages: one for building and another for running.

The structure is within a single Git repository (mono-repo) for the scope of test
and documentation. But ideally each service must have its own repository, and
optionally (recommended for the most complex deployments) a _project DevOps repository_
should be used as well.
And due to local deployment focus, no CD will be implemented.

### Coding & Frameworks

Java 21 with Spring Boot 3, due to be a realiable and scalable set for this scenario,
and also the expertise programing language.

As code architecture (project structure), Clean Arch (_dependency rule_) and Hexagonal
(_ports and adapters_) principles were used, but also aiming to keep a lean structure.

> **TODO:** Usage of in-memory caching for APIs (implement and explain);

### Tech Stack

| Category       | Item                    | Technology / Tool / Pattern                            |
| -------------- | ----------------------- | ------------------------------------------------------ |
| Architecture   | Architecture Styles     | Layered, Microservices                                 |
| Application    | Backend Framework       | Java 21 + SpringBoot 3                                 |
| Communication  | API Interface           | HTTP + REST                                            |
| Communication  | Integration             | REST Webhook, Sync & Async Notifications               |
| Communication  | Auth Patterns           | JWT, Spring Security                                   |
| Persistence    | SQL Database            | Postgres 16                                            |
| Infrastructure | Container Provider      | Docker                                                 |
| Infrastructure | Container Orchestrator  | Docker Compose                                         |
| Infrastructure | Deploy Target           | Local only                                             |
| Infrastructure | Repository              | GitHub, Mono-Repo                                      |


## System Design - Architecture TO BE

Now considering the requirements, specially the NFR ones, and also aiming to decouple
the software to achieve the bonus requirement:

> **Bonus Requirement:**
>
> ```
> O serviço de controle de lançamento não deve ficar indisponível se o sistema de consolidado diário cair.
> ```

And considering the choosed technologies as well, here goes the updated C4 Level 2 Diagram:

> **TODO:** Insert Sys Design diagram.


## ADRs

TODO


## Final Notes

* For the context of the test, there is a bigger focus at the technical aspects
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
