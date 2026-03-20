# Order Notification System - Microservices Project

## Problem Statement

**Scenario: E-Commerce Order Notification System**

You're building a simple e-commerce prototype with the following requirement:
- When a new order is placed, the system should send a message to RabbitMQ
- A separate consumer service should listen to that queue
- The consumer should log the order details

The challenge is to implement a reliable, asynchronous order processing system using message queuing.

---

## Solution Overview

This project implements an **event-driven microservices architecture** using **Spring Boot** and **RabbitMQ**. The solution decouples order placement from order processing, allowing the system to handle orders asynchronously and scale independently.

### Architecture Pattern

The solution follows the **Publish-Subscribe** pattern with message queuing:
1. **Producer**: REST API receives order requests and publishes them to RabbitMQ
2. **Message Broker**: RabbitMQ stores and routes messages
3. **Consumer**: Separate service listens to the queue and processes orders

---

## Key Components & Classes

### 1. **Domain Layer** - Order Model
**File**: [src/main/java/com/blueocn/microservices/modules/order/domain/Order.java](../src/main/java/com/blueocn/microservices/modules/order/domain/Order.java)

```java
public class Order {
    private String id;
    private String product;
    private int quantity;
    private double price;
}
```

The `Order` class is a simple POJO (Plain Old Java Object) that represents an order with the following properties:
- **id**: Unique order identifier
- **product**: Product name
- **quantity**: Number of items
- **price**: Total price

This entity is serialized to JSON and transmitted through RabbitMQ.

### 2. **Application Layer** - Order Service
**File**: [src/main/java/com/blueocn/microservices/modules/order/application/OrderService.java](../src/main/java/com/blueocn/microservices/modules/order/application/OrderService.java)

```java
@Service
public class OrderService {
    private final AmqpTemplate amqpTemplate;
    private static final String ORDER_QUEUE = "order.queue";

    public void placeOrder(Order order) {
        amqpTemplate.convertAndSend(ORDER_QUEUE, order);
    }
}
```

The `OrderService` class:
- Uses Spring's `AmqpTemplate` to send messages to RabbitMQ
- **Decouples** the REST API from message sending logic
- Sends orders to the `order.queue` queue
- Follows the Service layer pattern for business logic

### 3. **Infrastructure Layer** - REST API Controller
**File**: [src/main/java/com/blueocn/microservices/modules/order/infrastructure/OrderRestController.java](../src/main/java/com/blueocn/microservices/modules/order/infrastructure/OrderRestController.java)

```java
@RestController
@RequestMapping("/orders")
public class OrderRestController {
    @PostMapping
    public String placeOrder(@RequestBody Order order) {
        orderService.placeOrder(order);
        return "Order placed successfully.";
    }
}
```

The `OrderRestController` class:
- Exposes the **POST /orders** endpoint
- Accepts `Order` objects in JSON format
- Delegates to `OrderService` for asynchronous message publishing
- Returns immediate confirmation (non-blocking operation)

### 4. **Configuration** - RabbitMQ Setup
**File**: [src/main/java/com/blueocn/microservices/modules/order/config/RabbitMQConfig.java](../src/main/java/com/blueocn/microservices/modules/order/config/RabbitMQConfig.java)

The `RabbitMQConfig` class configures all RabbitMQ infrastructure beans:

#### Queue Bean
```java
@Bean
public Queue orderQueue() {
    return new Queue("order.queue", true);
}
```
- Creates a **durable queue** named `order.queue`
- Durable = persists messages even if RabbitMQ restarts

#### Exchange Bean
```java
@Bean
public DirectExchange orderExchange() {
    return new DirectExchange("order.exchange");
}
```
- Creates a **Direct Exchange** for routing messages
- Direct exchanges route messages based on exact routing key matches

#### Binding Bean
```java
@Bean
public Binding orderBinding(Queue orderQueue, DirectExchange orderExchange) {
    return BindingBuilder.bind(orderQueue)
        .to(orderExchange)
        .with("order.routingkey");
}
```
- **Binds** the queue to the exchange with routing key `order.routingkey`
- Ensures messages sent to the exchange are routed to the correct queue

