# Backup and restoration

Status: local procedure, not yet exercised. A successful restoration exercise is required before pilot use. PostgreSQL contains account records and password hashes; treat dumps as sensitive. Keep encrypted copies in a controlled backup destination outside Git and outside the only machine running the application.

## Database backup (PowerShell, from the backend folder)

Use the project's running Compose service. Do not redirect a binary pg_dump stream through Windows PowerShell 5, which can corrupt binary output. Write the dump inside the container and copy it as a file instead:

```powershell
New-Item -ItemType Directory -Force .storage/backups | Out-Null
docker compose exec -T postgres sh -c 'pg_dump --username=$POSTGRES_USER --dbname=$POSTGRES_DB --format=custom --file=/tmp/nevhuram-backup.dump'
# Continue only if pg_dump succeeded. Use a new filename for every retained backup.
docker compose cp postgres:/tmp/nevhuram-backup.dump .storage/backups/nevhuram-backup-YYYYMMDD-HHMM.dump
```

Replace the date/time placeholder. Preserve prior backups instead of overwriting them. `.storage/` is ignored by Git. The local dump should subsequently be copied to the agreed encrypted backup destination. Credentials remain inside the existing local/container configuration; do not put passwords in command arguments.

Record the application version, migration version, PostgreSQL version and backup time alongside the dump. Verify the command exits successfully and inspect the archive listing using pg_restore --list before considering the backup usable. A listing alone is not a restoration test.

## Restore check into a new database

Never restore over the live development/pilot database to test recovery. The following commands create a separate database. If its name already exists, stop and choose a new name; do not delete or reuse unknown existing data.

```powershell
docker compose cp .storage/backups/nevhuram-backup-YYYYMMDD-HHMM.dump postgres:/tmp/nevhuram-restore.dump
docker compose exec -T postgres sh -c 'createdb --username=$POSTGRES_USER nevhuram_restore_check'
# Continue only if database creation succeeded.
docker compose exec -T postgres sh -c 'pg_restore --username=$POSTGRES_USER --dbname=nevhuram_restore_check --exit-on-error /tmp/nevhuram-restore.dump'
```

Point a separately started backend at the restored database using DB_URL, DB_USERNAME and DB_PASSWORD process environment variables. Do not overwrite the normal backend/.env or change the live container's credentials. Use a free backend port and the same application version that created the backup. Verify Flyway validation, account counts and authorised login using an operator-owned credential. Later milestones must also verify restored client/project links, documents and progress history. Do not paste credentials into chat or logs.

The initial Compose database user can create the restore-check database locally. Production backup ownership, restricted database roles, retention, encryption and off-device storage must be agreed before deployment; this local procedure is not an automatic production backup service.

## Private uploaded files (future document milestone)

There are no implemented uploads yet. When added, database backups alone will be insufficient. Back up the private storage directory together with its matching database snapshot, preserving generated storage identifiers and permissions. Pause writes during the coordinated backup or use an explicitly designed snapshot strategy. Record the database dump and file archive as one recovery set.

Restore files into a private location outside frontend/public, build output and Git. Then verify authorised downloads, filenames, sizes and project associations, as well as denial for unauthorised accounts. Never mark recovery verified until both database records and file contents have been restored and checked.

Assign a backup owner and schedule, retention policy and recovery target with the company before pilot use. No scheduled backup or restore was performed by this setup work.
