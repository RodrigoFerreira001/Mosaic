package dev.catbit.mosaic.server.builder.event.builders.networking

import dev.catbit.mosaic.core.data.schemas.event.events.networking.SendNetworkRequestEventSchema
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTrigger
import dev.catbit.mosaic.core.data.schemas.network.HttpMethod
import dev.catbit.mosaic.core.data.schemas.network.TimeoutsSchema
import dev.catbit.mosaic.core.extensions.randomId
import dev.catbit.mosaic.core.serialization.serializers.AnySerializable
import dev.catbit.mosaic.server.builder.event.EventSchemaBuilder
import dev.catbit.mosaic.server.builder.event.EventSchemaBuilderScope

internal class SendNetworkRequestEventBuilder(
    private val id: String,
    private val trigger: EventTrigger,
    private val events: EventSchemaBuilderScope.() -> Unit = {},
    private val url: String?,
    private val method: HttpMethod,
    private val body: AnySerializable?,
    private val headers: Map<String, String>?,
    private val timeouts: TimeoutsSchema?,
) : EventSchemaBuilder<SendNetworkRequestEventSchema>() {

    override fun build() = SendNetworkRequestEventSchema(
        id = id,
        trigger = trigger,
        events = EventSchemaBuilderScope().apply(events).build(),
        url = url,
        method = method,
        body = body,
        headers = headers,
        timeouts = timeouts,
    )
}

/**
 * Sends an HTTP request to [url] with [method], [headers], [body] and an optional
 * [timeouts], and emits the response downstream — the general-purpose way to talk to a
 * backend from inside an event chain. A JSON response is parsed into plain maps, lists and
 * primitives (a JSON body that fails to parse yields `null`); anything else is passed through as
 * a raw `ByteArray`. Does not consume `incomingData`. Dispatches `onStart` before the request is
 * sent; `onNetworkResponse(status)`/`onNetworkFailure(status)` (carrying the parsed body) when a
 * child event is wired to that exact HTTP status — the former for 2xx, the latter for the rest;
 * `onSuccess` (carrying the parsed body) when the response is 2xx and no status-specific event
 * was declared; `onFailure` (carrying the parsed body, or the `Throwable` on transport failures
 * like timeout/no connectivity — logged) when the response isn't 2xx and no status-specific event
 * was declared. Exactly one outcome trigger fires per response.
 *
 * @param id Unique identifier of this event. Defaults to a random id.
 * @param trigger Trigger that fires this event, built via `EventTriggers`.
 * @param events Child events chained after this one, wired to its triggers (`onStart`, `onNetworkResponse`, `onNetworkFailure`, `onSuccess`, `onFailure`).
 * @param url URL requested. Defaults to none: the URL staged by `SetIncomingDataToNetworkParamsHolderUrl` is used instead, and with neither the event fails with a `MissingRequestUrlException`.
 * @param method HTTP method used for the request, built with [httpGet], [httpPost], [httpPut], [httpDelete], [httpPatch] etc.
 * @param body Request body. Defaults to none.
 * @param headers Request headers. Defaults to none.
 * @param timeouts Request, connect and socket timeout overrides, built with [timeout]. Defaults to none (client defaults).
 */
fun EventSchemaBuilderScope.SendNetworkRequest(
    id: String = randomId(),
    trigger: EventTrigger,
    events: EventSchemaBuilderScope.() -> Unit = {},
    url: String? = null,
    method: HttpMethod,
    body: AnySerializable? = null,
    headers: Map<String, String>? = null,
    timeouts: TimeoutsSchema? = null,
) {
    addBuilder(
        SendNetworkRequestEventBuilder(
            id = id,
            trigger = trigger,
            events = events,
            url = url,
            method = method,
            body = body,
            headers = headers,
            timeouts = timeouts,
        )
    )
}
