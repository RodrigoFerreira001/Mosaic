# client-file-storage Specification

## Purpose
Defines where the client keeps developer files and its own database, and how a file path from a file event is interpreted, so that no file event can reach the local database or anything outside the files root.

## Requirements

### Requirement: Files and database live in separate directories
On every platform the client SHALL keep the files written by file events in a `files` directory and the local database in a sibling `databases` directory, both inside the app's private storage. The `files` directory SHALL be the root `/` of every file event.

#### Scenario: Android layout
- **WHEN** the app runs on Android
- **THEN** files live under the app's files directory and the database under its databases directory, as before this change

#### Scenario: iOS layout
- **WHEN** the app runs on iOS
- **THEN** files live in `Documents/files` and the database in `Documents/databases`

#### Scenario: JVM layout
- **WHEN** the app runs on the JVM
- **THEN** files live in `<app data directory>/files` and the database in `<app data directory>/databases`, independent of the process working directory

#### Scenario: Web layout
- **WHEN** the app runs in the browser
- **THEN** files live in the `files` directory of the origin's private file system and the database in its `databases` directory

### Requirement: The database is unreachable from file events
No file event SHALL be able to list, read, write, replace or delete the local database or the files SQLite keeps next to it, whatever path it names.

#### Scenario: Listing the root
- **WHEN** `ListFiles` runs on `/` after the app saved files and opened its database
- **THEN** the result contains only the saved files and no database file

#### Scenario: Naming the database directly
- **WHEN** `GetFile`, `SaveFile` or `DeleteFiles` names `databases/<applicationId>_database.db` or `<applicationId>_database.db`
- **THEN** it targets a path inside `files` with that name, never the database

### Requirement: Paths are normalised once and cannot leave the root
Every file path SHALL be normalised before use: `\` is treated as `/`, empty and `.` segments are dropped, and each `..` removes the previous segment and never climbs above the root. The platform storage SHALL receive only the normalised path. `""`, `/`, `.` and `../..` SHALL all mean the root.

#### Scenario: Climbing above the root
- **WHEN** `SaveFile` writes `../../escaped.txt`
- **THEN** the file is stored as `escaped.txt` inside the root and nothing is written outside it

#### Scenario: Equivalent spellings
- **WHEN** `GetFile` reads `a/./b.txt`, `a//b.txt`, `a\b.txt` and `x/../a/b.txt`
- **THEN** each reads the same file `a/b.txt`

#### Scenario: Root spellings
- **WHEN** `ListFiles` runs on `""`, `/`, `.` and `../..`
- **THEN** each lists the root

### Requirement: Deleting the root deletes only the files
Deleting the root path SHALL delete the files directly inside the root and leave the database and its directory untouched. The root itself SHALL keep existing.

#### Scenario: Delete root
- **WHEN** `DeleteFiles` runs on `/` after files were saved
- **THEN** the files are gone, the root still exists and the app still reads its database

### Requirement: The name-based guard no longer exists
File events SHALL NOT refuse a path because of its name. Operations on any normalised path inside the root SHALL behave the same regardless of the path text.

#### Scenario: A name that used to be reserved
- **WHEN** `SaveFile` writes `MyApp_database.db` and `GetFile` reads it back
- **THEN** the content round-trips and no failure trigger fires
