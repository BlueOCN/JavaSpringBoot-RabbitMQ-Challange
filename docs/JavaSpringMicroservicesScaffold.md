# Distributed Modular Monolith Project Structure

This document describes the **distributed modular monolith** architecture reflected in the given project structure. Each file and directory is explained in relation to modular monolith principles and best practices.

---

# Principles

1. **Single Deployable Unit**  
   - All modules packaged together but logically separated.

2. **High Cohesion, Low Coupling**  
   - Each module encapsulates its domain logic, persistence, and API.

3. **Explicit Boundaries**  
   - Clear separation between domain, application, and infrastructure layers.

4. **Shared Kernel**  
   - Common utilities and configurations in `shared/`.

5. **Event-Driven Communication**  
   - Domain events (`UserRegistered`, `OrderCreated`, `InventoryUpdated`) enable decoupled interactions.

6. **Consistency Across Modules**  
   - Uniform structure (domain, application, infrastructure) ensures scalability and maintainability.

---

## Project structure

modular-monolith/
- pom.xml
- docs/
  - README.md
- src/
  - main/
    - java/com/example/app/
      - Application.java
      - shared/
        - config/
        - domain/
          - exception/
        - infrastructure/
          - config/
            - SecurityConfig.java
            - WebConfig.java
          - exception/
        - utils/
      - modules/
        - user/
          - domain/
            - model/
              - User.java
            - repository/
              - UserRepository.java
            - events/
              - UserRegistered.java
            - exception/
          - application/
            - listeners/
              - UserEventHandler.java
            - commands/
              - CreateUserCommand.java
              - UpdateUserEmailCommand.java
            - facade/
              - UserServiceFacade.java
              - UserServiceFacadeImpl.java
            - service/
              - UserService.java
              - UserServiceImpl.java
            - config/
          - infrastructure/
            - persistence/
              - SpringDataUserRepository.java
              - SpringDataUserRepositoryImpl.java
            - api/
              - dto/
                - UserDTO.java
              - mapper/
                - UserMapper.java
              - UserRestController.java
            - config/
            - exception/
        - order/
          - domain/
            - model/
              - Order.java
            - repository/
              - OrderRepository.java
            - events/
              - OrderCreated.java
            - exception/
          - application/
            - listeners/
              - OrderEventHandler.java
            - commands/
              - CreateOrderCommand.java
              - UpdateOrderStatusCommand.java
            - facade/
              - OrderServiceFacade.java
              - OrderServiceFacadeImpl.java
            - service/
              - OrderService.java
              - OrderServiceImpl.java
            - config/
          - infrastructure/
            - persistence/
              - SpringDataOrderRepository.java
              - SpringDataOrderRepositoryImpl.java
            - api/
              - dto/
                - OrderDTO.java
              - mapper/
                - OrderMapper.java
              - OrderRestController.java
            - config/
            - exception/
        - inventory/
          - domain/
            - model/
              - Inventory.java
            - repository/
              - InventoryRepository.java
            - events/
              - InventoryUpdated.java
            - exception/
          - application/
            - listeners/
              - InventoryEventHandler.java
            - commands/
              - CreateInventoryCommand.java
              - UpdateInventoryQuantityCommand.java
            - facade/
              - InventoryServiceFacade.java
              - InventoryServiceFacadeImpl.java
            - service/
              - InventoryService.java
              - InventoryServiceImpl.java
            - config/
          - infrastructure/
            - persistence/
              - SpringDataInventoryRepository.java
              - SpringDataInventoryRepositoryImpl.java
            - api/
              - dto/
                - InventoryDTO.java
              - mapper/
                - InventoryMapper.java
              - InventoryRestController.java
            - config/
            - exception/
    - resources/
      - application.yml
      - common-config.yml
      - db/migration/
  - test/
    - java/com/example/app/modules/
      - user/
      - order/
      - inventory/

---

## Root Level

- **pom.xml**
  - Maven build descriptor.
  - Defines dependencies, plugins, and build lifecycle.
  - Centralized configuration ensures consistency across modules while maintaining modular boundaries.

