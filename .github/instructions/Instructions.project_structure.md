---
description: This document serves as an **example template** for generating or reorganizing a project into a **distributed modular monolith**. It is designed for both **developers** and **AI copilots/agents** to use as a reference when scaffolding new projects or restructuring existing ones.
---

# Distributed Modular Monolith Project Structure

## Purpose

- Provide a **repeatable blueprint** for modular monolith projects.  
- Enable **AI-assisted generation** of project structures.  
- Ensure **scalability, maintainability, and clarity** across modules.  

---

# Principles

**Principle: Single Deployable Unit**  
- All modules packaged together but logically separated.  
- *AI cue:* Entry point is always `Application.java`.  

**Principle: High Cohesion, Low Coupling**  
- Each module encapsulates its domain logic, persistence, and API.  
- *Best practice:* Avoid cross-module dependencies except via events or facades.  

**Principle: Explicit Boundaries**  
- Clear separation between domain, application, and infrastructure layers.  
- *AI cue:* Look for `domain/`, `application/`, `infrastructure/` folders.  

**Principle: Shared Kernel**  
- Common utilities and configurations in `shared/`.  
- *Best practice:* Use only for cross-cutting concerns, not business logic.  

**Principle: Event-Driven Communication**  
- Domain events (`UserRegistered`, `OrderCreated`, `InventoryUpdated`) enable decoupled interactions.  
- *AI cue:* Events always live in `domain/events/`.  

**Principle: Consistency Across Modules**  
- Uniform structure (domain, application, infrastructure) ensures scalability and maintainability.  
- *Best practice:* Follow naming conventions for predictability.  

---

## Naming Conventions

- **Domain Events:** `<Entity><Action>.java` (e.g., `UserRegistered.java`)  
- **Commands:** `<Action><Entity>Command.java` (e.g., `CreateOrderCommand.java`)  
- **DTOs:** `<Entity>DTO.java`  
- **Repositories:** `<Entity>Repository.java` (interface), `SpringData<Entity>RepositoryImpl.java` (implementation)  
- **Facades:** `<Entity>ServiceFacade.java` and `<Entity>ServiceFacadeImpl.java`  

---

## Project Structure

modular-monolith/  
- **pom.xml** → *AI cue: root build descriptor*  
- **docs/** → *AI cue: documentation lives here*  
- **src/main/java/com/example/app/**  
  - **Application.java** → *AI cue: entrypoint*  
  - **shared/** → *AI cue: cross-cutting utilities*  
  - **modules/** → *AI cue: business capabilities (e.g., user, order, inventory)*  
- **src/main/resources/** → *AI cue: e.g. configs + migrations*  
- **src/test/java/com/example/app/modules/** → *AI cue: module-specific tests*  

---

### Shared Layer (`shared/`)

- **config/** → Centralized configuration utilities.  
- **domain/exception/** → Shared exception hierarchy.  
- **infrastructure/config/** → e.g. Security + web configs.  
- **infrastructure/exception/** → REST error handling.  
- **utils/** → Shared utility classes.  

*AI cue:* Use `shared/` only for cross-cutting concerns, not business logic.  

---

### Modules (`modules/`)

Each business capability is encapsulated in its own module.  
*AI cue:* Always structured as `domain/`, `application/`, `infrastructure/`.  

#### User Module Example (`user/`)

- **domain/** → `User.java`, `UserRepository.java`, `UserRegistered.java`  
- **application/** → Commands (`CreateUserCommand`), services (`UserServiceImpl`), facades (`UserServiceFacadeImpl`)  
- **infrastructure/** → Persistence (`SpringDataUserRepositoryImpl`), API (`UserRestController`)  

*AI cue:* User lifecycle events live in `domain/events/`.  

---

## Resources (`src/main/resources/`)

- **application.yml** → Central app config.  
- **common-config.yml** → Shared config across modules.  
- **db/migration/** → Database migration scripts.

---

## Tests (`src/test/java/com/example/app/modules/`)

- **user/**, **order/**, **inventory/** → Module-specific test suites.  
- *Best practice:* Reinforce modular isolation by testing each module independently.  

---

## Module Communication

- **Events:** Decoupled async communication (e.g., `OrderCreated`, `InventoryUpdated`).  
- **Facades:** Synchronous service calls (e.g., `UserServiceFacade`).  
- **REST APIs:** External exposure (e.g., `UserRestController`).  

---

## Testing Best Practices

- **Unit Tests:** Per module, focusing on domain logic.  
- **Integration Tests:** For persistence layer.  
- **Contract Tests:** For REST APIs.  

---

## Generation Recipe (Step‑by‑Step)
This recipe provides a repeatable checklist for generating or reorganizing a project using this structure.

1. Create Root Project
- Generate pom.xml with dependencies the given dependencies if applicable.
- Add docs/README.md with architectural overview.

2. Add Application Entry Point
- Create Application.java in src/main/java/com/example/app/ if applicable.
- Ensure it bootstraps Spring Boot if applicable.

3. Set Up Shared Layer
- Add shared/config/ for global configs.
- Add shared/domain/exception/ for common exceptions.
- Add shared/infrastructure/config/ for security/web configs.
- Add shared/utils/ for reusable helpers.

4. Generate Modules
- For each business capability (e.g., user, order, inventory):
- domain/ → models, repositories, events, exceptions.
- application/ → commands, services, facades, listeners.
- infrastructure/ → persistence, API (DTOs, mappers, controllers), configs, exceptions.

5. Configure Resources
- Add application.yml for environment configs.
- Add common-config.yml for shared settings.
- Add db/migration/ scripts for schema evolution.

6. Add Tests
- Create src/test/java/com/example/app/modules/ with module-specific test suites.
- Follow unit/integration/contract testing principles.