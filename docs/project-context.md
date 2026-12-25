# Nevhuram Management System ? project context

For local backend startup, use `docker compose up --build` once or after backend changes, then `docker compose up` to reuse the image. Run Compose from backend/. Run npm.cmd run dev from frontend/. Vite proxies /api to the backend on localhost port 8081. The host PowerShell launcher remains available for tests.

Last verified: 29 November 2026 (Africa/Harare).

## Scope and working agreement

Private staff records application for Nevhuram Builders & Construction, Zimbabwe. The broad company request is to keep/manage company data; detailed workflows/fields are proposals until confirmed. Keep Version 1 small and incremental: authentication/users, clients, projects, private documents, progress/photos, real dashboard.

This workspace is separate from the public website. Never access, copy, move or change that website. Do not scaffold again. Preserve unrelated files, existing services and database volumes. No deployment, remote push, global prerequisite installation or system-wide changes without a request. Continue planning/review/implementation in this Codex conversation.

Stack: React JavaScript/JSX, Vite, Tailwind, React Router; Java 21, Spring Boot, Maven, Spring Security, JPA, validation and OpenAPI; PostgreSQL/Flyway. One feature-organised backend. Do not switch stacks or introduce microservices without discussion.

## Confirmed permissions ? 29 November 2026

The user explicitly approved this restricted STAFF model:

| Capability | ADMIN | STAFF |
| --- | --- | --- |
| Login/logout/current session | Yes | Yes |
| Account creation/listing/deactivation | Yes | No |
| Client/project creation and editing | Yes | No |
| View projects and associated client details | All | Assigned projects only |
| Project documents | All | Read/upload for assigned projects |
| Progress updates | All | View/add for assigned projects |
| General company documents | Yes | No |
| Exports | Yes | No |

The Clients module is implemented for ADMIN only. Remaining business-module routes stay denied until their modules exist. When added, enforce record-level scope on lists, searches, detail views, downloads and dashboards; UI visibility is not security.

## Milestone 1 ? foundation verified

- No applicable AGENTS.md found. Existing .github/modernize and .vscode work was preserved.
- Docker Desktop/Linux daemon is available. Pinned PostgreSQL 17.12 finally downloaded successfully after previous timeouts.
- Project Compose service is healthy with a named persistent volume. No existing volume or data was deleted.
- Existing listeners on 5432/8080 were left alone. This project uses PostgreSQL host port 5433, backend 8081 and frontend 5173 locally.
- The ignored backend/.env contains the previously generated local database credentials. Never print or overwrite them. The ignored frontend/.env targets backend port 8081.
- Real PostgreSQL connection, Flyway/JPA initialisation and Hibernate ddl-auto=validate passed. Direct/proxied health, denied business APIs and local OpenAPI passed.
- Browser host access remains unavailable. Native fallback state capture had timed out previously; desktop/phone layout and interaction remain unverified.

## Milestone 2 ? authentication implemented, browser acceptance pending

- Flyway V1 creates staff_account: UUID, normalised unique login, display name, BCrypt hash, ADMIN/STAFF role, active flag and timestamps. Applied migrations must not be edited.
- Spring Security form login at /api/auth/login uses server-side sessions with session-ID rotation. Cookie: NEVHURAM_SESSION, HttpOnly, SameSite=Lax, Secure by default; local profile relaxes Secure and binds loopback. Inactivity timeout is 30 minutes. Restart ends sessions but retains users.
- Session-backed masked CSRF tokens are fetched at /api/auth/csrf. CSRF is required for login/logout/account changes. No auth tokens are stored in localStorage. Auth session DTOs exclude hashes.
- ADMIN can list accounts with pagination, create STAFF accounts and deactivate accounts. No role-change/additional-admin endpoint was silently added. Deactivation preserves the row and invalidates active access on the next API request. The last active administrator cannot be deactivated.
- ActiveAccountFilter checks stored active status/role on every authenticated request. LoginInputFilter rejects malformed or overlong credentials before hashing. Errors use problem JSON with 401 for unauthenticated and 403 for permission/CSRF denials.
- First ADMIN requires an explicit non-web packaged-JAR console command, hidden password/confirmation and no existing administrator. Bootstrap is serialised with a PostgreSQL table lock. It refuses non-interactive execution and is restricted to non-web application mode.
- No real administrator or shared default account was created. Only isolated test schemas contained generated test accounts; they were removed after their tests.
- Frontend now implements sign-in/sign-out, session loading and role-aware navigation, with an administrator Users page for creation/listing/deactivation. Other business pages remain placeholders with no invented figures. Sidebar reads NEVHURAM BUILDERS; no logo was invented.

