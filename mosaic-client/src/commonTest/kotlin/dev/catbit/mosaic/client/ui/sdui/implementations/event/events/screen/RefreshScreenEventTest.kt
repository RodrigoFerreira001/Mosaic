package dev.catbit.mosaic.client.ui.sdui.implementations.event.events.screen

import dev.catbit.mosaic.client.exceptions.GetRequestWithBodyException
import dev.catbit.mosaic.client.exceptions.NetworkResponseException
import dev.catbit.mosaic.client.test.PlatformUiTest
import dev.catbit.mosaic.client.test.support.checkbox
import dev.catbit.mosaic.client.test.support.listener
import dev.catbit.mosaic.client.test.support.outcomes
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.internal.screen.ScreenTileSchema
import dev.catbit.mosaic.core.data.models.screen.ScreenModel
import dev.catbit.mosaic.core.data.schemas.event.EventSchema
import dev.catbit.mosaic.core.data.schemas.event.events.screen.RefreshScreenEventSchema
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

class RefreshScreenEventTest : PlatformUiTest() {

    private fun refresh(
        method: HttpMethod = HttpMethod.GET,
        body: Any? = null,
        headers: Map<String, String>? = null,
        timeouts: TimeoutsSchema? = null,
        sendNavigationData: Boolean = true,
        navigationDataKeys: List<String>? = null,
        events: List<EventSchema> = outcomes()
    ) = RefreshScreenEventSchema("refresh", EventTriggers.onClick(), events.toPersistentList(), method, body, headers, timeouts, sendNavigationData, navigationDataKeys)

    @Test
    fun theScreenGoesToItsInitialStateThenShowsWhatCameBack() = screenTest { harness, server ->
        val duringTheRequest = given { mutableListOf<ScreenTileSchema.State>() }
        val response = given { harness.serve(server, checkbox("fetched")).let { server.answer } }

        given {
            server.answer = { request -> duringTheRequest += harness.screen.root.state; response(request) }
            harness.runToEnd(refresh(events = emptyList()))
            assertEquals(ScreenTileSchema.State.DISPLAYING, harness.screen.root.state)
        }

        whenever { harness.runToEnd(refresh(), data = "ignored") }

        then {
            assertEquals(listOf(ScreenTileSchema.State.INITIAL, ScreenTileSchema.State.INITIAL), duringTheRequest)
            assertEquals(ScreenTileSchema.State.DISPLAYING, harness.screen.root.state)
            assertEquals(listOf("fetched"), harness.rootTileIds)
            assertEquals(listOf("onSuccess"), harness.ran)
            assertEquals(listOf("fetched"), assertIs<ScreenModel>(harness.dataOf("onSuccess")).tiles.map { it.id })
        }
    }

    @Test
    fun theRequestIsShapedLikeGetScreens() = screenTest(navigationData = mapOf("s" to "x", "n" to 3, "l" to listOf(1))) { harness, server ->
        given { harness.serve(server) }

        val (shaped, bare) = whenever {
            harness.runToEnd(refresh(method = HttpMethod.PUT, body = "b", headers = mapOf("x-k" to "v"), timeouts = TimeoutsSchema(requestTimeoutMillis = 99), navigationDataKeys = listOf("n", "l")))
            harness.runToEnd(refresh(sendNavigationData = false))
            server.requests
        }

        then {
            assertEquals("http://localhost/screens/home?n=3", shaped.url.toString())
            assertEquals("PUT", shaped.method.value)
            assertEquals("v", shaped.headers["x-k"])
            assertEquals(99L, shaped.getCapabilityOrNull(HttpTimeoutCapability)?.requestTimeoutMillis)
            assertEquals("http://localhost/screens/home", bare.url.toString())
        }
    }

    @Test
    fun aFailureLeavesTheScreenInItsFailureStateFiresOnFailureWithTheErrorAndIsLogged() = screenTest { harness, server ->
        given { server.answer = { error("offline") } }

        whenever { harness.runToEnd(refresh()) }

        then {
            assertEquals(ScreenTileSchema.State.FAILURE, harness.screen.root.state)
            assertEquals(listOf("failed"), harness.rootTileIds)
            assertEquals(listOf("onFailure"), harness.ran)
            assertIs<Throwable>(harness.dataOf("onFailure"))
            harness.screen.logger.errors.single().let { assertTrue(it.startsWith("RefreshScreenEventRunner"), it) }
        }
    }

    @Test
    fun aGetWithABodyFailsTheScreenBeforeAnythingIsSent() = screenTest { harness, server ->
        given { harness.serve(server, checkbox("fresh")) }

        whenever { harness.runToEnd(refresh(body = mapOf("q" to 1))) }

        then {
            assertEquals(emptyList(), server.requests)
            assertEquals(ScreenTileSchema.State.FAILURE, harness.screen.root.state)
            assertIs<GetRequestWithBodyException>(harness.dataOf("onFailure"))
        }
    }

    @Test
    fun anHttpErrorGoesToTheListenerOfItsStatusAndTheScreenStillFails() = screenTest { harness, server ->
        given { server.answer = { respond("missing", HttpStatusCode.NotFound) } }

        whenever {
            harness.runToEnd(refresh(events = outcomes() + listener("404", EventTriggers.onNetworkFailure(404))))
            harness.runToEnd(refresh(events = outcomes() + listener("500", EventTriggers.onNetworkFailure(500))))
        }

        then {
            assertEquals(listOf("404", "onFailure"), harness.ran)
            assertEquals(HttpStatusCode.NotFound, assertIs<NetworkResponseException>(harness.dataOf("404")).status)
            assertEquals(ScreenTileSchema.State.FAILURE, harness.screen.root.state)
        }
    }
}
