package dev.catbit.mosaic.server.test

import io.ktor.client.HttpClient
import io.ktor.client.request.request
import io.ktor.client.request.setBody
import io.ktor.client.statement.bodyAsBytes
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpMethod
import io.ktor.http.content.ByteArrayContent
import io.ktor.http.takeFrom
import io.ktor.server.application.Application
import io.ktor.server.routing.RoutingRoot
import io.ktor.server.testing.TestApplication
import kotlinx.coroutines.runBlocking

private const val MATCHED_HEADER = "x-mosaic-test-route-matched"

/**
 * A server that runs the developer's Ktor application [module] in process with Ktor's
 * `TestApplication`: real routing, real plugins and real JSON, with no port opened. The application
 * starts on the first request and stops when the session closes the server.
 *
 * The request reaches the module with the host of the URL the client called as its `Host` header,
 * so routes inside `host("api.example.com") { ... }` answer only that host.
 *
 * A request is recorded as matched when Ktor's routing resolved a route for it and the answer is
 * not `404`, so a route like `screens/{screenId}` that answers `404` for an unknown id counts as
 * unmatched.
 *
 * ```kotlin
 * mosaicTest(server = ktorServer { module() }) { ... }
 * ```
 */
fun ktorServer(module: Application.() -> Unit): MosaicTestServer = KtorServer(module)

private class KtorServer(private val module: Application.() -> Unit) : MosaicTestServer {

    private var application: TestApplication? = null
    private var client: HttpClient? = null

    @Synchronized
    private fun started(): HttpClient {
        client?.let { return it }
        val app = TestApplication {
            application {
                monitor.subscribe(RoutingRoot.RoutingCallStarted) { call ->
                    call.response.headers.append(MATCHED_HEADER, "true")
                }
                module()
            }
        }
        application = app
        return app.createClient { followRedirects = false }.also { client = it }
    }

    override suspend fun handle(request: TestRequest): TestResponse {
        val response = started().request {
            method = HttpMethod.parse(request.method)
            url.takeFrom(request.path)
            request.query.forEach { (name, values) -> values.forEach { url.parameters.append(name, it) } }
            request.headers
                .filterKeys { it !in setOf(HttpHeaders.ContentType.lowercase(), HttpHeaders.ContentLength.lowercase(), HttpHeaders.Host.lowercase()) }
                .forEach { (name, values) -> values.forEach { headers.append(name, it) } }
            request.host?.let { headers[HttpHeaders.Host] = it }
            request.body?.let { body ->
                val contentType = request.header(HttpHeaders.ContentType)?.let(ContentType::parse) ?: ContentType.Application.Json
                setBody(ByteArrayContent(body, contentType))
            }
        }
        val routed = response.headers[MATCHED_HEADER] == "true"
        return TestResponse(
            status = response.status.value,
            body = response.bodyAsBytes(),
            contentType = response.headers[HttpHeaders.ContentType],
            headers = response.headers.entries()
                .filter { (name, _) -> !name.equals(MATCHED_HEADER, ignoreCase = true) && !name.equals(HttpHeaders.ContentType, ignoreCase = true) }
                .associate { (name, values) -> name to values.joinToString(",") },
            matched = routed && response.status.value != 404
        )
    }

    @Synchronized
    override fun close() {
        client?.close()
        application?.let { runBlocking { it.stop() } }
        client = null
        application = null
    }
}
