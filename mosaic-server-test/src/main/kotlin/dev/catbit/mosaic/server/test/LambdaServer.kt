package dev.catbit.mosaic.server.test

import dev.catbit.mosaic.core.data.responses.graph.GraphResponse
import dev.catbit.mosaic.core.data.responses.screen.ScreenResponse
import dev.catbit.mosaic.core.data.responses.version.VersionResponse
import dev.catbit.mosaic.core.serialization.MosaicSerializer

/**
 * Declares the routes of a [lambdaServer]. Every handler receives the [TestRequest] and returns a
 * value the server encodes with its [MosaicSerializer].
 */
class LambdaServerScope internal constructor() {

    internal var graph: ((TestRequest) -> GraphResponse)? = null
    internal var version: (TestRequest) -> VersionResponse = { VersionResponse(version = 1) }
    internal val screens = mutableMapOf<String, (TestRequest) -> ScreenResponse>()
    internal val routes = mutableMapOf<Triple<String, String, String?>, suspend (TestRequest) -> TestResponse>()

    /** Answers `GET /initialGraph`, typically with the `Graph(...)` DSL of `mosaic-server`. */
    fun graph(build: (TestRequest) -> GraphResponse) {
        graph = build
    }

    /** Answers `GET /version`. Without it the server answers version `1`. */
    fun version(build: (TestRequest) -> VersionResponse) {
        version = build
    }

    /** Answers `GET` and `POST /screens/[id]`, typically with the `Screen(...)` DSL of `mosaic-server`. */
    fun screen(id: String, build: (TestRequest) -> ScreenResponse) {
        screens[id] = build
    }

    /**
     * Answers [method] [path] with whatever [handle] returns, for the requests a screen's own events
     * send (`SendNetworkRequest`, downloads, uploads). [path] is matched exactly, without the query.
     * With [host] (`"cdn.example.com"`) the route answers only requests to that host; without it, it
     * answers any host. A route for the request's host wins over one without a host.
     */
    fun route(method: String, path: String, host: String? = null, handle: suspend (TestRequest) -> TestResponse) {
        routes[Triple(method.uppercase(), path, host)] = handle
    }
}

/**
 * A server answered by lambdas, for a backend that builds screens with the `mosaic-server` DSL and
 * has no Ktor application to start. `/initialGraph`, `/version` and `/screens/{id}` are encoded
 * with [serializer]; any other request needs a [LambdaServerScope.route]. A request no handler
 * matches gets a `404` and is recorded as unmatched.
 *
 * ```kotlin
 * val server = lambdaServer {
 *     graph { Graph(startEntryId = "home") { entry("home") } }
 *     screen("home") { Screen(id = "home") { SimpleText(id = "title", text = "Hello") } }
 * }
 * ```
 *
 * @param serializer serializer of the payloads; pass the one the backend uses when it registers
 * custom schemas.
 */
fun lambdaServer(
    serializer: MosaicSerializer = MosaicSerializer(),
    routes: LambdaServerScope.() -> Unit
): MosaicTestServer {
    val scope = LambdaServerScope().apply(routes)
    return LambdaServer(scope, serializer)
}

private class LambdaServer(
    private val scope: LambdaServerScope,
    private val serializer: MosaicSerializer
) : MosaicTestServer {

    override suspend fun handle(request: TestRequest): TestResponse {
        (scope.routes[Triple(request.method, request.path, request.host)] ?: scope.routes[Triple(request.method, request.path, null)])
            ?.let { return it(request) }
        val graph = scope.graph
        return when {
            request.path == "/initialGraph" && request.method == "GET" && graph != null ->
                encode(GraphResponse.serializer(), graph(request))

            request.path == "/version" && request.method == "GET" ->
                encode(VersionResponse.serializer(), scope.version(request))

            request.path.startsWith("/screens/") && request.method in setOf("GET", "POST") -> {
                val screen = scope.screens[request.path.removePrefix("/screens/")] ?: return TestResponse.unmatched(request)
                encode(ScreenResponse.serializer(), screen(request))
            }

            else -> TestResponse.unmatched(request)
        }
    }

    private fun <T> encode(strategy: kotlinx.serialization.KSerializer<T>, value: T) =
        TestResponse.json(serializer.json.encodeToString(strategy, value))
}
