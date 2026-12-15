package dev.catbit.mosaic.client.data.data_sources.network

import dev.catbit.mosaic.client.data.data_sources.file_system.MosaicFileSystemImpl
import dev.catbit.mosaic.client.exceptions.MissingRequestUrlException
import dev.catbit.mosaic.core.serialization.MosaicSerializer
import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.client.request.HttpRequestData
import io.ktor.http.HttpMethod
import io.ktor.http.HttpStatusCode
import kotlinx.coroutines.runBlocking
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertNull
import kotlin.test.assertTrue

class StagedRequestUrlTest {

    private val requests = mutableListOf<HttpRequestData>()
    private val holder = NetworkParametersHolder()

    private val network = MosaicNetworkImpl(
        baseUrl = "http://host",
        httpClient = HttpClient(MockEngine { request ->
            requests.add(request)
            respond("ok", HttpStatusCode.OK)
        }),
        networkParametersHolder = holder,
        mosaicSerializer = MosaicSerializer(),
        fileSystem = MosaicFileSystemImpl()
    )

    private suspend fun send(url: String?) = network.sendHttpRequest(
        url = url,
        headers = null,
        body = null,
        httpMethod = HttpMethod.Get
    )

    private suspend fun downloadToMemory(url: String?): Throwable? {
        var failure: Throwable? = null
        network.downloadFileToMemory(
            url = url,
            body = null,
            httpMethod = HttpMethod.Get,
            onDownloadFailure = { failure = it }
        )
        return failure
    }

    private suspend fun downloadToDisk(url: String?): Throwable? {
        var failure: Throwable? = null
        network.downloadFileToDisk(
            url = url,
            body = null,
            httpMethod = HttpMethod.Get,
            targetFileName = "staged_url_test.bin",
            onDownloadFailure = { failure = it }
        )
        return failure
    }

    private suspend fun downloadFile(url: String?): Throwable? {
        var failure: Throwable? = null
        network.downloadFile(
            url = url,
            body = null,
            httpMethod = HttpMethod.Get,
            targetFileName = "staged_url_test.bin",
            onDownloadFailure = { failure = it }
        )
        return failure
    }

    @Test
    fun `a request without url goes to the staged url`() = runBlocking {
        holder.setUrl("http://staged/path")

        assertTrue(send(null).isSuccess)

        assertEquals("staged", requests.single().url.host)
        assertEquals("/path", requests.single().url.encodedPath)
    }

    @Test
    fun `a url on the request wins over the staged one`() = runBlocking {
        holder.setUrl("http://staged/path")

        send("http://own/path")

        assertEquals("own", requests.single().url.host)
    }

    @Test
    fun `a request without url and nothing staged fails without being sent`() = runBlocking {
        val result = send(null)

        assertIs<MissingRequestUrlException>(result.exceptionOrNull())
        assertTrue(requests.isEmpty())
    }

    @Test
    fun `the staged url is consumed by the request that used it`() = runBlocking {
        holder.setUrl("http://staged/path")

        send(null)

        assertNull(holder.peek().url)
        assertIs<MissingRequestUrlException>(send(null).exceptionOrNull())
        Unit
    }

    @Test
    fun `a request with its own url still clears the staged url`() = runBlocking {
        holder.setUrl("http://staged/path")

        send("http://own/path")

        assertNull(holder.peek().url)
        Unit
    }

    @Test
    fun `a download to memory without url uses the staged url`() = runBlocking {
        holder.setUrl("http://staged/file")

        assertNull(downloadToMemory(null))

        assertEquals("staged", requests.single().url.host)
    }

    @Test
    fun `downloads without url and nothing staged report the failure`() = runBlocking {
        assertIs<MissingRequestUrlException>(downloadToMemory(null))
        assertIs<MissingRequestUrlException>(downloadToDisk(null))
        assertIs<MissingRequestUrlException>(downloadFile(null))
        assertTrue(requests.isEmpty())
    }
}
