package dev.catbit.mosaic.client.test.support

import coil3.ImageLoader
import coil3.SingletonImageLoader
import coil3.annotation.DelicateCoilApi
import coil3.network.ktor3.KtorNetworkFetcherFactory
import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.respond
import io.ktor.http.HttpStatusCode
import kotlinx.coroutines.awaitCancellation

/** The server Coil loads its urls from. Each path answers what [images] has for it, and `404` when it has nothing. */
class ImageServer {
    private val server = FakeServer()

    val images = mutableMapOf<String, ByteArray>()

    /** The urls asked for, in order. */
    val requested get() = server.requests.map { it.url.toString() }

    init {
        server.answer = { request -> images[request.url.encodedPath]?.let { respond(it) } ?: respond("", HttpStatusCode.NotFound) }
    }

    /** Leaves every request from now on without an answer. */
    fun hold() {
        server.answer = { awaitCancellation() }
    }

    /** Runs [block] with the app's Coil loader, without what it cached before, asking this server. */
    @OptIn(DelicateCoilApi::class)
    suspend fun use(block: suspend (ImageServer) -> Unit) {
        SingletonImageLoader.reset()
        SingletonImageLoader.setSafe { context ->
            ImageLoader.Builder(context)
                .components { add(KtorNetworkFetcherFactory(HttpClient(server.engine))) }
                .diskCache(null)
                .build()
        }
        try {
            block(this)
        } finally {
            SingletonImageLoader.reset()
        }
    }
}
