package dev.catbit.mosaic.client.data.data_sources.file_system

import dev.catbit.mosaic.client.logger.Level
import dev.catbit.mosaic.client.logger.MosaicLogger
import io.github.vinceglb.filekit.FileKit
import kotlinx.coroutines.async
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.yield
import java.io.File
import java.nio.file.Files
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class StorageMigrationTest {

    private class RecordingLogger : MosaicLogger(Level.DEBUG) {
        val lines = mutableListOf<Pair<Level, String>>()
        override fun display(level: Level, msg: String) {
            lines += level to msg
        }
        fun has(level: Level) = lines.any { it.first == level }
    }

    private lateinit var sandbox: File
    private lateinit var legacyRoot: File
    private lateinit var legacyDatabaseDir: File
    private lateinit var locations: StorageLocations
    private val logger = RecordingLogger()
    private val databaseName = "TestApp_database.db"

    @BeforeTest
    fun setUp() {
        sandbox = Files.createTempDirectory("mosaic-migration").toFile()
        legacyRoot = File(sandbox, "app").also { it.mkdirs() }
        legacyDatabaseDir = File(sandbox, "cwd").also { it.mkdirs() }
        locations = StorageLocations(
            filesRoot = File(legacyRoot, "files").path,
            databasesDir = File(legacyRoot, "databases").path,
            legacyRoot = legacyRoot.path,
            legacyDatabaseDir = legacyDatabaseDir.path,
            migrates = true
        )
        FileKit.init(filesDir = legacyRoot, cacheDir = File(sandbox, "cache"))
    }

    @AfterTest
    fun tearDown() {
        sandbox.deleteRecursively()
    }

    private fun migration(backend: StorageBackend = createStorageBackend()) =
        StorageMigration("TestApp", backend, logger, locations)

    private val marker get() = File(legacyRoot, StorageMigration.MARKER_NAME)
    private fun files(name: String) = File(legacyRoot, "files/$name")
    private fun databases(name: String) = File(legacyRoot, "databases/$name")

    private class FaultyBackend(
        private val delegate: StorageBackend,
        var failCopyOf: (String) -> Boolean = { false },
        var failRenameOf: (String) -> Boolean = { false },
        var sizeOfTargetsIsWrong: Boolean = false
    ) : StorageBackend by delegate {
        override suspend fun copyFile(from: String, to: String) {
            if (failCopyOf(from)) error("simulated copy failure for $from")
            delegate.copyFile(from, to)
        }

        override suspend fun rename(from: String, to: String): Boolean {
            if (failRenameOf(from)) error("simulated rename failure for $from")
            return delegate.rename(from, to)
        }

        override suspend fun size(path: String): Long? {
            val real = delegate.size(path)
            return if (sizeOfTargetsIsWrong && path.contains("/databases/") && real != null) real + 1 else real
        }
    }

    @Test
    fun freshInstallCreatesTheLayoutAndWritesTheMarker() = runBlocking {
        val migration = migration()
        migration.run()

        assertTrue(File(legacyRoot, "files").isDirectory)
        assertTrue(File(legacyRoot, "databases").isDirectory)
        assertTrue(marker.exists())
        assertEquals(File(legacyRoot, "databases/$databaseName").path, migration.databasePath())
    }

    @Test
    fun looseFilesAndNestedFoldersMoveIntoTheFilesRoot() = runBlocking {
        File(legacyRoot, "report.pdf").writeBytes(byteArrayOf(1, 2))
        File(legacyRoot, "docs").mkdirs()
        File(legacyRoot, "docs/a.txt").writeBytes(byteArrayOf(3))

        migration().run()

        assertContentEquals(byteArrayOf(1, 2), files("report.pdf").readBytes())
        assertContentEquals(byteArrayOf(3), files("docs/a.txt").readBytes())
        assertFalse(File(legacyRoot, "report.pdf").exists())
        assertFalse(File(legacyRoot, "docs").exists())
        assertTrue(marker.exists())
    }

    @Test
    fun theMarkerAndTheDatabaseDirectoryNeverEndUpInTheFilesRoot() = runBlocking {
        File(legacyRoot, "report.pdf").writeBytes(byteArrayOf(1))
        migration().run()

        assertEquals(listOf("report.pdf"), MosaicFileSystemImpl().listFiles(""))
    }

    @Test
    fun aNameCollisionKeepsBothAndWarns() = runBlocking {
        File(legacyRoot, "files").mkdirs()
        files("same.txt").writeBytes(byteArrayOf(9))
        File(legacyRoot, "same.txt").writeBytes(byteArrayOf(1))

        migration().run()

        assertContentEquals(byteArrayOf(9), files("same.txt").readBytes())
        assertContentEquals(byteArrayOf(1), File(legacyRoot, "same.txt").readBytes())
        assertTrue(logger.has(Level.WARNING))
    }

    @Test
    fun aFailingEntryDoesNotStopTheOthersAndIsRetriedNextStart() = runBlocking {
        File(legacyRoot, "bad.txt").writeBytes(byteArrayOf(1))
        File(legacyRoot, "good.txt").writeBytes(byteArrayOf(2))

        val faulty = FaultyBackend(createStorageBackend(), failRenameOf = { it.endsWith("bad.txt") })
        migration(faulty).run()

        assertTrue(files("good.txt").exists())
        assertTrue(File(legacyRoot, "bad.txt").exists())
        assertFalse(marker.exists())
        assertTrue(logger.has(Level.ERROR))

        migration().run()

        assertTrue(files("bad.txt").exists())
        assertTrue(marker.exists())
    }

    @Test
    fun theDatabaseIsCopiedWithItsCompanionsAndTheOldCopyRemovedAfterTheMarker() = runBlocking {
        File(legacyDatabaseDir, databaseName).writeBytes(byteArrayOf(1, 2, 3))
        File(legacyDatabaseDir, "$databaseName-wal").writeBytes(byteArrayOf(4))
        File(legacyDatabaseDir, "$databaseName-journal").writeBytes(byteArrayOf(5))

        val migration = migration()
        migration.run()

        assertContentEquals(byteArrayOf(1, 2, 3), databases(databaseName).readBytes())
        assertContentEquals(byteArrayOf(4), databases("$databaseName-wal").readBytes())
        assertContentEquals(byteArrayOf(5), databases("$databaseName-journal").readBytes())
        assertFalse(File(legacyDatabaseDir, databaseName).exists())
        assertFalse(File(legacyDatabaseDir, "$databaseName-wal").exists())
        assertFalse(File(legacyDatabaseDir, "$databaseName-journal").exists())
        assertTrue(marker.exists())
        assertEquals(databases(databaseName).path, migration.databasePath())
    }

    @Test
    fun theDatabaseNeverShowsUpAsALegacyFile() = runBlocking {
        File(legacyRoot, databaseName).writeBytes(byteArrayOf(7))
        File(legacyRoot, "$databaseName-wal").writeBytes(byteArrayOf(8))
        locations = locations.copy(legacyDatabaseDir = legacyRoot.path)

        migration().run()

        assertFalse(files(databaseName).exists())
        assertFalse(files("$databaseName-wal").exists())
        assertContentEquals(byteArrayOf(7), databases(databaseName).readBytes())
    }

    @Test
    fun anInterruptionBeforeTheMarkerStartsOverFromTheOldDatabase() = runBlocking {
        File(legacyDatabaseDir, databaseName).writeBytes(byteArrayOf(1, 2, 3))
        File(legacyDatabaseDir, "$databaseName-wal").writeBytes(byteArrayOf(4))

        val interrupted = FaultyBackend(createStorageBackend(), failCopyOf = { it.endsWith("-wal") })
        val first = migration(interrupted)
        first.run()

        assertFalse(marker.exists())
        assertTrue(File(legacyDatabaseDir, databaseName).exists())
        assertFalse(databases(databaseName).exists())
        assertEquals(File(legacyDatabaseDir, databaseName).path, first.databasePath())

        val second = migration()
        second.run()

        assertContentEquals(byteArrayOf(1, 2, 3), databases(databaseName).readBytes())
        assertContentEquals(byteArrayOf(4), databases("$databaseName-wal").readBytes())
        assertTrue(marker.exists())
        assertEquals(databases(databaseName).path, second.databasePath())
    }

    @Test
    fun aSizeMismatchKeepsTheOldDatabaseInUseAndWritesNoMarker() = runBlocking {
        File(legacyDatabaseDir, databaseName).writeBytes(byteArrayOf(1, 2, 3))

        val wrong = FaultyBackend(createStorageBackend(), sizeOfTargetsIsWrong = true)
        val migration = migration(wrong)
        migration.run()

        assertTrue(File(legacyDatabaseDir, databaseName).exists())
        assertFalse(databases(databaseName).exists())
        assertFalse(marker.exists())
        assertEquals(File(legacyDatabaseDir, databaseName).path, migration.databasePath())
        assertTrue(logger.has(Level.ERROR))
    }

    @Test
    fun aCompletedMigrationDoesNothingOnLaterStarts() = runBlocking {
        migration().run()
        File(legacyRoot, "late.txt").writeBytes(byteArrayOf(1))

        migration().run()

        assertTrue(File(legacyRoot, "late.txt").exists())
        assertFalse(files("late.txt").exists())
    }

    @Test
    fun platformsWithoutALegacyLayoutDoNothing() = runBlocking {
        locations = locations.copy(migrates = false)
        File(legacyRoot, "keep.txt").writeBytes(byteArrayOf(1))

        migration().run()

        assertTrue(File(legacyRoot, "keep.txt").exists())
        assertFalse(marker.exists())
    }

    @Test
    fun theDatabasePathCannotBeReadBeforeTheMigrationFinished() {
        assertFailsWith<IllegalStateException> { migration().databasePath() }
    }

    @Test
    fun aFileEventStartedBeforeCompletionWaitsForIt() = runBlocking {
        File(legacyRoot, "waiting.txt").writeBytes(byteArrayOf(6))
        val migration = migration()
        val fileSystem = MosaicFileSystemImpl(awaitStorageReady = migration::awaitReady)

        val pending = async { fileSystem.getFile("waiting.txt") }
        yield()
        assertFalse(pending.isCompleted)

        migration.run()

        assertContentEquals(byteArrayOf(6), pending.await())
    }
}