#### Message Converter Bean
```java
@Bean
public MessageConverter jackson2JsonMessageConverter() {
    return new Jackson2JsonMessageConverter();
}
```
- Uses **Jackson** to serialize/deserialize Order objects to/from JSON
- Essential for transmitting Java objects through RabbitMQ

#### RabbitTemplate Bean
```java
@Bean
public RabbitTemplate rabbitTemplate(ConnectionFactory connectionFactory, MessageConverter converter) {
    RabbitTemplate template = new RabbitTemplate(connectionFactory);
    template.setMessageConverter(converter);
    return template;
}
```
- Creates the template used by `AmqpTemplate` to send messages
- Uses the Jackson2JsonMessageConverter for automatic serialization

### 5. **Consumer** - Message Listener
**File**: [src/main/java/com/blueocn/microservices/modules/consumer/infrastructure/OrderConsumer.java](../src/main/java/com/blueocn/microservices/modules/consumer/infrastructure/OrderConsumer.java)

```java
@Component
public class OrderConsumer {
    @RabbitListener(queues = "order.queue")
    public void receiveOrder(Order order) {
        System.out.println("Received order: " + order);
    }
}
```

The `OrderConsumer` class:
- Uses `@RabbitListener` annotation to listen to `order.queue`
- Automatically deserializes incoming JSON messages to `Order` objects
- Logs received orders to the console
- Can be extended to perform additional processing (save to database, send email, etc.)
- Runs on a separate thread pool (non-blocking)

### 6. **Application Properties** - Configuration
**File**: [src/main/resources/application.properties](../src/main/resources/application.properties)

```properties
spring.rabbitmq.host=localhost
spring.rabbitmq.port=5672
spring.rabbitmq.username=guest
spring.rabbitmq.password=guest
```

RabbitMQ connection settings:
- Default host: `localhost`
- Default port: `5672`
- Default credentials: `guest/guest` (development only)

---

## How the Problem is Solved

### Order Processing Flow

```
1. Client sends POST request to /orders with Order JSON
   ↓
2. OrderRestController receives the request
   ↓
3. OrderService.placeOrder() is called
   ↓
4. AmqpTemplate.convertAndSend() serializes Order to JSON
   ↓
5. Jackson2JsonMessageConverter converts Order → JSON
   ↓
6. Message is sent to RabbitMQ → order.queue
   ↓
7. OrderConsumer listens on order.queue
   ↓
8. Message is received and deserialized back to Order
   ↓
9. receiveOrder() method logs the order details
```

### Key Design Benefits

1. **Asynchronous Processing**: Client gets immediate response, order is processed in background
2. **Decoupling**: Producer and consumer are independent services
3. **Scalability**: Multiple consumers can process orders in parallel
4. **Reliability**: Durable queue persists messages if consumer is down
5. **Flexibility**: Easy to add more consumers or transform the order before processing

---

## Dependency Management: Solving the Jackson Version Conflict

### The Problem

RabbitMQ and Spring Boot 4.0.4 have a dependency conflict with **Jackson**:
- **Spring Boot 4.0.4** typically depends on **Jackson 3.x** (from `tools.jackson.core`)
- **RabbitMQ** requires **Jackson 2.x** (from `com.fasterxml.jackson.core`)
- This causes serialization/deserialization failures when converting Order objects

### The Solution

The `pom.xml` file carefully resolves this conflict through three strategic steps:

#### Step 1: Import Jackson 2.x BOM (Bill of Materials)
```xml
<dependencyManagement>
    <dependencies>
        <dependency>
            <groupId>com.fasterxml.jackson</groupId>
            <artifactId>jackson-bom</artifactId>
            <version>2.17.0</version>
            <type>pom</type>
            <scope>import</scope>
        </dependency>
    </dependencies>
</dependencyManagement>
```
- Imports Jackson **2.17.0** BOM to manage all Jackson dependency versions
- BOM ensures consistent versions across all Jackson libraries

