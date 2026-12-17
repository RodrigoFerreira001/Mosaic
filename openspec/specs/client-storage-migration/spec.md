# client-storage-migration Specification

## Purpose
Moves data created by earlier client versions into the new files and databases layout without losing it, and defines how that migration behaves when interrupted, partial or impossible.

## Requirements

### Requirement: Migration runs before any storage access
On the first start after the update, the client SHALL finish the storage migration before any file event runs and before the local database is opened. Later starts SHALL skip it.

#### Scenario: First start after update
- **WHEN** the app starts with data in the old layout and no completion marker
- **THEN** the migration runs first and the first screen sees migrated files and database

#### Scenario: Later starts
- **WHEN** the completion marker exists
- **THEN** the migration does nothing

#### Scenario: Fresh install
- **WHEN** the app starts with no old data
- **THEN** nothing is migrated, the marker is written and the new layout is created empty

### Requirement: Legacy files move into the files root
Files and folders saved in the old root SHALL be moved into `files`, keeping their relative paths, except the database, its companions, the `files` and `databases` directories and the migration marker. Where the platform can list them, nested folders SHALL move too.

#### Scenario: Loose file
- **WHEN** `report.pdf` sits in the old root
- **THEN** after migration `GetFile` reads `report.pdf` from `/`

#### Scenario: Nested folder on iOS and JVM
- **WHEN** `docs/a.txt` sits in the old root
- **THEN** after migration `GetFile` reads `docs/a.txt`

#### Scenario: Legacy folder on the web
- **WHEN** a folder sits at the old root of the browser's private file system
- **THEN** it is not migrated and stays where it was, because the web storage can only list files there

#### Scenario: Name collision
- **WHEN** the same relative path already exists in `files`
- **THEN** the existing file is kept, the legacy one is not overwritten or deleted, and a warning is logged

### Requirement: The database is copied, then switched safely
The database and its `-wal`, `-shm` and `-journal` companions SHALL be copied together into `databases` under temporary names, renamed to their final names, verified by size, and only then marked as migrated. The old copy SHALL be deleted only after the marker is written.

#### Scenario: Successful migration
- **WHEN** an old database with rows exists in the old location
- **THEN** after migration the app reads the same rows from `databases` and the old files are gone

#### Scenario: Interrupted before the marker
- **WHEN** the process is killed after some copies were written and before the marker
- **THEN** the next start discards the partial copies, starts again from the old database and loses no rows

#### Scenario: Verification fails
- **WHEN** a copied file's size differs from its source
- **THEN** the old database stays in place, the failure is logged and the app opens the database at its old location for that run

#### Scenario: Pending write-ahead data
- **WHEN** the old database has a `-wal` or `-journal` file
- **THEN** it is copied together with the database so no committed data is lost

### Requirement: Migration failures never stop the app
A failure to move one entry SHALL NOT stop the other entries or the app. The marker SHALL be written only when everything that can be moved was moved, so a failed run is retried on the next start.

#### Scenario: One entry fails
- **WHEN** one legacy file cannot be moved
- **THEN** the other entries still move, the app starts and the migration is retried next start

### Requirement: The marker is invisible to the app
The completion marker SHALL be stored outside `files` and SHALL NOT appear in any file event result.

#### Scenario: Listing after migration
- **WHEN** `ListFiles` runs on `/` after a migration
- **THEN** no marker entry is listed
