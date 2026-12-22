package dev.catbit.mosaic.client.ui.sdui.implementations.event.events.screen

import dev.catbit.mosaic.client.data.data_sources.network.NetworkParametersHolder
import dev.catbit.mosaic.client.exceptions.GetRequestWithBodyException
import dev.catbit.mosaic.client.exceptions.NetworkResponseException
import dev.catbit.mosaic.client.test.PlatformUiTest
import dev.catbit.mosaic.client.test.support.bodyText
import dev.catbit.mosaic.client.test.support.checkbox
import dev.catbit.mosaic.client.test.support.listener
import dev.catbit.mosaic.client.test.support.outcomes
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.internal.screen.ScreenTileSchema
import dev.catbit.mosaic.core.data.models.screen.ScreenModel
import dev.catbit.mosaic.core.data.schemas.event.EventSchema
import dev.catbit.mosaic.core.data.schemas.event.events.screen.GetScreenEventSchema
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import dev.catbit.mosaic.core.data.schemas.network.HttpMethod
import dev.catbit.mosaic.core.data.schemas.network.TimeoutsSchema
import io.ktor.client.engine.mock.respond
import io.ktor.client.plugins.HttpTimeoutCapability
import io.ktor.http.HttpStatusCode
import kotlinx.collections.immutable.toPersistentList
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertTrue

class GetScreenEventTest : PlatformUiTest() {

    private fun get(
        method: HttpMethod = HttpMethod.GET,
        body: Any? = null,
        headers: Map<String, String>? = null,
        timeouts: TimeoutsSchema? = null,
        sendNavigationData: Boolean = true,
        navigationDataKeys: List<String>? = null,
        events: List<EventSchema> = listOf(listener("onStart", EventTriggers.onStart())) + outcomes()
    ) = GetScreenEventSchema("get", EventTriggers.onClick(), events.toPersistentList(), method, body, headers, timeouts, sendNavigationData, navigationDataKeys)

    @Test
    fun theScreenIsFetchedAndPassedOnWithoutBeingApplied() = screenTest { harness, server ->
        harness.serve(server, checkbox("fetched"))

        harness.runToEnd(get(), data = "ignored")

        val request = server.requests.single()
        assertEquals("http://localhost/screens/home", request.url.toString())
        assertEquals("GET", request.method.value)
        assertEquals(listOf("onStart", "onSuccess"), harness.ran)
        assertEquals(null, harness.dataOf("onStart"))
        assertEquals(listOf("fetched"), assertIs<ScreenModel>(harness.dataOf("onSuccess")).tiles.map { it.id })
        assertEquals(ScreenTileSchema.State.INITIAL, harness.screen.root.state)
        assertEquals(listOf("group"), harness.rootTileIds)
    }

    @Test
    fun methodBodyHeadersAndTimeoutsShapeTheRequest() = screenTest { harness, server ->
        harness.serve(server)

        harness.runToEnd(get(method = HttpMethod.POST, body = mapOf("q" to 1), headers = mapOf("x-k" to "v"), timeouts = TimeoutsSchema(requestTimeoutMillis = 1234)))

        val request = server.requests.single()
        assertEquals("POST", request.method.value)
        assertEquals("""{"q":1}""", request.bodyText)
        assertEquals("v", request.headers["x-k"])
        assertEquals(1234L, request.getCapabilityOrNull(HttpTimeoutCapability)?.requestTimeoutMillis)
    }

    @Test
    fun aGetWithABodyFailsBeforeAnythingIsSent() = screenTest { harness, server ->
        harness.serve(server)

        harness.runToEnd(get(body = mapOf("q" to 1)))

        assertEquals(emptyList(), server.requests)
        assertIs<GetRequestWithBodyException>(harness.dataOf("onFailure"))
    }

