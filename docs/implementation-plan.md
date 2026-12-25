# Nevhuram Management System â€” Implementation Plan

Prepared: 28 November 2026

Progress update ? 29 November 2026: PostgreSQL foundation and direct/proxy checks passed. Authentication/users are implemented with passing PostgreSQL API tests and a passing frontend build. Browser interaction and actual first-administrator setup remain pending. STAFF permissions were explicitly confirmed as restricted assigned-project access. See [project-context.md](project-context.md) for current verified facts; the baseline below records the state when this plan was drafted.

## Understanding of the project

Build a private staff application for Nevhuram Builders & Construction in Zimbabwe to keep company records organised, secure and easy to retrieve. This application is separate from the existing public website. Its implementation must not access, copy or modify that website's source files.

The company's confirmed request is broad: a system that can keep and manage company data. The modules below are the agreed Version 1 direction. Detailed fields, permissions and workflows remain proposals where company confirmation has not yet been obtained.

Start small, deliver working features incrementally, and use company feedback to guide expansion. Do not build a speculative ERP.

## Intended outcome

Authorised staff should be able to:

- Keep client details.
- Organise projects and their responsible staff.
- Store and retrieve private company and project documents.
- Record progress updates and optional photos.
- Search relevant records.
- See a basic overview based on actual saved data.

## Baseline state when this plan was drafted

The initial foundation exists; it must be continued rather than scaffolded again.

| Area | Current status |
| --- | --- |
| Frontend | Responsive shell, navigation and placeholder pages exist. Production build passed. Sidebar branding reads NEVHURAM BUILDERS. |
| Backend | Java application, health endpoint, security configuration and database configuration exist. Build, setup security tests and JAR packaging passed. |
| Security | Unimplemented business endpoints are denied. CSRF remains enabled. Local documentation is enabled only in the loopback-bound local profile. |
| Database | PostgreSQL Compose configuration exists, but image downloads timed out. No project database container has been verified running. |
| Integration tests | Two real PostgreSQL tests were added and compile. They are explicitly skipped unless enabled against a configured PostgreSQL instance. They have not passed against a running database yet. |
| Full-stack verification | Backend database connection and frontend API proxy remain unverified. |
| Browser verification | Frontend HTTP response was verified, but browser inspection timed out. Page navigation and responsive layout remain unverified. |
| Authentication/business data | Not implemented. Login and business pages are placeholders. |

The foundation milestone is not complete merely because builds pass.

## Technical approach

- Frontend: React with JavaScript/JSX, Vite, Tailwind CSS and React Router.
- Backend: Java 21, Spring Boot, Maven, Spring Security, Spring Data JPA, Bean Validation and Swagger/OpenAPI.
- Database: PostgreSQL, with Flyway migrations and Hibernate `ddl-auto=validate`.
- Structure: one backend application organised by feature; frontend and backend remain in separate folders within this project root.
- API: same-origin relative `/api` URLs, with a Vite development proxy.

Do not change the language, database, framework direction or single-application architecture without discussing a concrete reason.

## Milestone 1 â€” Verify the foundation with PostgreSQL

### Work

1. Resolve the pinned PostgreSQL image download without changing system-wide settings or substituting another database.
2. Start the configured Compose service without deleting volumes or resetting data.
3. Run the real PostgreSQL integration checks.
4. Start the backend and confirm its database connection, Flyway and JPA initialisation.
5. Verify direct health, denied business endpoints and local API documentation.
6. Run the frontend and confirm its proxy reaches backend health.
7. Inspect placeholder pages on desktop and phone layouts when browser tooling is available.
8. Fix setup issues and record passed, failed and blocked checks accurately.

### Acceptance

- PostgreSQL is running with persistent storage and a localhost-only port binding.
- The backend starts using real PostgreSQL with schema validation enabled.
- PostgreSQL integration tests actually run and pass.
- Direct and proxied `/api/health` return the expected response.
- Unimplemented business APIs remain denied.
- Browser results or exact remaining tooling limitations are documented separately.

### Local configuration

