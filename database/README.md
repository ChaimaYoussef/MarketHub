# MarketHub Database

This directory holds the initial PostgreSQL relational schema for **MarketHub**.

## Files

- `schema.sql` — DDL defining the 15 core tables, constraints, indexes, and default role seeds.

## Entities

1. **Identity & Access**: `users`, `roles`, `user_roles`
2. **B2C Marketplace**: `shops`, `categories`, `products`
3. **Shopping Cart**: `carts`, `cart_items`
4. **Orders & Payments**: `orders`, `order_items`, `payments`
5. **C2C Rental Platform**: `rental_items`, `reservations`, `contracts`
6. **Reviews**: `reviews`

## Initialization

When running with `docker-compose.yml`, `schema.sql` is automatically mounted into `/docker-entrypoint-initdb.d/01-schema.sql` and executed on first container startup.

For a manual local PostgreSQL instance:

```bash
psql -U markethub_user -d markethub -f database/schema.sql
```
