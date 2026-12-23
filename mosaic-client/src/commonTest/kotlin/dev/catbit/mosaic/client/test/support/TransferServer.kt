package dev.catbit.mosaic.client.test.support

import io.ktor.client.engine.mock.respond
import io.ktor.client.plugins.HttpTimeoutCapability
import io.ktor.client.request.HttpRequestData
import io.ktor.http.content.OutgoingContent
import io.ktor.http.headers
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.utils.io.ByteChannel
import io.ktor.utils.io.readRemaining
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import kotlinx.io.readByteArray
import org.koin.core.module.Module

/** A download or upload as it reached the server. */
data class Transfer(val method: String, val url: String, val headers: Map<String, String>, val body: String?, val timeoutMillis: Long?)

/**
 * The server side of downloads and uploads. [module] puts it in the graph; by default it answers an
 * empty `200`. Use the one [transferServer] gives, which also covers the browser's own transport.
 */
interface TransferServer {
    val transfers: List<Transfer>
    val module: Module

    fun respond(status: Int = 200, contentType: String? = null, body: ByteArray = ByteArray(0))

    /** Leaves every transfer from now on without an answer. */
    fun hold()

    suspend fun awaitTransfer()

    /** Gives the platform its own transport back. */
    fun close()
}

/**
 * The [TransferServer] for the platform's transport: Ktor's, except on the web, where downloads and
 * uploads go through `XMLHttpRequest`.
 */
expect fun transferServer(): TransferServer

class KtorTransferServer : TransferServer {
    private val received = MutableStateFlow(emptyList<Transfer>())
    private val server = FakeServer()

    override val transfers get() = received.value
    override val module = server.module

    init {
        respond()
    }

    override fun respond(status: Int, contentType: String?, body: ByteArray) {
        server.answer = { request ->
            val transfer = request.toTransfer()
            received.value += transfer
            respond(body, HttpStatusCode.fromValue(status), headers {
                contentType?.let { append(HttpHeaders.ContentType, it) }
                append(HttpHeaders.ContentLength, body.size.toString())
            })
        }
    }

    override fun hold() {
        server.answer = { request ->
            received.value += request.toTransfer()
            awaitCancellation()
        }
    }

    override suspend fun awaitTransfer() {
        received.first { it.isNotEmpty() }
    }

    override fun close() = Unit
}

private suspend fun HttpRequestData.toTransfer() = Transfer(
    method = method.value,
    url = url.toString(),
    headers = headers.entries().associate { it.key to it.value.first() } +
        listOfNotNull(body.contentType?.let { HttpHeaders.ContentType to it.toString() }),
    body = bodyText ?: body.streamed(),
    timeoutMillis = getCapabilityOrNull(HttpTimeoutCapability)?.requestTimeoutMillis
)

private suspend fun OutgoingContent.streamed(): String? = when (this) {
    is OutgoingContent.ReadChannelContent -> readFrom().readRemaining().readByteArray().decodeToString()
    is OutgoingContent.WriteChannelContent -> coroutineScope {
        val channel = ByteChannel()
        launch {
            writeTo(channel)
            channel.flushAndClose()
        }
        channel.readRemaining().readByteArray().decodeToString()
    }
    else -> null
}
