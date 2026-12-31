package dev.catbit.mosaic.client.data.data_sources.file_system

import dev.catbit.mosaic.client.logger.Level
import dev.catbit.mosaic.client.logger.MosaicLogger
import dev.catbit.mosaic.test.coroutineTestCase
import dev.catbit.mosaic.test.failureOf
import dev.catbit.mosaic.test.testCase
import io.github.vinceglb.filekit.FileKit
import kotlinx.coroutines.async
import kotlinx.coroutines.yield
import java.io.File
import java.nio.file.Files
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertIs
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
        var refuseRenameOf: (String) -> Boolean = { false },
        var failDeleteOf: (String) -> Boolean = { false },
        var failMarker: Boolean = false,
        var sizeOfTargetsIsWrong: Boolean = false
    ) : StorageBackend by delegate {
        override suspend fun delete(path: String) {
            if (failDeleteOf(path)) error("simulated delete failure for $path")
            delegate.delete(path)
        }

        override suspend fun writeEmptyFile(path: String) {
            if (failMarker) error("simulated marker failure")
            delegate.writeEmptyFile(path)
        }

        override suspend fun copyFile(from: String, to: String) {
            if (failCopyOf(from)) error("simulated copy failure for $from")
            delegate.copyFile(from, to)
        }

        override suspend fun rename(from: String, to: String): Boolean {
            if (failRenameOf(from)) error("simulated rename failure for $from")
            if (refuseRenameOf(from)) return false
            return delegate.rename(from, to)
        }

        override suspend fun size(path: String): Long? {
            val real = delegate.size(path)
            return if (sizeOfTargetsIsWrong && path.contains("/databases/") && real != null) real + 1 else real
        }
    }

    @Test
    fun freshInstallCreatesTheLayoutAndWritesTheMarker() = coroutineTestCase {
        val migration = given { migration() }

        whenever { migration.run() }

        then {
            assertTrue(File(legacyRoot, "files").isDirectory)
            assertTrue(File(legacyRoot, "databases").isDirectory)
            assertTrue(marker.exists())
            assertEquals(File(legacyRoot, "databases/$databaseName").path, migration.databasePath())
        }
    }

    @Test
    fun looseFilesAndNestedFoldersMoveIntoTheFilesRoot() = coroutineTestCase {
        given {
            File(legacyRoot, "report.pdf").writeBytes(byteArrayOf(1, 2))
            File(legacyRoot, "docs").mkdirs()
            File(legacyRoot, "docs/a.txt").writeBytes(byteArrayOf(3))
        }

        whenever { migration().run() }

        then {
            assertContentEquals(byteArrayOf(1, 2), files("report.pdf").readBytes())
            assertContentEquals(byteArrayOf(3), files("docs/a.txt").readBytes())
            assertFalse(File(legacyRoot, "report.pdf").exists())
            assertFalse(File(legacyRoot, "docs").exists())
            assertTrue(marker.exists())
        }
    }

    @Test
    fun theMarkerAndTheDatabaseDirectoryNeverEndUpInTheFilesRoot() = coroutineTestCase {
        whenever {
            File(legacyRoot, "report.pdf").writeBytes(byteArrayOf(1))
            migration().run()
        }

        then { assertEquals(listOf("report.pdf"), MosaicFileSystemImpl().listFiles("")) }
    }

    @Test
    fun aNameCollisionKeepsBothAndWarns() = coroutineTestCase {
        given {
            File(legacyRoot, "files").mkdirs()
            files("same.txt").writeBytes(byteArrayOf(9))
            File(legacyRoot, "same.txt").writeBytes(byteArrayOf(1))
        }

        whenever { migration().run() }

        then {
            assertContentEquals(byteArrayOf(9), files("same.txt").readBytes())
            assertContentEquals(byteArrayOf(1), File(legacyRoot, "same.txt").readBytes())
            assertTrue(logger.has(Level.WARNING))
        }
    }

    @Test
    fun aFailingEntryDoesNotStopTheOthersAndIsRetriedNextStart() = coroutineTestCase {
        given {
            File(legacyRoot, "bad.txt").writeBytes(byteArrayOf(1))
            File(legacyRoot, "good.txt").writeBytes(byteArrayOf(2))
        }

        val faulty = given { FaultyBackend(createStorageBackend(), failRenameOf = { it.endsWith("bad.txt") }) }

        given {
            migration(faulty).run()
            assertTrue(files("good.txt").exists())
            assertTrue(File(legacyRoot, "bad.txt").exists())
            assertFalse(marker.exists())
            assertTrue(logger.has(Level.ERROR))
        }

        whenever { migration().run() }

        then {
            assertTrue(files("bad.txt").exists())
            assertTrue(marker.exists())
        }
    }

    @Test
    fun theDatabaseIsCopiedWithItsCompanionsAndTheOldCopyRemovedAfterTheMarker() = coroutineTestCase {
        given {
            File(legacyDatabaseDir, databaseName).writeBytes(byteArrayOf(1, 2, 3))
            File(legacyDatabaseDir, "$databaseName-wal").writeBytes(byteArrayOf(4))
            File(legacyDatabaseDir, "$databaseName-journal").writeBytes(byteArrayOf(5))
        }

        val migration = given { migration() }

        whenever { migration.run() }

        then {
            assertContentEquals(byteArrayOf(1, 2, 3), databases(databaseName).readBytes())
            assertContentEquals(byteArrayOf(4), databases("$databaseName-wal").readBytes())
            assertContentEquals(byteArrayOf(5), databases("$databaseName-journal").readBytes())
            assertFalse(File(legacyDatabaseDir, databaseName).exists())
            assertFalse(File(legacyDatabaseDir, "$databaseName-wal").exists())
            assertFalse(File(legacyDatabaseDir, "$databaseName-journal").exists())
            assertTrue(marker.exists())
            assertEquals(databases(databaseName).path, migration.databasePath())
        }
    }

    @Test
    fun theDatabaseNeverShowsUpAsALegacyFile() = coroutineTestCase {
        given {
            File(legacyRoot, databaseName).writeBytes(byteArrayOf(7))
            File(legacyRoot, "$databaseName-wal").writeBytes(byteArrayOf(8))
            locations = locations.copy(legacyDatabaseDir = legacyRoot.path)
        }

        whenever { migration().run() }

        then {
            assertFalse(files(databaseName).exists())
            assertFalse(files("$databaseName-wal").exists())
            assertContentEquals(byteArrayOf(7), databases(databaseName).readBytes())
        }
    }

    @Test
    fun anInterruptionBeforeTheMarkerStartsOverFromTheOldDatabase() = coroutineTestCase {
        given {
            File(legacyDatabaseDir, databaseName).writeBytes(byteArrayOf(1, 2, 3))
            File(legacyDatabaseDir, "$databaseName-wal").writeBytes(byteArrayOf(4))
        }

        val interrupted = given { FaultyBackend(createStorageBackend(), failCopyOf = { it.endsWith("-wal") }) }
        val first = given { migration(interrupted) }

        given {
            first.run()
            assertFalse(marker.exists())
            assertTrue(File(legacyDatabaseDir, databaseName).exists())
            assertFalse(databases(databaseName).exists())
            assertEquals(File(legacyDatabaseDir, databaseName).path, first.databasePath())
        }

        val second = given { migration() }

        whenever { second.run() }

        then {
            assertContentEquals(byteArrayOf(1, 2, 3), databases(databaseName).readBytes())
            assertContentEquals(byteArrayOf(4), databases("$databaseName-wal").readBytes())
            assertTrue(marker.exists())
            assertEquals(databases(databaseName).path, second.databasePath())
        }
    }

    @Test
    fun aSizeMismatchKeepsTheOldDatabaseInUseAndWritesNoMarker() = coroutineTestCase {
        given { File(legacyDatabaseDir, databaseName).writeBytes(byteArrayOf(1, 2, 3)) }

        val wrong = given { FaultyBackend(createStorageBackend(), sizeOfTargetsIsWrong = true) }
        val migration = given { migration(wrong) }

        whenever { migration.run() }

        then {
            assertTrue(File(legacyDatabaseDir, databaseName).exists())
            assertFalse(databases(databaseName).exists())
            assertFalse(marker.exists())
            assertEquals(File(legacyDatabaseDir, databaseName).path, migration.databasePath())
            assertTrue(logger.has(Level.ERROR))
        }
    }

    @Test
    fun aCompletedMigrationDoesNothingOnLaterStarts() = coroutineTestCase {
        given {
            migration().run()
            File(legacyRoot, "late.txt").writeBytes(byteArrayOf(1))
        }

        whenever { migration().run() }

        then {
            assertTrue(File(legacyRoot, "late.txt").exists())
            assertFalse(files("late.txt").exists())
        }
    }

    @Test
    fun platformsWithoutALegacyLayoutDoNothing() = coroutineTestCase {
        given {
            locations = locations.copy(migrates = false)
            File(legacyRoot, "keep.txt").writeBytes(byteArrayOf(1))
        }

        whenever { migration().run() }

        then {
            assertTrue(File(legacyRoot, "keep.txt").exists())
            assertFalse(marker.exists())
        }
    }

    @Test
    fun theDatabasePathCannotBeReadBeforeTheMigrationFinished() = testCase {
        val failure = whenever { failureOf { migration().databasePath() } }

        then { assertIs<IllegalStateException>(failure) }
    }

    @Test
    fun aFileEventStartedBeforeCompletionWaitsForIt() = coroutineTestCase {
        given { File(legacyRoot, "waiting.txt").writeBytes(byteArrayOf(6)) }

        val migration = given { migration() }
        val fileSystem = given { MosaicFileSystemImpl(awaitStorageReady = migration::awaitReady) }
        val pending = given { async { fileSystem.getFile("waiting.txt") } }

        given {
            yield()
            assertFalse(pending.isCompleted)
        }

        whenever { migration.run() }

        then { assertContentEquals(byteArrayOf(6), pending.await()) }
    }

    @Test
    fun anEntryThatCannotBeRenamedIsCopiedAndTheOldOneDeleted() = coroutineTestCase {
        given { File(legacyRoot, "moved.txt").writeBytes(byteArrayOf(4, 2)) }

        whenever { migration(FaultyBackend(createStorageBackend(), refuseRenameOf = { it.endsWith("moved.txt") })).run() }

        then {
            assertContentEquals(byteArrayOf(4, 2), files("moved.txt").readBytes())
            assertFalse(File(legacyRoot, "moved.txt").exists())
            assertTrue(marker.exists())
        }
    }

    @Test
    fun anOldDatabaseFileThatCannotBeRemovedOnlyWarns() = coroutineTestCase {
        given { File(legacyDatabaseDir, databaseName).writeBytes(byteArrayOf(1)) }

        val migration = given { migration(FaultyBackend(createStorageBackend(), failDeleteOf = { it.startsWith(legacyDatabaseDir.path) })) }

        whenever { migration.run() }

        then {
            assertTrue(marker.exists())
            assertContentEquals(byteArrayOf(1), databases(databaseName).readBytes())
            assertTrue(File(legacyDatabaseDir, databaseName).exists())
            assertEquals(databases(databaseName).path, migration.databasePath())
            assertTrue(logger.has(Level.WARNING))
            assertFalse(logger.has(Level.ERROR))
        }
    }

    @Test
    fun aMigrationThatFailsKeepsThePreviousLayoutForThisRunAndStillUnblocksTheFiles() = coroutineTestCase {
        given { File(legacyDatabaseDir, databaseName).writeBytes(byteArrayOf(1)) }

        val migration = given { migration(FaultyBackend(createStorageBackend(), failMarker = true)) }

        whenever { migration.run() }

        then {
            assertFalse(marker.exists())
            assertEquals(File(legacyDatabaseDir, databaseName).path, migration.databasePath())
            assertTrue(logger.has(Level.ERROR))
            migration.awaitReady()
        }
    }
}
