# Local account register

Last checked: 1 December 2026 (Africa/Harare).

## Current accounts

There are no seeded accounts, including no seeded administrator account.
There are also no staff accounts in the real PostgreSQL database at this
time.

This is intentional: the application has no shared/default credentials.
The first administrator must be created by an authorised operator on the
local machine, who chooses the password privately.

## Create the first administrator

From the `backend` folder, with PostgreSQL running, open an interactive
PowerShell window and run:

```powershell
.\scripts\Start-Backend.ps1 -Action Bootstrap
```

The command safely prompts for the administrator login, display name and
password. It does not print or save the password in this file, source
control, or application logs. It refuses to create another administrator
when one already exists.

## Create staff accounts

After signing in as the administrator, use the **Users** page to create
STAFF accounts. Record only non-sensitive details here if an operator needs
an inventory, for example the login, display name, role, active status and
creation date. Never record passwords, password hashes, session cookies,
database credentials, or CSRF tokens.

| Login | Display name | Role | Active | Created | Notes |
| --- | --- | --- | --- | --- | --- |
| _No accounts created yet_ |  |  |  |  |  |

## Account lifecycle

- Only an ADMIN can create, list, or deactivate staff accounts.
- Deactivation retains historical authorship and prevents further use.
- The final active administrator cannot be deactivated.
- There is currently no public registration, password reset, or password
  change feature. Those need to be agreed and implemented before pilot use.
