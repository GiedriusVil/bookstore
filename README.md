# Bookstore demo

A minimal Spring Boot demo (Java 25, Spring Boot 3.5, PostgreSQL). It has no users and no authentication. It covers browsing books, a shopping cart, shipping options and a fake payment.

## Run

Prerequisites: JDK 25, Maven 3.9+, Docker (or any PostgreSQL 14+).

```bash
# 1. Start PostgreSQL (db/user/password: bookstore)
docker compose up -d

# 2. Start the app on http://localhost:8080
mvn spring-boot:run
```

Tables are created automatically (`ddl-auto=update`). Sample books and shipping options are inserted on first start.

To use another database, set `DB_URL`, `DB_USER` and `DB_PASSWORD` environment variables.

## Run the tests

```bash
mvn test
```

The tests are `@WebMvcTest` controller tests with mocked dependencies. They don't need a database.

## API

### Books

| Method | Path | What it does |
|--------|------|--------------|
| GET | `/api/books` | List all books |
| GET | `/api/books/{id}` | Get one book (404 if missing) |
| POST | `/api/books` | Create a book. Body: `{"title","author","price"}` |

### Shipping options

| Method | Path | What it does |
|--------|------|--------------|
| GET | `/api/shipping-options` | List shipping options (seeded: Pickup 0.00, Standard 4.99, Express 12.99) |

### Cart

A cart is anonymous. You identify it by the `id` returned when you create it.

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
- `404`: cart, book, shipping option or cart item not found.
- `409`: the cart is already paid and can't be changed.

### Example flow

```bash
curl -X POST localhost:8080/api/carts
curl -X POST localhost:8080/api/carts/1/items -H 'Content-Type: application/json' -d '{"bookId":1,"quantity":2}'
curl -X PUT  localhost:8080/api/carts/1/shipping -H 'Content-Type: application/json' -d '{"shippingOptionId":2}'
curl -X POST localhost:8080/api/carts/1/payment -H 'Content-Type: application/json' -d '{"cardNumber":"4111111111111111"}'
```

## Project layout

- `Entities`, `Repositories`, `Dtos`: JPA entities, Spring Data repositories and request/response records, each in one file.
- `BookController`, `ShippingController`, `CartController`: REST endpoints.
- `CartService`: cart, shipping and payment logic.
- `DataSeeder`: sample data.
