# E-commerce API

A Spring Boot REST API for an e-commerce application. The project currently provides product catalog, user registration/login, cart management, and order/checkout endpoints backed by PostgreSQL.

> **Development status:** This is a learning/development project. Authentication and authorization are not configured, passwords are not hashed, and payment status is simulated. Do not expose it to the public internet or use real credentials/payment data.

## Technology

- Java 21
- Spring Boot 4.2
- Spring MVC
- Spring Data JPA / Hibernate
- Jakarta Bean Validation
- PostgreSQL
- Maven Wrapper
- Lombok

## Requirements

- JDK 21
- PostgreSQL
- Windows PowerShell or a compatible shell

## Getting started

1. Create a PostgreSQL database. The default database name in the current configuration is `test`:

   ```sql
   CREATE DATABASE test;
   ```

2. Configure the datasource. Spring Boot environment variables can override the datasource values in `src/main/resources/application.properties`. In PowerShell, for example:

   ```powershell
   $env:SPRING_DATASOURCE_URL = "jdbc:postgresql://localhost:5432/test"
   $env:SPRING_DATASOURCE_USERNAME = "postgres"
   $env:SPRING_DATASOURCE_PASSWORD = "<your-local-postgres-password>"
   ```

   Use your own local credentials. Do not commit passwords or production secrets.

3. From the project root, run the application:

   ```powershell
   .\mvnw.cmd spring-boot:run
   ```

   The API is available at `http://localhost:8080`.

4. Run tests:

   ```powershell
   .\mvnw.cmd test
   ```

   Compile without running tests:

   ```powershell
   .\mvnw.cmd compile
   ```

Hibernate is configured with `spring.jpa.hibernate.ddl-auto=update`; it creates/updates tables when the application starts. Review this setting and use managed database migrations before production.

## API endpoints

All endpoints are currently unauthenticated. `{userId}`, `{productId}`, `{orderId}`, and `{id}` are path variables.

### Products

Base path: `/api/products`

| Method | Endpoint | Description |
|---|---|---|
| `POST` | `/api/products` | Add a product; responds `201 Created` |
| `GET` | `/api/products` | List products |
| `GET` | `/api/products/{id}` | Find by ID |
| `GET` | `/api/products/search?name={name}` | Partial, case-insensitive name search |
| `GET` | `/api/products/category/{category}` | Find by category |
| `PATCH` | `/api/products/{id}/price?price={price}` | Set price |
| `PATCH` | `/api/products/{id}/stock/increase` | Increase stock by one |
| `PATCH` | `/api/products/{id}/stock/decrease` | Decrease stock by one |
| `DELETE` | `/api/products/{id}` | Delete product; responds `204 No Content` |

Product categories: `CLOTHING`, `ELECTRONICS`, `KITCHEN`, `WATCHES`, `JEWELERY`, `BABY`, `BOOKS`.

Example product request:

```json
{
  "name": "Everyday Backpack",
  "imageUrl": "https://example.com/backpack.jpg",
  "price": 49.99,
  "description": "Lightweight backpack",
  "quantity": 12,
  "category": "CLOTHING"
}
```

Name, price, quantity, and category are required; price and initial stock must be greater than zero. Decreasing stock cannot make it zero or negative.

### Users

Base path: `/api/users`

| Method | Endpoint | Description |
|---|---|---|
| `POST` | `/api/users/register` | Register a user; responds `201 Created` |
| `POST` | `/api/users/login?email={email}&password={password}` | Check credentials |

User roles: `ADMIN`, `USER`. Registration expects a JSON `User` entity. Example:

```json
{
  "name": "Alex User",
  "email": "alex@example.com",
  "phone": "5550100",
  "password": "replace-this-password",
  "role": "USER"
}
```

The password is write-only in JSON responses. Login currently accepts credentials as query parameters; avoid using real passwords because URLs can be recorded in logs and browser history.

### Cart and cart items

Cart base path: `/api/carts`; cart-item convenience base path: `/api/cart-items`.

