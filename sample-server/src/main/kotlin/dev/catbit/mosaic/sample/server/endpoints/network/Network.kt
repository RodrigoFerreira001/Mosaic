package dev.catbit.mosaic.sample.server.endpoints.network

import io.ktor.http.ContentType
import io.ktor.http.HttpStatusCode
import io.ktor.server.request.header
import io.ktor.server.request.httpMethod
import io.ktor.server.request.receiveChannel
import io.ktor.server.request.receiveText
import io.ktor.server.response.header
import io.ktor.server.response.respondBytesWriter
import io.ktor.server.response.respondText
import io.ktor.server.routing.Route
import io.ktor.server.routing.route
import io.ktor.http.HttpHeaders
import io.ktor.utils.io.readRemaining
import io.ktor.utils.io.writeFully
import kotlinx.coroutines.delay
import kotlinx.io.readByteArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put

private const val DEMO_HEADER_PREFIX = "x-demo-"
private const val PLATFORM_HEADER_PREFIX = "x-mosaic-"

/**
 * Backs the networking showroom demos. `echo` answers any method with what it received: the
 * method, the query parameters, the `x-demo-*` headers, how many `x-mosaic-*` platform headers the client stamped on it, and the body. `status/{code}` answers
 * with that HTTP status. `sample-file` streams N kilobytes in slices so a download shows
 * progress. `bad-json` answers with a JSON content type and a body that does not parse. `upload-sink` accepts a body and reports how many bytes arrived.
 */
fun Route.network() {
    route("echo") {
        handle {
            val body = call.receiveText()
            val payload = buildJsonObject {
                put("method", call.request.httpMethod.value)
                put("query", JsonObject(call.request.queryParameters.entries().associate { (key, values) ->
                    key to JsonPrimitive(values.joinToString(","))
                }))
                put("headers", JsonObject(call.request.headers.entries()
                    .filter { it.key.lowercase().startsWith(DEMO_HEADER_PREFIX) }
                    .associate { (key, values) -> key.lowercase() to JsonPrimitive(values.joinToString(",")) }))
                put("platformHeaders", call.request.headers.names().count { it.lowercase().startsWith(PLATFORM_HEADER_PREFIX) })
                put("body", body)
                put("contentType", call.request.header(HttpHeaders.ContentType) ?: "")
            }
            call.respondText(payload.toString(), ContentType.Application.Json)
        }
    }

    route("status/{code}") {
        handle {
            val code = call.parameters["code"]?.toIntOrNull()?.coerceIn(200, 599) ?: 200
            call.respondText("""{"status":$code}""", ContentType.Application.Json, HttpStatusCode.fromValue(code))
        }
    }

    route("bad-json") {
        handle {
            call.respondText("{this is not json", ContentType.Application.Json)
        }
    }

    route("sample-file") {
        handle {
            val kilobytes = (call.request.queryParameters["kb"]?.toIntOrNull() ?: 256).coerceIn(1, 8192)
            val millis = (call.request.queryParameters["ms"]?.toLongOrNull() ?: 1200L).coerceIn(0L, 10_000L)
            val slices = 10
            val total = kilobytes * 1024
            call.response.header(HttpHeaders.ContentDisposition, "attachment; filename=\"sample-$kilobytes-kb.bin\"")
            call.respondBytesWriter(ContentType.Application.OctetStream, HttpStatusCode.OK, total.toLong()) {
                val sliceSize = total / slices
                repeat(slices) { index ->
                    val size = if (index == slices - 1) total - sliceSize * (slices - 1) else sliceSize
                    writeFully(ByteArray(size) { (it % 251).toByte() })
                    flush()
                    delay(millis / slices)
                }
            }
        }
    }

    route("upload-sink") {
        handle {
            val received = call.receiveChannel().readRemaining().readByteArray().size
            val contentType = call.request.header(HttpHeaders.ContentType) ?: ""
            call.respondText(
                """{"method":"${call.request.httpMethod.value}","receivedBytes":$received,"contentType":"$contentType"}""",
                ContentType.Application.Json
            )
        }
    }
}
