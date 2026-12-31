package dev.catbit.mosaic.client.ui.sdui.implementations.event.events.networking

import dev.catbit.mosaic.client.data.data_sources.network.NetworkParametersHolder
import dev.catbit.mosaic.client.exceptions.GetRequestWithBodyException
import dev.catbit.mosaic.client.exceptions.MissingRequestUrlException
import dev.catbit.mosaic.client.test.PlatformUiTest
import dev.catbit.mosaic.client.test.support.bodyText
import dev.catbit.mosaic.client.test.support.EventHarness
import dev.catbit.mosaic.client.test.support.eventTest
import dev.catbit.mosaic.client.test.support.FakeServer
import dev.catbit.mosaic.client.test.support.listener
import dev.catbit.mosaic.client.test.support.outcomes
import dev.catbit.mosaic.core.data.schemas.event.events.networking.SendNetworkRequestEventSchema
import dev.catbit.mosaic.core.data.schemas.event.EventSchema
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import dev.catbit.mosaic.core.data.schemas.network.HttpMethod
import dev.catbit.mosaic.core.data.schemas.network.TimeoutsSchema
import dev.catbit.mosaic.test.TestCase
import io.ktor.client.engine.mock.respond
import io.ktor.client.plugins.HttpTimeoutCapability
import io.ktor.http.headersOf
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import kotlinx.collections.immutable.toPersistentList
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.CompletableDeferred
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertTrue
import kotlin.test.Test
import kotlinx.coroutines.test.TestScope

class SendNetworkRequestEventTest : PlatformUiTest() {

    private val url = "http://api.test/items"

    private fun send(
        vararg statusListeners: EventSchema,
        url: String? = this.url,
        method: HttpMethod = HttpMethod.GET,
        body: Any? = null,
        headers: Map<String, String>? = null,
        timeouts: TimeoutsSchema? = null
    ) = SendNetworkRequestEventSchema(
        "send", EventTriggers.onClick(),
        (listOf(listener("onStart", EventTriggers.onStart())) + outcomes() + statusListeners).toPersistentList(),
        url, method, body, headers, timeouts
    )

    private fun test(block: suspend TestCase<TestScope>.(EventHarness, FakeServer) -> Unit) = run {
        val server = FakeServer()
        eventTest(storage = true, additionalModule = server.module) { block(it, server) }
    }

    @Test
    fun theRequestCarriesTheUrlMethodHeadersJsonBodyAndTimeouts() = test { harness, server ->
        val sent = whenever {
            harness.runToEnd(
                send(method = HttpMethod.POST, body = mapOf("id" to 1), headers = mapOf("X-Call" to "1"), timeouts = TimeoutsSchema(requestTimeoutMillis = 7_000)),
                data = "ignored"
            )
            server.requests.single()
        }

        then {
            assertEquals(listOf("POST", url, """{"id":1}""", "1"), listOf(sent.method.value, sent.url.toString(), sent.bodyText, sent.headers["X-Call"]))
            assertEquals(7_000, sent.getCapabilityOrNull(HttpTimeoutCapability)?.requestTimeoutMillis)
            assertEquals(listOf("onStart", "onSuccess"), harness.ran)
            assertEquals(null, harness.dataOf("onStart"))
        }
    }

    @Test
    fun everyMethodIsSentAsItself() = test { harness, server ->
        whenever { HttpMethod.entries.forEach { harness.runToEnd(send(method = it)) } }

        then { assertEquals(HttpMethod.entries.map { it.name }, server.requests.map { it.method.value }) }
    }

    @Test
    fun aJsonResponseComesAsPlainValuesWhateverItsShape() = test { harness, server ->
        whenever {
            listOf("""{"name":"Ana","tags":[1,null]}""", "[1,2]", "3").forEach {
                server.json(it)
                harness.runToEnd(send())
            }
            server.answer = { respond("""{"a":true}""", HttpStatusCode.OK, headersOf(HttpHeaders.ContentType, "application/json; charset=utf-8")) }
            harness.runToEnd(send())
        }

        then {
            assertEquals<List<Any?>>(
                listOf(mapOf("name" to "Ana", "tags" to listOf(1, null)), listOf(1, 2), 3, mapOf("a" to true)),
                harness.received.filter { it.first == "onSuccess" }.map { it.second }
            )
        }
    }

    @Test
    fun aJsonBodyThatDoesNotParseComesAsNull() = test { harness, server ->
        given { server.json("{broken") }

        whenever { harness.runToEnd(send()) }

        then { assertEquals<List<Pair<String, Any?>>>(listOf("onStart" to null, "onSuccess" to null), harness.received) }
    }

