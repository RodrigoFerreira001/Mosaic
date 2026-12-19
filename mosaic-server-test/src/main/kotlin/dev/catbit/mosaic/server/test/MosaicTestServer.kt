package dev.catbit.mosaic.server.test

/**
 * One request the client sent, as the server sees it: the path relative to the client's base URL
 * (`/initialGraph`, `/screens/home`), the query parameters, the headers (including every
 * `x-mosaic-*` header) and the raw body.
 *
 * @property method HTTP method, upper case (`GET`, `POST`…).
 * @property path path of the request, always starting with `/`.
 * @property host host of the URL the client called (`api.example.com`); `null` only for a request
 * built by hand without one.
 * @property query query parameters, each with every value it was sent with.
 * @property headers request headers, each with every value it was sent with; names are lower case.
 * @property body raw body, `null` when the request had none.
 */
class TestRequest(
    val method: String,
    val path: String,
    val query: Map<String, List<String>>,
    val headers: Map<String, List<String>>,
    val body: ByteArray?,
    val host: String? = null
) {
    /** The body decoded as UTF-8 text, `null` when the request had none. */
    val bodyText: String? get() = body?.decodeToString()

    /** First value of the header [name] (case-insensitive), `null` when absent. */
    fun header(name: String): String? = headers[name.lowercase()]?.firstOrNull()

    /** First value of the query parameter [name], `null` when absent. */
    fun queryParameter(name: String): String? = query[name]?.firstOrNull()
}

/**
 * What a [MosaicTestServer] answers to a [TestRequest].
 *
 * @property status HTTP status code.
 * @property body raw body.
 * @property contentType value of the `Content-Type` header, `null` for none.
 * @property headers extra response headers.
 * @property matched whether the server had a handler for the request; a request nobody handles is
 * answered with `404` and `matched = false`, and the session records it as unmatched.
 */
class TestResponse(
    val status: Int,
    val body: ByteArray,
    val contentType: String? = "application/json",
    val headers: Map<String, String> = emptyMap(),
    val matched: Boolean = true
) {
    companion object {
        /** A `200` JSON response with [json] as its body. */
        fun json(json: String, status: Int = 200) = TestResponse(status = status, body = json.encodeToByteArray())

        /** The `404` a server answers for a request it has no handler for. */
        fun unmatched(request: TestRequest) = TestResponse(
            status = 404,
            body = "No handler for ${request.method} ${request.path}".encodeToByteArray(),
            contentType = "text/plain",
            matched = false
        )
    }
}

/**
 * The backend a test session talks to. The session's client sends every HTTP request it makes
 * (initial graph, version, screens, `SendNetworkRequest`, downloads, uploads) to [handle] as
 * plain bytes, so screens go through real JSON encoding and decoding on both sides.
 *
 * Two implementations come with the module: [ktorServer], which runs the developer's own Ktor
 * application module, and [lambdaServer], which answers from DSL lambdas. A session closes its
 * server when it ends.
 */
interface MosaicTestServer : AutoCloseable {

    /** Answers [request]. Called from the client's IO threads, possibly concurrently. */
    suspend fun handle(request: TestRequest): TestResponse

    /** Releases what the server started. A closed server may be started again by the next [handle]. */
    override fun close() = Unit
}
