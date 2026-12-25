# Architecture

This is a separate private staff application, independent of the public website. React JSX, Vite, Tailwind and React Router provide the interface. Browser API calls use relative /api URLs, proxied to the backend in development. Future production hosting needs an equivalent same-origin reverse proxy and SPA history fallback.

One Java 21 Spring Boot application is organised by feature. Auth and users now contain implemented account/session functionality. Other business packages remain empty until implemented. Shared HTTP errors live in common; security policy and request filters live in security; shared password configuration lives in config. Add controllers, services, repositories, entities and DTOs only for actual functionality.

PostgreSQL is the only database. Flyway owns versioned schema migrations; Hibernate validates with ddl-auto=validate. V1 creates staff_account, using UUID identifiers, normalised unique login names, BCrypt hashes, roles, active status and timestamps. DTOs explicitly exclude hashes. Do not edit applied migrations. User creation/deactivation is not a complete audit trail; business created/updated-by metadata will be added with those records.

Authentication uses server-side Spring Security HTTP sessions, an HttpOnly/SameSite=Lax cookie, 30-minute inactivity expiry, standard session fixation protection and session-backed CSRF tokens. The frontend refreshes its token after login/logout and never stores authentication tokens in localStorage. Cookies are Secure by default; the local profile relaxes Secure for local HTTP and binds the backend to loopback. Sessions do not survive backend restarts; users do.

The first administrator requires an explicit console-only non-web bootstrap command with a hidden password and confirmation. A PostgreSQL table lock serialises bootstrap attempts. Any existing administrator disables bootstrap. ADMIN alone accesses account endpoints; the API creates STAFF accounts only. Deactivation preserves identity and the account-state filter invalidates deactivated sessions on their next API request. Last-active-admin protection is enforced transactionally. No default account, public registration or public setup endpoint exists.

GET /api/health returns minimal process status, not a database readiness metric. Local Swagger is enabled only under the local profile; it is disabled by default. Protected anonymous requests return 401, role/CSRF denials return 403 and errors use problem JSON. Unimplemented business APIs remain denied for all roles. Frontend routes and hidden navigation are never security boundaries.

Confirmed future permissions: ADMIN manages all records and accounts. STAFF accesses assigned projects and linked client details, reads/uploads those project documents and adds progress updates. ADMIN retains client/project creation and editing, general company documents and exports. Record-level filtering must apply consistently to lists, searches, detail views, downloads and dashboards when those modules are implemented.

Future documents/photos must be stored outside frontend/public, frontend builds and Git. The backend must validate format/size, use generated storage identifiers and authorise every retrieval. Archiving must preserve links and authorship. Database and private-file backups must be coordinated; see backup-and-restore.md.

No deployment, remote repository change or public website integration is configured. Password recovery/change, additional administrators and login throttling remain operational follow-ups before pilot/public exposure.
