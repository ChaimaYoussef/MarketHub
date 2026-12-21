# MarketHub Marketplace Module

## 1. Overview

The **Marketplace** module implements the B2C side of MarketHub:
- **Categories** (`com.markethub.category`) — managed by `ADMIN`.
- **Shops** (`com.markethub.shop`) — created and managed by `SELLER` owners (ownership enforced).
- **Products** (`com.markethub.product`) — full CRUD for `SELLER` owners, public browse/search/filter/pagination for buyers.

## 2. REST API Endpoints

### Categories (`/api/v1/categories`)
| Method | Path | Access | Description |
| --- | --- | --- | --- |
| `GET` | `/api/v1/categories` | Public | List all categories |
| `GET` | `/api/v1/categories/{id}` | Public | Get category details |
| `POST` | `/api/v1/categories` | `ADMIN` | Create a category |
| `PUT` | `/api/v1/categories/{id}` | `ADMIN` | Update a category |
| `DELETE` | `/api/v1/categories/{id}` | `ADMIN` | Delete a category |

### Shops (`/api/v1/shops`)
| Method | Path | Access | Description |
| --- | --- | --- | --- |
| `GET` | `/api/v1/shops` | Public | List all shops |
| `GET` | `/api/v1/shops/my` | `SELLER`, `ADMIN` | List shops owned by the authenticated user |
| `GET` | `/api/v1/shops/{id}` | Public | Get shop details |
| `POST` | `/api/v1/shops` | `SELLER` | Create a new shop |
| `PUT` | `/api/v1/shops/{id}` | `SELLER` (owner), `ADMIN` | Update shop details |

### Products (`/api/v1/products`)
| Method | Path | Access | Description |
| --- | --- | --- | --- |
| `GET` | `/api/v1/products` | Public | Paginated list of active products |
| `GET` | `/api/v1/products/search` | Public | Filter by `keyword`, `categoryId`, `minPrice`, `maxPrice` + pagination |
| `GET` | `/api/v1/products/{id}` | Public | Get product details |
| `POST` | `/api/v1/products` | `SELLER` (owner), `ADMIN` | Create a product inside an owned shop |
| `PUT` | `/api/v1/products/{id}` | `SELLER` (owner), `ADMIN` | Update an owned product |
| `DELETE` | `/api/v1/products/{id}` | `SELLER` (owner), `ADMIN` | Delete an owned product |

## 3. Ownership & Security Rules

- Only `ADMIN` can create, update, or delete categories.
- Sellers can only create/update/delete products inside shops they own (`AccessDeniedException` -> `403 Forbidden` otherwise).
- All responses use DTOs (`CategoryResponse`, `ShopResponse`, `ProductResponse`) wrapped in `ApiResponse<T>`.
