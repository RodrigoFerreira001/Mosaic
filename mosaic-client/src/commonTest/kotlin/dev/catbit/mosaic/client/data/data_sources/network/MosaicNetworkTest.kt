package dev.catbit.mosaic.client.data.data_sources.network

import dev.catbit.mosaic.client.data.data_sources.file_system.MosaicFileSystem
import dev.catbit.mosaic.client.exceptions.GetRequestWithBodyException
import dev.catbit.mosaic.client.exceptions.MissingRequestUrlException
import dev.catbit.mosaic.client.exceptions.NetworkResponseException
import dev.catbit.mosaic.client.test.PlatformUiTest
import dev.catbit.mosaic.client.test.support.FakeServer
import dev.catbit.mosaic.client.test.support.bodyText
import dev.catbit.mosaic.client.test.support.withTestStorage
import dev.catbit.mosaic.core.data.responses.graph.GraphResponse
import dev.catbit.mosaic.core.data.responses.screen.ScreenResponse
import dev.catbit.mosaic.core.data.responses.version.VersionResponse
import dev.catbit.mosaic.core.data.schemas.network.TimeoutsSchema
import dev.catbit.mosaic.core.serialization.MosaicSerializer
import dev.catbit.mosaic.test.TestCase
import dev.catbit.mosaic.test.testCase
import io.ktor.client.engine.mock.MockRequestHandleScope
import io.ktor.client.engine.mock.respond
import io.ktor.client.engine.mock.respondError
import io.ktor.client.plugins.HttpTimeoutCapability
import io.ktor.client.request.HttpRequestData
import io.ktor.client.request.HttpResponseData
import io.ktor.client.statement.bodyAsText
import io.ktor.http.HttpMethod
import io.ktor.serialization.JsonConvertException
import io.ktor.http.HttpStatusCode
import kotlinx.collections.immutable.persistentListOf
import kotlinx.coroutines.test.runTest
import org.koin.core.Koin
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class MosaicNetworkTest : PlatformUiTest() {

    private val graph = GraphResponse(entries = persistentListOf(), startEntryId = "home")

    private val screen = ScreenResponse(
        id = "home",
        tiles = persistentListOf(),
        navigationDrawerTiles = null,
        events = null
    )

    private fun test(block: suspend TestCase<Koin>.(FakeServer, MosaicNetwork) -> Unit) = runTest {
        val server = FakeServer()
        withTestStorage(additionalModule = server.module) { testCase(this) { block(server, this@withTestStorage.get()) } }
    }

    private fun Koin.encode(value: GraphResponse) = get<MosaicSerializer>().encodeToString(value)
    private fun Koin.encode(value: ScreenResponse) = get<MosaicSerializer>().encodeToString(value)

    private val Koin.staged get() = get<NetworkParametersHolder>()

    @Test
    fun theInitialGraphIsFetchedFromTheBaseUrlAndDecoded() = test { server, network ->
        whenever { server.json(encode(graph)) }

        then {
            assertEquals(graph, network.getInitialGraph().getOrThrow())
            assertEquals("http://localhost/initialGraph", server.requests.single().url.toString())
            assertEquals(HttpMethod.Get, server.requests.single().method)
        }
    }

    @Test
    fun theVersionIsFetchedFromTheBaseUrlAndDecoded() = test { server, network ->
        whenever { server.json("""{"version":42}""") }

        then {
            assertEquals(VersionResponse(42), network.getVersion().getOrThrow())
            assertEquals("http://localhost/version", server.requests.single().url.toString())
        }
    }

    @Test
    fun aResponseOutsideTwoHundredFailsWithItsStatusAndBody() = test { server, network ->
        whenever { server.answer = { respond("down for maintenance", HttpStatusCode.ServiceUnavailable) } }

        then {
            val failure = assertIs<NetworkResponseException>(network.getInitialGraph().exceptionOrNull())
            assertEquals(HttpStatusCode.ServiceUnavailable, failure.status)
            assertEquals("down for maintenance", failure.error)
        }
    }

    @Test
    fun aBodyThatIsNotTheExpectedJsonIsAFailedResult() = test { server, network ->
        given { server.json("""{"unexpected":true}""") }

        val (graph, screen) = whenever { network.getInitialGraph() to network.getScreen("home", null, null, HttpMethod.Get) }

        then {
            assertIs<JsonConvertException>(graph.exceptionOrNull())
            assertIs<JsonConvertException>(screen.exceptionOrNull())
        }
    }

    @Test
    fun aCallNeedsOnlyItsRequest() = test { server, network ->
        val file = given {
            get<MosaicFileSystem>().saveFile("up.txt", "sent".encodeToByteArray())
            assertNotNull(get<MosaicFileSystem>().getFilePlatformFile("up.txt"))
        }

        val (sent, uploaded, downloads) = whenever {
            Triple(
                network.sendHttpRequest("http://f", body = "b", httpMethod = HttpMethod.Get).exceptionOrNull(),
                network.uploadFile("http://f", httpMethod = HttpMethod.Get, contentType = null, platformFile = file).exceptionOrNull(),
                listOf(
                    network.downloadFileToMemory("http://f", body = "b", httpMethod = HttpMethod.Get),
                    network.downloadFileToDisk("http://f", body = "b", httpMethod = HttpMethod.Get, targetFileName = "a"),
                    network.downloadFile("http://f", body = "b", httpMethod = HttpMethod.Get, targetFileName = "a")
                )
            )
        }

        then {
            assertIs<GetRequestWithBodyException>(sent)
            assertIs<GetRequestWithBodyException>(uploaded)
            assertEquals(List(3) { Result.success(Unit) }, downloads, "a download tells its failure only to who listens")
            assertTrue(server.requests.isEmpty())
        }
    }

    @Test
    fun everyRequestCarriesTheDeviceHeaders() = test { server, network ->
        val names = given {
            listOf(
                "x-mosaic-platform-name", "x-mosaic-device", "x-mosaic-os-version", "x-mosaic-extra-info",
                "x-mosaic-screen-size", "x-mosaic-screen-density", "x-mosaic-locale", "x-mosaic-timezone",
                "x-mosaic-dark-mode"
            )
        }

        given { server.json(encode(graph)) }

        whenever { network.getInitialGraph() }

        then {
            val headers = server.requests.single().headers
            assertEquals(emptyList(), names.filterNot { headers.contains(it) })
            assertNull(headers["x-mosaic-app-version"])
        }
    }

    @Test
    fun requestsUseTheDefaultTimeoutsUnlessTheCallOverridesSomeOfThem() = test { server, network ->
        given { server.json(encode(screen)) }

        val (default, overridden) = whenever {
            network.getScreen("home", null, null, HttpMethod.Get)
            network.getScreen("home", null, null, HttpMethod.Get, timeouts = TimeoutsSchema(connectTimeoutMillis = 3_000))
            server.requests.map { it.getCapabilityOrNull(HttpTimeoutCapability)!! }
        }

        then {
            assertEquals(20_000, default.requestTimeoutMillis)
            assertEquals(20_000, default.socketTimeoutMillis)
            assertNull(default.connectTimeoutMillis)
            assertEquals(20_000, overridden.requestTimeoutMillis)
            assertEquals(3_000, overridden.connectTimeoutMillis)
        }
    }

    @Test
    fun aCallCanReplaceEveryTimeout() = test { server, network ->
        given { server.json(encode(screen)) }

        val timeouts = given { TimeoutsSchema(requestTimeoutMillis = 1_000, connectTimeoutMillis = 2_000, socketTimeoutMillis = 3_000) }

        val sent = whenever {
            network.getScreen("home", null, null, HttpMethod.Get, timeouts = timeouts)
            server.requests.single().getCapabilityOrNull(HttpTimeoutCapability)!!
        }

        then {
            assertEquals(listOf<Long?>(1_000, 2_000, 3_000), listOf(sent.requestTimeoutMillis, sent.connectTimeoutMillis, sent.socketTimeoutMillis))
        }
    }

    @Test
    fun aScreenIsRequestedByIdWithItsMethodHeadersAndJsonBody() = test { server, network ->
        given { server.json(encode(screen)) }

        val result = whenever {
            network.getScreen(
                screenId = "home",
                headers = mapOf("x-call" to "1"),
                body = mapOf("query" to "shoes"),
                httpMethod = HttpMethod.Post
            )
        }

        then {
            assertEquals(screen, result.getOrThrow())
            val request = server.requests.single()
            assertEquals("http://localhost/screens/home", request.url.toString())
            assertEquals(HttpMethod.Post, request.method)
            assertEquals("1", request.headers["x-call"])
            assertEquals("""{"query":"shoes"}""", request.bodyText)
            assertEquals("application/json", request.body.contentType?.withoutParameters().toString())
        }
    }

    @Test
    fun stagedHeadersAndBodyGoWithTheScreenRequestAndTheCallsOwnHeadersWin() = test { server, network ->
        given {
            server.json(encode(screen))
            staged.setHeaders(mapOf("x-staged" to "s", "x-both" to "staged"))
            staged.setBody(listOf(1, 2))
        }

        val request = whenever {
            network.getScreen("home", mapOf("x-both" to "call"), null, HttpMethod.Put)
            server.requests.single()
        }

        then {
            assertEquals("s", request.headers["x-staged"])
            assertEquals("call", request.headers["x-both"])
            assertEquals("[1,2]", request.bodyText)
        }
    }

    @Test
    fun aGetScreenWithABodyFailsWithoutBeingSent() = test { server, network ->
        val failure = whenever { network.getScreen("home", null, mapOf("a" to 1), HttpMethod.Get).exceptionOrNull() }

        then {
            assertIs<GetRequestWithBodyException>(failure)
            assertTrue(server.requests.isEmpty())
        }
    }

    @Test
    fun aRequestSendsItsMethodHeadersBodyAndStagedQueryAndKeepsAnErrorResponse() = test { server, network ->
        given {
            server.answer = { respond("nope", HttpStatusCode.InternalServerError) }
            staged.setQueryParameters(mapOf("page" to 2, "skip" to null))
        }

        val response = whenever {
            network.sendHttpRequest(
                url = "http://api/items",
                headers = mapOf("x-call" to "1"),
                body = mapOf("name" to "a"),
                httpMethod = HttpMethod.Patch
            ).getOrThrow()
        }

        then {
            assertEquals(HttpStatusCode.InternalServerError, response.status)
            assertEquals("nope", response.bodyAsText())
            val request = server.requests.single()
            assertEquals("http://api/items?page=2", request.url.toString())
            assertEquals(HttpMethod.Patch, request.method)
            assertEquals("1", request.headers["x-call"])
            assertEquals("""{"name":"a"}""", request.bodyText)
        }
    }

    @Test
    fun aGetRequestWithABodyFailsWithoutBeingSent() = test { server, network ->
        val failure = whenever { network.sendHttpRequest("http://api", null, "body", HttpMethod.Get).exceptionOrNull() }

        then {
            assertIs<GetRequestWithBodyException>(failure)
            assertTrue(server.requests.isEmpty())
        }
    }

    @Test
    fun aFailedDownloadIsReportedToItsFailureCallback() = test { server, network ->
        given { server.answer = { respondError(HttpStatusCode.NotFound) } }

        val failures = given { mutableListOf<Throwable>() }

        whenever {
            network.downloadFileToMemory("http://files/a", body = null, httpMethod = HttpMethod.Get, onDownloadFailure = { failures += it })
            network.downloadFileToDisk("http://files/a", body = null, httpMethod = HttpMethod.Get, targetFileName = "a", onDownloadFailure = { failures += it })
        }

        then {
            assertEquals(2, failures.size)
            assertFalse(get<MosaicFileSystem>().fileExists("a"))
        }
    }

    @Test
    fun aGetDownloadWithABodyIsReportedWithoutBeingSent() = test { server, network ->
        val failures = given { mutableListOf<Throwable>() }

        whenever {
            network.downloadFileToMemory("http://f", body = "b", httpMethod = HttpMethod.Get, onDownloadFailure = { failures += it })
            network.downloadFileToDisk("http://f", body = "b", httpMethod = HttpMethod.Get, targetFileName = "a", onDownloadFailure = { failures += it })
            network.downloadFile("http://f", body = "b", httpMethod = HttpMethod.Get, targetFileName = "a", onDownloadFailure = { failures += it })
        }

        then {
            assertEquals(3, failures.size)
            failures.forEach { assertIs<GetRequestWithBodyException>(it) }
            assertTrue(server.requests.isEmpty())
        }
    }

    @Test
    fun aPublicDownloadWithoutUrlIsReportedWithoutBeingSent() = test { server, network ->
        var failure: Throwable? = null

        whenever {
            network.downloadFile(null, body = null, httpMethod = HttpMethod.Get, targetFileName = "a", onDownloadFailure = { failure = it })
        }

        then {
            assertIs<MissingRequestUrlException>(failure)
            assertTrue(server.requests.isEmpty())
        }
    }

    @Test
    fun theConnectionIsUpOnlyWhenTheVersionEndpointAnswersSuccessfully() = test { server, network ->
        val answers = given {
            listOf<Pair<suspend MockRequestHandleScope.(HttpRequestData) -> HttpResponseData, Boolean>>(
                Pair({ respond("") }, true),
                Pair({ respond("", HttpStatusCode.BadGateway) }, false),
                Pair({ error("no route to host") }, false)
            )
        }

        forEachCase(answers) { (answer, up) ->
            given { server.answer = answer }

            val connected = whenever { network.hasInternetConnection() }

            then { assertEquals(up, connected) }
        }

        then {
            assertEquals("http://localhost/version", server.requests.first().url.toString())
            assertEquals(5_000, server.requests.first().getCapabilityOrNull(HttpTimeoutCapability)?.requestTimeoutMillis)
        }
    }
}
