package dev.catbit.mosaic.client.data.data_sources.network.plugins

import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respondOk
import io.ktor.client.request.get
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class MosaicHeadersPluginTest {

    private suspend fun appVersionHeaderSentWith(appVersion: String?): String? {
        var received: String? = null
        val client = HttpClient(MockEngine { request ->
            received = request.headers["x-mosaic-app-version"]
            respondOk()
        }) {
            install(MosaicHeadersPlugin) { this.appVersion = appVersion }
        }
        client.get("http://localhost/")
        client.close()
        return received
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
}
