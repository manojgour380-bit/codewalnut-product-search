# codewalnut-product-search

A small product search API (Spring Boot) and a React search page.

## Structure

- `beckend/catalog` – Spring Boot 4.2 / Java 21 REST API with an in-memory, seeded product catalog
- `frontend` – React 19 + Vite single search page

## Requirements

- JDK 21 or later
- Node.js 20 or later

## Run

Backend (port 8080):

```bash
cd beckend/catalog
./mvnw spring-boot:run        # Windows: mvnw.cmd spring-boot:run
```

Frontend (port 5173, proxies `/api` to the backend):

```bash
cd frontend
npm install
npm run dev
```

Open http://localhost:5173.

## Test

```bash
cd beckend/catalog && ./mvnw test
cd frontend && npm test
```

## API

`GET /api/products/search`

| Param      | Type    | Default | Notes                                           |
|------------|---------|---------|-------------------------------------------------|
| `q`        | string  |         | Case-insensitive match on name or description   |
| `category` | string  |         | Exact category, case-insensitive                |
| `minPrice` | decimal |         | Inclusive                                       |
| `maxPrice` | decimal |         | Inclusive; must be ≥ `minPrice`                 |
| `inStock`  | boolean |         | Omit for all products                           |
| `sort`     | string  | `name`  | `name`, `price_asc`, `price_desc`               |
| `page`     | int     | `0`     | Zero-based                                      |
| `size`     | int     | `10`    | 1–50                                            |

Response:

```json
{ "items": [ { "id": 1, "name": "...", "description": "...", "category": "...", "price": 3.99, "inStock": true } ],
  "page": 0, "size": 10, "totalItems": 20, "totalPages": 2 }
```

Invalid input (bad sort, negative page, size out of range, `minPrice > maxPrice`) returns `400`.

`GET /api/products/categories` returns the distinct category names, sorted.

Example: `curl "http://localhost:8080/api/products/search?q=bamboo&sort=price_asc"`

## Design notes

Backend packages under `com.codewalnut.catalog`:

| Package      | Contents                                                                 |
|--------------|--------------------------------------------------------------------------|
| `controller` | `ProductController`: HTTP endpoints only, no business logic             |
| `service`    | `ProductSearchService` interface; `impl.ProductSearchServiceImpl` holds validation, filtering, sorting, paging |
| `repository` | `ProductRepository` interface and `InMemoryProductRepository` seed data |
| `model`      | `Product` domain record                                                  |
| `dto`        | `ProductSearchRequest`, `ProductResponse`, `ProductPageResponse`         |
| `exception`  | `InvalidSearchException` and `GlobalExceptionHandler` (problem JSON)    |

- Data lives in an in-memory repository so the project runs with no database. Moving to MongoDB
  or JPA means adding another `ProductRepository` implementation; the service doesn't change.
- The API returns DTOs, not the domain model, so the response shape can stay stable if the model changes.
- Errors come back as RFC 9457 problem JSON, e.g.
  `{"title":"Invalid search request","status":400,"detail":"minPrice must not be greater than maxPrice"}`.
- Login, admin features and deployment are out of scope.

## AI usage

<!-- Edit to describe your own use. -->
I used an AI coding assistant (Kiro) to scaffold the code, tests and this README. I checked the
result by reading every file, running the backend and frontend test suites, and running the
app locally to exercise search, filters, sorting and pagination by hand.
