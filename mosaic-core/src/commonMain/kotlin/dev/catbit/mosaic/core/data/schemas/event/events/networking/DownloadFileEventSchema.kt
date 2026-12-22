package dev.catbit.mosaic.core.data.schemas.event.events.networking

import androidx.compose.runtime.Immutable
import dev.catbit.mosaic.core.annotations.Triggers
import dev.catbit.mosaic.core.data.schemas.event.EventSchema
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTrigger
import dev.catbit.mosaic.core.data.schemas.event.trigger.triggers.OnDownloadFailureEventTrigger
import dev.catbit.mosaic.core.data.schemas.event.trigger.triggers.OnDownloadFinishEventTrigger
import dev.catbit.mosaic.core.data.schemas.event.trigger.triggers.OnDownloadProgressEventTrigger
import dev.catbit.mosaic.core.data.schemas.event.trigger.triggers.OnCancelledEventTrigger
import dev.catbit.mosaic.core.data.schemas.event.trigger.triggers.OnFailureEventTrigger
import dev.catbit.mosaic.core.data.schemas.event.trigger.triggers.OnStartEventTrigger
import dev.catbit.mosaic.core.data.schemas.event.trigger.triggers.OnSuccessEventTrigger
import dev.catbit.mosaic.core.data.schemas.network.HttpMethod
import dev.catbit.mosaic.core.data.schemas.network.TimeoutsSchema
import dev.catbit.mosaic.core.serialization.serializers.AnySerializable
import dev.catbit.mosaic.core.serialization.serializers.SerializableImmutableList
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Downloads [url] and hands the result to the platform's own download destination — the user's
 * Downloads folder or equivalent — under [targetFileName], with [mimeType] describing the content.
 * [method], [headers] and [body] shape the request; [timeouts] overrides the client's timeouts
 * for this transfer. On Android the download is handed to the system `DownloadManager`, which
 * ignores [timeouts]; on the web only `requestTimeoutMillis` applies, and without it the transfer
 * gets the client's default of 20 seconds.
 *
 * **incomingData consumed:** not used.
 *
 * **url:** optional. When it is `null`, the URL staged by `SetIncomingDataToNetworkParamsHolderUrl`
 * in the client's `NetworkParametersHolder` is used; with neither, the event fails with a
 * `MissingRequestUrlException` (`onFailure`, or `onDownloadFailure` then `onFailure` for the
 * downloads). A schema `url` always wins over a staged one, and every network request clears the
 * staged values, used or not.
 *
 * **Triggers fired:**
 * - `OnStartEventTrigger` — before the download begins.
 * - `OnDownloadProgressEventTrigger` — repeatedly while downloading, with the progress passed as
 *   incomingData.
 * - `OnDownloadFinishEventTrigger` then `OnSuccessEventTrigger` — when the download completed,
 *   both carrying [targetFileName] as incomingData.
 * - `OnDownloadFailureEventTrigger` then `OnFailureEventTrigger` — when the download failed, both
 *   carrying the `Throwable`; the error is logged.
 * - `OnCancelledEventTrigger` — when the user cancels the download. No data is passed downstream,
 *   and neither the download-failure nor the failure trigger fires in that case.
 */
@Immutable
@Triggers(
    [
        OnStartEventTrigger::class,
        OnDownloadProgressEventTrigger::class,
        OnDownloadFinishEventTrigger::class,
        OnDownloadFailureEventTrigger::class,
        OnSuccessEventTrigger::class,
        OnFailureEventTrigger::class,
        OnCancelledEventTrigger::class,
    ]
)
@Serializable
@SerialName("DownloadFile")
data class DownloadFileEventSchema(
    @SerialName("id") override val id: String,
    @SerialName("trigger") override val trigger: EventTrigger,
    @SerialName("events") override val events: SerializableImmutableList<EventSchema>?,
    @SerialName("url") val url: String?,
    @SerialName("method") val method: HttpMethod,
    @SerialName("body") val body: AnySerializable?,
    @SerialName("headers") val headers: Map<String, String>?,
    @SerialName("targetFileName") val targetFileName: String,
    @SerialName("mimeType") val mimeType: String?,
    @SerialName("timeouts") val timeouts: TimeoutsSchema? = null
) : EventSchema
