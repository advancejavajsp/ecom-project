# E-commerce API Features

This document describes the endpoints and behavior currently implemented in the project.

## Architecture

The application is a Spring Boot REST API using Spring MVC, Spring Data JPA, and PostgreSQL. It uses a layered structure: controllers accept HTTP requests, services apply application rules, repositories persist entities, and a centralized exception handler returns consistent API errors.

## Product catalog

Product endpoints are exposed under `/api/products` and currently require no authorization.

| Method | Endpoint | Feature |
|---|---|---|
| `POST` | `/api/products` | Create a product |
| `GET` | `/api/products` | List all products |
| `GET` | `/api/products/{id}` | Find by ID |
| `GET` | `/api/products/search?name={name}` | Search names, ignoring letter case |
| `GET` | `/api/products/category/{category}` | List by category |
| `PATCH` | `/api/products/{id}/price?price={price}` | Set a product price |
| `PATCH` | `/api/products/{id}/stock/increase` | Increase stock by one |
| `PATCH` | `/api/products/{id}/stock/decrease` | Decrease stock by one |
| `DELETE` | `/api/products/{id}` | Delete a product |

Product creation accepts a JSON `Product` object directly. Fields are `name`, `imageUrl`, `price`, `description`, `quantity`, and `category`; the database generates the ID. Category values are `CLOTHING`, `ELECTRONICS`, `KITCHEN`, `WATCHES`, `JEWELERY`, `BABY`, and `BOOKS`. Product name, positive price, positive initial stock, and category are validated by the service. Decreasing stock cannot make it zero or less. Name search supports partial, case-insensitive matches.

Example request:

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

## User registration and login

The user API is exposed under `/api/users`:

| Method | Endpoint | Feature |
|---|---|---|
| `POST` | `/api/users/register` | Register a user; returns HTTP `201` |
| `POST` | `/api/users/login?email={email}&password={password}` | Check credentials; returns HTTP `200` |

Users have a name, unique email, phone, password, role, cart, and orders. Registration validates required fields, email format, and field lengths, then rejects duplicate emails. Roles are `ADMIN` and `USER`. Login returns `401 Unauthorized` for invalid credentials without distinguishing an unknown email from an incorrect password. Password is write-only in JSON responses.

## Cart and cart items

Cart endpoints are exposed under `/api/carts`:

| Method | Endpoint | Feature |
|---|---|---|
| `POST` | `/api/carts/{userId}/{productId}` | Add a product; increment its quantity if already present |
| `GET` | `/api/carts/{userId}` | Retrieve a user's cart |
| `PATCH` | `/api/carts/{userId}/{productId}` | Increase quantity by one |
| `PATCH` | `/api/carts/{userId}/{productId}/decrease` | Decrease quantity by one; remove item when it reaches zero |
| `DELETE` | `/api/carts/{userId}/{productId}` | Remove a product from the cart |
| `DELETE` | `/api/carts/{userId}/items` | Clear the cart |

Equivalent cart-item endpoints are available under `/api/cart-items`:

| Method | Endpoint | Feature |
|---|---|---|
| `GET` | `/api/cart-items/{userId}` | List a user's cart items |
| `PATCH` | `/api/cart-items/{userId}/{productId}/increase` | Increase quantity by one |
| `PATCH` | `/api/cart-items/{userId}/{productId}/decrease` | Decrease quantity by one |
| `DELETE` | `/api/cart-items/{userId}/{productId}` | Remove a product from the cart |

Cart items store a snapshot of product ID, name, image URL, price, description, category, and quantity. The subtotal is recalculated when cart contents change. Adding or increasing quantity checks current product stock. A cart is associated with a user.

## Orders and checkout

Order endpoints are exposed under `/api/orders`:

| Method | Endpoint | Feature |
|---|---|---|
| `POST` | `/api/orders/{userId}?address={address}` | Create a pending order from a non-empty cart; returns HTTP `201` |
| `POST` | `/api/orders/{userId}/{orderId}` | Process the order using the payment request |
| `GET` | `/api/orders/{userId}` | List the user's orders |
| `GET` | `/api/orders/{userId}/{orderId}` | Find one of the user's orders |
| `GET` | `/api/order-items/order/{orderId}` | List the items in an order |
| `GET` | `/api/order-items/{id}` | Find an order item |

Creating an order copies cart item details into order items and sets status and payment type to `PENDING`. The payment request contains `payment_Status` and `type`. `FAILED` marks the order cancelled. `SUCCESS` with a non-pending payment type checks stock, deducts ordered quantities, clears the cart, and confirms the order. Checkout is transactional, and order lookup/checkout verifies that the order belongs to the supplied user. Order statuses are `PENDING`, `CONFIRMED`, `SHIPPED`, `DELIVERED`, and `CANCELLED`. Payment types are `UPI`, `COD`, `CREDIT_CARD`, `DEBIT_CARD`, `NET_BANKING`, and `PENDING`.

## Error handling

The centralized exception handler returns JSON containing a timestamp, HTTP status, error name, message, request path, and validation-error map.

| Condition | HTTP status |
|---|---:|
| Resource not found | `404 Not Found` |
| Duplicate resource, stock shortage, invalid order-state conflict, or database constraint violation | `409 Conflict` |
| Invalid credentials | `401 Unauthorized` |
| Business-rule violation, invalid/malformed request, missing query parameter, or validation failure | `400 Bad Request` |
| Unsupported HTTP method | `405 Method Not Allowed` |
| Unexpected server error | `500 Internal Server Error` |

Unexpected exception details are logged server-side and not returned to clients.

## Persistence

JPA entities map to PostgreSQL tables. `spring.jpa.hibernate.ddl-auto=update` is configured. The current datasource points to a local PostgreSQL database; production credentials should be supplied through environment-specific secret management rather than committed to source control.

## Current limitations

- **Authentication and authorization are not configured.** `ADMIN` and `USER` are stored as roles but do not protect endpoints.
- **Passwords are not securely stored.** Login compares submitted passwords directly with stored values. Hash passwords (for example, BCrypt) and send login credentials in a validated JSON request body, not URL query parameters.
- **Entity-based user responses remain.** The password is write-only, but response DTOs are recommended to prevent exposing persistence relationships.
- **Payment is simulated.** A client-provided payment status is not proof of payment; production checkout requires trusted payment-provider integration and webhook verification.
- **Currency uses floating-point types** in product/cart/order entities; use `BigDecimal` to avoid rounding errors.
- Standalone CRUD endpoints for users and direct order-item mutation are not provided. Order items are order snapshots and should not be edited independently.