## Milestone 3 - clients implemented, browser acceptance pending

- Flyway V2 creates `client` with required name and phone number; optional email, address and notes; archive information; timestamps; and creator/updater references to retained staff accounts.
- ADMIN-only `/api/clients` APIs create, retrieve, search, paginate, update and archive records. An archived client is retained but cannot be edited. There is no client deletion.
- The backend enforces ADMIN access for client lists, searches, details and changes. STAFF access is denied; hiding or showing a page is never relied upon as security.
- The Clients page is now a working administrator interface with client creation, searching, pagination, editing and archive confirmation. It contains no invented business records or figures.

## Verification evidence

- Frontend production build passed.
- Maven verify with RUN_DB_TESTS=true passed: five test cases, zero failures/errors/skips. The PostgreSQL-backed workflow now also creates, searches, updates and archives a client and confirms STAFF denial. Two foundation cases use real PostgreSQL; two security cases use an isolated MVC context.
- Authentication integration tests create a fresh auth_it_<random UUID> schema, apply Flyway there and remove only that owned test schema. The normal public schema retains its migration and empty real account table.
- scripts/Test-Foundation.ps1 passed for direct/proxied health, business denial and local OpenAPI. Proxied CSRF and HttpOnly session-cookie checks also passed; token values were withheld.
- Packaged bootstrap was executed without a console and correctly failed with a console-required error, without creating an account. Actual operator console input remains unverified.
- Browser UI checks, Unix wrapper execution and backup restoration have not been verified. Backup instructions are documentation, not a claimed recovery test.
- Final checks confirmed PostgreSQL is healthy on localhost:5433 and the real account count is zero. Source/document UTF-8 and PowerShell launcher syntax checks passed. Owned backend/frontend verification processes were stopped afterward; PostgreSQL was left running with its volume intact. Use the commands below to start the application for operator acceptance.

## Commands and environment ownership

Run from the backend folder:

```powershell
docker compose up -d --wait postgres
.\scripts\Start-Backend.ps1 -Action Verify
# In the operator's actual interactive PowerShell console, once:
.\scripts\Start-Backend.ps1 -Action Bootstrap
# Start the backend:
.\scripts\Start-Backend.ps1 -Port 8081
# Separate terminal:
Set-Location ../frontend
npm.cmd run dev
# Another backend-folder terminal, with both servers running:
.\scripts\Test-Foundation.ps1
```

Compose reads backend/.env. Start-Backend.ps1 explicitly reads documented database keys from it and supplies process environment, restoring previous values afterward. Spring Boot itself never automatically loads .env. backend/.env.example documents Compose keys and optional host-Java variables. Vite reads frontend/.env for API_PROXY_TARGET. Keep passwords outside chat, Git, logs and browser-visible configuration. Use the same browser host (127.0.0.1) consistently for cookie testing.

## Next steps and limits

1. Operator creates the actual first administrator locally, choosing the password privately.
2. Verify browser administrator sign-in, staff creation, logout/login and deactivation when browser tooling is available, or perform a user-guided local acceptance check. Build/API success does not prove browser interaction.
3. Next implement Projects, followed by private Documents, progress/photos and the real Dashboard/pilot milestone. Do not jump ahead while current acceptance is unresolved.
4. Before pilot/external exposure, agree and implement password change/recovery, any additional administrator provisioning and login throttling. These are not implemented or silently replaced with public recovery/registration.
5. Agree file formats/limits before uploads. Files stay private outside frontend/public, builds and Git; preserve record links/authorship when archiving/deactivating.
6. Exercise coordinated database/private-file backup restoration before pilot use. See backup-and-restore.md; no restoration has been performed yet.

First complete workflow: log in ? add client ? create project ? upload document ? add progress update ? log out and back in ? retrieve saved records. Test saved records and negative permissions as each module becomes available. Created/updated-by metadata is not a complete audit history.

Payroll, accounting, payments, stock, procurement, estimating engines, AI, integrations, client portals and microservices are outside this Version 1 scope.
