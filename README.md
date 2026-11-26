# Bookstore demo

A minimal Spring Boot demo (Java 25, Spring Boot 3.5, PostgreSQL). It covers user registration and login (JWT), role-based access (USER / ADMIN), browsing books, a per-user shopping cart, shipping options and a fake payment.

## Run

Prerequisites: JDK 25, Maven 3.9+, Docker (or any PostgreSQL 14+).

```bash
# 1. Start PostgreSQL (db/user/password: bookstore)
docker compose up -d

# 2. Start the app on http://localhost:8080
mvn spring-boot:run
```

Tables are created automatically (`ddl-auto=update`). Sample books, shipping options and an admin account are inserted on first start.

To use another database, set `DB_URL`, `DB_USER` and `DB_PASSWORD` environment variables.

Other settings (environment variables):

| Variable | Default | Purpose |
|----------|---------|---------|
| `JWT_SECRET` | demo value | HS256 signing secret, at least 32 characters. **Change it outside of demos** |
| `ADMIN_EMAIL` | `admin@bookstore.local` | Admin account created on first start |
| `ADMIN_PASSWORD` | `admin123` | Password of that admin account. **Change it outside of demos** |

## Run the tests

```bash
mvn test
```

The tests are `@WebMvcTest` controller tests with mocked dependencies and a mocked JWT user. They don't need a database.

## Authentication

Send the token from register/login on protected requests: `Authorization: Bearer <token>`. Tokens are HS256 JWTs valid for 1 hour. The JWT `sub` claim is the user id and the `role` claim is `USER` or `ADMIN`.

| Access | Endpoints |
|--------|-----------|
| Public | `POST /api/auth/register`, `POST /api/auth/login`, `GET /api/books/**`, `GET /api/shipping-options` |
| Any logged-in user | `GET /api/auth/me`, all `/api/carts/**` |
| `ADMIN` only | `POST /api/books`, all `/api/users/**` |

Missing or invalid token gives `401`. A valid token without the required role gives `403`.

## API

### Auth

| Method | Path | What it does |
|--------|------|--------------|
| POST | `/api/auth/register` | Create a `USER` account. Body: `{"email","password"}` (password 6-72 chars). Returns 201 and a token. `409` if the email is taken |
| POST | `/api/auth/login` | Body: `{"email","password"}`. Returns a token (`token`, `tokenType`, `expiresInSeconds`, `userId`, `email`, `role`). `401` on bad credentials |
| GET | `/api/auth/me` | Returns the current user `{id,email,role}` |

### Users (ADMIN only)

| Method | Path | What it does |
|--------|------|--------------|
| GET | `/api/users` | List users |
| PUT | `/api/users/{id}/role` | Change a user's role. Body: `{"role":"ADMIN"}` or `{"role":"USER"}` |

### Books

| Method | Path | What it does |
|--------|------|--------------|
| GET | `/api/books` | List all books |
| GET | `/api/books/{id}` | Get one book (404 if missing) |
| POST | `/api/books` | Create a book (ADMIN only). Body: `{"title","author","price"}` |

### Shipping options

| Method | Path | What it does |
|--------|------|--------------|
| GET | `/api/shipping-options` | List shipping options (seeded: Pickup 0.00, Standard 4.99, Express 12.99) |

### Cart

All cart endpoints need a token. The cart is owned by the authenticated user: its `userId` is taken from the token and is returned in cart and payment responses. Using another user's cart returns `403`. The payment also stores the user id.

| Method | Path | What it does |
|--------|------|--------------|
| POST | `/api/carts` | Create an empty cart (201) |
| GET | `/api/carts/{cartId}` | Show the cart: items, chosen shipping, `itemsTotal`, `shippingCost`, `total` |
| POST | `/api/carts/{cartId}/items` | Add a book. Body: `{"bookId":1,"quantity":2}`. Adding a book already in the cart increases its quantity |
| PUT | `/api/carts/{cartId}/items/{bookId}` | Set an item's quantity. Body: `{"quantity":3}` |
| DELETE | `/api/carts/{cartId}/items/{bookId}` | Remove an item from the cart |
| PUT | `/api/carts/{cartId}/shipping` | Choose shipping. Body: `{"shippingOptionId":2}` |
| POST | `/api/carts/{cartId}/payment` | Pay for the cart. Body: `{"cardNumber":"4111111111111111"}` |

Payment is simulated. It is always approved if the cart has at least one item and a shipping option. It stores a payment with the total and the last 4 digits of the card (the full number is never stored). It then marks the cart `PAID`.

Error responses:
- `400`: invalid body, empty cart, or no shipping option chosen on payment.
- `401`: missing or invalid token.
- `403`: the cart belongs to another user, or the role is not allowed.
- `404`: cart, book, shipping option or cart item not found.
- `409`: the cart is already paid and can't be changed.

### Example flow

```bash
# Register and keep the token (needs jq; or copy the "token" value by hand)
TOKEN=$(curl -s -X POST localhost:8080/api/auth/register -H 'Content-Type: application/json' \
  -d '{"email":"me@example.com","password":"secret1"}' | jq -r .token)
AUTH="Authorization: Bearer $TOKEN"

curl -X POST localhost:8080/api/carts -H "$AUTH"
curl -X POST localhost:8080/api/carts/1/items -H "$AUTH" -H 'Content-Type: application/json' -d '{"bookId":1,"quantity":2}'
curl -X PUT  localhost:8080/api/carts/1/shipping -H "$AUTH" -H 'Content-Type: application/json' -d '{"shippingOptionId":2}'
curl -X POST localhost:8080/api/carts/1/payment -H "$AUTH" -H 'Content-Type: application/json' -d '{"cardNumber":"4111111111111111"}'
```

## Insomnia collection

Import [`insomnia/bookstore-insomnia.json`](insomnia/bookstore-insomnia.json) in Insomnia (Application > Import). It has requests for books, shipping options, carts and admin user management, but no register/login requests.

Get a token yourself (see the example flow above, or log in as the admin), then paste it into the base environment: `token` for a normal user and `admin_token` for the admin. The same environment holds `base_url`, `book_id`, `cart_id`, `shipping_option_id` and `user_id`, which the requests use.

## Project layout

- `Entities`, `Repositories`, `Dtos`: JPA entities, Spring Data repositories and request/response records, each in one file.
- `BookController`, `ShippingController`, `CartController`, `AuthController`, `UserController`: REST endpoints.
- `SecurityConfig`: JWT issuing/validation and URL access rules. `AuthService`: register, login, token creation.
- `CartService`: cart, shipping and payment logic.
- `DataSeeder`: admin account, sample books and shipping options.