Existing services occupy ports 5432 and 8080. Preserve them. This project's ignored local configuration uses PostgreSQL host port 5433; use backend port 8081 and the corresponding frontend proxy target. Default documented development ports remain 5173, 8080 and 5432 on machines where they are free.

The `backend/.env` contains local database configuration and is ignored by Git. Do not print its credentials or overwrite it. `scripts/Start-Backend.ps1` explicitly reads its documented database keys and supplies environment variables to the backend. Spring Boot does not automatically load `.env`.

## Milestone 2 â€” Authentication and administrator-managed users

### Proposed approach

Use server-side Spring Security sessions with an HttpOnly cookie and CSRF protection. Use SameSite=Lax and require Secure cookies for deployed HTTPS environments. Start with a proposed 30-minute inactivity timeout. Do not store authentication tokens in browser localStorage.

Hash passwords with BCrypt and enforce appropriate password length validation, including its byte-length limit. Never expose passwords or hashes in responses or logs. There will be no public registration or shared default password.

### First administrator

Provide an explicit one-time local console command against PostgreSQL. It will prompt for the password without displaying it, request confirmation, refuse non-interactive use and refuse to bootstrap when an administrator already exists. Credentials must not be passed through chat, checked-in files or command-line arguments.

### Work

- Add user entities and Flyway migrations.
- Implement login, logout and current-session information.
- Add ADMIN and STAFF roles.
- Add administrator-only account creation, listing and deactivation.
- Deactivate accounts without deleting historical authorship.
- Ensure deactivation removes access from existing sessions.
- Prevent deactivation of the last active administrator.
- Replace login and Users placeholders with working interfaces.
- Decide and document the initial account recovery process.

### Acceptance

- An explicitly provisioned administrator can log in and manage staff accounts.
- STAFF cannot call administrator endpoints, even by bypassing the interface.
- Unauthenticated requests, invalid credentials and missing/invalid CSRF tokens are handled consistently.
- Logout invalidates the session; deactivation blocks subsequent access.
- Password hashes and credentials are never returned.
- Meaningful authentication and authorisation tests pass against PostgreSQL.

## Confirmed permission direction ? 29 November 2026

The user confirmed the restricted STAFF model below. Apply it when business modules are implemented; currently their API routes remain denied.

| Capability | ADMIN | Confirmed STAFF access |
| --- | --- | --- |
| Login/logout and own session information | Yes | Yes |
| Manage accounts | Yes | No |
| View projects | All | Assigned projects only |
| View project documents and progress | All | Assigned projects only |
| Add progress updates | Yes | Assigned projects only |
| Create/edit clients | Yes | No |
| Create/edit projects | Yes | No |
| View client details linked to assigned projects | Yes | Yes, assigned projects only |
| Access general company documents | Yes | No |
| Export records | Yes | No |

Enforce these permissions in the backend on lists, searches, detail views, downloads and dashboard queries. Changes to this confirmed model require discussion; do not silently grant company-wide STAFF visibility.

## Milestone 3 â€” Clients

### Proposed records and behaviour

- Name or company name and phone number.
- Optional email, address and notes.
- Created/updated timestamps and responsible user information.
- Create, view, search, paginate, edit and archive.

### Acceptance

- Validated records persist across application restarts.
- Search and pagination return only authorised records.
- Direct record access follows the agreed permissions.
- Archiving preserves linked projects and historical relationships.
- Created/updated-by metadata is recorded and is clearly distinguished from a complete audit history.

### Implementation status

Implemented: Flyway V2 creates the `client` table. ADMIN-only APIs support creation, detail retrieval, search, pagination, editing and archiving. Records retain creator/updater identity and timestamps; archiving retains the record and prevents edits. STAFF requests are denied by the backend. The frontend provides an administrator-only client directory and create/edit/archive workflow. Browser acceptance with an operator-created account remains pending.

## Milestone 4 â€” Projects

### Proposed records and behaviour

- Project reference and name.
- Linked client, site location and service/work description.
- Responsible staff member.
- Start date and target completion date.
- Status: Planned, In progress, On hold, Completed or Cancelled.
- Created/updated timestamps and responsible user metadata.
- Search, filtering, editing and archiving.

