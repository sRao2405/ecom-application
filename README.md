# E-Commerce Backend (Spring Boot)

A RESTful e-commerce backend built with **Java 21**, **Spring Boot**, **Spring Data JPA** and **PostgreSQL**. It covers the core shopping flow: manage users and products, add items to a cart, and place an order from that cart.

> Status: work in progress. See [Roadmap](#roadmap) for what is planned next.

## Features

- **Users:** create, list, fetch and update users, each with an optional address (customer or admin role).
- **Products:** create, update, list and search products. Deleting a product is a *soft delete* (`active = false`), so past orders keep their references.
- **Cart:** add items (with a stock check), view the cart and remove items. Adding the same product again updates the existing cart line.
- **Orders:** convert a user's cart into an order (status `CONFIRMED`), calculate the total and clear the cart.
- **Ops:** Spring Boot Actuator for health and metrics, graceful shutdown, Docker Compose for the database.

## Tech Stack

| Area | Technology |
|---|---|
| Language | Java 21 |
| Framework | Spring Boot (Web MVC, Data JPA, Actuator) |
| Database | PostgreSQL 14 (via Docker) |
| ORM | Hibernate / Spring Data JPA |
| Build | Maven (Maven Wrapper included) |
| Utilities | Lombok |
| Containers | Docker Compose (PostgreSQL + pgAdmin) |

## Architecture

The project follows a layered **Controller → Service → Repository** structure, with DTOs separating the API from the entities.

```
ecom-application/
├── docker-compose.YAML          # PostgreSQL + pgAdmin
└── application/
    ├── pom.xml
    └── src/main/
        ├── java/com/ecom/application/
        │   ├── Controller/      # REST endpoints (User, Product, Cart, Order)
        │   ├── Service/         # Business logic
        │   ├── Repository/      # Spring Data JPA repositories
        │   ├── Model/           # JPA entities and enums
        │   └── dto/             # Request / response objects
        └── resources/
            └── application.yml  # Datasource, JPA and actuator config
```

### Data model

```mermaid
erDiagram
    USER ||--o| ADDRESS : has
    USER ||--o{ CART_ITEM : owns
    USER ||--o{ ORDER : places
    PRODUCT ||--o{ CART_ITEM : "added as"
    ORDER ||--|{ ORDER_ITEM : contains
    PRODUCT ||--o{ ORDER_ITEM : "ordered as"
```

## Getting Started

### Prerequisites

- Java 21
- Docker and Docker Compose
- (Optional) Postman or curl for testing the API

### 1. Start the database

From the repository root:

```bash
docker compose -f docker-compose.YAML up -d
```

This starts:

- **PostgreSQL** on `localhost:5432` (user `root`, password `root`, database `root`)
- **pgAdmin** on [http://localhost:5050](http://localhost:5050) (default login `pgadmin4@pgadmin.org` / `admin`)

> These are local development credentials only. Do not reuse them anywhere else.

### 2. Run the application

```bash
cd application
./mvnw spring-boot:run        # Windows: mvnw.cmd spring-boot:run
```

The API is available at **http://localhost:8080**. Tables are created automatically on first run (`spring.jpa.hibernate.ddl-auto: update`).

### 3. Run the tests

```bash
cd application
./mvnw test
```

The database container must be running, because the current test loads the full Spring context.

## API Reference

All endpoints are under `/api`. Request and response bodies are JSON.

### Users

| Method | Endpoint | Description |
|---|---|---|
| `GET` | `/api/users` | List all users |
| `GET` | `/api/users/{id}` | Get one user (404 if not found) |
| `POST` | `/api/users` | Create a user |
| `PUT` | `/api/users/{id}` | Update a user |

```json
{
  "firstName": "Asha",
  "lastName": "Verma",
  "email": "asha@example.com",
  "phone": "9876543210",
  "address": {
    "street": "12 MG Road",
    "city": "New Delhi",
    "state": "Delhi",
    "country": "India",
    "zipcode": "110001"
  }
}
```

### Products

| Method | Endpoint | Description |
|---|---|---|
| `GET` | `/api/products` | List active products |
| `GET` | `/api/products/search?keyword=phone` | Search active, in-stock products by name |
| `POST` | `/api/products` | Create a product |
| `PUT` | `/api/products/{id}` | Update a product |
| `DELETE` | `/api/products/{id}` | Soft-delete a product |

```json
{
  "name": "Wireless Mouse",
  "description": "2.4 GHz, rechargeable",
  "price": 799.00,
  "stockQuantity": 50,
  "category": "Accessories",
  "imageUrl": "https://example.com/mouse.jpg"
}
```

### Cart

The user is identified with the `X-User-ID` request header.

| Method | Endpoint | Description |
|---|---|---|
| `POST` | `/api/cart` | Add a product to the cart |
| `GET` | `/api/cart` | View the cart |
| `DELETE` | `/api/cart/items/{productId}` | Remove a product from the cart |

```bash
curl -X POST http://localhost:8080/api/cart \
  -H "Content-Type: application/json" \
  -H "X-User-ID: 1" \
  -d '{"productId": 1, "quantity": 2}'
```

`POST /api/cart` returns `201 Created`, or `400 Bad Request` if the product or user does not exist or there is not enough stock.

### Orders

| Method | Endpoint | Description |
|---|---|---|
| `POST` | `/api/orders` | Create an order from the user's cart |

```bash
curl -X POST http://localhost:8080/api/orders -H "X-User-ID: 1"
```

Returns `201 Created` with the order (id, total, status, items, timestamp), or `400 Bad Request` if the cart is empty or the user does not exist.

### Actuator

Health and metrics are available at `/actuator/health`, `/actuator/info` and other Actuator endpoints.

## Roadmap

Planned improvements, roughly in priority order:

- [ ] Authentication and authorization (Spring Security + JWT) to replace the `X-User-ID` header
- [ ] Prevent overselling: re-check and decrement stock when an order is placed, inside one transaction, with locking for concurrent orders
- [ ] Make order creation and cart clearing a single atomic transaction
- [ ] Request validation (`@Valid`) and a global exception handler with consistent error responses
- [ ] Return DTOs from the cart endpoint instead of entities
- [ ] Pagination for product and user listings
- [ ] Database migrations with Flyway
- [ ] Unit and integration tests (JUnit, Mockito, Testcontainers)
- [ ] OpenAPI / Swagger documentation
- [ ] Dockerfile for the application and a full Compose setup
- [ ] Restrict Actuator endpoints and move credentials to environment variables

## Author

**Sahil Rao** · [GitHub](https://github.com/sRao2405) · [LinkedIn](https://linkedin.com/in/sahil-rao2405)
