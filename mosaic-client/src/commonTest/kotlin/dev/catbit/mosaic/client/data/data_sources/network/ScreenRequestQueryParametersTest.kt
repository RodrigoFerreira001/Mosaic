package dev.catbit.mosaic.client.data.data_sources.network

import dev.catbit.mosaic.client.data.data_sources.file_system.MosaicFileSystemImpl
import dev.catbit.mosaic.core.serialization.MosaicSerializer
import dev.catbit.mosaic.test.coroutineTestCase
import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.client.request.HttpRequestData
import io.ktor.http.HttpMethod
import io.ktor.http.HttpStatusCode
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class ScreenRequestQueryParametersTest {

    private val requests = mutableListOf<HttpRequestData>()
    private val holder = NetworkParametersHolder()

    private val network = MosaicNetworkImpl(
        baseUrl = "http://host",
        httpClient = HttpClient(MockEngine { request ->
            requests.add(request)
            respond("", HttpStatusCode.NotFound)
        }),
        networkParametersHolder = holder,
        mosaicSerializer = MosaicSerializer(),
        fileSystem = MosaicFileSystemImpl()
    )

    private suspend fun getScreen(navigationQueryParameters: Map<String, Any?>?) {
        network.getScreen(
            screenId = "tileDetails",
            headers = null,
            body = null,
            httpMethod = HttpMethod.Get,
            timeouts = null,
            navigationQueryParameters = navigationQueryParameters
        )
    }

    private fun query(name: String) = requests.single().url.parameters.getAll(name)

    @Test
    fun `navigation arguments are sent as query parameters`() = coroutineTestCase {
        whenever { getScreen(mapOf("event" to "Button", "id" to 7)) }

        then {
            assertEquals("/screens/tileDetails", requests.single().url.encodedPath)
            assertEquals(listOf("Button"), query("event"))
            assertEquals(listOf("7"), query("id"))
        }
    }

    @Test
    fun `without arguments no query is sent`() = coroutineTestCase {
        whenever { getScreen(null) }

        then { assertEquals(emptyMap(), requests.single().url.parameters.entries().associate { it.key to it.value }) }
    }

    @Test
    fun `a staged parameter replaces a navigation argument with the same name`() = coroutineTestCase {
        given { holder.setQueryParameters(mapOf("event" to "Switch")) }

        whenever { getScreen(mapOf("event" to "Button", "id" to 7)) }

        then {
            assertEquals(listOf("Switch"), query("event"))
            assertEquals(listOf("7"), query("id"))
        }
    }

    @Test
    fun `staged parameters are still consumed by the request`() = coroutineTestCase {
        given { holder.setQueryParameters(mapOf("a" to "b")) }

        whenever { getScreen(mapOf("event" to "Button")) }

        then { assertNull(holder.peek().queryParameters) }
    }
}