#### Step 2: Exclude Jackson 3.x from Spring Boot
```xml
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-jackson</artifactId>
    <exclusions>
        <exclusion>
            <groupId>tools.jackson.core</groupId>
            <artifactId>jackson-databind</artifactId>
        </exclusion>
        <exclusion>
            <groupId>tools.jackson.core</groupId>
            <artifactId>jackson-core</artifactId>
        </exclusion>
    </exclusions>
</dependency>
```
- Explicitly excludes Jackson 3.x artifacts (`tools.jackson.core`)
- Prevents the wrong Jackson version from being transitive dependency

#### Step 3: Explicitly Include Jackson 2.x
```xml
<dependency>
    <groupId>com.fasterxml.jackson.core</groupId>
    <artifactId>jackson-databind</artifactId>
</dependency>
<dependency>
    <groupId>com.fasterxml.jackson.core</groupId>
    <artifactId>jackson-core</artifactId>
</dependency>
<dependency>
    <groupId>com.fasterxml.jackson.core</groupId>
    <artifactId>jackson-annotations</artifactId>
</dependency>
```
- Explicitly declares Jackson 2.x artifacts from `com.fasterxml.jackson.core`
- Version is automatically managed by the imported BOM
- Ensures RabbitMQ can properly serialize/deserialize Order objects

### Why This Matters

Without this careful dependency management:
- Jackson 3.x and 2.x classes would conflict
- `Jackson2JsonMessageConverter` would fail to find the correct classes
- Order serialization/deserialization would throw `ClassNotFoundException`
- The entire message-based communication would break

By explicitly excluding Jackson 3.x and importing Jackson 2.x BOM, we ensure that:
✓ RabbitMQ gets the Jackson version it expects  
✓ Message conversion works correctly  
✓ Order objects are properly serialized/deserialized  
✓ No class conflicts occur  

---

## Project Structure

```
microservices/
├── src/
│   ├── main/
│   │   ├── java/com/blueocn/microservices/
│   │   │   ├── MicroservicesApplication.java          # Spring Boot entry point
│   │   │   └── modules/
│   │   │       ├── order/
│   │   │       │   ├── application/
│   │   │       │   │   └── OrderService.java          # Business logic (place order)
│   │   │       │   ├── config/
│   │   │       │   │   └── RabbitMQConfig.java        # RabbitMQ configuration
│   │   │       │   ├── domain/
│   │   │       │   │   └── Order.java                 # Order domain model
│   │   │       │   └── infrastructure/
│   │   │       │       └── OrderRestController.java   # REST API endpoint
│   │   │       └── consumer/
│   │   │           └── infrastructure/
│   │   │               └── OrderConsumer.java         # Message listener
│   │   └── resources/
│   │       └── application.properties                  # RabbitMQ config
│   └── test/
│       └── java/com/blueocn/microservices/
│           └── MicroservicesApplicationTests.java
├── pom.xml                                            # Maven configuration
└── docs/
    └── README.md                                      # This file
```

---

## Running the Project

### Prerequisites
- Java 21
- Maven 3.6+
- RabbitMQ running on localhost:5672

### Build
```bash
mvn clean install
```

### Run
```bash
mvn spring-boot:run
```

### Test Order Placement
```bash
curl -X POST http://localhost:8080/orders \
  -H "Content-Type: application/json" \
  -d '{
    "id": "ORD001",
    "product": "Laptop",
    "quantity": 1,
    "price": 999.99
  }'
```

Expected output in the consumer:
```
Received order: Order{id='ORD001', product='Laptop', quantity=1, price=999.99}
```

---

## Summary

This project demonstrates a **production-grade asynchronous message-driven architecture** using:
- **Spring Boot** for application framework
- **RabbitMQ** for message brokering
- **Jackson 2.x** for JSON serialization (carefully managed for compatibility)
- **Spring AMQP** for RabbitMQ integration

The solution elegantly handles the Jackson dependency conflict while implementing a scalable, maintainable order processing system suitable for real e-commerce applications.
