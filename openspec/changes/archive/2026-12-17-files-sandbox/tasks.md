# Tasks

## 1. Reproduce and verify assumptions

- [x] 1.1 Add a JVM test that saves `../../escaped.txt` and `a/../../x` through `MosaicFileSystemImpl` and shows the file landing outside the root today; verify it fails on the current code (documents the traversal finding before the fix)
- [x] 1.2 In the Wasm showroom (Playwright, 1440x900), list the real OPFS root with the current client and record every entry the SQLite worker creates; verify the migration skip list in `design.md` against that listing
- [x] 1.3 In the browser, open `OpfsDb("databases/test.db")` through the SQLite worker and verify whether it creates the `databases` directory; if not, record the Kotlin-side directory creation to use in 4.2
- [x] 1.4 Check where `FileKit.init(appId)` is called for the JVM target (sample desktopApp and `MosaicApplication.jvm.kt`) and verify by running the desktop sample that `FileKit.filesDir` resolves

## 2. Path containment and removal of the guard (common code)

- [x] 2.1 Make `MosaicFileSystemImpl` normalise every path once (`\` to `/`, drop `.` and empty segments, `..` never above the root) and pass only the normalised path to `PlatformFileHandler`; verify with the new `FilesRootContainmentTest` (traversal spellings, `""`, `/`, `.`, `../..` all meaning the root)
- [x] 2.2 Remove the `applicationId` parameter, the `<applicationId>_database` prefix check and `ProtectedFileException`; update `MosaicModules.kt` and any caller; verify `./gradlew :mosaic-client:jvmTest` compiles and passes
- [x] 2.3 Replace `ProtectedDatabaseFilesTest` with the containment test and add: deleting the root deletes only files directly inside it and keeps the root, a formerly reserved name round-trips; verify the tests pass
- [x] 2.4 Update the KDoc of `MosaicFileSystem` and `MosaicFileSystemImpl` to describe the root and the path rule; verify no reference to protected files remains with a repository `grep`

## 3. Storage layout and platform handlers

- [x] 3.1 Add the internal `StorageLayout` (`filesRoot`, `databasesDir`) with actuals for Android (unchanged locations), iOS, JVM and Wasm; verify `./gradlew :mosaic-client:compileKotlinJvm` and the iOS framework link task succeed
- [x] 3.2 Point the Android, iOS and JVM `PlatformFileHandler` actuals at `filesRoot` (listing returns paths relative to it); verify with a JVM test that saved files land in `<filesDir>/files` and `listFiles("")` returns them relative to the root
- [x] 3.3 Make the Wasm `PlatformFileHandler` prepend `files/` to every worker call and strip it from listings; verify with the browser listing of `/` after saving `a/b.txt`
- [x] 3.4 Move the database in `MosaicModules.ios.kt` and `MosaicModules.jvm.kt` to `databasesDir`, and in `MosaicModules.wasmJs.kt` to `databases/<applicationId>_database.db`; call `FileKit.init(applicationId)` from `MosaicApplication.jvm.kt` if 1.4 shows it is missing; verify the desktop sample opens, and Wasm opens in the browser, with the database in the new location
- [x] 3.5 Add a test (JVM, real temp directory) that the database file never appears in `listFiles("")` and cannot be reached by `GetFile` with any name; verify it passes

## 4. Migration

- [x] 4.1 Add the internal `LegacyStorage` expect/actual (list old root, rename, copy with size, delete, read and write the hidden marker) for iOS, JVM and Wasm, and a no-op for Android; verify the iOS framework link and the JVM compile
- [x] 4.2 Implement `StorageMigration` step A (legacy files into `files/`, skip list, collision keeps both with a warning, marker last, per-entry failure isolation, Wasm top-level files only); verify with JVM tests using real temp directories: loose file, nested folder, collision, failure of one entry, resume after interruption
- [x] 4.3 Implement step B (copy `.db` and companions to temporary names, rename, size check, marker, then delete the old files; fall back to the old path for the run on failure); verify with JVM tests: rows survive, interrupted before the marker, size mismatch, `-wal` and `-journal` companions copied
- [x] 4.4 Wire the gate: run the migration in `MosaicApplication` before the body that creates the state holder is composed (splash meanwhile) and hold a completion signal in Koin that `MosaicFileSystemImpl` and the database provider await; verify with a test that a file event started before completion waits and then sees migrated files
- [x] 4.5 Browser verification (Playwright, 1440x900 and 390x844): with the previous client build populate OPFS with a database row and files, then start the new build and verify the files list under `/`, the database row still loads, no marker or database appears in `ListFiles`, and a second start does nothing; free the Gradle, Java and Chrome processes afterwards
- [x] 4.6 Verify the desktop sample on a legacy layout (database in the working directory, files in the app data directory): start the new build and verify files and data survive

## 5. Documentation and showroom (Rules 8, 10 and 11)

- [x] 5.1 Update the KDoc of `SaveFileEventSchema`, `GetFileEventSchema`, `DeleteFilesEventSchema` and `ListFilesEventSchema` (root `/`, path rule, no reserved names, `@Triggers` unchanged); verify they agree with the catalog
- [x] 5.2 Update `.claude/context/events-catalog.md`, `.claude/context/architecture.md` (data layer: layout, containment, migration, web limitation), `skill/mosaic-server/SKILL.md` and `skill/mosaic-server/references/events.md`; verify with `grep -ri "protected\|_database" .claude skill` that no stale statement remains
- [x] 5.3 Update the showroom: the four file event detail pages (`SaveFile`, `GetFile`, `ListFiles`, `DeleteFiles` under `event_details/builders/`) and `FileSystemEditorial.kt` with the root, the path spellings, deleting `/`, and the web limitation, with a demo for each case; verify each demo in the Wasm client at 1440x900 and 390x844 (happy path, empty, repeat, reset) and correct any text the observation contradicts
- [x] 5.4 Run `./gradlew :mosaic-client:jvmTest :mosaic-core:allTests :mosaic-server:test`, then `grep -rn "ProtectedFileException" .` and verify no match remains outside `openspec/changes/archive`
