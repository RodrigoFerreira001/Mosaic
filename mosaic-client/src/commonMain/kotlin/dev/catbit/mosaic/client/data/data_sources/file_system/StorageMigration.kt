package dev.catbit.mosaic.client.data.data_sources.file_system

import dev.catbit.mosaic.client.logger.MosaicLogger
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

internal data class StorageLocations(
    val filesRoot: String,
    val databasesDir: String,
    val legacyRoot: String,
    val legacyDatabaseDir: String,
    val migrates: Boolean
) {
    companion object {
        fun ofPlatform() = StorageLocations(
            filesRoot = StorageLayout.filesRootPath,
            databasesDir = StorageLayout.databasesPath,
            legacyRoot = StorageLayout.legacyRootPath,
            legacyDatabaseDir = StorageLayout.legacyDatabasePath,
            migrates = StorageLayout.migrates
        )
    }
}

/**
 * One-time move of what earlier client versions stored in the shared layout into the current one:
 * loose files and folders go from the old root into the files root, and the local database (with the
 * files SQLite keeps next to it) is copied into the databases directory. It runs once, before any file
 * event and before the database is opened, and records its completion in a marker kept outside the
 * files root so file events can never see it.
 *
 * The database is copied, never moved: until the marker is written the old copy is the source of
 * truth, so an interrupted run starts over from it. If the copy cannot be completed, the database
 * keeps being opened at its old location for that run ([databaseDirectory]) and the migration is retried
 * on the next start. A failing entry never stops the others or the app.
 */
internal class StorageMigration(
    private val applicationId: String,
    private val backend: StorageBackend,
    private val logger: MosaicLogger,
    private val locations: StorageLocations = StorageLocations.ofPlatform()
) {

    private val ready = CompletableDeferred<Unit>()
    private val mutex = Mutex()
    private var databaseStaysInLegacyDirectory = false

    private val databaseName = "${applicationId}_database.db"
    private val databaseFileNames = listOf("", "-wal", "-shm", "-journal").map { databaseName + it }
    private val markerPath get() = backend.join(locations.legacyRoot, MARKER_NAME)

    suspend fun awaitReady() = ready.await()

    suspend fun run() {
        mutex.withLock {
            if (ready.isCompleted) return@withLock
            try {
                migrate()
            } catch (throwable: Throwable) {
                databaseStaysInLegacyDirectory = true
                logger.error("Storage migration failed, keeping the previous layout for this run: ${throwable.message}")
            } finally {
                ready.complete(Unit)
            }
        }
    }

    fun databaseDirectory(): String {
        check(ready.isCompleted) { "The storage migration has not finished" }
        return if (databaseStaysInLegacyDirectory) locations.legacyDatabaseDir else locations.databasesDir
    }

    fun databasePath(): String = backend.join(databaseDirectory(), databaseName)

    private suspend fun migrate() {
        if (!locations.migrates) return
        backend.createDirectories(locations.filesRoot)
        backend.createDirectories(locations.databasesDir)
        if (backend.exists(markerPath)) return

        val filesMoved = migrateFiles()
        val copiedDatabaseFiles = migrateDatabase()

        if (filesMoved && copiedDatabaseFiles != null) {
            backend.writeEmptyFile(markerPath)
            copiedDatabaseFiles.forEach { name ->
                runCatching { backend.delete(backend.join(locations.legacyDatabaseDir, name)) }
                    .onFailure { logger.warn("Could not remove the previous database file '$name': ${it.message}") }
            }
        }
    }

    private suspend fun migrateFiles(): Boolean {
        val entries = backend.list(locations.legacyRoot) ?: return true
        var allMoved = true
        entries.filterNot { isStorageOwned(it.name) }.forEach { entry ->
            val source = backend.join(locations.legacyRoot, entry.name)
            val target = backend.join(locations.filesRoot, entry.name)
            try {
                when {
                    backend.exists(target) -> logger.warn("'${entry.name}' exists in the old and in the new root, keeping both")
                    !backend.rename(source, target) -> {
                        backend.copyFile(source, target)
                        backend.delete(source)
                    }
                }
            } catch (throwable: Throwable) {
                allMoved = false
                logger.error("Could not move '${entry.name}' to the files root: ${throwable.message}")
            }
        }
        return allMoved
    }

    private fun isStorageOwned(name: String) =
        name == FILES_DIRECTORY_NAME ||
            name == DATABASES_DIRECTORY_NAME ||
            name == MARKER_NAME ||
            name.startsWith("${applicationId}_database", ignoreCase = true)

    /** Returns the old database files that were copied (to delete once the marker exists), an empty list when
     * there was nothing to copy, or `null` when the copy failed and the old location stays in use. */
    private suspend fun migrateDatabase(): List<String>? {
        val legacyDirectory = locations.legacyDatabaseDir
        val present = databaseFileNames.filter { backend.exists(backend.join(legacyDirectory, it)) }
        if (databaseName !in present) return emptyList()

        databaseFileNames.forEach { backend.delete(backend.join(locations.databasesDir, it)) }
        return try {
            present.forEach { name ->
                val source = backend.join(legacyDirectory, name)
                val target = backend.join(locations.databasesDir, name)
                backend.copyFile(source, target)
                check(backend.size(target) == backend.size(source)) { "'$name' was not copied completely" }
            }
            present
        } catch (throwable: Throwable) {
            databaseFileNames.forEach { runCatching { backend.delete(backend.join(locations.databasesDir, it)) } }
            databaseStaysInLegacyDirectory = true
            logger.error("Could not copy the database to its new location, keeping the old one for this run: ${throwable.message}")
            null
        }
    }

    companion object {
        const val FILES_DIRECTORY_NAME = "files"
        const val DATABASES_DIRECTORY_NAME = "databases"
        const val MARKER_NAME = ".mosaic-storage-v2"
    }
}