    @Test
    fun anyOtherResponseComesAsBytes() = test { harness, server ->
        whenever {
            server.answer = { respond("plain", HttpStatusCode.OK, headersOf(HttpHeaders.ContentType, "text/plain")) }
            harness.runToEnd(send())
            server.answer = { respond("untyped") }
            harness.runToEnd(send())
        }

        then {
            val bodies = harness.received.filter { it.first == "onSuccess" }.map { assertIs<ByteArray>(it.second) }
            assertContentEquals("plain".encodeToByteArray(), bodies[0])
            assertContentEquals("untyped".encodeToByteArray(), bodies[1])
        }
    }

    @Test
    fun aResponseOutsideTwoHundredFiresOnFailureWithItsBody() = test { harness, server ->
        given { server.json("""{"error":"no"}""", HttpStatusCode.UnprocessableEntity) }

        whenever { harness.runToEnd(send(listener("on500", EventTriggers.onNetworkFailure(500)))) }

        then { assertEquals<List<Pair<String, Any?>>>(listOf("onStart" to null, "onFailure" to mapOf("error" to "no")), harness.received) }
    }

    @Test
    fun aListenerForTheExactStatusReplacesOnSuccessOrOnFailure() = test { harness, server ->
        val statuses = given {
            arrayOf<EventSchema>(listener("on201", EventTriggers.onNetworkResponse(201)), listener("on401", EventTriggers.onNetworkFailure(401)))
        }

        whenever {
            server.json("1", HttpStatusCode.Created)
            harness.runToEnd(send(*statuses))
            server.json("2", HttpStatusCode.Unauthorized)
            harness.runToEnd(send(*statuses))
            server.json("3", HttpStatusCode.OK)
            harness.runToEnd(send(*statuses))
        }

        then {
            assertEquals<List<Pair<String, Any?>>>(listOf("on201" to 1, "on401" to 2, "onSuccess" to 3), harness.received.filter { it.first != "onStart" })
        }
    }

    @Test
    fun aRequestThatFailsFiresOnFailureWithTheErrorAndIsLogged() = test { harness, server ->
        given { server.answer = { error("offline") } }

        whenever { harness.runToEnd(send(listener("on500", EventTriggers.onNetworkFailure(500)))) }

        then {
            assertEquals("offline", assertIs<IllegalStateException>(harness.dataOf("onFailure")).message)
            assertEquals(listOf("onStart", "onFailure"), harness.ran)
            harness.screen.logger.errors.single().let { assertTrue(it.startsWith("SendNetworkRequestEventRunner"), it) }
        }
    }

    @Test
    fun withoutAnyUrlOrWithABodyInAGetItFailsWithoutARequest() = test { harness, server ->
        whenever {
            harness.runToEnd(send(url = null))
            harness.runToEnd(send(body = "b"))
        }

        then {
            assertIs<MissingRequestUrlException>(harness.received[1].second)
            assertIs<GetRequestWithBodyException>(harness.received[3].second)
            assertEquals(listOf("onStart", "onFailure", "onStart", "onFailure"), harness.ran)
            assertEquals(0, server.requests.size)
        }
    }

    @Test
    fun itsOwnValuesWinOverTheStagedOnesAndEveryRequestClearsThem() = test { harness, server ->
        val staged = given { harness.screen.koin.get<NetworkParametersHolder>() }

        fun stage() {
            staged.setUrl("http://api.test/staged")
            staged.setBody("staged")
            staged.setHeaders(mapOf("X-A" to "staged", "X-B" to "staged"))
            staged.setQueryParameters(mapOf("page" to 2, "none" to null))
        }

        val (own, fromStage) = whenever {
            stage()
            harness.runToEnd(send(method = HttpMethod.POST, body = "own", headers = mapOf("X-A" to "own")))
            stage()
            harness.runToEnd(send(url = null, method = HttpMethod.POST))
            server.requests
        }

        then {
            assertEquals(listOf("$url?page=2", "\"own\"", "own", "staged"), listOf(own.url.toString(), own.bodyText, own.headers["X-A"], own.headers["X-B"]))
            assertEquals(
                listOf("http://api.test/staged?page=2", "\"staged\"", "staged"),
                listOf(fromStage.url.toString(), fromStage.bodyText, fromStage.headers["X-A"])
            )
            assertEquals(NetworkParametersHolder.NetworkParameters(null, null, null, null), staged.peek())
        }
    }

    @Test
    fun cancellingTheEventDuringTheRequestFiresNothingElse() = test { harness, server ->
        val requested = given { CompletableDeferred<Unit>() }

        given {
            server.answer = {
                requested.complete(Unit)
                awaitCancellation()
            }
        }

        whenever { harness.cancelDuring(send()) { requested.await() } }

        then { assertEquals(listOf("onStart"), harness.ran) }
    }
}
