# Validation

Validated locally on 27 December 2026.

| Check | Result |
| --- | --- |
| Spring Boot integration suite | 7 tests passed; zero failures, errors, or skips |
| TypeScript and production Vite build | Passed |
| npm dependency audit | Zero known vulnerabilities at verification time |
| Docker Compose image builds | Passed for backend and frontend |
| MySQL 8.4 migration and schema validation | Both Flyway migrations applied; application started successfully |
| Backend and database readiness probes | Healthy |
| Chromium browser suite against Docker/MySQL | 3 tests passed |
| Mobile viewport | Navigation, search, and no horizontal overflow verified at 390px |

The backend suite covers registration/login, domain restrictions, case normalization, duplicate accounts, invalid credentials/tokens, profile updates, ownership, malformed listing input, unsafe image URLs, pagination bounds, price ranges, CORS, image validation/retrieval, wishlist behavior, seller contact, sold status, moderation, and dependent record cleanup.

The browser suite covers seller registration, photo upload, publishing, editing, buyer registration, saving/removing wishlist items, seller contact, marking sold, disabling contact for sold items, deletion, admin moderation, logout, and mobile browsing. Screenshots in this directory were captured from the running application.

This is functional and targeted security verification, not an exhaustive penetration test. Campus email ownership and enrollment verification require an external mail/identity integration. Public hosting, DNS, TLS certificates, and production backups must be configured for the chosen deployment environment. See the root README for deployment requirements and operating limits.
