# PlayNow

Online auction web platform. Training project of the *Tecnólogo en Análisis y Desarrollo de Software* program (SENA).

Users publish products, create auctions and bid in real time; the highest bid wins when the auction ends.
The code is written in English and the user interface is in Spanish.

**Live application:** https://playnow-xzer.onrender.com/app/ · **Interactive API documentation:** https://playnow-xzer.onrender.com/docs/

## Repository structure

| Folder | Content |
|---|---|
| `frontend/` | User interface: React 18 + Vite + React Router, ESLint and Vitest |
| `backend/` | REST API: Java 17 + Spring Boot 3 (Web, Data JPA, Validation, BCrypt), migrations in `src/main/resources/db/migration` |
| `database/` | Complete script `playnow.sql` (generated from the migrations), SQL tests, optional least-privilege role; `legacy/` keeps the first design |
| `tests/` | API end-to-end test (`api_smoke_test.sh`) and browser test (`e2e_browser_test.py`) |
| `tools/` | `build_db_script.py`: builds `database/playnow.sql` from the migrations |
| `docs/` | API reference (`API.md`) |
| `.github/` | CI (lint, tests, build, database, integration, releases), keep-alive and Dependabot |
| `Dockerfile`, `render.yaml` | Container image and cloud deployment (Render) |

## Architecture

```
Browser ──> Spring Boot server (single service)
              ├── /app/**   React front-end (static build inside the JAR)
              ├── /docs/    Swagger UI (OpenAPI 3)
              └── /api/**   REST API ──> PostgreSQL (Neon in production)
                   └── /api/auctions/stream  live updates (Server-Sent Events)
```

### Security
* **Sessions with signed tokens (JWT HS256).** Login returns a token that expires in 2 hours; it travels in `Authorization: Bearer`. The server takes the user from the token, never from the request body, so nobody can bid or publish in another user's name.
* **Access rules on the server:** public reading; personal data and writing need a session; audit, reports, the user list, blocking and closing auctions need the administrator role. Users can only change their own data, products and notifications.
* **Brute-force protection:** 5 failed logins lock the email for 15 minutes (HTTP 429).
* Passwords are stored as BCrypt hashes and never returned. Public endpoints only show names, never emails.
* Security headers: Content-Security-Policy, HSTS, X-Frame-Options, nosniff, Referrer-Policy. Styled error pages without technical details.
* Secrets only in environment variables (`DB_PASSWORD`, `JWT_SECRET`), never in Git. The Docker image runs without administrator permissions.

### Data and business rules
* Layers: `controller` → `service` → `repository` → `model`, with `dto` records and a global exception handler.
* **Migrations:** the application creates and updates the database by itself when it starts (`V1` schema, `V2` improvements, `V3` sample data), recording each one in `schema_history` with a checksum.
* **Rules in the database too:** a trigger checks every bid (open auction, not the seller, minimum amount) with a row lock, a unique index allows one active auction per product, emails are unique ignoring upper/lower case.
* **Concurrency:** optimistic locking (`@Version`) on auctions; two simultaneous bids never overwrite each other.
* **Audit:** triggers record every change in `audit_log`, with the application user who made it and the origin (API, automatic closing, sample data). The log cannot be modified; entries older than a year move to `audit_log_archive` every month.
* **Logical delete** of products (history is kept), `updated_at` columns, product photos stored in the database (JPG/PNG/WEBP up to 2 MB, type checked by content), trigram index for searches, report view `v_auction_summary`.
* A scheduled task closes expired auctions every minute and notifies the winner and the seller.

## Run locally

Requirements: Java 17, Maven 3.9, Node.js 22, PostgreSQL 16.

1. Create an empty database (the application creates the tables):
   ```bash
   createdb -U postgres playnow
   ```
2. Set the environment variables (never written in the code):
   ```bash
   # Windows (open a new terminal afterwards)
   setx DB_PASSWORD "your_password"
   setx JWT_SECRET "a-long-random-text-of-at-least-32-characters"
   # Linux / macOS
   export DB_PASSWORD=your_password JWT_SECRET=a-long-random-text-of-at-least-32-characters
   ```
   Optional: `DB_URL` (default `jdbc:postgresql://localhost:5432/playnow`), `DB_USER` (default `postgres`).
   Without `JWT_SECRET` the server uses a temporary key and sessions end when it restarts.
3. Start the API (port 8082): `cd backend && mvn spring-boot:run`
4. Start the front-end (port 5173): `cd frontend && npm install && npm run dev`, then open `http://localhost:5173/app/`.

To start again from zero with the sample data, run `database/playnow.sql` (it deletes and recreates the tables).

### Tests

| Command | What it checks |
|---|---|
| `cd backend && mvn test` | Back-end unit tests (JUnit 5 + Mockito) |
| `cd frontend && npm run lint && npm test` | ESLint and front-end unit tests (Vitest + Testing Library) |
| `psql -d playnow -f database/tests/db_tests.sql` | Database rules, triggers and audit (changes are rolled back) |
| `bash tests/api_smoke_test.sh` | The whole API with the application running (needs curl and jq) |
| `python tests/e2e_browser_test.py` | Real browser: login, live bids, photo upload, audit (needs Playwright) |

GitHub Actions runs all of them except the browser test on every push.

### Test accounts

| Role | Email | Password |
|---|---|---|
| Client | andres.rojas@correo.com | 123456 |
| Administrator | laura.mendoza@correo.com | 123456 |

## Deployment

* **Application:** Render Blueprint (`render.yaml`) builds the `Dockerfile`, which compiles the front-end, packages it inside the Spring Boot JAR, runs the unit tests and starts the server. On start, pending migrations are applied to Neon.
* **Environment variables in Render:** `DB_URL` (`jdbc:postgresql://HOST/neondb?sslmode=require`), `DB_USER`, `DB_PASSWORD`; `JWT_SECRET` is generated by Render.
* **Optional least privilege:** `database/security/app_role.sql` creates the role `playnow_app` (only reads and writes data). Then use it in `DB_USER`/`DB_PASSWORD` and put the owner in `DB_MIGRATION_USER`/`DB_MIGRATION_PASSWORD`.
* The *Keep alive* workflow calls `/api/health` every 10 minutes so the free service does not fall asleep.
* Pushing a tag `v*` publishes a GitHub release with the compiled JAR, the front-end build and the test reports.
