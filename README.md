# VAULT — E-Commerce Platform

Spring Boot + PostgreSQL + Vanilla JS e-commerce application with JWT auth, RBAC, cart management, and order processing.

## Quick Start

```bash
cp .env.example .env
docker-compose up --build
```

App: http://localhost:8080  
Default admin: `admin@shop.com` / `password`

---

## API Reference

### Auth
| Method | Endpoint | Auth | Body |
|--------|----------|------|------|
| POST | `/api/auth/register` | None | `{email, password, firstName, lastName}` |
| POST | `/api/auth/login`    | None | `{email, password}` |

### Products
| Method | Endpoint | Auth | Notes |
|--------|----------|------|-------|
| GET    | `/api/products` | None | `?page=0&size=12&category=X&keyword=Y` |
| GET    | `/api/products/{id}` | None | |
| POST   | `/api/products` | Admin | `{name, description, price, stockQuantity, imageUrl, category}` |
| PUT    | `/api/products/{id}` | Admin | Same as POST body |
| DELETE | `/api/products/{id}` | Admin | Soft delete |

### Cart
| Method | Endpoint | Auth | Notes |
|--------|----------|------|-------|
| GET    | `/api/cart` | User | |
| POST   | `/api/cart/items` | User | `{productId, quantity}` |
| PUT    | `/api/cart/items/{itemId}` | User | `?quantity=N` |
| DELETE | `/api/cart/items/{itemId}` | User | |
| DELETE | `/api/cart` | User | Clear cart |

### Orders
| Method | Endpoint | Auth | Notes |
|--------|----------|------|-------|
| POST   | `/api/orders` | User | `{shippingAddress}` — processes payment + places order |
| GET    | `/api/orders/my` | User | `?page=0` |
| GET    | `/api/orders/{id}` | User | Own orders only |
| GET    | `/api/orders` | Admin | All orders |
| PATCH  | `/api/orders/{id}/status` | Admin | `?status=SHIPPED` |

### Admin
| Method | Endpoint | Auth |
|--------|----------|------|
| GET    | `/api/admin/users` | Admin |
| PATCH  | `/api/admin/users/{id}/role` | Admin | `?role=ROLE_ADMIN` |

---

## JWT Usage
Include token in all authenticated requests:
```
Authorization: Bearer <token>
```

## Order Status Flow
```
PENDING → CONFIRMED → PROCESSING → SHIPPED → DELIVERED
                                          ↘ CANCELLED
```

## Environment Variables
| Variable | Default | Description |
|----------|---------|-------------|
| `DB_URL` | `jdbc:postgresql://localhost:5432/shopdb` | PostgreSQL URL |
| `DB_USER` | `shopuser` | DB username |
| `DB_PASS` | `shoppass` | DB password |
| `JWT_SECRET` | (hardcoded dev value) | **Change in production** |
| `JWT_EXPIRATION_MS` | `86400000` | Token TTL (24h) |
| `PORT` | `8080` | Server port |

## Run Tests
```bash
mvn test
```

## Build JAR
```bash
mvn package -DskipTests
java -jar target/ecommerce-1.0.0.jar
```
