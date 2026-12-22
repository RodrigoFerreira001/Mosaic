package dev.catbit.mosaic.client.data.data_sources.network.plugins

import dev.catbit.mosaic.client.data.data_sources.network.MosaicNetwork
import dev.catbit.mosaic.client.test.PlatformUiTest
import dev.catbit.mosaic.client.test.support.FakeServer
import dev.catbit.mosaic.client.test.support.withTestStorage
import io.ktor.client.HttpClient
import io.ktor.client.request.get
import kotlinx.coroutines.test.runTest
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
    fun sendsTheAppVersionWhenPresent() = runTest {
        assertEquals("1.4.2", appVersionHeaderSentWith("1.4.2"))
    }

    @Test
    fun omitsTheHeaderWhenTheAppVersionIsNull() = runTest {
        assertNull(appVersionHeaderSentWith(null))
    }

    @Test
    fun omitsTheHeaderWhenTheAppVersionIsBlank() = runTest {
        assertNull(appVersionHeaderSentWith("   "))
    }

    @Test
    fun theClientGivesTheSameHeadersThePluginSends() = runTest {
        val server = FakeServer()
        withTestStorage {
            val client = HttpClient(server.engine) { install(MosaicHeadersPlugin) { appVersion = "2.0" } }

            client.get("http://localhost/")

            val exposed = client.mosaicHeaders()
            val sent = server.requests.single().headers
            assertEquals(sent.names().filter { it.startsWith("x-mosaic-") }.toSet(), exposed.keys)
            exposed.forEach { (name, value) -> assertEquals(sent[name], value, name) }
            assertEquals("2.0", exposed["x-mosaic-app-version"])
        }
    }

    @Test
    fun aClientWithoutThePluginGivesNoHeaders() = runTest {
        assertEquals(emptyMap(), HttpClient(FakeServer().engine).mosaicHeaders())
    }
}
