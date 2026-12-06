# OrderFlow Inventory Service

The Inventory Service owns product stock and reservations for OrderFlow. It consumes `OrderCreated`, atomically reserves all requested lines or none, and publishes an inventory outcome through a transactional outbox.

## Planned stack

- Java 21 and Spring Boot 3
- PostgreSQL owned by this service
- Apache Kafka for versioned business events
- Maven

## Development status

Repository bootstrap. Implementation is planned on `feature/orderflow-mvp` after the default branch is initialized.

See the OrderFlow project board: https://github.com/users/bhokarerahul72/projects/1
