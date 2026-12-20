# MarketHub Architecture

## 1. Architectural Style: Modular Monolith

MarketHub uses a **modular monolith** architecture in Spring Boot 3.x (Java 21). Each business domain lives in its own top-level package under `com.markethub`, keeping clear boundaries while avoiding the operational overhead of microservices for a three-student team.

Each module follows the same layered structure:

```
<module>/
├── controller/   # REST controllers (thin, no business logic, DTOs only)
├── service/      # Business logic and transaction boundaries
├── repository/   # Spring Data JPA repositories
├── entity/       # JPA entities mapped to PostgreSQL tables
└── dto/          # Request/response Data Transfer Objects
```

## 2. Backend Modules

| Module | Responsibility |
| --- | --- |
| `config` | Security, CORS, OpenAPI/Swagger, global exception handling, shared API responses |
| `auth` | Authentication endpoints, token issuance/validation, registration |
| `user` | User profiles, role assignment (`BUYER`, `SELLER`, `RENTER`, `ADMIN`) |
| `shop` | B2C seller shops and shop metadata |
| `category` | Hierarchical product and rental categories |
| `product` | B2C product catalog, pricing, stock |
| `cart` | Persistent shopping carts and cart items |
| `order` | Order lifecycle and order line items |
| `payment` | Payment records and future Stripe Sandbox integration |
| `rental` | C2C rental item listings and date-based reservations |
| `contract` | Electronic rental contracts and digital signature tracking |
| `review` | Ratings and comments for both products and rental items |

## 3. Frontend Architecture

The React + Vite frontend (`frontend/`) is organized by responsibility:

- `components/` — Reusable UI (`common/`), page chrome (`layout/`), and form inputs (`forms/`)
- `pages/` — Feature pages (`Home`, `Auth`, `Products`, `Shops`, `Cart`, `Orders`, `Rentals`, `Dashboard`, `Admin`)
- `services/` — Centralized Axios client (`api.js`) and domain service modules
- `context/` — Global state providers (`AuthContext`, `CartContext`)
- `routes/` — React Router configuration and `ProtectedRoute` guard
- `styles/` — Design tokens and global CSS variables

## 4. API Design Conventions

- Base path: `/api/v1`
- Standard wrapper: `ApiResponse<T>` for success payloads
- Standard error payload: `ErrorResponse` returned by `GlobalExceptionHandler` (`@RestControllerAdvice`)
- Entities are never returned directly from controllers; always map to DTOs.
- Interactive OpenAPI documentation: `http://localhost:8080/swagger-ui.html`
