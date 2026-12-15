package dev.catbit.mosaic.sample.server.endpoints.slow

import io.ktor.http.ContentType
import io.ktor.server.response.respondText
import io.ktor.server.routing.Route
import io.ktor.server.routing.get
import kotlinx.coroutines.delay

/**
 * Backs the event orchestration showroom demos: `slow-response?ms=N` answers a small JSON object
 * after N milliseconds (default 3000, capped at 10000), long enough for a cancellation to land
 * while the request is still in flight.
 */
fun Route.slowResponse() {
    get("slow-response") {
        val millis = (call.request.queryParameters["ms"]?.toLongOrNull() ?: 3000L).coerceIn(0L, 10_000L)
        delay(millis)
        call.respondText("""{"waited":$millis}""", ContentType.Application.Json)
    }
}
