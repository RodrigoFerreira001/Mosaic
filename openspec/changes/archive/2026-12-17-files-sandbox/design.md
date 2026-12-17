# Design

## Context

See `proposal.md` for the motivation. State today, read from the code:

- `MosaicFileSystemImpl(applicationId)` guards by name, then passes the **original** path text to `PlatformFileHandler`. `segmentsOf` normalises only for the check, so `a/../../x` reaches the handler un-normalised.
- `PlatformFileHandler` has four actuals. Android, iOS and JVM are identical and build paths with `PlatformFile(FileKit.filesDir, fileName)`. The Wasm actual talks to the OPFS worker by file name, resolving from the OPFS root; the worker's `list` returns only files, with the requested directory as a prefix, and writes create intermediate directories.
- The database is built in each `MosaicModules.<platform>.kt`: Android `Room.databaseBuilder(context, "<id>_database.db")` (databases directory); iOS `"$documents/<id>_database.db"`; JVM the relative `"<id>_database.db"` (process working directory); Wasm `"<id>_database.db"` handed to the SQLite web worker, which opens `OpfsDb(fileName)` at the OPFS root.
- `FileKit.filesDir` is `context.filesDir` on Android, `NSDocumentDirectory` on iOS, and on the JVM `<OS app data>/<FileKit appId>` (needs `FileKit.init(appId)`). `FileKit.databasesDir` is `filesDir/databases` on the JVM. No call to `FileKit.init` with an application id was found in `mosaic-client` or `sample-client` for the JVM target.
- Startup: `MosaicApplicationStateHolder.getInitialGraph()` waits one second, runs `checkCacheVersionUseCase()` and then `getGraph()`; the Koin `single` for the database is synchronous, so asynchronous work cannot run inside it.

## Goals / Non-Goals

**Goals:**
- One structural rule (where things live) replaces the name guard, plus one path rule in common code.
- Existing users keep their files and database.
- The web behaviour is implemented in Kotlin only.

**Non-Goals:**
- Changing the OPFS or SQLite workers, or publishing npm packages.
- Moving data on Android.
- Making the migration reversible.

## Decisions

### 1. Layout: `files/` and `databases/` as siblings under a per-platform base
A small `expect/actual` `StorageLayout` (internal) exposes `filesRoot` and `databasesDir` per platform, built on `FileKit.filesDir` as the base: Android keeps `filesDir` and `getDatabasePath`; iOS and JVM use `<base>/files` and `<base>/databases`; Wasm uses the logical prefixes `files/` and `databases/` at the OPFS root. The four `PlatformFileHandler` actuals resolve every path against `filesRoot`, and the three `MosaicModules.<platform>.kt` build the Room database from `databasesDir`.

*Alternative:* put only the files in a subfolder and leave the database. Rejected: it keeps the database in a directory shared with other things and does not match the Android layout the developer asked for.

### 2. Path normalisation lives in `MosaicFileSystemImpl`, handlers receive the result
`segmentsOf` becomes the single normaliser and its output (segments joined by `/`) is what every handler call receives. `..` at the root is dropped (chroot semantics), so nothing throws. The root is the empty path; handlers treat it as `filesRoot`.

*Alternative:* throw on traversal. Rejected: the developer described `files` as becoming `/`, and Unix `/..` is `/`; throwing would also add a new failure trigger to four events.

### 3. Remove the guard, `applicationId` parameter and `ProtectedFileException`
No tag exists in the repository and the exception was added in the same unreleased 2.0.1 line, so it is deleted, not deprecated. `MosaicModules.kt` stops passing the application id to the file system.

### 4. Web: prefix in Kotlin, the workers stay as they are
`PlatformFileHandler.wasmJs.kt` prepends `files/` to every name it sends to the worker and strips it from the list result. The worker already creates intermediate directories on write, and `list` reports the directory as a prefix, which Kotlin strips. Room opens `databases/<id>_database.db`; whether the SQLite worker's `OpfsDb` creates the `databases` directory is checked in the browser before the Wasm module change (see Open Questions).

