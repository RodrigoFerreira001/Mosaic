package dev.catbit.mosaic.client.test.support

import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.MockRequestHandleScope
import io.ktor.client.engine.mock.respond
import io.ktor.client.request.HttpRequestData
import io.ktor.client.request.HttpResponseData
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.content.OutgoingContent
import io.ktor.http.content.TextContent
import io.ktor.http.headersOf
import org.koin.core.module.Module
import org.koin.dsl.module

/**
 * The server side of the network boundary: every request the client sends is kept in [requests]
 * and answered by [answer] (an empty `200` by default). [module] puts its client in the graph, under
 * the real configuration `MosaicModules` adds to it.
 */
class FakeServer {
    val requests = mutableListOf<HttpRequestData>()

    var answer: suspend MockRequestHandleScope.(HttpRequestData) -> HttpResponseData = { respond("") }

    val engine = MockEngine { request ->
        requests += request
        answer(request)
    }

    val module: Module = module { single<HttpClient> { HttpClient(engine) } }

    fun json(body: String, status: HttpStatusCode = HttpStatusCode.OK) {
        answer = {
            respond(body, status, headersOf(HttpHeaders.ContentType, ContentType.Application.Json.toString()))
        }
    }
}

val HttpRequestData.bodyText: String?
    get() = when (val content = body) {
        is TextContent -> content.text
        is OutgoingContent.ByteArrayContent -> content.bytes().decodeToString()
        else -> null
    }
