package dev.catbit.mosaic.client.data.data_sources.network.plugins

import dev.catbit.mosaic.client.data.data_sources.network.MosaicNetwork
import dev.catbit.mosaic.client.test.PlatformUiTest
import dev.catbit.mosaic.client.test.support.FakeServer
import dev.catbit.mosaic.client.test.support.withTestStorage
import dev.catbit.mosaic.test.coroutineTestCase
import io.ktor.client.HttpClient
import io.ktor.client.request.get
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class MosaicHeadersPluginTest : PlatformUiTest() {

    private suspend fun appVersionHeaderSentWith(appVersion: String?): String? {
        val server = FakeServer()
        withTestStorage(appVersion = appVersion, additionalModule = server.module) {
            get<MosaicNetwork>().hasInternetConnection()
        }
        return server.requests.single().headers["x-mosaic-app-version"]
    }

    @Test
    fun sendsTheAppVersionWhenPresent() = coroutineTestCase {
        val result = whenever { appVersionHeaderSentWith("1.4.2") }

        then { assertEquals("1.4.2", result) }
    }

    @Test
    fun omitsTheHeaderWhenTheAppVersionIsNull() = coroutineTestCase {
        val result = whenever { appVersionHeaderSentWith(null) }

        then { assertNull(result) }
    }

    @Test
    fun omitsTheHeaderWhenTheAppVersionIsBlank() = coroutineTestCase {
        val result = whenever { appVersionHeaderSentWith("   ") }

        then { assertNull(result) }
    }

    @Test
    fun theClientGivesTheSameHeadersThePluginSends() = coroutineTestCase {
        val server = given { FakeServer() }

        withTestStorage {
            val client = given { HttpClient(server.engine) { install(MosaicHeadersPlugin) { appVersion = "2.0" } } }

            given { client.get("http://localhost/") }

            val exposed = whenever { client.mosaicHeaders() }

            then {
                val sent = server.requests.single().headers
                assertEquals(sent.names().filter { it.startsWith("x-mosaic-") }.toSet(), exposed.keys)
                exposed.forEach { (name, value) -> assertEquals(sent[name], value, name) }
                assertEquals("2.0", exposed["x-mosaic-app-version"])
            }
        }
    }

    @Test
    fun aClientWithoutThePluginGivesNoHeaders() = coroutineTestCase {
        val client = given { HttpClient(FakeServer().engine) }

        val headers = whenever { client.mosaicHeaders() }

        then { assertEquals(emptyMap(), headers) }
    }
}
