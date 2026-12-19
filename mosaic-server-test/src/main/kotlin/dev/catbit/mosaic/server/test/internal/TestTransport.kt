package dev.catbit.mosaic.server.test.internal

import dev.catbit.mosaic.server.test.DeviceProfile
import dev.catbit.mosaic.server.test.MosaicTestServer
import dev.catbit.mosaic.server.test.NetworkProfile
import dev.catbit.mosaic.server.test.RecordedRequest
import dev.catbit.mosaic.server.test.RequestLog
import dev.catbit.mosaic.server.test.TestRequest
import dev.catbit.mosaic.server.test.TestResponse
import dev.catbit.mosaic.server.test.VirtualClock
import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.MockRequestHandleScope
import io.ktor.client.request.HttpResponseData
import io.ktor.client.engine.mock.respond
import io.ktor.client.engine.mock.toByteArray
import io.ktor.client.plugins.HttpRequestTimeoutException
import io.ktor.client.plugins.HttpTimeoutCapability
import io.ktor.client.request.HttpRequestData
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.headersOf
import io.ktor.utils.io.ByteReadChannel
import io.ktor.utils.io.writeFully
import io.ktor.utils.io.writer
import java.io.IOException
import java.net.ConnectException
import java.time.Instant
import java.time.ZoneId
import java.util.concurrent.atomic.AtomicInteger
import kotlin.random.Random
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.CompletableDeferred

internal const val TEST_BASE_URL = "http://mosaic.test"

private const val DEFAULT_TIMEOUT_MILLIS = 20_000L
private const val MIN_CHUNK_BYTES = 8 * 1024
private const val MAX_CHUNKS = 20

