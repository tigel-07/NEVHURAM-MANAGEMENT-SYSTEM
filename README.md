# Nevhuram Management System

Private staff application for Nevhuram Builders & Construction, separate from its public website. This repository never depends on the public website's files.

## Start locally

Open two PowerShell terminals in the project root.

**Backend and PostgreSQL**

```powershell
cd backend
docker compose up
```

Use `docker compose up --build` on the first run and after changing backend code or dependencies. To create the first administrator, run `docker compose run --rm backend --app.bootstrap-admin=true` from this folder in another terminal.

**Frontend**

```powershell
cd frontend
npm.cmd run dev
```

On a fresh checkout, run `npm.cmd ci` in frontend first. Open http://127.0.0.1:5173/login. Vite forwards API requests to the backend on port 8081.

## Current state ? 29 November 2026

- PostgreSQL 17.12 is running with a persistent named volume. The real database connection, Flyway, Hibernate validation, backend health and frontend API proxy were verified.
- Authentication and account management are implemented: login/logout, ADMIN/STAFF roles, administrator-created STAFF accounts and deactivation. No real administrator or default account has been created automatically.
- The frontend production build and PostgreSQL-backed authentication checks pass. Browser layout and interactive UI checks remain blocked by browser access tooling.
- Client records are implemented for ADMIN users: creation, search, pagination, editing and archiving with responsible-user metadata. Projects, Documents, progress and Dashboard business data remain unimplemented. No business figures are invented.

See [project context](docs/project-context.md), [implementation plan](docs/implementation-plan.md), [development plan](docs/development-plan.md) and [authentication design](docs/authentication-design.md).

## Structure and prerequisites

```text
frontend/   React JSX, Vite, Tailwind, React Router; features and shared API client
backend/    Java 25 Spring Boot, feature packages, migrations and Maven Wrapper
docs/       Architecture, decisions, implementation plan and verified status
backend/scripts/    Local environment launcher and HTTP verification
backend/compose.yaml    Java backend and PostgreSQL, localhost ports and persistent database volume
backend/.env.example    Placeholder database configuration; no credentials
```

Frontend features live under src/features; shared layout is in src/components/layout and API requests are in src/services/api.js. Backend base package is com.nevhuram.management; auth/users contain implemented functionality, security/common/config contain shared concerns. Other feature directories are intentionally empty until implemented. Git does not track empty directories.

Required: JDK 25, a Node version compatible with Vite (20.19+ or 22.12+), npm and Docker Desktop/Engine with Compose, or a separately configured PostgreSQL server. The wrapper downloads Maven 3.9.16; a global Maven install is optional. Initial dependency/image downloads require internet access. No global tools are installed by this repository.

