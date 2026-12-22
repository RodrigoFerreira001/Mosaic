package dev.catbit.mosaic.client.data.data_sources.network

import dev.catbit.mosaic.core.data.schemas.network.TimeoutsSchema

/**
 * `XMLHttpRequest.timeout` value for [TimeoutsSchema] on this target. XHR only has a whole-request
 * timeout, so only [TimeoutsSchema.requestTimeoutMillis] applies — the connect and socket values
 * are ignored, like Ktor's Js engine does. Without a request timeout of its own, the request gets
 * the same default as every other Mosaic request ([DefaultRequestTimeoutMillis]); `0` means no
 * timeout.
 */
internal fun TimeoutsSchema?.toXhrTimeoutMillis(): Int =
    (this?.requestTimeoutMillis ?: DefaultRequestTimeoutMillis).coerceIn(0, Int.MAX_VALUE.toLong()).toInt()
