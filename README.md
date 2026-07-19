# Order & Payment Processing Service

An event-driven Spring Boot microservice that models a real-world order → payment → notification pipeline using Apache Kafka, MySQL, and REST APIs.

## Architecture

```
Client
  │  POST /api/orders
  ▼
OrderController → OrderService → MySQL (status: CREATED)
                       │
                       └──► publishes OrderCreatedEvent ──► Kafka topic: order-created
                                                                    │
                                                                    ▼
                                                          PaymentConsumer
                                                          (simulates payment gateway,
                                                           ~90% success rate)
                                                                    │
                                                                    └──► publishes PaymentProcessedEvent ──► Kafka topic: payment-processed
                                                                                                                       │
                                                                                                                       ▼
                                                                                                          OrderStatusConsumer
                                                                                                          → updates MySQL (PAID / PAYMENT_FAILED)
                                                                                                          → logs simulated notification
```

Client polls `GET /api/orders/{id}` to see the order move from `CREATED` → `PAID` (or `PAYMENT_FAILED`) as the async pipeline runs.

## Tech Stack

- Java 17, Spring Boot 3
- Spring Web (REST), Spring Data JPA, Bean Validation
- Spring Kafka (producer + two independent consumers)
- MySQL 8
- JUnit 5 + Mockito (unit tests)
- Docker & docker-compose (MySQL + Kafka in KRaft mode + the app, one command)

## Running locally

Requires Docker Desktop (or Docker Engine + Compose) with internet access to pull images and Maven dependencies.

```bash
docker-compose up --build
```

This starts MySQL, Kafka, and the app together. The app is available at `http://localhost:8080` once all three health checks pass (first boot takes ~30-60s while Kafka and Maven dependencies come up).

## Running without Docker

```bash
# Start MySQL and Kafka separately (e.g. via docker-compose up mysql kafka),
# then:
mvn spring-boot:run
```

## Try it

```bash
# Create an order
curl -X POST http://localhost:8080/api/orders \
  -H "Content-Type: application/json" \
  -d '{"product": "Wireless Mouse", "quantity": 2, "amount": 29.99}'

# Response: {"id":1,"product":"Wireless Mouse","quantity":2,"amount":29.99,"status":"CREATED",...}

# Check status a moment later - it will have moved to PAID or PAYMENT_FAILED
curl http://localhost:8080/api/orders/1

# List all orders
curl http://localhost:8080/api/orders
```

Watch the app logs to see the Kafka producer/consumer flow happen in real time.

## Running tests

```bash
mvn test
```
