package dev.catbit.mosaic.client.data.repository

import dev.catbit.mosaic.client.data.data_sources.database.MosaicDatabase
import dev.catbit.mosaic.client.data.data_sources.database.MosaicRoomDatabase
import dev.catbit.mosaic.client.data.data_sources.database.entities.PlainDataEntity
import dev.catbit.mosaic.client.data.data_sources.database.entities.SegmentedDataEntity
import dev.catbit.mosaic.client.data.data_sources.file_system.MosaicFileSystem
import dev.catbit.mosaic.client.data.data_sources.network.NetworkParametersHolder
import dev.catbit.mosaic.client.exceptions.DataNotFoundException
import dev.catbit.mosaic.client.exceptions.DirNotFoundException
import dev.catbit.mosaic.client.exceptions.GetRequestWithBodyException
import dev.catbit.mosaic.client.exceptions.NetworkResponseException
import dev.catbit.mosaic.client.test.PlatformUiTest
import dev.catbit.mosaic.client.test.support.FakeServer
import dev.catbit.mosaic.client.test.support.TransferServer
import dev.catbit.mosaic.client.test.support.transferServer
import dev.catbit.mosaic.client.test.support.bodyText
import dev.catbit.mosaic.client.test.support.withTestStorage
import dev.catbit.mosaic.core.data.models.graph.GraphModel
import dev.catbit.mosaic.core.data.models.screen.ScreenModel
import dev.catbit.mosaic.core.data.responses.graph.GraphResponse
import dev.catbit.mosaic.core.data.responses.screen.ScreenResponse
import dev.catbit.mosaic.core.serialization.MosaicSerializer
import dev.catbit.mosaic.test.TestCase
import dev.catbit.mosaic.test.testCase
import io.ktor.client.engine.mock.respond
import io.ktor.http.HttpMethod
import io.ktor.http.HttpStatusCode
import kotlinx.collections.immutable.persistentListOf
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.test.runTest
import org.koin.core.Koin
import kotlin.random.Random
import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class MosaicRepositoryTest : PlatformUiTest() {

    private val future = "2999-01-01T00:00:00"
    private val past = "2000-01-01T00:00:00"

    private fun graph(start: String, ttl: String? = null) = GraphResponse(
        entries = persistentListOf(
            GraphResponse.Entry(
                screenId = start,
                initialTiles = persistentListOf(),
                initialEvents = persistentListOf(),
                failureTiles = persistentListOf(),
                failureEvents = persistentListOf()
            )
        ),
        startEntryId = start,
        ttl = ttl
    )

    private fun screen(id: String, ttl: String? = null) = ScreenResponse(
        id = id,
        tiles = persistentListOf(),
        navigationDrawerTiles = null,
        events = null,
        ttl = ttl
    )

    private fun test(block: suspend TestCase<Koin>.(FakeServer, MosaicRepository) -> Unit) = runTest {
        val server = FakeServer()
        withTestStorage(additionalModule = server.module) { testCase(this) { block(server, this@withTestStorage.get()) } }
    }

    /** A [test] whose server also gets the downloads and uploads of the browser, which do not go through Ktor. */
    private fun transferTest(block: suspend TestCase<Koin>.(TransferServer, MosaicRepository) -> Unit) = runTest {
        val server = transferServer()
        try {
            withTestStorage(additionalModule = server.module) { testCase(this) { block(server, this@withTestStorage.get()) } }
        } finally {
            server.close()
        }
    }

    private fun Koin.answer(server: FakeServer, graph: GraphResponse) =
        server.json(get<MosaicSerializer>().encodeToString(graph))

    private fun Koin.answer(server: FakeServer, screen: ScreenResponse) =
        server.json(get<MosaicSerializer>().encodeToString(screen))

    private fun Koin.answerVersion(server: FakeServer, version: Long) =
        server.json("""{"version":$version}""")

    private val Koin.database get() = get<MosaicDatabase>()

    @Test
    fun withoutACachedGraphTheGraphIsFetchedStoredAndReturned() = test { server, repository ->
        whenever { answer(server, graph("home")) }

        then {
            assertEquals(GraphModel.fromGraphResponse(graph("home")), repository.getInitialGraph().getOrThrow())
            assertEquals(graph("home"), database.getInitialGraph())
        }
    }

    @Test
    fun withoutACachedGraphAFailedFetchFails() = test { server, repository ->
        whenever { server.answer = { respond("", HttpStatusCode.ServiceUnavailable) } }

        then {
            assertIs<NetworkResponseException>(repository.getInitialGraph().exceptionOrNull())
            assertNull(database.getInitialGraph())
        }
    }

    @Test
    fun aCachedGraphWithATtlInTheFutureIsUsedWithoutAskingTheServer() = test { server, repository ->
        whenever { database.setInitialGraph(graph("cached", future)) }

        then {
            assertEquals("cached", repository.getInitialGraph().getOrThrow().startEntryId)
            assertEquals(emptyList(), server.requests)
        }
    }

    @Test
    fun aCachedGraphWithoutAFreshTtlIsReplacedByTheServersGraph() = test { server, repository ->
        forEachCase(listOf(null, past, "not a date")) { ttl ->
            whenever {
                database.setInitialGraph(graph("cached", ttl))
                answer(server, graph("fresh"))
            }

            then {
                assertEquals("fresh", repository.getInitialGraph().getOrThrow().startEntryId, "ttl $ttl")
                assertEquals(graph("fresh"), database.getInitialGraph(), "$ttl")
            }
        }

        then { assertEquals(3, server.requests.size) }
    }

    @Test
    fun aCachedGraphIsUsedWhenTheServerFailsInAnyWay() = test { server, repository ->
        given {
            database.setInitialGraph(graph("cached", past))
            server.answer = { respond("", HttpStatusCode.InternalServerError) }
        }

        val errorResponse = given { repository.getInitialGraph() }

        given { server.answer = { error("offline") } }

        val offline = given { repository.getInitialGraph() }

        given { server.json("""{"unexpected":true}""") }

        val unreadable = whenever { repository.getInitialGraph() }

        then {
            listOf(errorResponse, offline, unreadable).forEach { assertEquals("cached", it.getOrThrow().startEntryId) }
            assertEquals(graph("cached", past), database.getInitialGraph())
        }
    }

    @Test
    fun aCachedScreenWithATtlInTheFutureIsUsedWithoutAskingTheServerAndUsesUpTheStagedParameters() = test { server, repository ->
        val staged = given { get<NetworkParametersHolder>() }

        whenever {
            staged.setBody("b")
            database.setScreen("home?body=b", screen("cached", future))
        }

        then {
            assertEquals(
                ScreenModel.fromScreenResponse(screen("cached", future)),
                repository.getScreen("home", null, null, HttpMethod.Post).getOrThrow()
            )
            assertEquals(emptyList(), server.requests)
            assertEquals(NetworkParametersHolder.NetworkParameters(null, null, null, null), staged.peek())
        }
    }

    @Test
    fun aCachedScreenWithoutAFreshTtlIsReplacedByTheServersScreen() = test { server, repository ->
        forEachCase(listOf(null, past, "not a date")) { ttl ->
            given {
                database.setScreen("home", screen("cached", ttl))
                answer(server, screen("fresh"))
            }

            whenever { repository.getScreen("home", null, null, HttpMethod.Get).getOrThrow() }

            then { assertEquals(screen("fresh"), database.getScreen("home"), "ttl $ttl") }
        }

        then { assertEquals(3, server.requests.size) }
    }

    @Test
    fun aCachedScreenIsUsedWhenTheServerCannotBeReachedOrAnswersSomethingUnreadable() = test { server, repository ->
        val cached = given { screen("cached", past) }

        given { database.setScreen("home", cached) }

        case("it cannot be reached") {
            given { server.answer = { error("offline") } }

            val answer = whenever { repository.getScreen("home", null, null, HttpMethod.Get) }

            then { assertEquals(ScreenModel.fromScreenResponse(cached), answer.getOrThrow()) }
        }

        case("it answers something unreadable") {
            given { server.json("""{"unexpected":true}""") }

            val answer = whenever { repository.getScreen("home", null, null, HttpMethod.Get) }

            then { assertEquals(ScreenModel.fromScreenResponse(cached), answer.getOrThrow()) }
        }

        then { assertEquals(cached, database.getScreen("home")) }
    }

    @Test
    fun aCachedScreenDoesNotHideAnErrorResponse() = test { server, repository ->
        whenever {
            database.setScreen("home", screen("cached"))
            server.answer = { respond("", HttpStatusCode.Forbidden) }
        }

        then {
            val failure = assertIs<NetworkResponseException>(repository.getScreen("home", null, null, HttpMethod.Get).exceptionOrNull())
            assertEquals(HttpStatusCode.Forbidden, failure.status)
        }
    }

    @Test
    fun withoutACachedScreenTheScreenIsFetchedWithTheRequestAndStored() = test { server, repository ->
        given { answer(server, screen("home")) }

        val result = whenever {
            repository.getScreen(
                screenId = "home",
                headers = mapOf("x-call" to "1"),
                body = mapOf("q" to "a"),
                httpMethod = HttpMethod.Post
            )
        }

        then {
            assertEquals(ScreenModel.fromScreenResponse(screen("home")), result.getOrThrow())
            val request = server.requests.single()
            assertEquals("http://localhost/screens/home", request.url.toString())
            assertEquals("1", request.headers["x-call"])
            assertEquals("""{"q":"a"}""", request.bodyText)
            assertEquals(screen("home"), database.getScreen("home?body={q=a}"))
        }
    }

    @Test
    fun withoutACachedScreenAFailedFetchFails() = test { server, repository ->
        whenever { server.answer = { respond("", HttpStatusCode.NotFound) } }

        then { assertIs<NetworkResponseException>(repository.getScreen("home", null, null, HttpMethod.Get).exceptionOrNull()) }
    }

    @Test
    fun theScreenCacheKeyHoldsTheSortedQueryAndTheBody() = test { server, repository ->
        given { answer(server, screen("home")) }

        whenever {
            repository.getScreen("home", null, null, HttpMethod.Get)
            repository.getScreen("home", null, null, HttpMethod.Get, navigationQueryParameters = mapOf("b" to 2, "a" to 1))
            get<NetworkParametersHolder>().setQueryParameters(mapOf("c" to 3))
            get<NetworkParametersHolder>().setBody(listOf(1))
            repository.getScreen("home", null, null, HttpMethod.Post, navigationQueryParameters = mapOf("a" to 1))
        }

        then {
            assertNotNull(database.getScreen("home"))
            assertNotNull(database.getScreen("home?a=1&b=2"))
            assertNotNull(database.getScreen("home?a=1&c=3&body=[1]"))
            assertEquals("[1]", server.requests.last().bodyText)
            assertEquals("http://localhost/screens/home?a=1&c=3", server.requests.last().url.toString())
        }
    }

    @Test
    fun aNewerRemoteVersionDropsTheScreensAndTheGraphAndIsStored() = test { server, repository ->
        whenever {
            database.setCacheVersion(1)
            database.setInitialGraph(graph("home"))
            database.setScreen("home", screen("home"))
            answerVersion(server, 2)
        }

        then {
            assertTrue(repository.getVersion().isSuccess)
            assertEquals(2, database.getCacheVersion())
            assertNull(database.getInitialGraph())
            assertNull(database.getScreen("home"))
            assertEquals("http://localhost/version", server.requests.single().url.toString())
        }
    }

    @Test
    fun withoutAStoredVersionTheCachesAreDroppedAndTheVersionStored() = test { server, repository ->
        given {
            database.setScreen("home", screen("home"))
            answerVersion(server, 5)
        }

        whenever { repository.getVersion() }

        then {
            assertEquals(5, database.getCacheVersion())
            assertNull(database.getScreen("home"))
        }
    }

    @Test
    fun anEqualOrOlderRemoteVersionKeepsTheCaches() = test { server, repository ->
        given {
            database.setCacheVersion(3)
            database.setScreen("home", screen("home"))
            answerVersion(server, 3)
            repository.getVersion()
            answerVersion(server, 2)
        }

        whenever { repository.getVersion() }

        then {
            assertEquals(3, database.getCacheVersion())
            assertEquals(screen("home"), database.getScreen("home"))
        }
    }

    @Test
    fun aFailedVersionCheckFailsAndKeepsTheCaches() = test { server, repository ->
        whenever {
            database.setCacheVersion(1)
            database.setScreen("home", screen("home"))
            server.answer = { error("offline") }
        }

        then {
            assertEquals("offline", repository.getVersion().exceptionOrNull()?.message)
            assertEquals(1, database.getCacheVersion())
            assertEquals(screen("home"), database.getScreen("home"))
        }
    }

    private suspend fun Koin.fillCaches() {
        database.setInitialGraph(graph("home"))
        database.setScreen("home", screen("home"))
        database.setCacheVersion(4)
    }

    @Test
    fun theScreensFlagDropsOnlyTheScreens() = test { _, repository ->
        given { fillCaches() }

        whenever { repository.dropCaches(dropScreensCache = true, dropInitialGraphCache = false, dropVersionCache = false) }

        then {
            assertNull(database.getScreen("home"))
            assertNotNull(database.getInitialGraph())
            assertEquals(4, database.getCacheVersion())
        }
    }

    @Test
    fun theGraphFlagDropsOnlyTheGraph() = test { _, repository ->
        given { fillCaches() }

        whenever { repository.dropCaches(dropScreensCache = false, dropInitialGraphCache = true, dropVersionCache = false) }

        then {
            assertNotNull(database.getScreen("home"))
            assertNull(database.getInitialGraph())
        }
    }

    @Test
    fun theVersionFlagDropsOnlyTheVersion() = test { _, repository ->
        given { fillCaches() }

        whenever { repository.dropCaches(dropScreensCache = false, dropInitialGraphCache = false, dropVersionCache = true) }

        then {
            assertNotNull(database.getInitialGraph())
            assertNull(database.getCacheVersion())
        }
    }

    @Test
    fun aRequestIsSentAsGivenAndAnErrorResponseIsNotAFailure() = test { server, repository ->
        given { server.answer = { respond("nope", HttpStatusCode.BadRequest) } }

        val response = whenever { repository.sendHttpRequest("http://api/x", mapOf("x-call" to "1"), "body", HttpMethod.Post) }

        then {
            assertEquals(HttpStatusCode.BadRequest, response.getOrThrow().status)
            assertEquals("1", server.requests.single().headers["x-call"])
        }
    }

    @Test
    fun downloadsReachTheNetworkThroughTheRepository() = transferTest { server, repository ->
        val failures = given { mutableListOf<Throwable>() }

        given { server.respond(status = 404) }

        whenever {
            repository.downloadFileToMemory("http://f/a", null, body = null, httpMethod = HttpMethod.Get, onDownloadFailure = { failures += it })
            repository.downloadFileToDisk("http://f/b", null, body = null, httpMethod = HttpMethod.Get, targetFileName = "a", onDownloadFailure = { failures += it })
        }

        then {
            assertEquals(List(2) { HttpStatusCode.NotFound }, failures.map { assertIs<NetworkResponseException>(it).status })
            assertEquals(listOf("http://f/a", "http://f/b"), server.transfers.map { it.url })
        }
    }

    @Test
    fun anUploadReachesTheNetworkThroughTheRepository() = transferTest { server, repository ->
        val file = given {
            server.respond(status = 404)
            get<MosaicFileSystem>().saveFile("up.txt", "sent".encodeToByteArray())
            assertNotNull(get<MosaicFileSystem>().getFilePlatformFile("up.txt"))
        }

        val uploaded = whenever { repository.uploadFile("http://f/up", null, httpMethod = HttpMethod.Post, contentType = null, platformFile = file) }

        then {
            assertEquals(404, uploaded.getOrThrow().statusCode)
            assertEquals(listOf("POST", "http://f/up", "sent"), server.transfers.single().let { listOf(it.method, it.url, it.body) })
        }
    }

    @Test
    fun aDownloadToTheDeviceTellsItsFailureThroughTheRepository() = test { _, repository ->
        val failures = given { mutableListOf<Throwable>() }

        whenever {
            repository.downloadFile("http://f/a", null, body = "b", httpMethod = HttpMethod.Get, targetFileName = "a", mimeType = null, onDownloadFailure = { failures += it })
        }

        then { assertIs<GetRequestWithBodyException>(failures.single()) }
    }

    @Test
    fun aDownloadNobodyListensToFailsQuietly() = test { _, repository ->
        val results = whenever {
            listOf(
                repository.downloadFileToMemory("http://f/a", null, body = "b", httpMethod = HttpMethod.Get),
                repository.downloadFileToDisk("http://f/a", null, body = "b", httpMethod = HttpMethod.Get, targetFileName = "a"),
                repository.downloadFile("http://f/a", null, body = "b", httpMethod = HttpMethod.Get, targetFileName = "a", mimeType = null)
            )
        }

        then { assertEquals(List(3) { Result.success(Unit) }, results) }
    }

    @Test
    fun plainDataIsSavedAndReadThroughTheRepository() = test { _, repository ->
        whenever {
            repository.savePlainData("a", 1)
            repository.savePlainData("b", "two")
            repository.savePlainData("c", true)
        }

        then {
            assertEquals(1, repository.getPlainData("a").getOrThrow())
            assertEquals(mapOf("a" to 1, "b" to "two", "c" to true), repository.getAllPlainData().getOrThrow())
            assertEquals(mapOf("b" to "two"), repository.getPlainDataByIds(listOf("b")).getOrThrow())
        }
    }

    @Test
    fun plainDataIsDeletedThroughTheRepository() = test { _, repository ->
        given {
            repository.savePlainData("a", 1)
            repository.savePlainData("b", "two")
            repository.savePlainData("c", true)
        }

        whenever {
            repository.deletePlainData("a")
            repository.deletePlainDataByIds(listOf("b"))
        }

        then { assertEquals(mapOf("c" to true), repository.getAllPlainData().getOrThrow()) }
    }

    @Test
    fun plainDataIsWipedThroughTheRepository() = test { _, repository ->
        given {
            repository.savePlainData("a", 1)
            repository.savePlainData("b", "two")
            repository.savePlainData("c", true)
        }

        whenever { repository.wipePlainData() }

        then { assertEquals(emptyMap(), repository.getAllPlainData().getOrThrow()) }
    }

    @Test
    fun missingOrUnreadablePlainDataFailsWithDataNotFound() = test { _, repository ->
        given { assertIs<DataNotFoundException>(repository.getPlainData("missing").exceptionOrNull()) }

        whenever { get<MosaicRoomDatabase>().plainDataDao().upsert(PlainDataEntity(dataKey = "bad", data = "{")) }

        then {
            assertIs<DataNotFoundException>(repository.getAllPlainData().exceptionOrNull())
            assertIs<DataNotFoundException>(repository.getPlainDataByIds(listOf("bad")).exceptionOrNull())
        }
    }

    @Test
    fun segmentedDataIsSavedAndReadThroughTheRepository() = test { _, repository ->
        whenever {
            repository.saveSegmentedData("s", "a", 1)
            repository.saveSegmentedData("s", "b", 2)
            repository.saveSegmentedData("s", "c", 3)
            repository.saveSegmentedData("other", "a", 9)
        }

        then {
            assertEquals(1, repository.getSegmentedData("s", "a").getOrThrow())
            assertEquals(mapOf("a" to 1, "b" to 2, "c" to 3), repository.getAllSegmentedData("s").getOrThrow())
            assertEquals(mapOf("b" to 2), repository.getSegmentedDataByIds("s", listOf("b")).getOrThrow())
        }
    }

    @Test
    fun segmentedDataIsDeletedThroughTheRepository() = test { _, repository ->
        given {
            repository.saveSegmentedData("s", "a", 1)
            repository.saveSegmentedData("s", "b", 2)
            repository.saveSegmentedData("s", "c", 3)
            repository.saveSegmentedData("other", "a", 9)
        }

        whenever {
            repository.deleteSegmentedData("s", "a")
            repository.deleteSegmentedDataByIds("s", listOf("b"))
        }

        then { assertEquals(mapOf("c" to 3), repository.getAllSegmentedData("s").getOrThrow()) }
    }

    @Test
    fun aWipedSegmentLeavesTheOthers() = test { _, repository ->
        given {
            repository.saveSegmentedData("s", "a", 1)
            repository.saveSegmentedData("s", "b", 2)
            repository.saveSegmentedData("s", "c", 3)
            repository.saveSegmentedData("other", "a", 9)
        }

        whenever { repository.wipeSegmentedData("s") }

        then {
            assertEquals(emptyMap(), repository.getAllSegmentedData("s").getOrThrow())
            assertEquals(mapOf("a" to 9), repository.getAllSegmentedData("other").getOrThrow())
        }
    }

    @Test
    fun missingOrUnreadableSegmentedDataFailsWithDataNotFound() = test { _, repository ->
        given { assertIs<DataNotFoundException>(repository.getSegmentedData("s", "missing").exceptionOrNull()) }

        whenever { get<MosaicRoomDatabase>().segmentedDataDao().upsert(SegmentedDataEntity(segmentKey = "s", dataKey = "bad", data = "{")) }

        then {
            assertIs<DataNotFoundException>(repository.getAllSegmentedData("s").exceptionOrNull())
            assertIs<DataNotFoundException>(repository.getSegmentedDataByIds("s", listOf("bad")).exceptionOrNull())
        }
    }

    @Test
    fun filesAreSavedReadStreamedListedAndDeletedThroughTheRepository() = test { _, repository ->
        val docs = given { "docs${Random.nextLong().toULong()}" }

        whenever {
            repository.saveFile("$docs/b.txt", "bee".encodeToByteArray())
            repository.saveFile("$docs/a.txt", "a".encodeToByteArray())
        }

        then {
            assertContentEquals("bee".encodeToByteArray(), repository.getFile("$docs/b.txt").getOrThrow())
            val streamed = assertNotNull(repository.getFileStreaming("$docs/b.txt").getOrThrow()).toList()
            assertContentEquals("bee".encodeToByteArray(), streamed.fold(ByteArray(0)) { all, part -> all + part })
            assertNotNull(repository.getFilePlatformFile("$docs/a.txt").getOrThrow())
            assertEquals(listOf("$docs/a.txt", "$docs/b.txt"), repository.listFiles(docs).getOrThrow())
            assertTrue(repository.fileExists("$docs/a.txt").getOrThrow())
            assertTrue(repository.deleteFile("$docs/a.txt").isSuccess)
            assertFalse(repository.fileExists("$docs/a.txt").getOrThrow())
            assertNull(repository.getFile("$docs/a.txt").getOrThrow())
        }
    }

    @Test
    fun deletingAMissingFileFailsWithNoSuchElement() = test { _, repository ->
        val result = whenever { repository.deleteFile("missing.json") }

        then { assertIs<NoSuchElementException>(result.exceptionOrNull()) }
    }

    @Test
    fun savingABlankNameFailsAndWritesNothing() = test { _, repository ->
        val result = whenever { repository.saveFile("  ", byteArrayOf(1)) }

        then {
            assertIs<IllegalArgumentException>(result.exceptionOrNull())
            assertEquals(emptyList(), repository.listFiles("").getOrThrow())
        }
    }

    @Test
    fun listingAMissingDirectoryFailsWithDirNotFound() = test { _, repository ->
        val result = whenever { repository.listFiles("nope") }

        then { assertIs<DirNotFoundException>(result.exceptionOrNull()) }
    }
}
