# OrderFlow Inventory Service

The Inventory Service owns product stock and reservations for OrderFlow. It consumes `OrderCreated`, atomically reserves all requested lines or none, and publishes an inventory outcome through a transactional outbox.

## Planned stack

- Java 21 and Spring Boot 3
- PostgreSQL owned by this service
- Apache Kafka for versioned business events
- Maven

## Development status

The first vertical slice is being implemented on `feature/orderflow-mvp`: product and stock reads, stock replenishment, all-or-nothing reservation handling, duplicate-event protection, and outcome publication through a transactional outbox.

## Local run

The service expects PostgreSQL on `localhost:5434` and Kafka on `localhost:9092`. Seeded sample products are loaded by Flyway. A shared Compose environment is maintained in the `orderflow-platform` repository.

```powershell
mvn test
mvn spring-boot:run
```

Read stock at `GET http://localhost:8082/api/v1/inventory` and products at `GET http://localhost:8082/api/v1/products`.

See the OrderFlow project board: https://github.com/users/bhokarerahul72/projects/1
