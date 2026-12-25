# Incremental development plan

For local backend startup, use `docker compose up --build` once or after backend changes, then `docker compose up` to reuse the image. Run Compose from backend/. Run npm.cmd run dev from frontend/. Vite proxies /api to the backend on localhost port 8081. The host PowerShell launcher remains available for tests.

Updated: 29 November 2026. See project-context.md for handover state and implementation-plan.md for detailed acceptance criteria.

## Current status

1. Foundation: PostgreSQL 17.12, Flyway/JPA startup, direct health, frontend health proxy and local OpenAPI verified. Real PostgreSQL tests run and pass. Browser layout remains blocked by browser tooling.
2. Authentication/users: implementation added. Five backend test cases pass with none skipped, including an isolated-schema authentication workflow. Frontend build passes. The packaged bootstrap refuses non-interactive execution. Actual operator first-admin creation and interactive browser checks remain pending.
3. Clients: implemented and verified through the PostgreSQL-backed integration workflow and frontend production build. Browser acceptance with an operator-created administrator remains pending.

## Next acceptance steps

- Operator runs scripts/Start-Backend.ps1 -Action Bootstrap in a real PowerShell console and chooses credentials locally, never in chat.
- Start backend/frontend; verify administrator sign-in, STAFF account creation, logout, STAFF sign-in, access denial and deactivation in the browser when tooling is available.
- Keep the proposed recovery/additional-administrator/password-change process and login throttling as explicit pre-pilot operational follow-ups; do not silently add public recovery or registration.

## Following milestones

4. Projects: client relationship, responsible staff, dates/status, filtering and archiving.
5. Private documents: agreed formats/limits, generated storage identifiers, metadata and authorised retrieval. Quotations/BOQs are files initially.
6. Progress/photos: project history, author/date, completed work, blockers and next action, with optional private photos.
7. Dashboard/pilot: real authorised summaries, empty states, phone/desktop checks, coordinated backup/restore exercise and company feedback.

Confirmed on 29 November: STAFF views assigned projects and linked client details, uploads/reads those project documents and adds progress updates. ADMIN alone creates/edits clients/projects, manages general documents, exports and accounts. Apply these boundaries on every record list, search, detail, download and dashboard result. Until business modules exist, deny their endpoints for both roles.

First complete workflow: log in ? add client ? create project ? upload document ? add progress update ? log out and back in ? retrieve saved records. Verify PostgreSQL persistence and negative permission boundaries as modules are added.

Payroll, stock, procurement, accounting, payments, client portals, AI, estimating engines and microservices remain outside Version 1.
