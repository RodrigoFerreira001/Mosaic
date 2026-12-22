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
import io.ktor.client.engine.mock.respond
import io.ktor.client.engine.mock.respondError
import io.ktor.client.plugins.HttpTimeoutCapability
import io.ktor.client.statement.bodyAsText
import io.ktor.http.HttpMethod
import io.ktor.http.HttpStatusCode
import kotlinx.collections.immutable.persistentListOf
import kotlinx.coroutines.test.runTest
import org.koin.core.Koin
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertIs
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

    private fun test(block: suspend Koin.(FakeServer, MosaicNetwork) -> Unit) = runTest {
        val server = FakeServer()
        withTestStorage(additionalModule = server.module) { block(server, get()) }
    }

    private fun Koin.encode(value: GraphResponse) = get<MosaicSerializer>().encodeToString(value)
    private fun Koin.encode(value: ScreenResponse) = get<MosaicSerializer>().encodeToString(value)

    private val Koin.staged get() = get<NetworkParametersHolder>()

    @Test
    fun theInitialGraphIsFetchedFromTheBaseUrlAndDecoded() = test { server, network ->
        server.json(encode(graph))

        assertEquals(graph, network.getInitialGraph().getOrThrow())
        assertEquals("http://localhost/initialGraph", server.requests.single().url.toString())
        assertEquals(HttpMethod.Get, server.requests.single().method)
    }

    @Test
    fun theVersionIsFetchedFromTheBaseUrlAndDecoded() = test { server, network ->
        server.json("""{"version":42}""")

        assertEquals(VersionResponse(42), network.getVersion().getOrThrow())
        assertEquals("http://localhost/version", server.requests.single().url.toString())
    }

    @Test
    fun aResponseOutsideTwoHundredFailsWithItsStatusAndBody() = test { server, network ->
        server.answer = { respond("down for maintenance", HttpStatusCode.ServiceUnavailable) }

        val failure = assertIs<NetworkResponseException>(network.getInitialGraph().exceptionOrNull())

        assertEquals(HttpStatusCode.ServiceUnavailable, failure.status)
        assertEquals("down for maintenance", failure.error)
    }

    @Test
    fun aBodyThatIsNotTheExpectedJsonIsAFailedResult() = test { server, network ->
        server.json("""{"unexpected":true}""")

        assertTrue(network.getInitialGraph().isFailure)
        assertTrue(network.getScreen("home", null, null, HttpMethod.Get).isFailure)
    }

    @Test
    fun everyRequestCarriesTheDeviceHeaders() = test { server, network ->
        server.json(encode(graph))

        network.getInitialGraph()

        val headers = server.requests.single().headers
        listOf(
            "x-mosaic-platform-name", "x-mosaic-device", "x-mosaic-os-version", "x-mosaic-extra-info",
            "x-mosaic-screen-size", "x-mosaic-screen-density", "x-mosaic-locale", "x-mosaic-timezone",
            "x-mosaic-dark-mode"
        ).forEach { assertTrue(headers.contains(it), it) }
        assertNull(headers["x-mosaic-app-version"])
    }

    @Test
    fun requestsUseTheDefaultTimeoutsUnlessTheCallOverridesSomeOfThem() = test { server, network ->
        server.json(encode(screen))

        network.getScreen("home", null, null, HttpMethod.Get)
        network.getScreen("home", null, null, HttpMethod.Get, timeouts = TimeoutsSchema(connectTimeoutMillis = 3_000))

        val (default, overridden) = server.requests.map { it.getCapabilityOrNull(HttpTimeoutCapability)!! }
        assertEquals(20_000, default.requestTimeoutMillis)
        assertEquals(20_000, default.socketTimeoutMillis)
        assertNull(default.connectTimeoutMillis)
        assertEquals(20_000, overridden.requestTimeoutMillis)
        assertEquals(3_000, overridden.connectTimeoutMillis)
    }

    @Test
    fun aCallCanReplaceEveryTimeout() = test { server, network ->
        server.json(encode(screen))
        val timeouts = TimeoutsSchema(requestTimeoutMillis = 1_000, connectTimeoutMillis = 2_000, socketTimeoutMillis = 3_000)

        network.getScreen("home", null, null, HttpMethod.Get, timeouts = timeouts)

        val sent = server.requests.single().getCapabilityOrNull(HttpTimeoutCapability)!!
        assertEquals(listOf<Long?>(1_000, 2_000, 3_000), listOf(sent.requestTimeoutMillis, sent.connectTimeoutMillis, sent.socketTimeoutMillis))
    }

    @Test
    fun aScreenIsRequestedByIdWithItsMethodHeadersAndJsonBody() = test { server, network ->
        server.json(encode(screen))

        val result = network.getScreen(
            screenId = "home",
            headers = mapOf("x-call" to "1"),
            body = mapOf("query" to "shoes"),
            httpMethod = HttpMethod.Post
        )

        assertEquals(screen, result.getOrThrow())
        val request = server.requests.single()
        assertEquals("http://localhost/screens/home", request.url.toString())
        assertEquals(HttpMethod.Post, request.method)
        assertEquals("1", request.headers["x-call"])
        assertEquals("""{"query":"shoes"}""", request.bodyText)
        assertEquals("application/json", request.body.contentType?.withoutParameters().toString())
    }

    @Test
    fun stagedHeadersAndBodyGoWithTheScreenRequestAndTheCallsOwnHeadersWin() = test { server, network ->
        server.json(encode(screen))
        staged.setHeaders(mapOf("x-staged" to "s", "x-both" to "staged"))
        staged.setBody(listOf(1, 2))

        network.getScreen("home", mapOf("x-both" to "call"), null, HttpMethod.Put)

        val request = server.requests.single()
        assertEquals("s", request.headers["x-staged"])
        assertEquals("call", request.headers["x-both"])
        assertEquals("[1,2]", request.bodyText)
    }

    @Test
    fun aGetScreenWithABodyFailsWithoutBeingSent() = test { server, network ->
        val failure = network.getScreen("home", null, mapOf("a" to 1), HttpMethod.Get).exceptionOrNull()

        assertIs<GetRequestWithBodyException>(failure)
        assertTrue(server.requests.isEmpty())
    }

    @Test
    fun aRequestSendsItsMethodHeadersBodyAndStagedQueryAndKeepsAnErrorResponse() = test { server, network ->
        server.answer = { respond("nope", HttpStatusCode.InternalServerError) }
        staged.setQueryParameters(mapOf("page" to 2, "skip" to null))

        val response = network.sendHttpRequest(
            url = "http://api/items",
            headers = mapOf("x-call" to "1"),
            body = mapOf("name" to "a"),
            httpMethod = HttpMethod.Patch
        ).getOrThrow()

        assertEquals(HttpStatusCode.InternalServerError, response.status)
        assertEquals("nope", response.bodyAsText())
        val request = server.requests.single()
        assertEquals("http://api/items?page=2", request.url.toString())
        assertEquals(HttpMethod.Patch, request.method)
        assertEquals("1", request.headers["x-call"])
        assertEquals("""{"name":"a"}""", request.bodyText)
    }

    @Test
    fun aGetRequestWithABodyFailsWithoutBeingSent() = test { server, network ->
        val failure = network.sendHttpRequest("http://api", null, "body", HttpMethod.Get).exceptionOrNull()

        assertIs<GetRequestWithBodyException>(failure)
        assertTrue(server.requests.isEmpty())
    }

    @Test
    fun aFailedDownloadIsReportedToItsFailureCallback() = test { server, network ->
        server.answer = { respondError(HttpStatusCode.NotFound) }
        val failures = mutableListOf<Throwable>()

        network.downloadFileToMemory("http://files/a", body = null, httpMethod = HttpMethod.Get, onDownloadFailure = { failures += it })
        network.downloadFileToDisk("http://files/a", body = null, httpMethod = HttpMethod.Get, targetFileName = "a", onDownloadFailure = { failures += it })

        assertEquals(2, failures.size)
        assertFalse(get<MosaicFileSystem>().fileExists("a"))
    }

    @Test
    fun aGetDownloadWithABodyIsReportedWithoutBeingSent() = test { server, network ->
        val failures = mutableListOf<Throwable>()

        network.downloadFileToMemory("http://f", body = "b", httpMethod = HttpMethod.Get, onDownloadFailure = { failures += it })
        network.downloadFileToDisk("http://f", body = "b", httpMethod = HttpMethod.Get, targetFileName = "a", onDownloadFailure = { failures += it })
        network.downloadFile("http://f", body = "b", httpMethod = HttpMethod.Get, targetFileName = "a", onDownloadFailure = { failures += it })

        assertEquals(3, failures.size)
        failures.forEach { assertIs<GetRequestWithBodyException>(it) }
        assertTrue(server.requests.isEmpty())
    }

    @Test
    fun aPublicDownloadWithoutUrlIsReportedWithoutBeingSent() = test { server, network ->
        var failure: Throwable? = null

        network.downloadFile(null, body = null, httpMethod = HttpMethod.Get, targetFileName = "a", onDownloadFailure = { failure = it })

        assertIs<MissingRequestUrlException>(failure)
        assertTrue(server.requests.isEmpty())
    }

    @Test
    fun theConnectionIsUpOnlyWhenTheVersionEndpointAnswersSuccessfully() = test { server, network ->
        server.answer = { respond("") }
        assertTrue(network.hasInternetConnection())

        server.answer = { respond("", HttpStatusCode.BadGateway) }
        assertFalse(network.hasInternetConnection())

        server.answer = { error("no route to host") }
        assertFalse(network.hasInternetConnection())

        assertEquals("http://localhost/version", server.requests.first().url.toString())
        assertEquals(5_000, server.requests.first().getCapabilityOrNull(HttpTimeoutCapability)?.requestTimeoutMillis)
    }
}
