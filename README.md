# Ride-Sharing Dispatcher API

A production-quality Spring Boot REST API modeling a ride-sharing platform.
Built as a portfolio project to demonstrate backend engineering fundamentals.

## Tech Stack
- **Java 21** + **Spring Boot 3**
- **Spring Data JPA** + **PostgreSQL** (production) / H2 (local)
- **Spring Data Cassandra** (migration branch)
- **Docker** + **Docker Compose**
- **AWS ECS Fargate** + **RDS** + **ECR** (deployment)
- **JUnit 5** + **Mockito** (testing)

## Architecture
```
Controller -> Service -> Repository -> Database
                |
          AsyncDispatchService (CompletableFuture)
                |
          DispatchCoordinator (BlockingQueue + ExecutorService)
                |
          DispatchStrategy (Strategy Pattern: Nearest / HighestRated)
```

## Key Concepts Demonstrated
- OOP: Inheritance (User -> Driver/Rider), Polymorphism (DispatchStrategy),
  Encapsulation, Abstraction
- Design Patterns: Strategy, Builder, Factory via Spring DI
- Concurrency: CompletableFuture, ExecutorService, BlockingQueue, volatile
- JPA: Entity relationships, LAZY loading, custom JPQL queries
- Exception handling: Global @RestControllerAdvice
- Cassandra: Denormalized data modeling, partition keys, multi-layer caching

## Running Locally
```bash
# Start app + PostgreSQL with Docker Compose
docker compose up --build

# App runs at http://localhost:8080
# H2 console at http://localhost:8080/h2-console (local profile only)
```

## Running Tests
```bash
./mvnw test
```

## Branches
- `main` — Spring Boot + PostgreSQL (JPA)
- `feature/cassandra-migration` — Migrated to Cassandra with dual-write strategy