Pinned frontend dependencies are recorded in package.json and package-lock.json. Backend uses Spring Boot 4.1.3 and springdoc 3.2.0, matching the [official compatibility matrix](https://springdoc.org/). PostgreSQL is pinned to 17.12. Flyway owns schema changes; Hibernate stays ddl-auto=validate. V1 creates staff_account and V2 creates client records; do not edit an applied migration.

## Alternative host-Java setup and test commands (Windows PowerShell)

Run these commands from the backend folder. Existing ignored .env is already configured on this machine; preserve it. On a fresh checkout only, copy .env.example to .env and replace every placeholder with your own local database name, user and strong password. Set a real POSTGRES_PORT. Never commit credentials or paste passwords into chat.

Default development ports are frontend 5173, backend 8080 and PostgreSQL 5432. Existing services on this machine occupy 5432/8080; leave them alone. This project's local configuration uses PostgreSQL 5433, backend 8081 and frontend 5173.

1. Start PostgreSQL explicitly:

```powershell
docker compose config --quiet
docker compose up -d --wait postgres
docker compose ps
```

The named volume retains data. `docker compose down` stops this project's infrastructure without removing its volume. Do not use volume deletion or database resets to solve configuration issues. Changing environment credentials does not change credentials already stored inside an existing database volume.

2. Build and verify against PostgreSQL:

```powershell
.\scripts\Start-Backend.ps1 -Action Verify
```

This enables RUN_DB_TESTS=true and runs Maven verify. Authentication tests create a fresh randomly named schema, use generated test credentials and remove only that owned schema afterwards. They never create test staff in the real public schema. Ordinary Maven verify without that opt-in skips database tests; skipped tests are not database passes.

3. Create the first administrator, once, in your own interactive PowerShell terminal:

```powershell
.\scripts\Start-Backend.ps1 -Action Bootstrap
```

The packaged application runs without an HTTP server and prompts for login name, display name and a hidden password with confirmation. Login names use 3?64 letters, numbers, dots, underscores or hyphens and are normalised to lowercase. Passwords require at least 12 characters and at most 72 UTF-8 bytes. Never trim or share the chosen password. The command refuses non-interactive execution and refuses if an administrator already exists. Do not run bootstrap through Maven: the hidden prompt needs a real console.

No public setup endpoint or default password exists. Additional administrator provisioning, password changes and recovery are not implemented in this milestone; agree the controlled recovery process before pilot use. Do not delete an administrator or database to regain access.

4. Start the backend:

```powershell
.\scripts\Start-Backend.ps1 -Port 8081
```

5. In a separate terminal:

```powershell
Set-Location frontend
npm.cmd ci
npm.cmd run dev
```

Open http://127.0.0.1:5173/login and use the administrator credentials you chose locally. ADMIN can open Users, create STAFF accounts and deactivate accounts. Credentials must be shared privately with the intended staff member. The last active administrator cannot be deactivated. Deactivation preserves the account row and blocks existing sessions on their next API request.

Use 127.0.0.1 consistently while testing sessions. localhost and 127.0.0.1 are different cookie hosts.

6. With both servers running, verify the real HTTP/proxy setup from another backend-folder terminal:

```powershell
.\scripts\Test-Foundation.ps1 -BackendPort 8081 -FrontendPort 5173
```

Health: http://127.0.0.1:8081/api/health. Local Swagger: http://127.0.0.1:8081/swagger-ui/index.html. Health is a minimal process endpoint; startup still requires PostgreSQL. The test checks direct/proxied health, denied business requests and local OpenAPI. Unauthenticated protected requests return 401; authenticated users without permission receive 403. Business APIs remain denied even for ADMIN until implemented.

Stop owned frontend/backend terminals with Ctrl+C. Docker is managed separately; no script silently starts Docker or deletes data.

## Exactly who reads each environment file

| File | Reader and purpose |
| --- | --- |
| backend/.env | Docker Compose reads POSTGRES_DB, POSTGRES_USER, POSTGRES_PASSWORD and POSTGRES_PORT for local PostgreSQL. Start-Backend.ps1 explicitly reads those same keys and supplies DB_URL/DB_USERNAME/DB_PASSWORD to the backend process, without printing them. |
| backend/.env.example | Template for backend/.env. Docker Compose reads the copy. Spring Boot receives database values through process environment variables. |
| frontend/.env | Vite reads API_PROXY_TARGET for its server-side development proxy. On this machine it is http://127.0.0.1:8081. |

The local helper accepts unquoted literal .env values; it never executes file content and restores previous process environment values after exit. Keep generated credentials intact. Do not use shell expressions or quoted/escaped values with this simple helper. Never place secrets in VITE_ variables, which are browser-visible.

Without the helper, set DB_URL (a PostgreSQL JDBC URL), DB_USERNAME, DB_PASSWORD and SPRING_PROFILES_ACTIVE=local in the backend process environment or IDE. Optionally set SERVER_PORT. Then run `npm.cmd` commands in frontend and `.\mvnw.cmd spring-boot:run` in backend. On macOS/Linux export equivalent process variables and use `./mvnw` (chmod +x if necessary), npm and docker compose; the PowerShell helper is Windows-specific. Unix wrapper execution has not been tested here.

To change ports, change POSTGRES_PORT in backend/.env and recreate this project's container through Compose, keeping its volume. Use -Port with the backend helper and match API_PROXY_TARGET in frontend/.env. Restart Vite after changes. Change the frontend with `npm.cmd run dev -- --port 5174`; strictPort prevents silently selecting another port.

## Authentication and permissions

Sessions live on the server and expire after 30 minutes of inactivity. The session cookie is HttpOnly and SameSite=Lax. Secure is enabled by default; only the loopback-bound local profile relaxes it for local HTTP. CSRF protection covers login, logout and account changes. The API client obtains a token and refreshes it after login/logout. No authentication tokens are stored in localStorage. Backend restarts end sessions but retain account records.

Passwords use BCrypt. API responses use DTOs without hashes; errors use problem JSON without secret details. Frontend route checks and hidden navigation provide presentation only: the backend enforces permissions. Documentation is disabled by default and enabled only in the local profile, which binds the backend to 127.0.0.1.

Confirmed Version 1 business direction: STAFF sees assigned projects and linked client details, reads/uploads their project documents and adds progress updates. ADMIN alone creates/edits clients and projects, manages general company documents, exports and accounts. Client APIs now enforce ADMIN-only access. Other business API routes remain denied until their modules exist.

Self-service password change/recovery, additional administrator provisioning and login throttling are not implemented. They need an explicit operational decision and verification before exposing this application beyond its current local development use.

## Checks and remaining limits

```powershell
# From frontend/
npm.cmd run build
# From backend/: includes real PostgreSQL checks
.\scripts\Start-Backend.ps1 -Action Verify
# From backend/: database tests skip without RUN_DB_TESTS=true and DB environment
.\mvnw.cmd verify
```

Latest verification: five test cases passed, none skipped, including one full authentication workflow covering bootstrap refusal, hashing, CSRF, session rotation, ADMIN/STAFF boundaries, duplicate/invalid accounts, last-admin protection, deactivation and logout; two real database foundation cases; and two isolated security cases. Frontend production build passed. Direct/proxied health, local OpenAPI and proxied CSRF/HttpOnly cookie checks passed. The packaged bootstrap correctly refused non-interactive execution without creating an administrator.

Browser host access is unavailable; desktop/phone UI and actual operator sign-in remain unverified. The first administrator must be created locally by the operator. Client persistence and API permission boundaries are verified; the client/project/document/progress workflow remains incomplete until later milestones. No deployment or remote push has been performed.

Future uploads must stay private outside frontend/public, build outputs and Git, with backend authorisation on every upload/download. See [backup and restoration](docs/backup-and-restore.md) before pilot use.