### 5. Migration component and startup gate
A `StorageMigration` in `commonMain` orchestrates two steps and delegates the platform-specific primitives (list, rename, copy, size, delete, write the marker) to an `expect/actual` `StorageBackend`. `MosaicApplication` runs it as the first thing inside the Koin application and renders the splash until it completes; only then is the body (which creates `MosaicApplicationStateHolder`, and through it the repository and the Room database) composed. `MosaicFileSystemImpl` and the database path provider also await the same completion signal, so a file event or a database open can never run early. The gate cannot live in `MosaicApplicationStateHolder`: its constructor resolves the repository, and with it the database, before any coroutine of the holder runs (found by running the Wasm client).

*Alternative:* run it in the Koin `single`. Rejected: the web needs `suspend` calls and the `single` is synchronous.

### 6. File migration (step A)
Per entry: rename where the platform can (`Files.move`, `NSFileManager.moveItemAtURL`), otherwise stream-copy then delete (Wasm: `getFileStreaming` → `saveFileStreaming("files/…")` → `deleteFile`). Skips `files`, `databases`, the marker and names starting with `<applicationId>_database` (case-insensitive). A collision keeps both and logs a warning. Wasm migrates only files directly in the OPFS root, because the worker lists no folders.

### 7. Database migration (step B)
Copy `.db`, `-wal`, `-shm` and `-journal` into `databases/` under `.tmp` names, rename all, compare sizes, write the marker, then delete the old files. On any failure the database provider returns the **old** path for that run, so the app never starts without its data. On Wasm the copy goes through the files worker with absolute OPFS names and runs before the SQLite worker is created; the SQLite worker holds exclusive handles once it opens the database.

### 8. Marker location
Outside `files`: a hidden `.mosaic-storage-v2` entry next to `files`/`databases` (OPFS root, `Documents`, the JVM app data directory). Android has no migration and no marker. Because the marker is outside the root, file events cannot see or delete it.

### 9. JVM needs the FileKit application id
`FileKit.filesDir` throws on the JVM until `FileKit.init(appId)` runs. `MosaicApplication.jvm.kt` will call it with the `applicationId` (idempotent if the host already initialised it). This is flagged because it also changes where JVM files live for hosts that already called `FileKit.init` themselves: they keep their directory, only the `files` subfolder is new.

## Risks / Trade-offs

- [Moving a production SQLite file] → copy-then-switch with marker, size check, companions copied together, fallback to the old path; JVM tests with real files, plus a browser check with legacy OPFS data.
- [Old client cannot read migrated data] → documented as no-downgrade; the files and database are deleted only after the marker.
- [Wasm legacy folders are orphaned] → accepted; recorded in the spec and the showroom page. A future `listDirectories` worker command can cover it.
- [OPFS exclusive handles if the database is already open] → the gate runs before the SQLite worker is created; a copy that fails to open a handle is treated as a failed verification and falls back to the old path.
- [Migration latency on first start] → rename is instant on iOS and JVM; web copies stream in 64 KB chunks, once; the one-second splash delay already exists.
- [Hosts that read `FileKit.filesDir` directly] → they see `files/` and `databases/` in it on iOS and JVM; the file event API is unaffected.

## Migration Plan

1. Ship the code; the first start after the update migrates and writes the marker.
2. No server change, no wire change, no flag.
3. Rollback means shipping the previous client; migrated data is then invisible to it (documented). The old files are removed only after the marker, so an interrupted first run is recoverable.

## Open Questions

None open. Resolved while implementing:

- The SQLite web worker's `OpfsDb("databases/x.db")` creates the `databases` directory itself (checked in the browser against the served worker); no Kotlin-side directory creation is needed.
- A clean OPFS root of the current client holds only the database file and the files the app saved; no `-journal`, `-wal`, `-shm` or hidden entries at rest. Companions are still copied when present (a journal can exist after an unclean exit).
- `FileKit.init(appId)` is never called for the JVM target in `mosaic-client` or `sample-client` (confirmed by search), and the FileKit source throws `FileKitNotInitializedException` from `filesDir` until it is, so decision 9 stands.
