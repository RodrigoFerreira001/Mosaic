package dev.catbit.mosaic.client.data.data_sources.file_system

import io.github.vinceglb.filekit.FileKit
import kotlinx.coroutines.runBlocking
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
    fun climbingAboveTheRootDoesNotWriteOutsideIt() = runBlocking {
        fileSystem.saveFile("../../escaped.txt", byteArrayOf(1))
        assertEquals(emptyList(), filesOutside())
    }

    @Test
    fun climbingAfterAFolderDoesNotWriteOutsideTheRoot() = runBlocking {
        fileSystem.saveFile("a/../../x", byteArrayOf(1))
        assertEquals(emptyList(), filesOutside())
    }

    @Test
    fun readingAboveTheRootDoesNotReachOtherFiles() = runBlocking {
        File(sandbox, "levels/secret.txt").writeBytes(byteArrayOf(9))
        assertNull(fileSystem.getFile("../../secret.txt"))
        assertFalse(fileSystem.fileExists("../../secret.txt"))
    }

    @Test
    fun deletingAboveTheRootDoesNotDeleteOtherFiles() = runBlocking {
        val outside = File(sandbox, "levels/secret.txt").also { it.writeBytes(byteArrayOf(9)) }
        fileSystem.deleteFile("../../secret.txt")
        assertTrue(outside.exists())
    }

    @Test
    fun equivalentSpellingsReachTheSameFile() = runBlocking {
        fileSystem.saveFile("a/b.txt", byteArrayOf(7))
        listOf("a/./b.txt", "a//b.txt", "a\\b.txt", "x/../a/b.txt", "/a/b.txt", "../../a/b.txt").forEach {
            assertContentEquals(byteArrayOf(7), fileSystem.getFile(it), it)
        }
    }

    @Test
    fun everyRootSpellingListsTheRoot() = runBlocking {
        fileSystem.saveFile("one.txt", byteArrayOf(1))
        listOf("", "/", ".", "../..", "a/..", "\\").forEach {
            assertEquals(listOf("one.txt"), fileSystem.listFiles(it), "'$it'")
        }
    }

    @Test
    fun deletingTheRootDeletesTheFilesAndKeepsTheRoot() = runBlocking {
        fileSystem.saveFile("one.txt", byteArrayOf(1))
        fileSystem.saveFile("two.txt", byteArrayOf(2))
        fileSystem.deleteFile("/")
        assertEquals(emptyList(), fileSystem.listFiles(""))
        assertTrue(fileSystem.fileExists("/"))
    }

    @Test
    fun aNameThatUsedToBeReservedRoundTrips() = runBlocking {
        fileSystem.saveFile("MyApp_database.db", byteArrayOf(5))
        assertContentEquals(byteArrayOf(5), fileSystem.getFile("MyApp_database.db"))
    }

    @Test
    fun savedFilesLiveInTheFilesDirectoryAndAreListedRelativeToIt() = runBlocking {
        fileSystem.saveFile("docs/a.txt", byteArrayOf(1))
        assertTrue(File(appData, "files/docs/a.txt").isFile)
        assertEquals(listOf("docs/a.txt"), fileSystem.listFiles("docs"))
    }

    @Test
    fun theDatabaseDirectoryIsNeverListedOrReachable() = runBlocking {
        val database = File(appData, "databases/MyApp_database.db").also {
            it.parentFile.mkdirs()
            it.writeBytes(byteArrayOf(4))
        }
        fileSystem.saveFile("one.txt", byteArrayOf(1))
        assertEquals(listOf("one.txt"), fileSystem.listFiles(""))
        listOf("databases/MyApp_database.db", "../databases/MyApp_database.db", "/databases/MyApp_database.db").forEach {
            assertNull(fileSystem.getFile(it), it)
            assertFalse(fileSystem.fileExists(it), it)
        }
        fileSystem.deleteFile("../databases/MyApp_database.db")
        fileSystem.deleteFile("/")
        assertTrue(database.exists())
    }
}
