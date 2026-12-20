# MarketHub

**MarketHub** is a hybrid full-stack web application combining:

1. **B2C Marketplace** — Professional sellers create shops and sell products to customers.
2. **C2C Rental Platform** — Individuals list objects for rent and reserve items from other users.

Supported roles: `BUYER`, `SELLER`, `RENTER`, `ADMIN`.

> **Note:** This repository currently contains the project foundation and initial architecture. Frontend previews use demonstration data and are not yet connected to live backend persistence.

## Technologies Used

- **Backend:** Java 21, Spring Boot 3.x, Maven, Spring Web, Spring Data JPA, Spring Security, Validation, Lombok, Springdoc OpenAPI
- **Frontend:** React 18, Vite, JavaScript (JSX), React Router, Axios
- **Database:** PostgreSQL 16
- **Containerization:** Docker & Docker Compose
- **Version Control:** Git & GitHub

## Folder Structure

```text
MarketHub/
├── backend/                # Spring Boot modular monolith
├── frontend/               # React + Vite SPA
├── database/               # PostgreSQL schema and documentation
├── docs/                   # Architecture documentation
├── docker-compose.yml      # Local multi-container stack
├── .env.example            # Environment variable template
├── .gitignore
└── README.md
```

## Prerequisites

- **Java 21** (JDK)
- **Maven 3.9+** (for running backend locally outside Docker)
- **Node.js 20+** and **npm 10+**
- **PostgreSQL 16+** (optional if using Docker)
- **Docker** and **Docker Compose**
- **Git**

## Getting Started

### 1. Environment Variables

Copy `.env.example` to `.env` and adjust values for your local environment:

```bash
cp .env.example .env
```

Never commit `.env` or real API keys.

### 2. Run with Docker Compose

```bash
docker compose up --build
```

Services:
- **Frontend:** http://localhost:5173
- **Backend API:** http://localhost:8080/api/v1
- **Swagger UI:** http://localhost:8080/swagger-ui.html
- **PostgreSQL:** `localhost:5432` (database: `markethub`, user: `markethub_user`)

### 3. Run the Backend Locally

```bash
cd backend
mvn spring-boot:run -Dspring-boot.run.profiles=dev
```

### 4. Run the Frontend Locally

```bash
cd frontend
npm install
npm run dev
```

## Git Workflow

Branching strategy for the development team:

- `main` — Production-ready releases
- `develop` — Integration branch
- `feature/authentication` — Auth & user management
- `feature/marketplace` — Shops, categories, products, cart, orders
- `feature/payment` — Stripe Sandbox integration
- `feature/rental` — C2C rental items & reservations
- `feature/contract` — Electronic contracts & digital signatures

Open pull requests from feature branches into `develop`.
