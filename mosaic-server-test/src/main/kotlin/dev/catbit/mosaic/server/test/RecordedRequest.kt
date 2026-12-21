package dev.catbit.mosaic.server.test

import kotlin.test.fail

/**
 * One request the client sent during a session, in the order it was sent, with what happened to it.
 *
 * @property index position in the session's request log, from 0.
 * @property method HTTP method, upper case.
 * @property host host of the URL the client called (`api.example.com`), so two services that share
 * a path are told apart.
 * @property path path relative to the client's base URL, starting with `/`.
 * @property query query parameters.
 * @property headers request headers as the server received them, names in lower case; the
 * `x-mosaic-*` headers carry the session's [DeviceProfile].
 * @property body raw request body, `null` when none.
 * @property sentAt virtual time the client sent it.
 * @property status HTTP status the client received, `null` while pending or when it failed before an
 * answer.
 * @property matched whether the server had a handler for it; `false` for an unmatched route and for a
 * request that never reached the server.
 * @property failure why the request failed before reaching the server or before its answer arrived
 * (offline, simulated failure, timeout, no connectivity), `null` otherwise.
 * @property finishedAt virtual time the request ended, `null` while pending.
 */
class RecordedRequest internal constructor(
    val index: Int,
    val method: String,
    val host: String,
    val path: String,
    val query: Map<String, List<String>>,
    val headers: Map<String, List<String>>,
    val body: ByteArray?,
    val sentAt: Long
) {
    @Volatile var status: Int? = null
        internal set

    @Volatile var matched: Boolean = false
        internal set

    @Volatile var failure: String? = null
        internal set

    @Volatile var finishedAt: Long? = null
        internal set

    /** Whether the request has not ended yet. */
    val pending: Boolean get() = finishedAt == null

    /** The body decoded as UTF-8 text. */
    val bodyText: String? get() = body?.decodeToString()

    /** First value of the header [name] (case-insensitive). */
    fun header(name: String): String? = headers[name.lowercase()]?.firstOrNull()

    /** First value of the query parameter [name]. */
    fun queryParameter(name: String): String? = query[name]?.firstOrNull()

    /** Fails unless the header [name] has [value]. */
    fun assertHeader(name: String, value: String) {
        val actual = header(name)
        if (actual != value) fail("Request #$index $method $path: header '$name' expected '$value' but was ${if (actual == null) "absent" else "'$actual'"}")
    }

    /**
     * Fails unless every standard `x-mosaic-*` header is present and the ones given match: the
     * platform name, the device, the app version and the locale. A `null` argument skips that check;
     * the app version is not a standard header, since the client sends it only when the app has one.
     */
    fun assertMosaicHeaders(
        platformName: String? = null,
        deviceName: String? = null,
        appVersion: String? = null,
        locale: String? = null
    ) {
        val missing = STANDARD_HEADERS.filter { header(it) == null }
        if (missing.isNotEmpty()) fail("Request #$index $method $path is missing the headers $missing")
        platformName?.let { assertHeader("x-mosaic-platform-name", it) }
        deviceName?.let { assertHeader("x-mosaic-device", it) }
        appVersion?.let { assertHeader("x-mosaic-app-version", it) }
        locale?.let { assertHeader("x-mosaic-locale", it) }
    }

    override fun toString() = buildString {
        append("#$index $method $path")
        if (query.isNotEmpty()) append(query.entries.joinToString("&", prefix = "?") { (k, v) -> v.joinToString("&") { "$k=$it" } })
        append(" -> ")
        append(
            when {
                failure != null -> "failed: $failure"
                status != null -> "$status${if (!matched) " (unmatched)" else ""}"
                else -> "pending"
            }
        )
    }

    internal companion object {
        val STANDARD_HEADERS = listOf(
            "x-mosaic-platform-name", "x-mosaic-device", "x-mosaic-os-version", "x-mosaic-extra-info",
            "x-mosaic-screen-size", "x-mosaic-screen-density", "x-mosaic-locale", "x-mosaic-timezone",
            "x-mosaic-dark-mode"
        )
    }
}

/** The requests of a session, in the order the client sent them. */
class RequestLog internal constructor() {

    private val requests = mutableListOf<RecordedRequest>()

    internal fun add(build: (index: Int) -> RecordedRequest): RecordedRequest =
        synchronized(requests) { build(requests.size).also { requests += it } }

    /** Every request so far, oldest first. */
    val all: List<RecordedRequest> get() = synchronized(requests) { requests.toList() }

    /** The requests to [path] (exact match, without the query), oldest first. */
    fun to(path: String): List<RecordedRequest> = all.filter { it.path == path }

    /** The requests to the screen [screenId] (`/screens/<id>`). */
    fun toScreen(screenId: String): List<RecordedRequest> = to("/screens/$screenId")

    /** The requests the server had no handler for, or that never reached it. */
    val unmatched: List<RecordedRequest> get() = all.filter { !it.pending && !it.matched }

    /** Fails unless [path] was requested, exactly [times] times when given; returns the last one. */
    fun assertRequested(path: String, times: Int? = null): RecordedRequest {
        val hits = to(path)
        if (hits.isEmpty()) fail("No request to $path. Requests sent:\n${describe()}")
        if (times != null && hits.size != times) fail("Expected $times requests to $path but found ${hits.size}. Requests sent:\n${describe()}")
        return hits.last()
    }

    /** Fails if [path] was requested. */
    fun assertNotRequested(path: String) {
        if (to(path).isNotEmpty()) fail("Expected no request to $path. Requests sent:\n${describe()}")
    }

    /** One line per request, for failure messages. */
    fun describe(): String = all.joinToString("\n") { "  $it" }.ifEmpty { "  (none)" }
}
