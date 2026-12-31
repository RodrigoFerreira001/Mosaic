package dev.catbit.mosaic.client.ui.sdui.implementations.event.events.networking

import dev.catbit.mosaic.client.data.data_sources.network.NetworkParametersHolder
import dev.catbit.mosaic.client.exceptions.GetRequestWithBodyException
import dev.catbit.mosaic.client.exceptions.MissingRequestUrlException
import dev.catbit.mosaic.client.test.PlatformUiTest
import dev.catbit.mosaic.client.test.support.EventHarness
import dev.catbit.mosaic.client.test.support.listener
import dev.catbit.mosaic.client.test.support.outcomes
import dev.catbit.mosaic.client.ui.sdui.implementations.event.events.file.files
import dev.catbit.mosaic.client.ui.sdui.implementations.event.events.file.freshDirectory
import dev.catbit.mosaic.client.ui.sdui.implementations.event.events.file.save
import dev.catbit.mosaic.core.data.schemas.event.events.networking.UploadFileEventSchema
import dev.catbit.mosaic.core.data.schemas.event.EventSchema
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import dev.catbit.mosaic.core.data.schemas.network.HttpMethod
import dev.catbit.mosaic.core.data.schemas.network.TimeoutsSchema
import kotlinx.collections.immutable.toPersistentList
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertNotNull
import kotlin.test.assertTrue
import kotlin.test.Test

class UploadFileEventTest : PlatformUiTest() {

    private val url = "http://files.test/upload"
    private val name = "${freshDirectory()}/a.txt"

    private fun upload(
        vararg statusListeners: EventSchema,
        url: String? = this.url,
        method: HttpMethod = HttpMethod.POST,
        headers: Map<String, String>? = null,
        contentType: String? = null,
        timeouts: TimeoutsSchema? = null
    ) = UploadFileEventSchema(
        "upload", EventTriggers.onClick(),
        (
            listOf(listener("onStart", EventTriggers.onStart()), listener("onUploadProgress", EventTriggers.onUploadProgress())) +
                outcomes() + statusListeners
        ).toPersistentList(),
        url, method, headers, contentType, timeouts
    )

    private suspend fun EventHarness.file(content: String = "hello") = save(name to content).let { assertNotNull(files.getFilePlatformFile(name)) }

    @Test
    fun theIncomingFileIsSentWithTheMethodHeadersContentTypeAndTimeout() = transferTest { harness, server ->
        given { server.respond(status = 201, contentType = "application/json; charset=utf-8", body = """{"id":7}""".encodeToByteArray()) }

        val sent = whenever {
            harness.runToEnd(
                upload(method = HttpMethod.PUT, headers = mapOf("X-Call" to "1"), contentType = "text/plain", timeouts = TimeoutsSchema(requestTimeoutMillis = 7_000)),
                data = harness.file()
            )
            server.transfers.single()
        }

        then {
            assertEquals(listOf("PUT", url, "hello", "1", "text/plain"), listOf(sent.method, sent.url, sent.body, sent.headers["X-Call"], sent.headers["Content-Type"]))
            assertEquals(7_000, sent.timeoutMillis)
            assertEquals(listOf("onStart", "onSuccess"), harness.ranWithoutProgress())
            assertEquals<Any?>(mapOf("id" to 7), harness.dataOf("onSuccess"))
            assertEquals(null, harness.dataOf("onStart"))
            harness.assertProgressReachesTheEnd("onUploadProgress")
        }
    }

    @Test
    fun aResponseThatIsNotJsonComesAsBytesAndBrokenJsonAsNull() = transferTest { harness, server ->
        val file = given { harness.file() }

        whenever {
            server.respond(contentType = "text/plain", body = "ok".encodeToByteArray())
            harness.runToEnd(upload(), data = file)
            server.respond(contentType = "application/json", body = "{broken".encodeToByteArray())
            harness.runToEnd(upload(), data = file)
        }

        then {
            val (bytes, broken) = harness.received.filter { it.first == "onSuccess" }.map { it.second }
            assertContentEquals("ok".encodeToByteArray(), assertIs<ByteArray>(bytes))
            assertEquals(null, broken)
        }
    }

    @Test
    fun aListenerForTheExactStatusReplacesOnSuccessOrOnFailure() = transferTest { harness, server ->
        val statuses = given {
            arrayOf<EventSchema>(listener("on201", EventTriggers.onNetworkResponse(201)), listener("on413", EventTriggers.onNetworkFailure(413)))
        }

        val file = given { harness.file() }

        whenever {
            listOf(201, 413, 200, 500).forEach {
                server.respond(status = it, contentType = "application/json", body = "$it".encodeToByteArray())
                harness.runToEnd(upload(*statuses), data = file)
            }
        }

        then {
            assertEquals<List<Pair<String, Any?>>>(
                listOf("on201" to 201, "on413" to 413, "onSuccess" to 200, "onFailure" to 500),
                harness.received.filter { it.first != "onStart" && it.first != "onUploadProgress" }
            )
        }
    }

    @Test
    fun incomingDataThatIsNotAFileFiresOnlyOnFailureWithoutDataAndSendsNothing() = transferTest { harness, server ->
        whenever {
            harness.runToEnd(upload(), data = "path/a.txt")
            harness.runToEnd(upload())
        }

        then {
            assertEquals<List<Pair<String, Any?>>>(List(2) { "onFailure" to null }, harness.received)
            assertEquals(emptyList(), server.transfers)
            assertEquals(2, harness.screen.logger.errors.size)
            harness.screen.logger.errors.forEach { assertTrue(it.startsWith("UploadFileEventRunner"), it) }
        }
    }

    @Test
    fun withoutAnyUrlOrWithGetItFailsWithoutARequestAndIsLogged() = transferTest { harness, server ->
        val file = given { harness.file() }

        whenever {
            harness.runToEnd(upload(url = null), data = file)
            harness.runToEnd(upload(method = HttpMethod.GET), data = file)
        }

        then {
            assertEquals(listOf("onStart", "onFailure", "onStart", "onFailure"), harness.ran)
            assertIs<MissingRequestUrlException>(harness.received[1].second)
            assertIs<GetRequestWithBodyException>(harness.received[3].second)
            assertEquals(emptyList(), server.transfers)
            assertEquals(2, harness.screen.logger.errors.size)
        }
    }

    @Test
    fun withoutAUrlTheStagedOneIsUsedWithTheOtherStagedValuesAndAllAreCleared() = transferTest { harness, server ->
        val staged = given { harness.screen.koin.get<NetworkParametersHolder>() }

        given {
            staged.setUrl("http://files.test/staged")
            staged.setHeaders(mapOf("X-Staged" to "1"))
            staged.setQueryParameters(mapOf("page" to 2, "none" to null))
        }

        val sent = whenever {
            harness.runToEnd(upload(url = null), data = harness.file())
            server.transfers.single()
        }

        then {
            assertEquals("http://files.test/staged?page=2" to "1", sent.url to sent.headers["X-Staged"])
            assertEquals(NetworkParametersHolder.NetworkParameters(null, null, null, null), staged.peek())
        }
    }

    @Test
    fun cancellingTheEventDuringTheUploadFiresNothingElse() = transferTest { harness, server ->
        val file = given { harness.file() }

        given { server.hold() }

        whenever { harness.cancelDuring(upload(), data = file) { server.awaitTransfer() } }

        then { assertEquals(listOf("onStart"), harness.ranWithoutProgress()) }
    }
}
