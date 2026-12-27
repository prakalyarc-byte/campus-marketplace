# Campus Marketplace

A student resale platform for discovering, selling, and saving second-hand campus essentials. The application connects buyers directly with sellers so books, electronics, furniture, cycles, and hostel supplies stay useful for longer.

## Features

- Registration, password-protected login, logout, and editable student profiles.
- Email ownership verification with expiring, single-use links, resend cooldowns, and optional campus email domain restrictions.
- Seller dashboard with paginated listings, editing, deletion, and sold status.
- Product photos: up to eight validated JPEG/PNG uploads per listing, image gallery, and previews.
- Categories, title and keyword search, price filters, sorting, and pagination.
- Saved items and authenticated access to seller contact information.
- Administrator dashboard with listing removal and a separately provisioned admin account.
- Responsive navigation, accessible forms, empty states, and request feedback.
- Flyway migrations, isolated demonstration data, automated tests, and container deployment.

## Screenshots

Captured from the running application using fictional demonstration accounts and sample listings. Open any image for full resolution.

![Campus Marketplace home with sample listings](docs/screenshots/home.png)

<details>
<summary>Browse marketplace and product details</summary>

**Search, filters, categories, pricing, and availability**

![Browse marketplace](docs/screenshots/browse.png)

**Product photos, condition, seller information, and buyer actions**

![Product details](docs/screenshots/listing.png)

</details>

<details>
<summary>Seller dashboard and listing editor</summary>

**Manage available and sold listings**

![Seller dashboard](docs/screenshots/dashboard.png)

**Edit listing details and uploaded photos**

![Listing editor](docs/screenshots/listing-editor.png)

</details>

<details>
<summary>Wishlist and administrator moderation</summary>

**Saved products**

![Wishlist](docs/screenshots/wishlist.png)

**Administrator listing review and removal**

![Listing moderation](docs/screenshots/moderation.png)

</details>

<details>
<summary>Email verification</summary>

![Successful email verification](docs/screenshots/verification.png)

</details>

<details>
<summary>Mobile marketplace</summary>

<img src="docs/screenshots/mobile.png" alt="Responsive mobile product details and buyer actions" width="320" />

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

Flyway applies the versioned schema, administrator-role, and email-verification migrations to a fresh MySQL database. Hibernate validates the resulting production schema. Back up any existing database before adoption; a database created by the original prototype requires a reviewed Flyway baseline rather than automatic destructive conversion.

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
- Email confirmation verifies ownership when enabled. Campus-domain checking restricts eligible addresses, but enrollment still requires an institutional identity integration. Existing regular accounts must confirm their address when verification is enabled; previously issued tokens cannot bypass that requirement. Administrators are provisioned separately.
- Buyer/seller interaction uses authenticated contact details; payments, shipping, escrow, and live chat are outside this project's scope.
- Back up both MySQL and upload volumes. Storage is local to a single backend deployment; object storage and cleanup of unused uploads are future improvements.
- Demo data references remote Unsplash images; uploaded product photos are served locally. An empty catalog has a bundled illustration fallback.
- No hosting account or domain is needed to clone and run the project. GitHub publication is source delivery, not a public live deployment.

## Project description

Built a full-stack campus resale marketplace using React, TypeScript, Spring Boot, and MySQL, with secure seller ownership, image uploads, search, saved items, administrator moderation, automated integration/browser tests, and Docker deployment.

## Email verification

Public deployment requires email verification. The ordinary local Compose configuration and the explicitly selected `demo` profile can run without it, so development does not require an email account. Native backend startup enables verification by default; set `EMAIL_VERIFICATION_REQUIRED=false` only for local/demo use.

Registration with verification enabled returns a pending-confirmation response and no login token. The email link opens a confirmation page; a button completes confirmation so email link scanners cannot consume links simply by opening them. Links expire in 30 minutes, work once, and are invalidated when a replacement is issued. The database stores only token hashes. Resend requests return a generic message, and per-account cooldowns combine with the existing proxy rate limits. SMTP failures return a temporary-unavailability response and roll back a new registration.

For local testing without a real mail account:

```sh
docker compose -f compose.yaml -f compose.mail-test.yaml up --build -d --wait
```

The application is at `http://localhost:3000` and the captured inbox is at `http://localhost:8025`. Mail stays in this local test inbox; no external email is sent. The inbox port binds only to localhost and is not part of public deployment.

For real delivery, configure `SMTP_HOST`, `SMTP_PORT`, `SMTP_USERNAME`, `SMTP_PASSWORD`, a provider-approved `MAIL_FROM`, and `PUBLIC_APP_URL`. STARTTLS and SMTP authentication are enabled by default. Use `SMTP_SSL=true` and `SMTP_STARTTLS=false` for providers requiring implicit TLS. Mail connection/read/write timeouts are bounded. Credentials belong in the server's secret environment, never Git.

## Public HTTPS deployment

`compose.production.yaml` adds Caddy with automatic HTTPS and persistent certificate storage. It forces email verification and requires an explicit public domain and SMTP host:

```sh
docker compose -f compose.yaml -f compose.production.yaml up --build -d --wait
```

Before public startup, supply `APP_DOMAIN`, `TLS_EMAIL`, verified SMTP settings, unique database passwords, and a random signing secret. Point the domain's DNS at the deployment server and allow inbound ports 80/443. Keep the database and backend private. Caddy handles certificate renewal and HTTP-to-HTTPS redirects; the existing frontend supplies the content security policy and request limits.

No hosting account, public domain, or external mail service is provisioned by these files. A live public URL and real email delivery require those external resources. Email verification cannot establish university enrollment without an institution-controlled domain/identity service.

The email browser test uses the local inbox. With the mail-test stack running, set `EMAIL_VERIFICATION_E2E=true` and run `npx playwright test email-verification.spec.ts` from `frontend/`. The backend suite independently covers expiry, replay, resend rotation/cooldown, pending accounts, legacy-token rejection, malformed tokens, and SMTP rollback. CI runs both the ordinary marketplace workflow and the SMTP capture workflow.
