package dev.catbit.mosaic.server.builder.event.builders.screen

import dev.catbit.mosaic.core.data.schemas.event.events.screen.RefreshScreenEventSchema
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTrigger
import dev.catbit.mosaic.core.data.schemas.network.HttpMethod
import dev.catbit.mosaic.core.data.schemas.network.TimeoutsSchema
import dev.catbit.mosaic.core.extensions.randomId
import dev.catbit.mosaic.core.serialization.serializers.AnySerializable
import dev.catbit.mosaic.server.builder.event.EventSchemaBuilder
import dev.catbit.mosaic.server.builder.event.EventSchemaBuilderScope
import dev.catbit.mosaic.server.builder.event.builders.networking.httpGet
import dev.catbit.mosaic.server.builder.event.builders.networking.timeout

internal class RefreshScreenEventBuilder(
    private val id: String,
    private val trigger: EventTrigger,
    private val events: EventSchemaBuilderScope.() -> Unit = {},
    private val method: HttpMethod,
    private val body: AnySerializable?,
    private val headers: Map<String, String>?,
    private val timeouts: TimeoutsSchema?,
    private val sendNavigationData: Boolean,
    private val navigationDataKeys: List<String>?,
) : EventSchemaBuilder<RefreshScreenEventSchema>() {

    override fun build() = RefreshScreenEventSchema(
        id = id,
        trigger = trigger,
        events = EventSchemaBuilderScope().apply(events).build(),
        method = method,
        body = body,
        headers = headers,
        timeouts = timeouts,
        sendNavigationData = sendNavigationData,
        navigationDataKeys = navigationDataKeys,
    )
}

/**
 * Refetches the screen this event lives in and applies the result to it directly — the screen
 * moves to its initial (loading) state, then to success with the new content or to its failure
 * state, unlike `GetScreen`, which needs a separate event to install what came back. The request
 * targets the screen's own id, shaped by [method], [body], [headers] and [timeouts]; the screen's navigation arguments are sent as query parameters too (see [sendNavigationData]). Does
 * not consume `incomingData`. Dispatches `onSuccess` (carrying the fetched `ScreenModel`) when the
 * screen was fetched and applied; `onNetworkFailure(status)` (carrying the failure) when the
 * request failed with an HTTP status and a child event is wired to that exact status; `onFailure`
 * (carrying the `Throwable`, logged) for every other failure and for HTTP failures with no
 * status-specific event declared — only one of the latter two fires per failure, and the screen
 * is left in its failure state either way.
 *
 * @param id Unique identifier of this event. Defaults to a random id.
 * @param trigger Trigger that fires this event, built via `EventTriggers`.
 * @param events Child events chained after this one, wired to its triggers (`onSuccess`, `onNetworkFailure`, `onFailure`).
 * @param method HTTP method used for the request, built with [httpGet], [httpPost], [httpPut], [httpDelete], [httpPatch] etc. Defaults to GET.
 * @param body Request body. Defaults to none.
 * @param headers Request headers. Defaults to none.
 * @param timeouts Request, connect and socket timeout overrides, built with [timeout]. Defaults to none (client defaults).
 * @param sendNavigationData Whether the arguments the screen was opened with are sent as query parameters of the request (strings, booleans and numbers only). Defaults to `true`.
 * @param navigationDataKeys When set, only these navigation argument keys are sent. Defaults to none (every argument is sent).
 */
fun EventSchemaBuilderScope.RefreshScreen(
    id: String = randomId(),
    trigger: EventTrigger,
    events: EventSchemaBuilderScope.() -> Unit = {},
    method: HttpMethod = httpGet(),
    body: AnySerializable? = null,
    headers: Map<String, String>? = null,
    timeouts: TimeoutsSchema? = null,
    sendNavigationData: Boolean = true,
    navigationDataKeys: List<String>? = null,
) {
    addBuilder(
        RefreshScreenEventBuilder(
            id = id,
            trigger = trigger,
            events = events,
            method = method,
            body = body,
            headers = headers,
            timeouts = timeouts,
            sendNavigationData = sendNavigationData,
            navigationDataKeys = navigationDataKeys,
        )
    )
}
