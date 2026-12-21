package dev.catbit.mosaic.server.test

/**
 * Simulated network conditions, applied by the session to every request the client sends (screens,
 * graph, version, `SendNetworkRequest`, downloads, uploads), on [VirtualClock] time only.
 *
 * A request takes [latencyMillis], plus the time its request body and its response body need at
 * [bandwidthBytesPerSecond]. The response body arrives in chunks over that time, so download
 * progress moves the way it would on a real link. When that total exceeds the request's timeout
 * (the `TimeoutsSchema` the event declared, or the client's 20 s default; `Long.MAX_VALUE`, Ktor's
 * infinite timeout, never expires, as on the real client), the request fails with
 * Ktor's `HttpRequestTimeoutException` once the timeout has passed: before reaching the server when
 * the latency and the request body alone exceed it, otherwise after the server has answered, while
 * the response body is still on its way.
 *
 * @property latencyMillis time before the server receives the request.
 * @property bandwidthBytesPerSecond transfer speed of bodies in both directions; `null` means
 * instant transfers.
 * @property offline when `true`, every request fails the way a refused connection does
 * (`java.net.ConnectException`) and never reaches the server.
 * @property failureRate share of requests, from `0.0` to `1.0`, that fail with a connection reset
 * (`java.io.IOException`) instead of reaching the server.
 * @property seed seed of the random draws behind [failureRate]: the same seed fails the same
 * requests, in the same order, every run.
 */
data class NetworkProfile(
    val latencyMillis: Long = 0,
    val bandwidthBytesPerSecond: Long? = null,
    val offline: Boolean = false,
    val failureRate: Double = 0.0,
    val seed: Long = 0
) {
    init {
        require(latencyMillis >= 0) { "latencyMillis must not be negative" }
        require(bandwidthBytesPerSecond == null || bandwidthBytesPerSecond > 0) { "bandwidthBytesPerSecond must be positive" }
        require(failureRate in 0.0..1.0) { "failureRate must be between 0.0 and 1.0" }
    }

    /** Virtual milliseconds that [bytes] take to cross the link. */
    fun transferMillis(bytes: Long): Long =
        bandwidthBytesPerSecond?.let { (bytes * 1000 + it - 1) / it } ?: 0

    companion object {
        /** No latency, instant transfers. */
        val instant = NetworkProfile()

        /** 20 ms, 6.25 MB/s (50 Mbit/s). */
        val wifi = NetworkProfile(latencyMillis = 20, bandwidthBytesPerSecond = 6_250_000)

        /** 60 ms, 1.25 MB/s (10 Mbit/s). */
        val fourG = NetworkProfile(latencyMillis = 60, bandwidthBytesPerSecond = 1_250_000)

        /** 400 ms, 93.75 kB/s (750 kbit/s). */
        val threeG = NetworkProfile(latencyMillis = 400, bandwidthBytesPerSecond = 93_750)

        /** 150 ms, 500 kB/s, a third of the requests fail; seed `0`. */
        val flaky = NetworkProfile(latencyMillis = 150, bandwidthBytesPerSecond = 500_000, failureRate = 1.0 / 3)

        /** No connection at all. */
        val offline = NetworkProfile(offline = true)
    }
}