| Method | Endpoint | Description |
|---|---|---|
| `POST` | `/api/carts/{userId}/{productId}` | Add a product or increment its cart quantity |
| `GET` | `/api/carts/{userId}` | Retrieve a user's cart |
| `PATCH` | `/api/carts/{userId}/{productId}` | Increase quantity by one |
| `PATCH` | `/api/carts/{userId}/{productId}/decrease` | Decrease quantity by one; removes it at zero |
| `DELETE` | `/api/carts/{userId}/{productId}` | Remove a product from the cart |
| `DELETE` | `/api/carts/{userId}/items` | Clear the cart |
| `GET` | `/api/cart-items/{userId}` | List a user's cart items |
| `PATCH` | `/api/cart-items/{userId}/{productId}/increase` | Increase quantity by one |
| `PATCH` | `/api/cart-items/{userId}/{productId}/decrease` | Decrease quantity by one |
| `DELETE` | `/api/cart-items/{userId}/{productId}` | Remove a product from the cart |

Cart changes recalculate subtotal. Adding/increasing quantity checks available product stock. Cart items keep a snapshot of the product's details and price.

### Orders and checkout

Order base path: `/api/orders`; order-item read-only base path: `/api/order-items`.

| Method | Endpoint | Description |
|---|---|---|
| `POST` | `/api/orders/{userId}?address={address}` | Create a pending order from a non-empty cart; responds `201 Created` |
| `POST` | `/api/orders/{userId}/{orderId}` | Process payment status and place the order |
| `GET` | `/api/orders/{userId}` | List the user's orders |
| `GET` | `/api/orders/{userId}/{orderId}` | Find an order belonging to the user |
| `GET` | `/api/order-items/order/{orderId}` | List items in an order |
| `GET` | `/api/order-items/{id}` | Find an order item |

Example place-order request:

```json
{
  "payment_Status": "SUCCESS",
  "type": "UPI"
}
```

The payment status may be `SUCCESS` or `FAILED`; payment types include `UPI`, `COD`, `CREDIT_CARD`, `DEBIT_CARD`, `NET_BANKING`, and `PENDING`. A failed payment cancels the order. A successful status with a non-pending type checks stock, deducts inventory, clears the user's cart, and confirms the order. These statuses are currently trusted from the caller and do not represent verified payment.

Order statuses: `PENDING`, `CONFIRMED`, `SHIPPED`, `DELIVERED`, `CANCELLED`.

### Error responses

The centralized exception handler returns JSON in this shape:

```json
{
  "timestamp": "2026-01-01T10:00:00Z",
  "status": 404,
  "error": "Not Found",
  "message": "Product not found",
  "path": "/api/products/123",
  "validationErrors": {}
}
```

Common statuses:

| Status | Meaning |
|---:|---|
| `400` | Invalid request, validation error, or business-rule violation |
| `401` | Invalid login credentials |
| `404` | Requested resource not found |
| `405` | HTTP method not supported by the endpoint |
| `409` | Duplicate data, stock shortage, order conflict, or database constraint conflict |
| `500` | Unexpected server error; details are logged server-side |

## Project layout

```text
src/main/java/com/jsp/ecom_app/
├── controller/   # REST endpoints
├── dto/          # Request objects, including payment request
├── entity/       # JPA entities and enums
├── exception/    # Domain exceptions and centralized API error handling
├── repository/   # Spring Data JPA repositories
└── service/      # Business and workflow logic
```

More feature detail is available in [`FEATURES.md`](FEATURES.md).

## Important limitations

- There is no authentication or role-based authorization; `ADMIN` and `USER` are stored values only.
- Passwords are compared directly and are not hashed. Add password hashing (for example BCrypt) before storing real accounts.
- Login credentials are passed in the URL rather than a request body.
- Payment is simulated; a client-provided `SUCCESS` value is not proof of payment. Production checkout needs a payment provider and verified callbacks/webhooks.
- Monetary values currently use floating-point types in parts of the model; use `BigDecimal` for reliable currency arithmetic.
- JPA schema auto-update is enabled for development, not as a substitute for production database migrations.