### Acceptance

- Projects retain valid client and staff relationships.
- Date/status validation works.
- Agreed assignment-based permissions apply to lists and individual records.
- Archiving preserves documents and progress history.
- Data and permissions remain correct after logout/login and application restart.

## Milestone 5 â€” Private documents

### Work

- Agree initial supported formats and upload limits before implementation.
- Add project documents and general company documents.
- Record title, category, original filename, uploader, upload date and optional project association.
- Store files privately outside frontend public folders, build outputs and Git.
- Use backend-generated storage identifiers and authorised upload/download endpoints.
- Treat quotations and BOQs as uploaded files; do not implement a calculation engine.

### Acceptance

- File size and format validation rejects unsupported uploads.
- Client filenames and paths cannot control storage locations.
- Unauthorised users cannot discover or download files through direct URLs or searches.
- Stored metadata and files remain consistent when operations fail.
- Documents remain retrievable after restarting the application.

## Milestone 6 â€” Progress updates and photos

### Proposed records and behaviour

- Linked project, date and author.
- Work completed.
- Problems or blockers.
- Next action.
- Optional privately stored photos with agreed format/size limits.

### Acceptance

- Author and date are retained.
- Only permitted users can create or retrieve project updates and photos.
- Photo validation and private storage follow the document security principles.
- Updates persist and appear with the correct project history.

## Milestone 7 â€” Dashboard and pilot readiness

### Work

- Show active projects, approaching/overdue deadlines and recent progress updates.
- Derive every figure from saved records within the current user's permissions.
- Provide useful empty states rather than invented data.
- Complete phone/desktop usability and permission checks.
- Document backup and restoration for both PostgreSQL and private uploaded files.
- Perform a restoration exercise before pilot use.
- Collect company feedback and prioritise small follow-up improvements.

### Acceptance

- Dashboard figures match authorised saved records.
- Empty and error states are understandable.
- Database records and uploaded files can be restored together.
- The first complete workflow and negative permission checks pass.
- Remaining limitations and operational responsibilities are documented before pilot use.

## First complete workflow to verify

1. Log in.
2. Add a client.
3. Create a project linked to that client.
4. Upload a private project document.
5. Add a progress update, optionally with a photo.
6. Log out and log back in.
7. Retrieve the saved client, project, document and update.

Also verify that an unauthorised user cannot retrieve those records through pages, direct API requests, searches or downloads. This workflow becomes executable incrementally as its modules are completed.

## Quality and working process

- Complete and verify each milestone before starting the next.
- Use Bean Validation and consistent JSON API errors without exposing secrets or exception internals.
- Use Flyway for schema changes and retain PostgreSQL for integration verification.
- Test meaningful access boundaries and persistence behaviour.
- Preserve linked history through archiving and preserve authorship through user deactivation.
- Keep secrets outside Git and browser-visible configuration.
- Preserve unrelated work, existing services and database volumes.
- Make routine reversible technical decisions independently; ask focused questions for consequential business rules.
- Maintain README.md, docs/development-plan.md and docs/project-context.md with verified status, decisions, blockers and the next step.
- Continue planning, implementation and review in this Codex conversation.
- Do not deploy, publish, push remotely, install global prerequisites or change system-wide settings without a request.

## Outside the current scope

Do not implement payroll, accounting, invoices/payments, procurement/suppliers, materials/stock, attendance/workforce management, BOQ or quotation calculations, equipment management, client portals, messaging integrations, AI or microservices now. Reconsider only when actual company needs justify them.

## Original first action (now resolved)

The original Docker image download timeout was resolved on 29 November. PostgreSQL 17.12 is now healthy and database verification passed. Preserve the pinned version and existing volume. The current next action is the operator's first-administrator setup and browser acceptance, as recorded in project-context.md.

After the download succeeds, run from the backend folder:

```powershell
docker compose up -d --wait postgres
.\scripts\Start-Backend.ps1 -Action Verify
.\scripts\Start-Backend.ps1 -Port 8081
```

Run the frontend in a separate terminal, confirm its configured proxy reaches backend health, and record the actual results before proceeding to authentication.
