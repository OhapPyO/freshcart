# FreshCart

Grocery-delivery backend in the style of Picnic.

Customers browse products, book a delivery slot and place an order. FreshCart makes sure a slot is never overbooked and stock never goes wrong, even when many people order at the same moment. Customers can cancel until the van leaves.

> Learning project, built week by week. The parts marked *planned* are not built yet.

## What it does

1. A customer registers and logs in, and gets a signed JWT token.
2. The customer picks products and a delivery slot and places an order.
3. The slot row is locked while existing orders are counted, so two orders can never take the last place at the same time.
4. Stock is lowered for every item. If another order changed the same product first, the order fails instead of selling stock that isn't there.
5. The whole order is one transaction: if any item fails, nothing is saved.
6. The customer can see and cancel only their own orders, and only before the slot starts. Cancelled stock goes back.
7. After the order is saved, order-service publishes an `order-placed` event to Kafka. warehouse-service turns it into a picking list (what to take off the shelves for that order).
8. A cancel publishes `order-cancelled`; the warehouse marks that picking list `CANCELLED`.
9. When an order drops a product below 5 in stock, a `stock-low` event makes the warehouse log a reorder warning.

| Role | What they can do |
|---|---|
| Customer | Browse products, place, view and cancel own orders |
| Admin | Everything a customer can, plus add products |

## Architecture

```
customer ──HTTPS + JWT──► order-service (Spring Boot)
                            ├─ security: JWT login, roles CUSTOMER / ADMIN
                            ├─ REST API: products, slots, orders
                            ├─ rules: slot lock (pessimistic), stock @Version (optimistic), @Transactional
                            ├─ PostgreSQL, schema by Flyway
                            └─ Kafka (sent only after the database commit)
                                 ├─ "order-placed"    ─► warehouse-service: create picking list (TO_PICK)
                                 ├─ "order-cancelled" ─► warehouse-service: picking list CANCELLED
                                 └─ "stock-low"       ─► warehouse-service: low-stock warning in the log

warehouse-service (Spring Boot): own database "warehouse", Flyway, GET /picking/{slotId}

planned:
  order-service ──RabbitMQ + dead-letter queue──► notification-service: "on the way", "delivered"
  Spring AI + pgvector: replacement for out-of-stock items, behind a circuit breaker
  React page · Python weekly report · Prometheus + Grafana · Kubernetes
```

## Tech stack

| Area | Technology |
|---|---|
| Language and framework | Java 21, Spring Boot 4 |
| Data | PostgreSQL, Hibernate, Flyway migrations |
| Security | Spring Security, JWT (HS256), BCrypt |
| Concurrency | Pessimistic lock on slots, optimistic locking on stock, transactions |
| Testing | JUnit 5 + Mockito (business rules), Testcontainers (repository and API security), API script (8 cases incl. concurrency) |
| Delivery | Multi-stage Dockerfile, Docker Compose, GitHub Actions (`mvn verify` on every push) |
| Messaging | Kafka (spring-kafka, JSON events, consumer group `warehouse`), RabbitMQ *planned* |

## Services

| Service | Responsibility | Status |
|---|---|---|
| order-service | Users, login, products, delivery slots, orders, stock | Working |
| warehouse-service | Picking lists from Kafka events, low-stock alerts | Working |
| notification-service | Order status messages through RabbitMQ, retries, dead-letter queue | Planned |

## Run it

Requirements: Docker.

Create a `.env` file next to `docker-compose.yml` (it is git-ignored):

```
password=freshcart
JWT_SECRET=<any random Base64 value of at least 32 bytes, e.g. from: openssl rand -base64 32>
```

Start PostgreSQL and the app:

```bash
docker compose up --build
```

Load test data and run the 8 API checks. This empties the database first:

```bash
bash api-test.sh
```

Run the tests from `order-service`:

```bash
./mvnw test     # unit tests only, no Docker needed
./mvnw verify   # also the *IT tests (Testcontainers, needs Docker)
```

Seeded users: `admin@freshcart.test`, `customer1@freshcart.test`, `customer2@freshcart.test`. The password is in `api-test.sh`.

