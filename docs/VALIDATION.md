# Validation

Validated locally on 27 December 2026.

| Check | Result |
| --- | --- |
| Spring Boot integration suite | 12 tests passed; zero failures, errors, or skips |
| TypeScript and production Vite build | Passed |
| npm dependency audit | Zero known vulnerabilities at verification time |
| Docker Compose image builds | Passed for backend and frontend |
| MySQL 8.4 migration and schema validation | All three Flyway migrations applied; application started successfully |
| Backend and database readiness probes | Healthy |
| Chromium browser suite against Docker/MySQL | 3 tests passed |
| Mobile viewport | Navigation, search, and no horizontal overflow verified at 390px |

The backend suite covers registration/login, domain restrictions, case normalization, duplicate accounts, invalid credentials/tokens, profile updates, ownership, malformed listing input, unsafe image URLs, pagination bounds, price ranges, CORS, image validation/retrieval, wishlist behavior, seller contact, sold status, moderation, and dependent record cleanup.

The browser suite covers seller registration, photo upload, publishing, editing, buyer registration, saving/removing wishlist items, seller contact, marking sold, disabling contact for sold items, deletion, admin moderation, logout, and mobile browsing. Screenshots in this directory were captured from the running application.

This is functional and targeted security verification, not an exhaustive penetration test. Campus email ownership and enrollment verification require an external mail/identity integration. Public hosting, DNS, TLS certificates, and production backups must be configured for the chosen deployment environment. See the root README for deployment requirements and operating limits.

## Email verification and HTTPS follow-up

The expanded backend suite includes five email-verification tests covering pending login rejection, confirmation, token hashing, expiry, one-time use, resend rotation/cooldowns, generic unknown-account responses, registration rollback on SMTP errors, and rejection of pre-verification JWTs.

The production Compose override and Caddy configuration were validated locally using reserved example domains. Public certificate issuance, public reachability, DNS, external inbox delivery, and university enrollment are not verified: no hosting account, public domain, SMTP provider, or campus domain was supplied. The local SMTP capture stack requires no external account and sends no external mail.

The dedicated Chromium SMTP test passed against the MySQL-backed capture stack: registration returned no session, a message arrived in the local inbox, confirmation enabled login, the URL fragment was removed, and replay was rejected. The frontend production build passed with the verification screens included.
