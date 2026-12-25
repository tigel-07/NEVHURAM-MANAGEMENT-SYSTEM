# Authentication and user management design

Status: implemented on 29 November 2026 after PostgreSQL foundation verification. Backend PostgreSQL checks and frontend build pass; interactive browser acceptance and actual operator first-admin setup remain pending. The design below describes implemented behaviour unless explicitly marked as future work.

## Scope

Staff login/logout, ADMIN and STAFF accounts, an explicit first-administrator command, and administrator-only account creation/listing/deactivation. No public registration, shared default password, JWT/localStorage authentication, business modules or deployment work.

ADMIN manages accounts. STAFF cannot list, create or deactivate accounts. All unimplemented business APIs remain denied. Business record permissions still require the separate STAFF permission discussion.

## Browser authentication

Use Spring Security's standard login filter and server-side HTTP sessions. Submit credentials as form-urlencoded values to an API login URL; return JSON/HTTP statuses instead of redirects. The existing React frontend remains a same-origin API consumer through the development proxy.

- Session cookie: HttpOnly, SameSite=Lax; Secure by default, relaxed only in the loopback-bound local development profile so local HTTP can work.
- Inactivity timeout: initially 30 minutes, documented as a proposed default.
- Keep Spring's session fixation protection: session identifiers change on successful authentication.
- Use a session-backed CSRF token exposed through a small public token endpoint. Read its masked token and header name in the browser and send that header on state-changing requests. Do not disable CSRF for login or logout.
- Obtain a fresh CSRF token after login/logout; never persist tokens in localStorage.
- No remember-me, cross-origin API access or persistent browser authentication in this milestone.
- Sessions are intentionally lost when this single backend restarts. User records remain in PostgreSQL.

References: [Spring session management](https://docs.spring.io/spring-security/reference/servlet/authentication/session-management.html) and [Spring CSRF guidance](https://docs.spring.io/spring-security/reference/servlet/exploits/csrf.html).

## API contract

| Method and route | Access | Behaviour |
| --- | --- | --- |
| GET /api/health | Public | Existing minimal process status |
| GET /api/auth/csrf | Public | Token and header name; no credentials |
| POST /api/auth/login | Public, valid CSRF required | Authenticate; JSON response; rotate session ID |
| GET /api/auth/session | Authenticated | Current account id, display name, login name and role |
| POST /api/auth/logout | Valid CSRF required | Invalidate session and clear session cookie |
| GET /api/users | ADMIN | Paginated account summaries without hashes |
| POST /api/users | ADMIN, valid CSRF required | Create a STAFF account with validated initial credentials |
| POST /api/users/{id}/deactivate | ADMIN, valid CSRF required | Deactivate; preserve historical identity |

For this initial scope, the bootstrap command creates the first ADMIN and the UI creates STAFF accounts. Additional administrator provisioning/role changes are not implemented; agree the operational need before exposing them. Protect the last active ADMIN even if later account-management options expand.

Use 401 for absent/invalid authentication and 403 for insufficient permissions or invalid CSRF. Use generic login failures that do not reveal whether an account exists or is deactivated. Use problem JSON for validation/conflicts/errors, with no stack traces or credentials. Disable request caching/redirect-based login behaviour for the API. Do not log request bodies containing passwords.

## Persistence and account lifecycle

Introduce a Flyway migration for an application-user table with generated id, unique normalised login name, display name, BCrypt hash, role, active flag and creation/update timestamps. Do not call the table `user`, a SQL keyword. Entity classes must not be serialised directly; return explicit DTOs that exclude the hash.

Validate password input length in characters and UTF-8 bytes before hashing; BCrypt's maximum input is 72 bytes. Select a minimum length and explain it in the form. Never trim passwords. Normalise login names consistently and enforce uniqueness in PostgreSQL as well as validation. Handle duplicate creation races as a conflict response.

Check the stored account's current active status on every authenticated request. This prevents an already-created session from retaining access after deactivation. Preserve account rows for future document/progress authorship. Do not implement hard-delete endpoints.

## First administrator command

An explicit, non-web bootstrap mode starts the application dependencies, connects to PostgreSQL and prompts through a real console. It requests a login name, display name and a hidden password with confirmation. Refuse use without a console and refuse if any administrator already exists. Serialize bootstrap checks/creation in a PostgreSQL transaction so concurrent runs cannot create multiple initial administrators. Clear password character arrays after use. Never use CLI password arguments, default passwords or a public setup endpoint.

The developer can verify bootstrap logic with generated test credentials in an isolated test database. The real operator chooses the actual administrator credentials locally; no password is sent through chat. Packaging/launcher instructions must preserve a real console for hidden input rather than assuming Maven provides one.

Account recovery remains a focused operational decision before pilot use. Do not silently introduce email delivery, public password-reset routes or shared recovery secrets. If a controlled local recovery command is implemented later, it must explicitly target an account, hide the password and invalidate existing access.

## Frontend behaviour

- Replace the login placeholder with accessible labelled fields, submitting/error states and generic login feedback.
- Load the current session on startup; show the login page when unauthenticated.
- Show the signed-in identity and a real logout action.
- Show Users navigation only to ADMIN, with an explanatory access-denied page for denied navigation.
- Implement account listing, STAFF creation and deactivate confirmation with clear loading/empty/error states.
- Keep Dashboard, Clients, Projects and Documents clearly labelled as unimplemented.
- Treat frontend navigation/route checks as presentation. The backend is the security boundary.

## PostgreSQL verification plan

Use a separate test database/schema with generated test credentials, never real staff passwords. Avoid deleting or resetting the developer's database to make tests pass.

1. Migrations and Hibernate schema validation pass against PostgreSQL.
2. Bootstrap succeeds once; a repeated/concurrent attempt is rejected.
3. Hashes are stored instead of passwords and are absent from every user/session response.
4. Login requires CSRF; wrong credentials and deactivated accounts receive generic failures.
5. Successful login changes the session identifier; the session authorises subsequent requests.
6. STAFF cannot list/create/deactivate accounts through direct API requests.
7. ADMIN can create a STAFF account; duplicate normalised login names are rejected.
8. Deactivation blocks new logins and requests from an existing session, while preserving the row.
9. Logout requires CSRF and prevents reuse of the prior authenticated session.
10. Unimplemented business routes remain denied for both roles.
11. Restarting the backend retains users but ends browser sessions.
12. Frontend build and browser login/logout/account-management checks pass, or exact browser tooling limits are recorded.

Do not mark this milestone complete while PostgreSQL integration checks are skipped or failing.

## Verified results and limits

Five backend cases ran with no failures or skips, including the isolated-schema account/session workflow described in project-context.md. Frontend build, proxied CSRF/HttpOnly cookie, direct/proxied health and local OpenAPI checks passed. Packaged non-interactive bootstrap refused correctly. Actual operator bootstrap/sign-in, browser layout, backend-restart session behaviour and backup restoration still require acceptance checks; do not imply these were manually verified. Login throttling and password change/recovery remain unimplemented pre-pilot follow-ups.