internal class TestTransport(
    private val server: MosaicTestServer,
    private val clock: VirtualClock,
    initialNetwork: NetworkProfile,
    initialDevice: DeviceProfile,
    private val activity: ActivityTracker
) {
    val log = RequestLog()

    @Volatile var network: NetworkProfile = initialNetwork
        set(value) {
            field = value
            random = Random(value.seed)
        }

    @Volatile var device: DeviceProfile = initialDevice
    @Volatile var connectivity: Boolean = true

    private var random = Random(initialNetwork.seed)
    private val bodyScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    private val gate = CompletableDeferred<Unit>()
    private var beforeFirstRequest: (suspend () -> Unit)? = null
    private val firstRequestSeen = AtomicInteger(0)

    /** Runs [block] once, before the first request is answered; other requests wait for it. */
    fun beforeFirstRequest(block: suspend () -> Unit) {
        beforeFirstRequest = block
    }

    val client: HttpClient = HttpClient(MockEngine { request -> answer(request) })

    private suspend fun MockRequestHandleScope.answer(request: HttpRequestData): HttpResponseData {
        if (firstRequestSeen.getAndIncrement() == 0) {
            try {
                beforeFirstRequest?.invoke()
            } finally {
                gate.complete(Unit)
            }
        } else {
            gate.await()
        }

        val profile = network
        val body = request.body.toByteArray().takeIf { it.isNotEmpty() }
        val headers = rewrittenHeaders(request)
        val recorded = log.add { index ->
            RecordedRequest(
                index = index,
                method = request.method.value,
                host = request.url.host,
                path = request.url.encodedPath.ifEmpty { "/" },
                query = request.url.parameters.entries().associate { it.key to it.value },
                headers = headers,
                body = body,
                sentAt = clock.now
            )
        }
        activity.changed()

        val timeout = request.getCapabilityOrNull(HttpTimeoutCapability)?.requestTimeoutMillis
            ?.takeIf { it > 0 && it != Long.MAX_VALUE } ?: DEFAULT_TIMEOUT_MILLIS

        var elapsed = 0L
        suspend fun waitFor(millis: Long) {
            elapsed += millis
            clock.delayUntil(recorded.sentAt + elapsed)
        }

        fun fail(error: Throwable): Nothing {
            recorded.failure = error.message
            recorded.finishedAt = recorded.sentAt + elapsed
            activity.changed()
            throw error
        }

        if (!connectivity) fail(ConnectException("Connection refused: the device has no connectivity (simulated)"))
        if (profile.offline) fail(ConnectException("Connection refused: the network is offline (simulated)"))
        val failsNow = synchronized(this) { profile.failureRate > 0 && random.nextDouble() < profile.failureRate }

        val upstream = profile.latencyMillis + profile.transferMillis(body?.size?.toLong() ?: 0)
        if (upstream > timeout) {
            waitFor(timeout)
            fail(HttpRequestTimeoutException(request.url.toString(), timeout))
        }
        waitFor(upstream)
        if (failsNow) fail(IOException("Connection reset: simulated network failure"))

        val response = activity.busy {
            server.handle(
                TestRequest(
                    method = recorded.method,
                    path = recorded.path,
                    query = recorded.query,
                    headers = headers,
                    body = body,
                    host = recorded.host
                )
            )
        }

        val download = profile.transferMillis(response.body.size.toLong())
        if (upstream + download > timeout) {
            waitFor(timeout - upstream)
            fail(HttpRequestTimeoutException(request.url.toString(), timeout))
        }

        recorded.status = response.status
        recorded.matched = response.matched
        activity.changed()

        return respond(
            content = bodyChannel(response, profile, startAt = recorded.sentAt + elapsed) {
                recorded.finishedAt = recorded.sentAt + elapsed + download
                activity.changed()
            },
            status = HttpStatusCode.fromValue(response.status),
            headers = headersOf(
                *(response.headers.map { (name, value) -> name to listOf(value) } +
                    listOfNotNull(response.contentType?.let { HttpHeaders.ContentType to listOf(it) }) +
                    listOf(HttpHeaders.ContentLength to listOf(response.body.size.toString()))).toTypedArray()
            )
        )
    }

    private fun bodyChannel(response: TestResponse, profile: NetworkProfile, startAt: Long, onDone: () -> Unit): ByteReadChannel {
        if (profile.bandwidthBytesPerSecond == null || response.body.isEmpty()) {
            onDone()
            return ByteReadChannel(response.body)
        }
        return bodyScope.writer {
            try {
                val body = response.body
                val chunkBytes = maxOf(MIN_CHUNK_BYTES, (body.size + MAX_CHUNKS - 1) / MAX_CHUNKS)
                for (start in body.indices step chunkBytes) {
                    val end = minOf(start + chunkBytes, body.size)
                    clock.delayUntil(startAt + profile.transferMillis(end.toLong()))
                    channel.writeFully(body, start, end)
                    channel.flush()
                }
            } finally {
                onDone()
            }
        }.channel
    }

    private fun rewrittenHeaders(request: HttpRequestData): Map<String, List<String>> {
        val profile = device
        val replaced = mapOf(
            "x-mosaic-platform-name" to profile.platformName,
            "x-mosaic-device" to profile.deviceName,
            "x-mosaic-screen-size" to "${profile.widthPx}x${profile.heightPx}",
            "x-mosaic-screen-density" to profile.density.toDouble().toString(),
            "x-mosaic-locale" to profile.locale,
            "x-mosaic-dark-mode" to profile.darkMode.toString()
        ) + listOfNotNull(
            profile.osVersion?.let { "x-mosaic-os-version" to it },
            profile.timezone?.let { id ->
                val zone = ZoneId.of(id)
                "x-mosaic-timezone" to "${zone.rules.getOffset(Instant.now())}|${zone.id}"
            },
            profile.extraInfo?.let { info -> "x-mosaic-extra-info" to info.map { it.key to it.value }.joinToString() }
        )
        val headers = request.headers.entries().associate { it.key.lowercase() to it.value }.toMutableMap()
        replaced.forEach { (name, value) -> headers[name] = listOf(value) }
        request.body.contentType?.let { headers.putIfAbsent(HttpHeaders.ContentType.lowercase(), listOf(it.toString())) }
        return headers
    }

    fun close() {
        bodyScope.cancel()
        client.close()
    }
}
