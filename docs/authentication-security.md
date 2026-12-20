# MarketHub Authentication & Security Documentation

## 1. Architecture Overview

MarketHub uses **stateless JWT authentication** integrated with **Spring Security 6** inside the modular monolith backend (`com.markethub.auth`, `com.markethub.user`, `com.markethub.config`).

- **Password hashing:** `BCryptPasswordEncoder` (adaptive salted hash).
- **Token format:** Signed HS256 JWT via `io.jsonwebtoken` (`jjwt` 0.12.6).
- **Secret management:** Configured through the `JWT_SECRET` environment variable (base64-encoded 256-bit+ key). No secrets are hardcoded in source code.
- **Session policy:** `SessionCreationPolicy.STATELESS`.

## 2. API Endpoints

| Method | Path | Access | Description |
| --- | --- | --- | --- |
| `POST` | `/api/v1/auth/register` | Public | Registers a new user (`BUYER`, `SELLER`, or `RENTER`; defaults to `BUYER`). Rejects `ADMIN`. |
| `POST` | `/api/v1/auth/login` | Public | Authenticates email/password and returns a signed JWT + `UserResponse`. |
| `GET` | `/api/v1/auth/me` | Authenticated | Returns the currently authenticated user profile (no password hash). |
| `POST` | `/api/v1/auth/logout` | Authenticated | Stateless logout endpoint (client discards the token). |
| `GET` | `/api/v1/health` | Public | Service health check. |
| `*` | `/api/v1/admin/**` | `ROLE_ADMIN` | Administrative endpoints protected by role check. |

## 3. Academic Security Justifications

### 3.1 Why BCrypt Instead of Plain SHA-256
SHA-256 is a fast general-purpose hash designed for integrity checks. Modern GPUs can compute billions of SHA-256 hashes per second, making brute-force and dictionary attacks feasible. **BCrypt** is intentionally slow and has a configurable work factor (cost), slowing down offline cracking attempts dramatically.

### 3.2 Purpose of Password Salting
A **salt** is a unique random value generated per password and embedded into the BCrypt hash output. It ensures two users with the same password produce different hashes and defeats precomputed rainbow table attacks.

### 3.3 How JWT Authentication Works
1. User sends credentials (`email`, `password`) to `POST /api/v1/auth/login`.
2. Backend verifies credentials via `AuthenticationManager` + `BCryptPasswordEncoder`.
3. Backend issues a signed JWT containing `sub` (email), `roles`, `iat`, and `exp`.
4. React stores the token and sends `Authorization: Bearer <token>` on subsequent requests.
5. `JwtAuthenticationFilter` validates signature and expiration before populating `SecurityContextHolder`.

### 3.4 Authentication vs. Authorization
- **Authentication (AuthN):** Proves *who* the user is (email + password, verified JWT).
- **Authorization (AuthZ):** Determines *what* the user is allowed to do (`BUYER`, `SELLER`, `RENTER`, `ADMIN` role checks via Spring Security and `@PreAuthorize`).

### 3.5 Role & Permission Management
Roles are stored in the normalized `roles` and `user_roles` tables (many-to-many with `users`). Public registration defaults to `BUYER` and explicitly rejects `ADMIN`. `ADMIN` accounts must be seeded or assigned through a controlled administrative process.

### 3.6 Transport Layer Security (TLS / HTTPS)
**JWT does not encrypt or protect data in transit.** In local development, HTTP is used only for convenience and is **not** encrypted. In production deployment, MarketHub **must** run behind HTTPS/TLS so credentials and Bearer tokens cannot be intercepted via man-in-the-middle attacks.

### 3.7 What JWT Protects (and What It Does Not)
- **Protects:** Integrity and authenticity of claims (signature prevents tampering) and expiration window (`exp`).
- **Does NOT protect:** Confidentiality of payload claims (Base64URL-encoded, readable by anyone who holds the token), transport security (requires TLS), or immediate server-side revocation without a denylist/refresh-token store.

## 4. Security Limitations & Production Recommendations

- Serve the application exclusively over **HTTPS** in production.
- Consider storing tokens in `HttpOnly`, `Secure`, `SameSite=Strict` cookies instead of `localStorage` to mitigate XSS token theft.
- Add a Redis or PostgreSQL **token denylist / refresh-token table** (storing hashed refresh tokens) if immediate revocation on logout is required.
- Enable **rate limiting** on `/api/v1/auth/login` and `/api/v1/auth/register`.