| What | Where |
|---|---|
| API (Docker) | http://localhost:1010 (8080 when run from IntelliJ) |
| Warehouse API | http://localhost:8082 |
| Kafka UI | http://localhost:1011 |
| Test page (login, order, cancel, picking lists) | http://localhost:1012 |
| PostgreSQL | localhost:5432, databases `freshcart` and `warehouse` |
| Kafka | localhost:9092 from your PC, kafka:9093 inside Docker |

## API

| Method | Path | Who |
|---|---|---|
| POST | `/auth/register` | Anyone |
| POST | `/auth/login` | Anyone, returns a token |
| GET | `/product`, `/product/{id}` | Logged in |
| POST | `/product` | Admin |
| POST | `/order` | Logged in |
| GET | `/order/list`, `/order/{id}` | Owner |
| POST | `/order/{id}/cancel` | Owner, before the slot starts |
| GET | `/picking/{slotId}` (warehouse-service, port 8082) | Anyone (internal) |

## Kafka events

| Topic | Sent when | Key | Body | Consumer |
|---|---|---|---|---|
| `order-placed` | An order is saved | order id | `{id, slot, orderItems: [{id: productId, value: quantity}]}` | warehouse-service: new picking list |
| `order-cancelled` | An order is cancelled | order id | `{id}` | warehouse-service: picking list `CANCELLED` |
| `stock-low` | Stock drops from 5 or more to below 5 | product id | `{productId, name, stockLeft}` | warehouse-service: warning in the log |

All topics have 3 partitions. Both services declare them, so they exist with the right partition count whichever service starts first.

Example:

```bash
curl -X POST http://localhost:1010/order \
  -H "Authorization: Bearer <token>" \
  -H "Content-Type: application/json" \
  -d '{"slot": 1, "orderItems": [{"quantity": 2, "product": 1}]}'
```

## Project structure

```
freshcart/
├── order-service/           Spring Boot: users, login, products, slots, orders
│   ├── src/main/resources/
│   │   ├── db/migration/    Flyway migrations
│   │   └── data.sql         Test data
│   └── Dockerfile           Multi-stage build: JDK builds the jar, JRE runs it
├── warehouse-service/       Spring Boot: Kafka consumers, picking lists, low-stock alerts
├── docker/postgres-init/    Creates the warehouse database on first start
├── tools/test-ui/           Plain test page + nginx proxy (port 1012)
├── .github/workflows/ci.yml mvn verify for both services on every push and pull request
├── api-test.sh              8 API checks incl. 10 concurrent orders
└── docker-compose.yml       PostgreSQL, Kafka, Kafka UI, both services, test page
```

## Key design decisions

- **Pessimistic lock on the slot.** Capacity depends on counting other rows, and the slot row itself never changes when an order is added, so `@Version` on the slot would not notice. Locking the slot first makes orders for the same slot wait in line.
- **Optimistic lock on the product.** Every order changes the stock value on the row itself, so `@Version` catches two orders from different slots buying the last item, without making unrelated orders wait.
- **One transaction per order.** If the second item is out of stock, the first item's stock is not lowered.
- **`>=` for capacity.** The count runs before the new order is saved, so a slot with max 5 and 5 orders is full.
- **Delivered orders still take a place.** A slot is one van trip; only cancelled orders free a place.
- **User from the token, never from the request body.** Ownership is checked in the database query, so other people's orders return 404.
- **Flyway owns the schema.** Hibernate only validates (`ddl-auto=validate`).
- **The JWT key is an environment variable**, never in git. Locally it comes from a git-ignored `.env`.
- **Events are sent after the commit.** `@TransactionalEventListener(AFTER_COMMIT)` sends to Kafka only when the order is really saved, so a rolled-back order never reaches the warehouse.
- **Each service owns its data.** warehouse-service has its own database and only stores ids; it learns about orders only through Kafka, never by reading order-service's tables or code.
- **Consumers handle duplicates.** Kafka can deliver a message twice; the warehouse skips an order it already has (unique `order_id`) and a cancel it already applied.
- **One JSON type per listener.** Each `@KafkaListener` sets its own target class, because the producer sends no type headers.
- **Unit tests and integration tests are split.** Unit tests (`*Test`) run in `mvn test` without Docker; Testcontainers tests (`*IT`) run in `mvn verify`, in CI on every push.
