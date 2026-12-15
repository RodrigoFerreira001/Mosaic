package dev.catbit.mosaic.server.builder.event.builders.networking

import dev.catbit.mosaic.core.data.schemas.event.events.networking.DownloadFileToDiskEventSchema
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTrigger
import dev.catbit.mosaic.core.data.schemas.network.HttpMethod
import dev.catbit.mosaic.core.data.schemas.network.TimeoutsSchema
import dev.catbit.mosaic.core.extensions.randomId
import dev.catbit.mosaic.core.serialization.serializers.AnySerializable
import dev.catbit.mosaic.server.builder.event.EventSchemaBuilder
import dev.catbit.mosaic.server.builder.event.EventSchemaBuilderScope

internal class DownloadFileToDiskEventBuilder(
    private val id: String,
    private val trigger: EventTrigger,
    private val events: EventSchemaBuilderScope.() -> Unit = {},
    private val url: String?,
    private val method: HttpMethod,
    private val body: AnySerializable?,
    private val headers: Map<String, String>?,
    private val targetFileName: String,
    private val timeouts: TimeoutsSchema?,
) : EventSchemaBuilder<DownloadFileToDiskEventSchema>() {

    override fun build() = DownloadFileToDiskEventSchema(
        id = id,
        trigger = trigger,
        events = EventSchemaBuilderScope().apply(events).build(),
        url = url,
        method = method,
        body = body,
        headers = headers,
        targetFileName = targetFileName,
        timeouts = timeouts,
    )
}

/**
 * Downloads [url] into the client's own file storage under [targetFileName], where `GetFile` and
 * `DeleteFiles` can reach it afterwards. [method], [headers] and [body] shape the request. Does
 * not consume `incomingData`. Dispatches `onStart` before the download begins;
 * `onDownloadProgress` repeatedly while downloading (carrying the progress); `onDownloadFinish`
 * then `onSuccess` (both carrying [targetFileName]) when the download completed;
 * `onDownloadFailure` then `onFailure` (both carrying the `Throwable`, logged) when it failed —
 * unless it failed for lack of device storage, in which case only `onInsufficientDiskSpace` fires
 * (carrying the `Throwable`, logged) and the partially written file is deleted.
 *
 * @param id Unique identifier of this event. Defaults to a random id.
 * @param trigger Trigger that fires this event, built via `EventTriggers`.
 * @param events Child events chained after this one, wired to its triggers (`onStart`, `onDownloadProgress`, `onDownloadFinish`, `onDownloadFailure`, `onSuccess`, `onFailure`, `onInsufficientDiskSpace`).
 * @param url URL requested. Defaults to none: the URL staged by `SetIncomingDataToNetworkParamsHolderUrl` is used instead, and with neither the event fails with a `MissingRequestUrlException`.
 * @param method HTTP method used for the request, built with [httpGet], [httpPost], [httpPut], [httpDelete], [httpPatch] etc.
 * @param body Request body. Defaults to none.
 * @param headers Request headers. Defaults to none.
 * @param targetFileName Name the downloaded file is saved under, in the client's own storage.
 * @param timeouts Request, connect and socket timeout overrides, built with [timeout]. Defaults to none (client defaults).
 */
fun EventSchemaBuilderScope.DownloadFileToDisk(
    id: String = randomId(),
    trigger: EventTrigger,
    events: EventSchemaBuilderScope.() -> Unit = {},
    url: String? = null,
    method: HttpMethod,
    body: AnySerializable? = null,
    headers: Map<String, String>? = null,
    targetFileName: String,
    timeouts: TimeoutsSchema? = null,
) {
    addBuilder(
        DownloadFileToDiskEventBuilder(
            id = id,
            trigger = trigger,
            events = events,
            url = url,
            method = method,
            body = body,
            headers = headers,
            targetFileName = targetFileName,
            timeouts = timeouts,
        )
    )
}
