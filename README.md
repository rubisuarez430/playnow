# PlayNow

Online auction web platform. Training project of the *Tecnólogo en Análisis y Desarrollo de Software* program (SENA).

Users publish products, create auctions and bid in real time; the highest bid wins when the auction ends.
The code is written in English and the user interface is in Spanish.

## Repository structure

| Folder | Content |
|---|---|
| `frontend/` | User interface: React 18 + Vite + React Router |
| `backend/` | REST API: Java 17 + Spring Boot 3 (Web, Data JPA, Validation, BCrypt) |
| `database/` | PostgreSQL script `playnow.sql` (schema, audit triggers and sample data); `legacy/` keeps the first design (MySQL Workbench) |
| `docs/` | API reference (`API.md`) |
| `.github/workflows/` | Continuous integration (build, unit tests, artifacts and releases) |
| `Dockerfile`, `render.yaml` | Container image and cloud deployment (Render) |

## Architecture

```
Browser ──> Spring Boot server (single service)
              ├── /app/**  React front-end (static build inside the JAR)
              └── /api/**  REST API ──> PostgreSQL (Neon in production)
```

* Layers in the back-end: `controller` → `service` → `repository` → `model`, with `dto` records for requests and responses and a global exception handler.
* Passwords are stored as BCrypt hashes and never returned by the API.
* A scheduled task closes expired auctions every minute and notifies the winner and the seller.
* Every insert, update and delete on `users`, `products`, `auctions` and `bids` is recorded in `audit_log` by database triggers (password hashes are excluded). Administrators see it in the **Auditoría** tab of the admin panel or at `GET /api/audit`.

## Run locally

Requirements: Java 17, Maven 3.9, Node.js 20, PostgreSQL 16.

1. Create the database and load the script:
   ```bash
   createdb -U postgres playnow
   psql -U postgres -d playnow -f database/playnow.sql
   ```
2. Set the database password as an environment variable (it is never written in the code):
   ```bash
   # Windows
   setx DB_PASSWORD "your_password"
   # Linux / macOS
   export DB_PASSWORD=your_password
   ```
   Optional variables: `DB_URL` (default `jdbc:postgresql://localhost:5432/playnow`) and `DB_USER` (default `postgres`).
3. Start the API (port 8082):
   ```bash
   cd backend
   mvn spring-boot:run
   ```
4. Start the front-end (port 5173):
   ```bash
   cd frontend
   npm install
   npm run dev
   ```
   Open `http://localhost:5173/app/`.

Run the unit tests with `mvn test` inside `backend/`.

### Test accounts

| Role | Email | Password |
|---|---|---|
| Client | andres.rojas@correo.com | 123456 |
| Administrator | laura.mendoza@correo.com | 123456 |

## Deployment

* **Database:** run `database/playnow.sql` in the Neon SQL Editor.
* **Application:** Render Blueprint (`render.yaml`) builds the `Dockerfile`, which compiles the front-end, packages it inside the Spring Boot JAR, runs the unit tests and starts the server.
* Environment variables in Render: `DB_URL` (`jdbc:postgresql://HOST/neondb?sslmode=require`), `DB_USER`, `DB_PASSWORD`.
* Pushing a tag `v*` publishes a GitHub release with the compiled JAR, the front-end build and the test reports.
