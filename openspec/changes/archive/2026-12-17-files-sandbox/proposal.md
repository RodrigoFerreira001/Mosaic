# Proposal

## Why

The client's file events (`SaveFile`, `GetFile`, `ListFiles`, `DeleteFiles`) work on the same storage root that holds the local Room database on iOS and on the web, so listing `/` could show the Mosaic database file. The current fix is a name-based guard (`<applicationId>_database*` raises `ProtectedFileException`), which is a deny-list: it only protects what it knows about, and it normalises the path only to decide, then hands the original text to the platform handler. Android already solves this structurally, with files in `filesDir` and the database in `databases/`. The other platforms should follow the same layout, so that protection comes from where things live and not from a list of reserved names.

## What Changes

- Every platform uses the Android layout: two sibling directories inside the app's private storage, `files/` (the root `/` of every file event) and `databases/` (the Room database, never reachable from file events).
  - Android: no layout change.
  - iOS: `Documents/files` and `Documents/databases`.
  - JVM: `<FileKit.filesDir>/files` and `<FileKit.filesDir>/databases`; the database leaves the process working directory.
  - Web (OPFS): `files/` and `databases/` at the OPFS root, applied in Kotlin; the OPFS and SQLite web workers are not changed.
- `MosaicFileSystemImpl` normalises each path once (`\` becomes `/`, `.` and empty segments are dropped, `..` never climbs above the root) and passes only the normalised path to the platform handler. `""`, `/` and `../..` all mean the root.
- The name-based guard is removed: the `applicationId` parameter of `MosaicFileSystemImpl`, the `<applicationId>_database` prefix check and `ProtectedFileException`.
- One-time, idempotent startup migrations, run before any file access and before Room opens:
  - loose entries in the old root move into `files/`;
  - the database (with its `-wal`, `-shm` and `-journal` companions) is copied into `databases/` safely and the old copy is removed only after a completion marker is written.
- **BREAKING** for clients: after migrating, an older client no longer finds its files or database (no downgrade). The server wire format and the file event schemas do not change.
- Web limitation (accepted): the OPFS worker lists only files, so legacy folders at the OPFS root cannot be discovered by Kotlin and are not migrated.

## Capabilities

### New Capabilities
- `client-file-storage`: the root `/` of the client's file events, the `files/` and `databases/` layout per platform, and path containment (normalisation, no escape above the root, database unreachable from file events).
- `client-storage-migration`: the one-time migration of legacy files and of the local database into the new layout, its marker, failure and resume behaviour.

### Modified Capabilities
<!-- None: no existing spec in openspec/specs covers client file storage. -->

## Impact

- Modules: `mosaic-client` (file system, platform handlers and platform modules for iOS, JVM and Wasm, Koin wiring, migration component, startup gate in `MosaicApplication`), `mosaic-core` (KDoc only of the four file event schemas, plus `@Triggers` unchanged), `sample-server` (file event detail pages and the file system editorial in the showroom). `mosaic-server`, `sample-client` and both web workers are untouched in code.
- Rule 8 sync targets: KDoc of `SaveFile`, `GetFile`, `DeleteFiles` and `ListFiles`; `.claude/context/events-catalog.md`; `skill/mosaic-server/SKILL.md` and `references/events.md`; the showroom event detail pages; plus `.claude/context/architecture.md` (data layer) under Rule 10. No tile is touched, so the parity matrix is not affected.
- Tests: `ProtectedDatabaseFilesTest` is replaced by a containment test; new migration tests on the JVM with real temporary directories; Wasm checked in the browser with legacy OPFS data.

Out of scope:
- Moving the Android layout, or changing `FileKit.filesDir` semantics for the file picker, camera or downloads that use their own APIs.
- Migrating legacy folders at the OPFS root (needs a new worker command and a new npm release).
- Any change to the `opfsWorker`, the `sqliteWasmWorker`, the server DSL or the wire format.
- Version bump (stays 2.0.1 until requested).
- Hiding the database from the iOS Files app beyond moving it into `databases/` (the directory stays under `Documents`).
