package dev.catbit.mosaic.client.data.data_sources.file_system

import dev.catbit.mosaic.test.coroutineTestCase
import io.github.vinceglb.filekit.FileKit
import java.io.File
import java.nio.file.Files
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class FilesRootContainmentTest {

    private lateinit var sandbox: File
    private lateinit var appData: File
    private val fileSystem = MosaicFileSystemImpl()

    @BeforeTest
    fun setUp() {
        sandbox = Files.createTempDirectory("mosaic-containment").toFile()
        appData = File(sandbox, "levels/up/app").also { it.mkdirs() }
        FileKit.init(filesDir = appData, cacheDir = File(sandbox, "cache"))
    }

    @AfterTest
    fun tearDown() {
        sandbox.deleteRecursively()
    }

    private fun filesOutside(): List<String> =
        sandbox.walkTopDown().filter { it.isFile && !it.startsWith(appData) }.map { it.name }.toList()

    @Test
    fun climbingAboveTheRootDoesNotWriteOutsideIt() = coroutineTestCase {
        whenever { fileSystem.saveFile("../../escaped.txt", byteArrayOf(1)) }

        then { assertEquals(emptyList(), filesOutside()) }
    }

    @Test
    fun climbingAfterAFolderDoesNotWriteOutsideTheRoot() = coroutineTestCase {
        whenever { fileSystem.saveFile("a/../../x", byteArrayOf(1)) }

        then { assertEquals(emptyList(), filesOutside()) }
    }

    @Test
    fun readingAboveTheRootDoesNotReachOtherFiles() = coroutineTestCase {
        whenever { File(sandbox, "levels/secret.txt").writeBytes(byteArrayOf(9)) }

        then {
            assertNull(fileSystem.getFile("../../secret.txt"))
            assertFalse(fileSystem.fileExists("../../secret.txt"))
        }
    }

    @Test
    fun deletingAboveTheRootDoesNotDeleteOtherFiles() = coroutineTestCase {
        val outside = given { File(sandbox, "levels/secret.txt").also { it.writeBytes(byteArrayOf(9)) } }

        whenever { fileSystem.deleteFile("../../secret.txt") }

        then { assertTrue(outside.exists()) }
    }

    @Test
    fun equivalentSpellingsReachTheSameFile() = coroutineTestCase {
        given { fileSystem.saveFile("a/b.txt", byteArrayOf(7)) }

        forEachCase(listOf("a/./b.txt", "a//b.txt", "a\\b.txt", "x/../a/b.txt", "/a/b.txt", "../../a/b.txt")) { path ->
            val read = whenever { fileSystem.getFile(path) }

            then { assertContentEquals(byteArrayOf(7), read) }
        }
    }

    @Test
    fun everyRootSpellingListsTheRoot() = coroutineTestCase {
        given { fileSystem.saveFile("one.txt", byteArrayOf(1)) }

        forEachCase(listOf("", "/", ".", "../..", "a/..", "\\")) { path ->
            val result = whenever { fileSystem.listFiles(path) }

            then { assertEquals(listOf("one.txt"), result, "'$path'") }
        }
    }

    @Test
    fun deletingTheRootDeletesTheFilesAndKeepsTheRoot() = coroutineTestCase {
        whenever {
            fileSystem.saveFile("one.txt", byteArrayOf(1))
            fileSystem.saveFile("two.txt", byteArrayOf(2))
            fileSystem.deleteFile("/")
        }

        then {
            assertEquals(emptyList(), fileSystem.listFiles(""))
            assertTrue(fileSystem.fileExists("/"))
        }
    }

    @Test
    fun aNameThatUsedToBeReservedRoundTrips() = coroutineTestCase {
        whenever { fileSystem.saveFile("MyApp_database.db", byteArrayOf(5)) }

        then { assertContentEquals(byteArrayOf(5), fileSystem.getFile("MyApp_database.db")) }
    }

    @Test
    fun savedFilesLiveInTheFilesDirectoryAndAreListedRelativeToIt() = coroutineTestCase {
        whenever { fileSystem.saveFile("docs/a.txt", byteArrayOf(1)) }

        then {
            assertTrue(File(appData, "files/docs/a.txt").isFile)
            assertEquals(listOf("docs/a.txt"), fileSystem.listFiles("docs"))
        }
    }

    @Test
    fun theDatabaseDirectoryIsNeverListedOrReachable() = coroutineTestCase {
        val database = given {
            File(appData, "databases/MyApp_database.db").also {
                it.parentFile.mkdirs()
                it.writeBytes(byteArrayOf(4))
            }
        }

        case("a listing") {
            given { fileSystem.saveFile("one.txt", byteArrayOf(1)) }

            val files = whenever { fileSystem.listFiles("") }

            then { assertEquals(listOf("one.txt"), files) }
        }

        forEachCase(listOf("databases/MyApp_database.db", "../databases/MyApp_database.db", "/databases/MyApp_database.db")) { path ->
            val (content, exists) = whenever { fileSystem.getFile(path) to fileSystem.fileExists(path) }

            then {
                assertNull(content)
                assertFalse(exists)
            }
        }

        case("a deletion") {
            whenever { listOf("../databases/MyApp_database.db", "/").forEach { fileSystem.deleteFile(it) } }

            then { assertTrue(database.exists()) }
        }
    }
}
