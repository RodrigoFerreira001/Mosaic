package dev.catbit.mosaic.client.data.repository

import dev.catbit.mosaic.client.data.data_sources.database.MosaicDatabase
import dev.catbit.mosaic.client.data.data_sources.database.MosaicRoomDatabase
import dev.catbit.mosaic.client.data.data_sources.database.entities.PlainDataEntity
import dev.catbit.mosaic.client.data.data_sources.database.entities.SegmentedDataEntity
import dev.catbit.mosaic.client.data.data_sources.file_system.MosaicFileSystem
import dev.catbit.mosaic.client.data.data_sources.network.NetworkParametersHolder
import dev.catbit.mosaic.client.exceptions.DataNotFoundException
import dev.catbit.mosaic.client.exceptions.DirNotFoundException
import dev.catbit.mosaic.client.exceptions.NetworkResponseException
import dev.catbit.mosaic.client.test.PlatformUiTest
import dev.catbit.mosaic.client.test.support.FakeServer
import dev.catbit.mosaic.client.test.support.bodyText
import dev.catbit.mosaic.client.test.support.withTestStorage
import dev.catbit.mosaic.core.data.models.graph.GraphModel
import dev.catbit.mosaic.core.data.models.screen.ScreenModel
import dev.catbit.mosaic.core.data.responses.graph.GraphResponse
import dev.catbit.mosaic.core.data.responses.screen.ScreenResponse
import dev.catbit.mosaic.core.serialization.MosaicSerializer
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

    private fun test(block: suspend Koin.(FakeServer, MosaicRepository) -> Unit) = runTest {
        val server = FakeServer()
        withTestStorage(additionalModule = server.module) { block(server, get()) }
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
        answer(server, graph("home"))

        assertEquals(GraphModel.fromGraphResponse(graph("home")), repository.getInitialGraph().getOrThrow())
        assertEquals(graph("home"), database.getInitialGraph())
    }

    @Test
    fun withoutACachedGraphAFailedFetchFails() = test { server, repository ->
        server.answer = { respond("", HttpStatusCode.ServiceUnavailable) }

        assertIs<NetworkResponseException>(repository.getInitialGraph().exceptionOrNull())
        assertNull(database.getInitialGraph())
    }

    @Test
    fun aCachedGraphWithATtlInTheFutureIsUsedWithoutAskingTheServer() = test { server, repository ->
        database.setInitialGraph(graph("cached", future))

        assertEquals("cached", repository.getInitialGraph().getOrThrow().startEntryId)
        assertEquals(emptyList(), server.requests)
    }

    @Test
    fun aCachedGraphWithoutAFreshTtlIsReplacedByTheServersGraph() = test { server, repository ->
        listOf(null, past, "not a date").forEach { ttl ->
            database.setInitialGraph(graph("cached", ttl))
            answer(server, graph("fresh"))

            assertEquals("fresh", repository.getInitialGraph().getOrThrow().startEntryId, "ttl $ttl")
            assertEquals(graph("fresh"), database.getInitialGraph())
        }
        assertEquals(3, server.requests.size)
    }

    @Test
    fun aCachedGraphIsUsedWhenTheServerFailsInAnyWay() = test { server, repository ->
        database.setInitialGraph(graph("cached", past))

        server.answer = { respond("", HttpStatusCode.InternalServerError) }
        val errorResponse = repository.getInitialGraph()
        server.answer = { error("offline") }
        val offline = repository.getInitialGraph()
        server.json("""{"unexpected":true}""")
        val unreadable = repository.getInitialGraph()

        listOf(errorResponse, offline, unreadable).forEach { assertEquals("cached", it.getOrThrow().startEntryId) }
        assertEquals(graph("cached", past), database.getInitialGraph())
    }

    @Test
    fun aCachedScreenWithATtlInTheFutureIsUsedWithoutAskingTheServerAndUsesUpTheStagedParameters() = test { server, repository ->
        val staged = get<NetworkParametersHolder>()
        staged.setBody("b")
        database.setScreen("home?body=b", screen("cached", future))

        assertEquals(
            ScreenModel.fromScreenResponse(screen("cached", future)),
            repository.getScreen("home", null, null, HttpMethod.Post).getOrThrow()
        )
        assertEquals(emptyList(), server.requests)
        assertEquals(NetworkParametersHolder.NetworkParameters(null, null, null, null), staged.peek())
    }

    @Test
    fun aCachedScreenWithoutAFreshTtlIsReplacedByTheServersScreen() = test { server, repository ->
        listOf(null, past, "not a date").forEach { ttl ->
            database.setScreen("home", screen("cached", ttl))
            answer(server, screen("fresh"))

            repository.getScreen("home", null, null, HttpMethod.Get).getOrThrow()

            assertEquals(screen("fresh"), database.getScreen("home"), "ttl $ttl")
        }
        assertEquals(3, server.requests.size)
    }

    @Test
    fun aCachedScreenIsUsedWhenTheServerCannotBeReachedOrAnswersSomethingUnreadable() = test { server, repository ->
        val cached = screen("cached", past)
        database.setScreen("home", cached)

        server.answer = { error("offline") }
        val offline = repository.getScreen("home", null, null, HttpMethod.Get)
        server.json("""{"unexpected":true}""")
        val unreadable = repository.getScreen("home", null, null, HttpMethod.Get)

        val model = ScreenModel.fromScreenResponse(cached)
        assertEquals(model, offline.getOrThrow())
        assertEquals(model, unreadable.getOrThrow())
        assertEquals(cached, database.getScreen("home"))
    }

    @Test
    fun aCachedScreenDoesNotHideAnErrorResponse() = test { server, repository ->
        database.setScreen("home", screen("cached"))
        server.answer = { respond("", HttpStatusCode.Forbidden) }

        val failure = assertIs<NetworkResponseException>(repository.getScreen("home", null, null, HttpMethod.Get).exceptionOrNull())

        assertEquals(HttpStatusCode.Forbidden, failure.status)
    }

    @Test
    fun withoutACachedScreenTheScreenIsFetchedWithTheRequestAndStored() = test { server, repository ->
        answer(server, screen("home"))

        val result = repository.getScreen(
            screenId = "home",
            headers = mapOf("x-call" to "1"),
            body = mapOf("q" to "a"),
            httpMethod = HttpMethod.Post
        )

        assertEquals(ScreenModel.fromScreenResponse(screen("home")), result.getOrThrow())
        val request = server.requests.single()
        assertEquals("http://localhost/screens/home", request.url.toString())
        assertEquals("1", request.headers["x-call"])
        assertEquals("""{"q":"a"}""", request.bodyText)
        assertEquals(screen("home"), database.getScreen("home?body={q=a}"))
    }

    @Test
    fun withoutACachedScreenAFailedFetchFails() = test { server, repository ->
        server.answer = { respond("", HttpStatusCode.NotFound) }

        assertIs<NetworkResponseException>(repository.getScreen("home", null, null, HttpMethod.Get).exceptionOrNull())
    }

    @Test
    fun theScreenCacheKeyHoldsTheSortedQueryAndTheBody() = test { server, repository ->
        answer(server, screen("home"))

        repository.getScreen("home", null, null, HttpMethod.Get)
        repository.getScreen("home", null, null, HttpMethod.Get, navigationQueryParameters = mapOf("b" to 2, "a" to 1))
        get<NetworkParametersHolder>().setQueryParameters(mapOf("c" to 3))
        get<NetworkParametersHolder>().setBody(listOf(1))
        repository.getScreen("home", null, null, HttpMethod.Post, navigationQueryParameters = mapOf("a" to 1))

        assertNotNull(database.getScreen("home"))
        assertNotNull(database.getScreen("home?a=1&b=2"))
        assertNotNull(database.getScreen("home?a=1&c=3&body=[1]"))
        assertEquals("[1]", server.requests.last().bodyText)
        assertEquals("http://localhost/screens/home?a=1&c=3", server.requests.last().url.toString())
    }

    @Test
    fun aNewerRemoteVersionDropsTheScreensAndTheGraphAndIsStored() = test { server, repository ->
        database.setCacheVersion(1)
        database.setInitialGraph(graph("home"))
        database.setScreen("home", screen("home"))
        answerVersion(server, 2)

        assertTrue(repository.getVersion().isSuccess)

        assertEquals(2, database.getCacheVersion())
        assertNull(database.getInitialGraph())
        assertNull(database.getScreen("home"))
        assertEquals("http://localhost/version", server.requests.single().url.toString())
    }

    @Test
    fun withoutAStoredVersionTheCachesAreDroppedAndTheVersionStored() = test { server, repository ->
        database.setScreen("home", screen("home"))
        answerVersion(server, 5)

        repository.getVersion()

        assertEquals(5, database.getCacheVersion())
        assertNull(database.getScreen("home"))
    }

    @Test
    fun anEqualOrOlderRemoteVersionKeepsTheCaches() = test { server, repository ->
        database.setCacheVersion(3)
        database.setScreen("home", screen("home"))

        answerVersion(server, 3)
        repository.getVersion()
        answerVersion(server, 2)
        repository.getVersion()

        assertEquals(3, database.getCacheVersion())
        assertEquals(screen("home"), database.getScreen("home"))
    }

    @Test
    fun aFailedVersionCheckFailsAndKeepsTheCaches() = test { server, repository ->
        database.setCacheVersion(1)
        database.setScreen("home", screen("home"))
        server.answer = { error("offline") }

        assertTrue(repository.getVersion().isFailure)

        assertEquals(1, database.getCacheVersion())
        assertEquals(screen("home"), database.getScreen("home"))
    }

    @Test
    fun eachFlagDropsItsOwnCache() = test { _, repository ->
        suspend fun fill() {
            database.setInitialGraph(graph("home"))
            database.setScreen("home", screen("home"))
            database.setCacheVersion(4)
        }

        fill()
        repository.dropCaches(dropScreensCache = true, dropInitialGraphCache = false, dropVersionCache = false)
        assertNull(database.getScreen("home"))
        assertNotNull(database.getInitialGraph())
        assertEquals(4, database.getCacheVersion())

        fill()
        repository.dropCaches(dropScreensCache = false, dropInitialGraphCache = true, dropVersionCache = false)
        assertNotNull(database.getScreen("home"))
        assertNull(database.getInitialGraph())

        fill()
        repository.dropCaches(dropScreensCache = false, dropInitialGraphCache = false, dropVersionCache = true)
        assertNotNull(database.getInitialGraph())
        assertNull(database.getCacheVersion())
    }

    @Test
    fun aRequestIsSentAsGivenAndAnErrorResponseIsNotAFailure() = test { server, repository ->
        server.answer = { respond("nope", HttpStatusCode.BadRequest) }

        val response = repository.sendHttpRequest("http://api/x", mapOf("x-call" to "1"), "body", HttpMethod.Post)

        assertEquals(HttpStatusCode.BadRequest, response.getOrThrow().status)
        assertEquals("1", server.requests.single().headers["x-call"])
    }

    @Test
    fun transfersReachTheNetworkThroughTheRepository() = test { server, repository ->
        server.answer = { respond("", HttpStatusCode.NotFound) }
        val failures = mutableListOf<Throwable>()

        repository.downloadFileToMemory("http://f/a", null, body = null, httpMethod = HttpMethod.Get, onDownloadFailure = { failures += it })
        repository.downloadFileToDisk("http://f/a", null, body = null, httpMethod = HttpMethod.Get, targetFileName = "a", onDownloadFailure = { failures += it })
        repository.downloadFile("http://f/a", null, body = "b", httpMethod = HttpMethod.Get, targetFileName = "a", mimeType = null, onDownloadFailure = { failures += it })
        get<MosaicFileSystem>().saveFile("up.txt", byteArrayOf(1))
        val file = assertNotNull(get<MosaicFileSystem>().getFilePlatformFile("up.txt"))
        val upload = repository.uploadFile("http://f/up", null, httpMethod = HttpMethod.Get, contentType = null, platformFile = file)

        assertEquals(3, failures.size)
        assertTrue(upload.isFailure)
    }

    @Test
    fun plainDataIsSavedReadAndDeletedThroughTheRepository() = test { _, repository ->
        repository.savePlainData("a", 1)
        repository.savePlainData("b", "two")
        repository.savePlainData("c", true)

        assertEquals(1, repository.getPlainData("a").getOrThrow())
        assertEquals(mapOf("a" to 1, "b" to "two", "c" to true), repository.getAllPlainData().getOrThrow())
        assertEquals(mapOf("b" to "two"), repository.getPlainDataByIds(listOf("b")).getOrThrow())

        repository.deletePlainData("a")
        repository.deletePlainDataByIds(listOf("b"))
        assertEquals(mapOf("c" to true), repository.getAllPlainData().getOrThrow())

        repository.wipePlainData()
        assertEquals(emptyMap(), repository.getAllPlainData().getOrThrow())
    }

    @Test
    fun missingOrUnreadablePlainDataFailsWithDataNotFound() = test { _, repository ->
        assertIs<DataNotFoundException>(repository.getPlainData("missing").exceptionOrNull())

        get<MosaicRoomDatabase>().plainDataDao().upsert(PlainDataEntity(dataKey = "bad", data = "{"))

        assertIs<DataNotFoundException>(repository.getAllPlainData().exceptionOrNull())
        assertIs<DataNotFoundException>(repository.getPlainDataByIds(listOf("bad")).exceptionOrNull())
    }

    @Test
    fun segmentedDataIsSavedReadAndDeletedThroughTheRepository() = test { _, repository ->
        repository.saveSegmentedData("s", "a", 1)
        repository.saveSegmentedData("s", "b", 2)
        repository.saveSegmentedData("s", "c", 3)
        repository.saveSegmentedData("other", "a", 9)

        assertEquals(1, repository.getSegmentedData("s", "a").getOrThrow())
        assertEquals(mapOf("a" to 1, "b" to 2, "c" to 3), repository.getAllSegmentedData("s").getOrThrow())
        assertEquals(mapOf("b" to 2), repository.getSegmentedDataByIds("s", listOf("b")).getOrThrow())

        repository.deleteSegmentedData("s", "a")
        repository.deleteSegmentedDataByIds("s", listOf("b"))
        assertEquals(mapOf("c" to 3), repository.getAllSegmentedData("s").getOrThrow())

        repository.wipeSegmentedData("s")
        assertEquals(emptyMap(), repository.getAllSegmentedData("s").getOrThrow())
        assertEquals(mapOf("a" to 9), repository.getAllSegmentedData("other").getOrThrow())
    }

    @Test
    fun missingOrUnreadableSegmentedDataFailsWithDataNotFound() = test { _, repository ->
        assertIs<DataNotFoundException>(repository.getSegmentedData("s", "missing").exceptionOrNull())

        get<MosaicRoomDatabase>().segmentedDataDao().upsert(SegmentedDataEntity(segmentKey = "s", dataKey = "bad", data = "{"))

        assertIs<DataNotFoundException>(repository.getAllSegmentedData("s").exceptionOrNull())
        assertIs<DataNotFoundException>(repository.getSegmentedDataByIds("s", listOf("bad")).exceptionOrNull())
    }

    @Test
    fun filesAreSavedReadStreamedListedAndDeletedThroughTheRepository() = test { _, repository ->
        val docs = "docs${Random.nextLong().toULong()}"
        repository.saveFile("$docs/b.txt", "bee".encodeToByteArray())
        repository.saveFile("$docs/a.txt", "a".encodeToByteArray())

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

    @Test
    fun deletingAMissingFileFailsWithNoSuchElement() = test { _, repository ->
        assertIs<NoSuchElementException>(repository.deleteFile("missing.json").exceptionOrNull())
    }

    @Test
    fun savingABlankNameFailsAndWritesNothing() = test { _, repository ->
        assertIs<IllegalArgumentException>(repository.saveFile("  ", byteArrayOf(1)).exceptionOrNull())
        assertEquals(emptyList(), repository.listFiles("").getOrThrow())
    }

    @Test
    fun listingAMissingDirectoryFailsWithDirNotFound() = test { _, repository ->
        assertIs<DirNotFoundException>(repository.listFiles("nope").exceptionOrNull())
    }
}
