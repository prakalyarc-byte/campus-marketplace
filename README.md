# Campus Marketplace

A student resale platform for discovering, selling, and saving second-hand campus essentials. The application connects buyers directly with sellers so books, electronics, furniture, cycles, and hostel supplies stay useful for longer.

## Features

- Registration, password-protected login, logout, and editable student profiles.
- Optional campus email domain restriction.
- Seller dashboard with paginated listings, editing, deletion, and sold status.
- Product photos: up to eight validated JPEG/PNG uploads per listing, image gallery, and previews.
- Categories, title and keyword search, price filters, sorting, and pagination.
- Saved items and authenticated access to seller contact information.
- Administrator dashboard with listing removal and a separately provisioned admin account.
- Responsive navigation, accessible forms, empty states, and request feedback.
- Flyway migrations, isolated demonstration data, automated tests, and container deployment.

## Screenshots

Captured from the running application:

![Campus Marketplace desktop](docs/screenshots/home.png)

<details><summary>Mobile view and product listing</summary>

<img src="docs/screenshots/mobile.png" alt="Mobile marketplace" width="300" />

![Product listing with uploaded photo](docs/screenshots/listing.png)

</details>

## Stack and architecture

| Layer | Technology |
| --- | --- |
| Client | React 18, TypeScript, React Router 7, Bootstrap 5, Vite 6 |
| API | Java 21, Spring Boot 3.5, Spring Security, JJWT |
| Persistence | Spring Data JPA, MySQL 8.4, Flyway |
| Demo/test database | H2 in MySQL compatibility mode |
| Testing | JUnit 5, Spring MockMvc, Playwright/Chromium |
| Deployment | Docker Compose, Nginx, GitHub Actions |

The browser talks to a same-origin `/api` endpoint. Nginx forwards API requests to Spring Boot. Controllers validate request DTOs, services enforce ownership and business rules, and repositories access MySQL through JPA. Images are decoded, checked for size and dimensions, re-encoded as JPEG, and stored in a persistent upload volume.

```text
backend/
  src/main/java/com/campusmarketplace/
    config/ controller/ dto/ entity/ exception/ repository/ security/ service/ specification/
  src/main/resources/db/migration/
  src/test/java/com/campusmarketplace/
frontend/
  src/api/ components/ context/ pages/
  tests/
docs/screenshots/
.github/workflows/ci.yml
compose.yaml
.env.example
```

### Database

`users` own `items`; each item belongs to one `category` and has zero or more `item_images`. `wishlists` join users to items with a unique user/item pair. Foreign keys preserve referential integrity; deleting an item removes its images and saved-item references. Administrators have an explicit database role flag, unavailable through registration and profile updates.

Flyway applies `V1__initial_schema.sql` and `V2__administrator_role.sql` to a fresh MySQL database. Hibernate validates the resulting production schema. Back up any existing database before adoption; a database created by the original prototype requires a reviewed Flyway baseline rather than automatic destructive conversion.

## Run with Docker

Requirements: Docker Engine/Desktop with Compose. Copy `.env.example` to `.env`, set unique database passwords and a random base64 JWT secret, then run:

```sh
docker compose up --build -d
```

Open **http://localhost:3000**. Change `APP_PORT` if needed. The published port binds to localhost by default; set `APP_HOST` explicitly when your hosting environment requires another interface. MySQL and the backend stay on the internal Docker network. Database and uploads persist in named volumes.

Generate a suitable signing secret locally:

```sh
openssl rand -base64 48
```

To provision an administrator, set `ADMIN_EMAIL` and an initial `ADMIN_PASSWORD` of 12?72 UTF-8 bytes before the first startup. The address is reserved from public registration. Existing regular users are never silently promoted. The bootstrap password is used only to create a new administrator; changing it later does not reset an existing account.

```sh
docker compose logs -f backend
docker compose down
```

`down` preserves the volumes. Do not delete volumes containing data you need.

## Native development and demo

Requirements: Java 21, Maven 3.9+, Node.js 22+, npm, and MySQL for the production profile. Ensure `JAVA_HOME` points to Java 21.

For a local demonstration without configuring MySQL:

```sh
cd backend
mvn spring-boot:run -Dspring-boot.run.profiles=demo
```

In another terminal:

```sh
cd frontend
npm ci
npm run dev
```

Open **http://localhost:5173**. Vite proxies `/api` to port 8080. The demo profile uses H2 under `backend/data`, permits Hibernate schema updates, and seeds sample data only into an empty catalog.