    @Test
    fun aStagedBodyOnAGetFailsTooAndIsStillCleared() = screenTest { harness, server ->
        harness.serve(server)
        val staged = harness.screen.koin.get<NetworkParametersHolder>()
        staged.setBody(mapOf("q" to 1))

        harness.runToEnd(get())

        assertEquals(emptyList(), server.requests)
        assertIs<GetRequestWithBodyException>(harness.dataOf("onFailure"))
        assertEquals(null, staged.peek().body)
    }

    @Test
    fun onlyTheScalarNavigationArgumentsAreSentAsQueryParameters() = screenTest(
        navigationData = mapOf("s" to "x", "b" to true, "n" to 3, "l" to listOf(1), "m" to mapOf("a" to 1))
    ) { harness, server ->
        harness.serve(server)

        harness.runToEnd(get())

        val parameters = server.requests.single().url.parameters
        assertEquals(setOf("s", "b", "n"), parameters.names())
        assertEquals(listOf("x", "true", "3"), listOf(parameters["s"], parameters["b"], parameters["n"]))
    }

    @Test
    fun navigationArgumentsCanBeLimitedToSomeKeysOrLeftOut() = screenTest(navigationData = mapOf("s" to "x", "n" to 3)) { harness, server ->
        harness.serve(server)

        harness.runToEnd(get(navigationDataKeys = listOf("n")))
        harness.runToEnd(get(sendNavigationData = false))

        assertEquals(listOf(setOf("n"), emptySet()), server.requests.map { it.url.parameters.names() })
    }

    @Test
    fun aStagedQueryParameterWinsOnASharedKey() = screenTest(navigationData = mapOf("s" to "x")) { harness, server ->
        harness.serve(server)
        harness.screen.koin.get<NetworkParametersHolder>().setQueryParameters(mapOf("s" to "staged"))

        harness.runToEnd(get())

        assertEquals("staged", server.requests.single().url.parameters["s"])
    }

    @Test
    fun anHttpErrorGoesToTheListenerOfItsStatusWhenThereIsOne() = screenTest { harness, server ->
        server.answer = { respond("missing", HttpStatusCode.NotFound) }

        harness.runToEnd(get(events = outcomes() + listener("404", EventTriggers.onNetworkFailure(404))))

        assertEquals(listOf("404"), harness.ran)
        assertEquals(HttpStatusCode.NotFound, assertIs<NetworkResponseException>(harness.dataOf("404")).status)
        harness.screen.logger.errors.single().let { assertTrue(it.startsWith("GetScreenEventRunner"), it) }
    }

    @Test
    fun anHttpErrorWithNoListenerForItsStatusGoesToOnFailure() = screenTest { harness, server ->
        server.answer = { respond("missing", HttpStatusCode.NotFound) }

        harness.runToEnd(get(events = outcomes() + listener("500", EventTriggers.onNetworkFailure(500))))

        assertEquals(listOf("onFailure"), harness.ran)
        assertEquals(HttpStatusCode.NotFound, assertIs<NetworkResponseException>(harness.dataOf("onFailure")).status)
    }

    @Test
    fun offlineTheCachedCopyIsPassedOnButAnHttpErrorIsNotReplaced() = screenTest { harness, server ->
        harness.serve(server, checkbox("cached"))
        harness.runToEnd(get(events = emptyList()))

        server.answer = { error("offline") }
        harness.runToEnd(get())
        assertEquals(listOf("cached"), assertIs<ScreenModel>(harness.dataOf("onSuccess")).tiles.map { it.id })

        harness.received.clear()
        server.answer = { respond("down", HttpStatusCode.InternalServerError) }
        harness.runToEnd(get())
        assertEquals(listOf("onStart", "onFailure"), harness.ran)
    }

    @Test
    fun whileTheCachedCopyIsWithinItsTtlNoRequestIsSent() = screenTest { harness, server ->
        harness.serve(server, checkbox("cached"), ttl = "2999-01-01T00:00:00")

        harness.runToEnd(get())
        harness.runToEnd(get())

        assertEquals(1, server.requests.size)
        assertEquals(listOf("onStart", "onSuccess", "onStart", "onSuccess"), harness.ran)
    }
}
