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
import dev.catbit.mosaic.client.test.support.EventHarness
import dev.catbit.mosaic.test.TestCase
import kotlinx.coroutines.test.TestScope
import kotlin.test.Test
import kotlin.test.assertEquals

class CheckIfHasInternetConnectionEventTest : PlatformUiTest() {

    private val check = CheckIfHasInternetConnectionEventSchema(
        "check", EventTriggers.onClick(), (listOf(listener("onStart", EventTriggers.onStart())) + outcomes()).toPersistentList()
    )

    private fun withServer(answer: HttpStatusCode?, block: suspend TestCase<TestScope>.(FakeServer, EventHarness) -> Unit) = run {
        val server = FakeServer().apply {
            this.answer = { if (answer == null) error("offline") else respond("", answer) }
        }
        eventTest(storage = true, additionalModule = server.module) { harness -> block(server, harness) }
    }

    @Test
    fun aSuccessfulAnswerFromTheVersionEndpointIsAConnection() = withServer(HttpStatusCode.OK) { server, harness ->
        whenever { harness.runToEnd(check, data = "ignored") }

        then {
            assertEquals(listOf("http://localhost/version"), server.requests.map { it.url.toString() })
            assertEquals(listOf("onStart", "onSuccess"), harness.ran)
            assertEquals(listOf<Any?>(null, null), harness.received.map { it.second })
        }
    }

    @Test
    fun anErrorStatusIsNoConnection() = withServer(HttpStatusCode.ServiceUnavailable) { server, harness ->
        whenever { harness.runToEnd(check, data = "ignored") }

        then {
            assertEquals(listOf("http://localhost/version"), server.requests.map { it.url.toString() })
            assertEquals(listOf("onStart", "onFailure"), harness.ran)
            assertEquals(listOf<Any?>(null, null), harness.received.map { it.second })
        }
    }

    @Test
    fun aRequestThatFailsIsNoConnection() = withServer(null) { server, harness ->
        whenever { harness.runToEnd(check, data = "ignored") }

        then {
            assertEquals(1, server.requests.size)
            assertEquals(listOf("onStart", "onFailure"), harness.ran)
        }
    }
}