Demo-only accounts: `aarav@example.com` and `meera@example.com`; password for both: `Password123!`. These public demonstration credentials and the demo signing key apply only to the explicitly enabled `demo` profile. Never enable that profile on an internet-facing deployment. The normal profile creates no demo users or known passwords.

For native MySQL use, create an empty database and a dedicated database user; export the variables below into the backend process, then run `mvn spring-boot:run`. Spring does not automatically load the root `.env`; Docker Compose does.

| Variable | Purpose |
| --- | --- |
| `DB_URL` | JDBC URL, e.g. `jdbc:mysql://localhost:3306/campus_marketplace` |
| `DB_USERNAME`, `DB_PASSWORD` | Dedicated MySQL credentials |
| `JWT_SECRET` | Required base64 signing key with at least 32 random bytes |
| `CORS_ORIGINS` | Comma-separated allowed frontend origins |
| `CAMPUS_EMAIL_DOMAIN` | Optional exact email domain; empty permits all domains |
| `ADMIN_EMAIL`, `ADMIN_PASSWORD` | Optional initial administrator provisioning |
| `UPLOAD_DIR` | Local image storage directory |
| `PORT` | Backend port, default 8080 |
| `VITE_API_URL` | Frontend API root, default `/api`; set at build time |

## Tests

```sh
cd backend
mvn clean verify
```

The integration suite uses a separate in-memory database and exercises registration, login, campus-domain restrictions, profiles, ownership, validation, search, uploads, wishlists, seller contact, sold status, and moderation.

```sh
cd frontend
npm ci
npm run build
npm audit --audit-level=moderate
npx playwright install chromium
npm run test:e2e
```

Browser tests expect an isolated application at `http://127.0.0.1:5173` by default. Set `PLAYWRIGHT_BASE_URL` for a different origin, e.g. `http://127.0.0.1:3000` for Docker. Provision `admin@example.com` with `AdminTest123!` **only in this disposable test environment**. The tests create unique seller/buyer accounts and listings, verify uploads, editing, wishlist operations, seller contact, sold status, deletion, moderation, and mobile layout. Do not run them against live user data.

GitHub Actions builds both applications, runs backend tests, audits frontend dependencies, and runs the Playwright suite against a disposable Docker/MySQL deployment.

## API

| Area | Routes |
| --- | --- |
| Authentication | `POST /api/auth/register`, `POST /api/auth/login` |
| Profiles | `GET/PUT /api/users/me` |
| Catalog | `GET /api/categories`, `GET /api/items`, `GET /api/items/{id}` |
| Listings | `POST /api/items`, `PUT/DELETE /api/items/{id}`, `GET /api/items/me`, `PATCH /api/items/{id}/sold` |
| Photos | `POST /api/images`, `GET /api/images/{filename}` |
| Saved items | `GET /api/wishlist`, `POST/DELETE /api/wishlist/{itemId}` |
| Seller contact | `GET /api/contact/{itemId}` |
| Administration | `GET /api/admin/items`, `DELETE /api/admin/items/{id}` |

Protected routes require `Authorization: Bearer <token>`. The backend exposes health at `/actuator/health` and OpenAPI at `/swagger-ui.html` when accessed directly on its private service port.

## Deployment and operating limits

- Put the frontend behind HTTPS before exposing it publicly. Configure DNS and TLS at your hosting ingress/reverse proxy. No paid service is required by the application.
- The provided Nginx configuration adds a content security policy, anti-framing headers, request size limits, and API/authentication rate limits. Keep the backend private so those limits cannot be bypassed.
- Passwords use BCrypt; tokens expire after one hour. Logout removes the client session; stateless tokens remain valid until expiration. React escapes user text; there is no raw HTML rendering. CSRF is disabled because API authentication uses explicit bearer headers rather than cookies.
- Campus-domain checking does **not** verify email ownership or enrollment. Email verification/SSO requires an institution or mail provider and is a future integration.
- Buyer/seller interaction uses authenticated contact details; payments, shipping, escrow, and live chat are outside this project's scope.
- Back up both MySQL and upload volumes. Storage is local to a single backend deployment; object storage and cleanup of unused uploads are future improvements.
- Demo data references remote Unsplash images; uploaded product photos are served locally. An empty catalog has a bundled illustration fallback.
- No hosting account or domain is needed to clone and run the project. GitHub publication is source delivery, not a public live deployment.

## Project description

Built a full-stack campus resale marketplace using React, TypeScript, Spring Boot, and MySQL, with secure seller ownership, image uploads, search, saved items, administrator moderation, automated integration/browser tests, and Docker deployment.