- **docs/**
  - Documentation directory.
  - **README.md**: Provides architectural overview, usage instructions, and developer guidelines.
  - Supports the principle of **explicit knowledge sharing** in modular monoliths.

---

## Source Code (`src/main/java/com/example/app/`)

### Application Entry Point
- **Application.java**
  - Spring Boot main class.
  - Bootstraps the application and wires modules together.
  - Reflects the **single deployable unit** principle of modular monoliths.

---

### Shared Layer (`shared/`)
Provides cross-cutting concerns and reusable components.

- **config/**
  - Centralized configuration utilities.
  - Encourages consistency without breaking module independence.

- **domain/exception/**
  - Shared exception hierarchy.
  - Promotes **uniform error handling** across modules.

- **infrastructure/config/**
  - **SecurityConfig.java**: Defines authentication/authorization.
  - **WebConfig.java**: Configures web layer (CORS, interceptors).
  - Shared infrastructure ensures **common policies** across modules.

- **infrastructure/exception/**
  - Infrastructure-level exception handling (e.g., REST error responses).

- **utils/**
  - Shared utility classes.
  - Avoids duplication while respecting modular boundaries.

---

### Modules (`modules/`)
Each business capability is encapsulated in its own module. This enforces **high cohesion within modules** and **loose coupling between modules**.

#### User Module (`user/`)
Handles user management.

- **domain/**
  - **model/User.java**: Aggregate root representing a user.
  - **repository/UserRepository.java**: Abstraction for persistence.
  - **events/UserRegistered.java**: Domain event for user lifecycle.
  - **exception/**: Domain-specific exceptions.

- **application/**
  - **listeners/UserEventHandler.java**: Handles domain events.
  - **commands/**: Encapsulates use cases (`CreateUserCommand`, `UpdateUserEmailCommand`).
  - **facade/**: Provides simplified API (`UserServiceFacade`, `UserServiceFacadeImpl`).
  - **service/**: Business logic (`UserService`, `UserServiceImpl`).
  - **config/**: Module-specific configuration.

- **infrastructure/**
  - **persistence/**: Implements repository with Spring Data.
  - **api/**: REST layer.
    - **dto/UserDTO.java**: Data transfer object.
    - **mapper/UserMapper.java**: Maps between domain and DTO.
    - **UserRestController.java**: Exposes endpoints.
  - **config/**: Infrastructure-specific configuration.
  - **exception/**: API/infrastructure exception handling.

---

#### Order Module (`order/`)
Handles order management.

- **domain/**
  - **model/Order.java**: Aggregate root.
  - **repository/OrderRepository.java**: Persistence abstraction.
  - **events/OrderCreated.java**: Domain event.
  - **exception/**: Domain-specific exceptions.

- **application/**
  - **listeners/OrderEventHandler.java**
  - **commands/**: Use cases (`CreateOrderCommand`, `UpdateOrderStatusCommand`).
  - **facade/**: Simplified API (`OrderServiceFacade`, `OrderServiceFacadeImpl`).
  - **service/**: Business logic (`OrderService`, `OrderServiceImpl`).
  - **config/**: Module configuration.

- **infrastructure/**
  - **persistence/**: Repository implementations.
  - **api/**: REST layer (`OrderDTO`, `OrderMapper`, `OrderRestController`).
  - **config/**: Infrastructure configuration.
  - **exception/**: Error handling.

---

#### Inventory Module (`inventory/`)
Handles inventory management.

- **domain/**
  - **model/Inventory.java**: Aggregate root.
  - **repository/InventoryRepository.java**
  - **events/InventoryUpdated.java**
  - **exception/**

- **application/**
  - **listeners/InventoryEventHandler.java**
  - **commands/**: Use cases (`CreateInventoryCommand`, `UpdateInventoryQuantityCommand`).
  - **facade/**: Simplified API (`InventoryServiceFacade`, `InventoryServiceFacadeImpl`).
  - **service/**: Business logic (`InventoryService`, `InventoryServiceImpl`).
  - **config/**

- **infrastructure/**
  - **persistence/**: Repository implementations.
  - **api/**: REST layer (`InventoryDTO`, `InventoryMapper`, `InventoryRestController`).
  - **config/**
  - **exception/**

---

## Resources (`src/main/resources/`)

- **application.yml**
  - Central application configuration.
  - Defines environment-specific properties.

- **common-config.yml**
  - Shared configuration across modules.

- **db/migration/**
  - Database migration scripts (Flyway/Liquibase).
  - Ensures **consistent schema evolution** across deployments.

---

## Tests (`src/test/java/com/example/app/modules/`)

- **user/**, **order/**, **inventory/**
  - Module-specific test suites.
  - Reinforces **modular isolation** by testing each module independently.

---
