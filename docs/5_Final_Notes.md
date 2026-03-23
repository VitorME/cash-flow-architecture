[← back to main doc](./Architecture.md)

# _Cash Flow's Architecture_ <br> **Final Notes**

The architecture was designed to balance simplicity and scalability within the constraints of the challenge.

Although the problem domain is relatively simple, a microservices approach was intentionally chosen to:

- Ensure isolation between transaction processing and balance consolidation;
- Guarantee that transaction ingestion remains available even if consolidation fails;
- Enable an event-driven integration model between components;

The solution focuses on delivering a solid architectural foundation, prioritizing system design, modularity, and evolution capability, while keeping the functional scope intentionally minimal.

It is structured to evolve naturally into a more robust distributed system as requirements grow.

It successfully implements the core business flow, covering the main functional and non-functional requirements, including performance, reliability, and basic testing.
The solution is suitable for low to moderate scale scenarios and provides a solid architectural foundation for future evolution into a more scalable and robust distributed system.

## Known Limitations & Simplifications

Due to time constraints and scope optimization, the following simplifications were applied:

**Architecture & Integration**
* HTTP-based communication used instead of a message broker (e.g. Kafka, RabbitMQ);
* No circuit breaker or advanced resilience patterns;
* Eventual consistency model without distributed transaction management;

**Security**
* Simplified (mocked) JWT authentication;
* No integration with a real IAM provider;

**Observability**
* No distributed tracing (e.g. OpenTelemetry);
* Logging limited to application and request-level logs;

**Data & Persistence**
* No schema versioning or database migration strategy (e.g. Liquibase/Flyway);
* No event schema versioning;
* No dedicated auditing or event history storage;

**Testing**
* Limited unit test coverage;
* End-to-end testing prioritized over full test pyramid;
* No load or stress testing;

**Documentation**
* API contracts (e.g. OpenAPI 3.0) not formally defined;
* No detailed data model documentation (ERD);
* Limited documentation of testing strategy and production deployment considerations;

**Implementation**
* Limited model and request validation;
* Basic error and exception handling;

These limitations were consciously accepted to ensure delivery within the challenge timeframe while maintaining a solid architectural foundation.

## Possible Future Improvements

The current solution provides a solid foundation and can be evolved in multiple
directions depending on business needs.

### Architecture & Scalability

* Replace HTTP-based integration with a message broker or event streaming platform;
* Introduce service-level CQRS (separate API and worker components);
* Adopt Kubernetes for orchestration, scaling, and resilience;
* Introduce distributed caching (e.g. Redis);
* Implement circuit breakers and resilience patterns;

### Observability

* Introduce distributed tracing (e.g. OpenTelemetry);
* Centralized logging and monitoring;
* Improve metrics and alerting;

### Data & Processing

* Introduce database migration/versioning strategy;
* Add event schema versioning;
* Implement full auditing and event history;
* Optimize consolidation storage (e.g. document-based read model);

### Security

* Integrate with a real IAM solution (e.g. Keycloak);
* Strengthen authentication and authorization policies;
* Firewall (e.g. WAF) and VPC boundaries;

### Testing

* Expand unit and integration test coverage;
* Introduce contract testing between services;
* Add load and performance testing;

### Functional Enhancements

* Full transaction lifecycle (update/delete);
* Batch transaction operations;
* Multi-user and multi-tenancy support;
* Frontend application for user interaction;

These improvements can be incrementally applied as the system evolves in scale and complexity.
