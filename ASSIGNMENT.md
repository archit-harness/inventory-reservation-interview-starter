# AI-Assisted Coding Exercise - Inventory Reservation API

You will extend an existing Spring Boot REST API for product inventory. AI tools such as Cursor, Copilot, Claude, ChatGPT, or similar tools are allowed.

Focus on one feature end-to-end: understand the existing code, design the change, implement it, test it, and explain your decisions.

## Setup before the interview

- Install JDK 17+
- Install Maven 3.9+
- Clone this repository
- Run:

```bash
mvn test
mvn spring-boot:run
```

Confirm the baseline API works:

```bash
curl -s http://localhost:8080/api/products
```

It should return:

```json
[]
```

The app uses an in-memory H2 database by default, so local data resets when the app restarts.

If the app does not start, fix local environment issues before the interview so the session can focus on design and implementation.

## Existing starter behavior

The starter API supports products with an `onHandQuantity`.

Baseline endpoints:

| Method | Path | Description |
| --- | --- | --- |
| `POST` | `/api/products` | Create a product |
| `GET` | `/api/products` | List products |
| `GET` | `/api/products/{id}` | Get one product |
| `PUT` | `/api/products/{id}` | Update a product |
| `DELETE` | `/api/products/{id}` | Delete a product |
| `GET` | `/api/products/{id}/availability` | Get product availability |

Initial availability is simple:

```text
availableQuantity = onHandQuantity
```

Your task is to add reservations so availability reflects active reservations.

## Task - Product reservation workflow

Customers should be able to reserve product stock before an order is confirmed. A reservation temporarily holds inventory. It can later be confirmed or released.

You may choose the exact schema and DTO design, but your solution should preserve inventory consistency and make state transitions explicit.

## Requirements

### 1. Persist reservation details

At minimum, each reservation should store:

- product
- quantity
- customer reference or customer name
- status
- created timestamp

Expected statuses:

- `ACTIVE`
- `CONFIRMED`
- `RELEASED`

You may add `expiresAt` or `EXPIRED` if you want to support reservation expiry, but expiry is optional.

### 2. Create reservation

Add:

```http
POST /api/products/{id}/reservations
```

Example request:

```json
{
  "customerName": "Ada Lovelace",
  "quantity": 3
}
```

Expected behavior:

- Create an `ACTIVE` reservation.
- Active reservations reduce available quantity.
- Return `404` if the product does not exist.
- Return `400` for invalid input, such as blank customer name or quantity less than 1.
- Return `409` if there is not enough available quantity to reserve.

Example:

If a product has `onHandQuantity = 10` and active reservations total `4`, then only `6` units are available.

### 3. Confirm reservation

Add:

```http
POST /api/reservations/{id}/confirm
```

Expected behavior:

- Only an `ACTIVE` reservation can be confirmed.
- Confirming permanently consumes stock by reducing the product's `onHandQuantity`.
- Confirmed reservations should no longer reduce availability separately.
- Return `404` if the reservation does not exist.
- Return `409` if the reservation is not in a confirmable state.

Example:

Product has `onHandQuantity = 10`.

There is one active reservation for quantity `3`.

Before confirmation:

```json
{
  "onHandQuantity": 10,
  "reservedQuantity": 3,
  "availableQuantity": 7
}
```

After confirmation:

```json
{
  "onHandQuantity": 7,
  "reservedQuantity": 0,
  "availableQuantity": 7
}
```

### 4. Release reservation

Add:

```http
POST /api/reservations/{id}/release
```

Expected behavior:

- Only an `ACTIVE` reservation can be released.
- Releasing frees the reserved stock.
- Return `404` if the reservation does not exist.
- Return `409` if the reservation is not in a releasable state.

### 5. List reservations

Add:

```http
GET /api/reservations
```

Expected behavior:

- Return reservations with product id, quantity, customer, status, and timestamps.
- You may optionally support filters such as `?status=ACTIVE` or `?productId=1`.

### 6. Update availability

Update:

```http
GET /api/products/{id}/availability
```

Expected response should include active reservation impact:

```json
{
  "productId": 1,
  "sku": "SKU-001",
  "onHandQuantity": 10,
  "reservedQuantity": 3,
  "availableQuantity": 7
}
```

The exact response shape can differ, but it must clearly show current stock and available stock.

## Important business rules

- Available quantity must never be negative.
- You cannot reserve more than currently available stock.
- Confirmed reservations consume stock exactly once.
- Released reservations no longer hold stock.
- Product stock updates must not make available quantity negative. For example, reject an `onHandQuantity` update below the active reserved quantity, or document and implement an equivalent rule.
- Product deletion must not leave reservation data inconsistent. For example, reject deleting a product with active reservations, or document and implement an equivalent rule.
- Invalid state transitions should return `409 Conflict`.
- Missing resources should return `404 Not Found`.
- Invalid request bodies should return `400 Bad Request`.

## Non-goals

Do not spend time on:

- authentication or authorization
- payment/order processing
- external databases
- queues or event streaming
- distributed locking
- pagination
- frontend UI

## Hints

- Start by reading `ProductService` and `ProductController`.
- Think in terms of a small state machine: `ACTIVE -> CONFIRMED` or `ACTIVE -> RELEASED`.
- Keep stock math in one place if possible.
- Use `@Transactional` around operations that change product or reservation state.
- Add tests for over-reservation and invalid transitions.
- If you make concurrency assumptions, document them and be ready to discuss them.

## How we evaluate

We care about engineering judgment more than prompt-writing.

Strong submissions usually show:

- clear understanding of the existing codebase
- explicit reservation state modeling
- correct inventory invariants
- useful tests for happy paths and edge cases
- reasonable REST API behavior and status codes
- small, readable changes
- ability to explain tradeoffs and AI-generated code

We do not expect a production-grade distributed inventory system in this exercise.

## Suggested manual test flow

Create a product:

```bash
curl -s -X POST http://localhost:8080/api/products \
  -H 'Content-Type: application/json' \
  -d '{"sku":"SKU-001","name":"Mechanical Keyboard","onHandQuantity":10}'
```

Create a reservation:

```bash
curl -s -X POST http://localhost:8080/api/products/1/reservations \
  -H 'Content-Type: application/json' \
  -d '{"customerName":"Ada Lovelace","quantity":3}'
```

Check availability:

```bash
curl -s http://localhost:8080/api/products/1/availability
```

Confirm or release the reservation:

```bash
curl -s -X POST http://localhost:8080/api/reservations/1/confirm
curl -s -X POST http://localhost:8080/api/reservations/1/release
```

## Submission

After the round, push your changes to a public GitHub repository or share a zip with the interviewer.

Do not commit secrets, credentials, IDE-specific local files, or generated build output.
