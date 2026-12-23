package dev.catbit.mosaic.client.ui.sdui.implementations.event.events.networking

import dev.catbit.mosaic.client.data.data_sources.network.NetworkParametersHolder
import dev.catbit.mosaic.client.exceptions.GetRequestWithBodyException
import dev.catbit.mosaic.client.exceptions.MissingRequestUrlException
import dev.catbit.mosaic.client.exceptions.NetworkResponseException
import dev.catbit.mosaic.client.test.PlatformUiTest
import dev.catbit.mosaic.core.data.schemas.event.events.networking.DownloadFileToMemoryEventSchema
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import dev.catbit.mosaic.core.data.schemas.network.HttpMethod
import dev.catbit.mosaic.core.data.schemas.network.TimeoutsSchema
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertTrue
import kotlin.test.Test

class DownloadFileToMemoryEventTest : PlatformUiTest() {

    private val content = ByteArray(50_000) { (it % 251).toByte() }

    private fun download(
        url: String? = "http://files.test/a.bin",
        method: HttpMethod = HttpMethod.GET,
        body: Any? = null,
        headers: Map<String, String>? = null,
        timeouts: TimeoutsSchema? = null
    ) = DownloadFileToMemoryEventSchema("download", EventTriggers.onClick(), downloadListeners(), url, method, body, headers, timeouts)

    @Test
    fun theContentComesAsAByteArrayInOnDownloadFinishThenOnSuccess() = transferTest { harness, server ->
        server.respond(body = content)

        harness.runToEnd(download(), data = "ignored")

        assertEquals(listOf("onStart", "onDownloadFinish", "onSuccess"), harness.ranWithoutProgress())
        assertEquals(null, harness.dataOf("onStart"))
        listOf("onDownloadFinish", "onSuccess").forEach { assertContentEquals(content, assertIs<ByteArray>(harness.dataOf(it))) }
        harness.assertProgressReachesTheEnd("onDownloadProgress")
        assertEquals("GET", server.transfers.single().method)
    }

    @Test
    fun theRequestCarriesTheMethodHeadersBodyAndTimeout() = transferTest { harness, server ->
        harness.runToEnd(
            download(method = HttpMethod.POST, body = mapOf("id" to 1), headers = mapOf("X-Call" to "1"), timeouts = TimeoutsSchema(requestTimeoutMillis = 7_000))
        )

        val sent = server.transfers.single()
        assertEquals(listOf("POST", "http://files.test/a.bin", """{"id":1}""", "1"), listOf(sent.method, sent.url, sent.body, sent.headers["X-Call"]))
        assertEquals(7_000, sent.timeoutMillis)
        assertEquals(listOf("onStart", "onDownloadFinish", "onSuccess"), harness.ran)
    }

    @Test
    fun withoutAUrlTheStagedOneIsUsedWithTheOtherStagedValuesAndAllAreCleared() = transferTest { harness, server ->
        val staged = harness.screen.koin.get<NetworkParametersHolder>()
        staged.setUrl("http://files.test/staged")
        staged.setHeaders(mapOf("X-Staged" to "1"))
        staged.setQueryParameters(mapOf("page" to 2, "none" to null))

        harness.runToEnd(download(url = null))

        val sent = server.transfers.single()
        assertEquals("http://files.test/staged?page=2" to "1", sent.url to sent.headers["X-Staged"])
        assertEquals(NetworkParametersHolder.NetworkParameters(null, null, null, null), staged.peek())
    }

    @Test
    fun withoutAnyUrlOrWithABodyInAGetItFailsWithoutARequest() = transferTest { harness, server ->
        harness.runToEnd(download(url = null))
        harness.runToEnd(download(body = "b"))

        assertEquals(List(2) { listOf("onStart", "onDownloadFailure", "onFailure") }.flatten(), harness.ran)
        assertIs<MissingRequestUrlException>(harness.received[1].second)
        assertIs<MissingRequestUrlException>(harness.received[2].second)
        assertIs<GetRequestWithBodyException>(harness.received[4].second)
        assertEquals(emptyList(), server.transfers)
    }

    @Test
    fun aResponseOutsideTwoHundredFiresOnDownloadFailureThenOnFailureWithTheErrorAndIsLogged() = transferTest { harness, server ->
        server.respond(status = 404, contentType = "text/plain", body = "missing".encodeToByteArray())

        harness.runToEnd(download())

        assertEquals(listOf("onStart", "onDownloadFailure", "onFailure"), harness.ran)
        listOf("onDownloadFailure", "onFailure").forEach { assertEquals(404, assertIs<NetworkResponseException>(harness.dataOf(it)).status.value) }
        harness.screen.logger.errors.single().let { assertTrue(it.startsWith("DownloadFileToMemoryEventRunner"), it) }
    }

    @Test
    fun cancellingTheEventDuringTheDownloadFiresNothingElse() = transferTest { harness, server ->
        server.hold()

        harness.cancelDuring(download()) { server.awaitTransfer() }

        assertEquals(listOf("onStart"), harness.ran)
    }
}
