-- MarketHub Initial Relational Schema (PostgreSQL 16+)
-- Covers both B2C Marketplace and C2C Rental Platform entities.

CREATE EXTENSION IF NOT EXISTS "pgcrypto";

-- =============================================================================
-- 1. Identity & Access Control
-- =============================================================================

CREATE TABLE IF NOT EXISTS roles (
    id          BIGSERIAL PRIMARY KEY,
    name        VARCHAR(30) NOT NULL UNIQUE,
    description VARCHAR(255),
    created_at  TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    CONSTRAINT chk_role_name CHECK (name IN ('BUYER', 'SELLER', 'RENTER', 'ADMIN'))
);

CREATE TABLE IF NOT EXISTS users (
    id              BIGSERIAL PRIMARY KEY,
    email           VARCHAR(255) NOT NULL UNIQUE,
    password_hash   VARCHAR(255) NOT NULL,
    first_name      VARCHAR(100) NOT NULL,
    last_name       VARCHAR(100) NOT NULL,
    phone           VARCHAR(30),
    is_active       BOOLEAN NOT NULL DEFAULT TRUE,
    created_at      TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at      TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE IF NOT EXISTS user_roles (
    user_id     BIGINT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    role_id     BIGINT NOT NULL REFERENCES roles(id) ON DELETE RESTRICT,
    assigned_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    PRIMARY KEY (user_id, role_id)
);

-- =============================================================================
-- 2. B2C Marketplace: Shops, Categories, Products
-- =============================================================================

CREATE TABLE IF NOT EXISTS shops (
    id          BIGSERIAL PRIMARY KEY,
    owner_id    BIGINT NOT NULL REFERENCES users(id) ON DELETE RESTRICT,
    name        VARCHAR(150) NOT NULL UNIQUE,
    slug        VARCHAR(160) NOT NULL UNIQUE,
    description TEXT,
    logo_url    VARCHAR(500),
    is_active   BOOLEAN NOT NULL DEFAULT TRUE,
    created_at  TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at  TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE IF NOT EXISTS categories (
    id          BIGSERIAL PRIMARY KEY,
    parent_id   BIGINT REFERENCES categories(id) ON DELETE SET NULL,
    name        VARCHAR(100) NOT NULL UNIQUE,
    slug        VARCHAR(120) NOT NULL UNIQUE,
    description TEXT,
    created_at  TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE IF NOT EXISTS products (
    id              BIGSERIAL PRIMARY KEY,
    shop_id         BIGINT NOT NULL REFERENCES shops(id) ON DELETE CASCADE,
    category_id     BIGINT NOT NULL REFERENCES categories(id) ON DELETE RESTRICT,
    title           VARCHAR(200) NOT NULL,
    slug            VARCHAR(220) NOT NULL UNIQUE,
    description     TEXT,
    price           NUMERIC(12, 2) NOT NULL CHECK (price >= 0),
    stock_quantity  INTEGER NOT NULL DEFAULT 0 CHECK (stock_quantity >= 0),
    image_url       VARCHAR(500),
    is_active       BOOLEAN NOT NULL DEFAULT TRUE,
    created_at      TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at      TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

-- =============================================================================
-- 3. Shopping Cart
-- =============================================================================

CREATE TABLE IF NOT EXISTS carts (
    id          BIGSERIAL PRIMARY KEY,
    user_id     BIGINT NOT NULL UNIQUE REFERENCES users(id) ON DELETE CASCADE,
    created_at  TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at  TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE IF NOT EXISTS cart_items (
    id          BIGSERIAL PRIMARY KEY,
    cart_id     BIGINT NOT NULL REFERENCES carts(id) ON DELETE CASCADE,
    product_id  BIGINT NOT NULL REFERENCES products(id) ON DELETE CASCADE,
    quantity    INTEGER NOT NULL CHECK (quantity > 0),
    added_at    TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    UNIQUE (cart_id, product_id)
);

-- =============================================================================
-- 4. Orders & Payments
-- =============================================================================

CREATE TABLE IF NOT EXISTS orders (
    id                      BIGSERIAL PRIMARY KEY,
    buyer_id                BIGINT NOT NULL REFERENCES users(id) ON DELETE RESTRICT,
    order_number            VARCHAR(50) NOT NULL UNIQUE,
    status                  VARCHAR(30) NOT NULL DEFAULT 'PENDING_PAYMENT',
    total_amount            NUMERIC(12, 2) NOT NULL CHECK (total_amount >= 0),
    currency                VARCHAR(3) NOT NULL DEFAULT 'EUR',
    shipping_address        TEXT,
    external_payment_id     VARCHAR(150) UNIQUE,
    payment_failure_reason  VARCHAR(500),
    cancellation_reason     VARCHAR(500),
    paid_at                 TIMESTAMPTZ,
    cancelled_at            TIMESTAMPTZ,
    created_at              TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at              TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    CONSTRAINT chk_order_status CHECK (
        status IN ('PENDING_PAYMENT', 'PAID', 'CANCELLED')
    )
);

CREATE TABLE IF NOT EXISTS order_items (
    id              BIGSERIAL PRIMARY KEY,
    order_id        BIGINT NOT NULL REFERENCES orders(id) ON DELETE CASCADE,
    product_id      BIGINT NOT NULL REFERENCES products(id) ON DELETE RESTRICT,
    shop_id         BIGINT NOT NULL REFERENCES shops(id) ON DELETE RESTRICT,
    product_title   VARCHAR(200) NOT NULL,
    shop_name       VARCHAR(150) NOT NULL,
    quantity        INTEGER NOT NULL CHECK (quantity > 0),
    unit_price      NUMERIC(12, 2) NOT NULL CHECK (unit_price >= 0),
    subtotal        NUMERIC(12, 2) NOT NULL CHECK (subtotal >= 0)
);

CREATE TABLE IF NOT EXISTS payments (
    id                  BIGSERIAL PRIMARY KEY,
    order_id            BIGINT REFERENCES orders(id) ON DELETE SET NULL,
    payer_id            BIGINT NOT NULL REFERENCES users(id) ON DELETE RESTRICT,
    provider            VARCHAR(30) NOT NULL DEFAULT 'STRIPE_SANDBOX',
    provider_payment_id VARCHAR(150) UNIQUE,
    amount              NUMERIC(12, 2) NOT NULL CHECK (amount >= 0),
    currency            CHAR(3) NOT NULL DEFAULT 'EUR',
    status              VARCHAR(30) NOT NULL DEFAULT 'PENDING',
    created_at          TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at          TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    CONSTRAINT chk_payment_status CHECK (
        status IN ('PENDING', 'SUCCEEDED', 'FAILED', 'CANCELLED', 'REFUNDED')
    )
);

-- =============================================================================
-- 5. C2C Rental Platform: Rental Items, Reservations, Electronic Contracts
-- =============================================================================

CREATE TABLE IF NOT EXISTS rental_items (
    id              BIGSERIAL PRIMARY KEY,
    owner_id        BIGINT NOT NULL REFERENCES users(id) ON DELETE RESTRICT,
    category_id     BIGINT NOT NULL REFERENCES categories(id) ON DELETE RESTRICT,
    title           VARCHAR(200) NOT NULL,
    description     TEXT,
    daily_rate      NUMERIC(10, 2) NOT NULL CHECK (daily_rate >= 0),
    deposit_amount  NUMERIC(10, 2) NOT NULL DEFAULT 0 CHECK (deposit_amount >= 0),
    location        VARCHAR(150),
    image_url       VARCHAR(500),
    is_available    BOOLEAN NOT NULL DEFAULT TRUE,
    created_at      TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at      TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE IF NOT EXISTS reservations (
    id              BIGSERIAL PRIMARY KEY,
    rental_item_id  BIGINT NOT NULL REFERENCES rental_items(id) ON DELETE RESTRICT,
    renter_id       BIGINT NOT NULL REFERENCES users(id) ON DELETE RESTRICT,
    start_date      DATE NOT NULL,
    end_date        DATE NOT NULL,
    total_price     NUMERIC(12, 2) NOT NULL CHECK (total_price >= 0),
    status          VARCHAR(30) NOT NULL DEFAULT 'REQUESTED',
    created_at      TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at      TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    CONSTRAINT chk_reservation_dates CHECK (end_date >= start_date),
    CONSTRAINT chk_reservation_status CHECK (
        status IN ('REQUESTED', 'APPROVED', 'ACTIVE', 'COMPLETED', 'CANCELLED', 'REJECTED')
    )
);

CREATE TABLE IF NOT EXISTS contracts (
    id                  BIGSERIAL PRIMARY KEY,
    reservation_id      BIGINT NOT NULL UNIQUE REFERENCES reservations(id) ON DELETE CASCADE,
    contract_number     VARCHAR(60) NOT NULL UNIQUE,
    document_url        VARCHAR(500),
    owner_signed_at     TIMESTAMPTZ,
    renter_signed_at    TIMESTAMPTZ,
    signature_hash      VARCHAR(255),
    status              VARCHAR(30) NOT NULL DEFAULT 'DRAFT',
    created_at          TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at          TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    CONSTRAINT chk_contract_status CHECK (
        status IN ('DRAFT', 'PENDING_SIGNATURE', 'SIGNED', 'CANCELLED')
    )
);

-- =============================================================================
-- 6. Reviews (Marketplace Products & Rental Items)
-- =============================================================================

CREATE TABLE IF NOT EXISTS reviews (
    id              BIGSERIAL PRIMARY KEY,
    author_id       BIGINT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    product_id      BIGINT REFERENCES products(id) ON DELETE CASCADE,
    rental_item_id  BIGINT REFERENCES rental_items(id) ON DELETE CASCADE,
    rating          SMALLINT NOT NULL CHECK (rating BETWEEN 1 AND 5),
    comment         TEXT,
    created_at      TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at      TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    CONSTRAINT chk_review_target CHECK (
        (product_id IS NOT NULL AND rental_item_id IS NULL) OR
        (product_id IS NULL AND rental_item_id IS NOT NULL)
    )
);

-- Seed default roles
INSERT INTO roles (name, description) VALUES
    ('BUYER', 'Customer who purchases products from B2C shops'),
    ('SELLER', 'Professional seller who manages shops and products'),
    ('RENTER', 'Individual who rents or lists C2C rental objects'),
    ('ADMIN', 'Platform administrator')
ON CONFLICT (name) DO NOTHING;

-- Helpful indexes
CREATE INDEX IF NOT EXISTS idx_products_shop_id ON products(shop_id);
CREATE INDEX IF NOT EXISTS idx_products_category_id ON products(category_id);
CREATE INDEX IF NOT EXISTS idx_cart_items_cart_id ON cart_items(cart_id);
CREATE INDEX IF NOT EXISTS idx_orders_buyer_id ON orders(buyer_id);
CREATE INDEX IF NOT EXISTS idx_orders_status ON orders(status);
CREATE INDEX IF NOT EXISTS idx_order_items_order_id ON order_items(order_id);
CREATE INDEX IF NOT EXISTS idx_order_items_shop_id ON order_items(shop_id);
CREATE INDEX IF NOT EXISTS idx_rental_items_owner_id ON rental_items(owner_id);
CREATE INDEX IF NOT EXISTS idx_reservations_rental_item_id ON reservations(rental_item_id);
CREATE INDEX IF NOT EXISTS idx_reservations_renter_id ON reservations(renter_id);
CREATE INDEX IF NOT EXISTS idx_reviews_product_id ON reviews(product_id);
CREATE INDEX IF NOT EXISTS idx_reviews_rental_item_id ON reviews(rental_item_id);
