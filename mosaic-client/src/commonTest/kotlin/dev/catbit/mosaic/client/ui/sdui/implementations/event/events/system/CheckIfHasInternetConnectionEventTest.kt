package dev.catbit.mosaic.client.ui.sdui.implementations.event.events.system

import dev.catbit.mosaic.client.test.PlatformUiTest
import dev.catbit.mosaic.client.test.support.FakeServer
import dev.catbit.mosaic.client.test.support.eventTest
import dev.catbit.mosaic.client.test.support.listener
import dev.catbit.mosaic.client.test.support.outcomes
import dev.catbit.mosaic.core.data.schemas.event.events.system.CheckIfHasInternetConnectionEventSchema
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import io.ktor.client.engine.mock.respond
import io.ktor.http.HttpStatusCode
import kotlinx.collections.immutable.toPersistentList
import kotlin.test.Test
import kotlin.test.assertEquals

class CheckIfHasInternetConnectionEventTest : PlatformUiTest() {

    private val check = CheckIfHasInternetConnectionEventSchema(
        "check", EventTriggers.onClick(), (listOf(listener("onStart", EventTriggers.onStart())) + outcomes()).toPersistentList()
    )

    private fun withServer(answer: HttpStatusCode?, block: suspend (FakeServer, List<String>, List<Pair<String, Any?>>) -> Unit) = run {
        val server = FakeServer().apply {
            this.answer = { if (answer == null) error("offline") else respond("", answer) }
        }
        eventTest(storage = true, additionalModule = server.module) { harness ->
            harness.runToEnd(check, data = "ignored")
            block(server, harness.ran, harness.received)
        }
    }

    @Test
    fun aSuccessfulAnswerFromTheVersionEndpointIsAConnection() = withServer(HttpStatusCode.OK) { server, ran, received ->
        assertEquals(listOf("http://localhost/version"), server.requests.map { it.url.toString() })
        assertEquals(listOf("onStart", "onSuccess"), ran)
        assertEquals(listOf<Any?>(null, null), received.map { it.second })
    }

    @Test
    fun anErrorStatusIsNoConnection() = withServer(HttpStatusCode.ServiceUnavailable) { server, ran, received ->
        assertEquals(listOf("http://localhost/version"), server.requests.map { it.url.toString() })
        assertEquals(listOf("onStart", "onFailure"), ran)
        assertEquals(listOf<Any?>(null, null), received.map { it.second })
    }

    @Test
    fun aRequestThatFailsIsNoConnection() = withServer(null) { server, ran, _ ->
        assertEquals(1, server.requests.size)
        assertEquals(listOf("onStart", "onFailure"), ran)
    }
}
