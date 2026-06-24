# Inventory Reservation API - Interview Starter

A small Spring Boot REST API for managing product inventory.

This repository is designed for an AI-assisted LLD/backend interview round. The starter app intentionally contains only product inventory CRUD and a simple availability endpoint. The candidate's task is to extend it with a reservation workflow.

See [ASSIGNMENT.md](ASSIGNMENT.md) for the coding exercise.

## Prerequisites

- JDK 17 or higher
- Maven 3.9+

Check your local setup:

```bash
java -version
mvn -version
```

## Run locally

```bash
mvn spring-boot:run
```

The API runs at:

```text
http://localhost:8080
```

H2 console is available at:

```text
http://localhost:8080/h2-console
```

Use these settings:

```text
JDBC URL: jdbc:h2:mem:inventory
User: sa
Password:
```

The default database is in-memory. Restarting the app resets local data, which keeps the interview setup repeatable.

## Baseline API

| Method | Path | Description |
| --- | --- | --- |
| `POST` | `/api/products` | Create a product |
| `GET` | `/api/products` | List products |
| `GET` | `/api/products/{id}` | Get one product |
| `PUT` | `/api/products/{id}` | Update a product |
| `DELETE` | `/api/products/{id}` | Delete a product |
| `GET` | `/api/products/{id}/availability` | Get current product availability |

## Example requests

Create a product:

```bash
curl -s -X POST http://localhost:8080/api/products \
  -H 'Content-Type: application/json' \
  -d '{
    "sku": "SKU-001",
    "name": "Mechanical Keyboard",
    "description": "Tenkeyless keyboard",
    "onHandQuantity": 12
  }'
```

List products:

```bash
curl -s http://localhost:8080/api/products
```

Check availability:

```bash
curl -s http://localhost:8080/api/products/1/availability
```

Initial availability is based only on `onHandQuantity`:

```json
{
  "productId": 1,
  "sku": "SKU-001",
  "onHandQuantity": 12,
  "availableQuantity": 12
}
```

The assignment asks you to update this behavior once reservations exist.

## Run tests

```bash
mvn test
```

## Project layout

```text
src/main/java/com/architharness/inventoryreservation
├── InventoryReservationApplication.java
├── common
│   ├── ApiError.java
│   ├── ConflictException.java
│   ├── GlobalExceptionHandler.java
│   └── ResourceNotFoundException.java
└── product
    ├── AvailabilityResponse.java
    ├── Product.java
    ├── ProductController.java
    ├── ProductRepository.java
    ├── ProductRequest.java
    ├── ProductResponse.java
    └── ProductService.java
```

## Notes for candidates

- AI tools are allowed and encouraged.
- You are expected to understand generated code before submitting it.
- Keep the solution small and focused.
- Prefer clear business rules and tests over broad rewrites.
- Do not add authentication, external services, queues, or a production database.
