package dev.catbit.mosaic.core.data.schemas.event.events.screen

import androidx.compose.runtime.Immutable
import dev.catbit.mosaic.core.annotations.Triggers
import dev.catbit.mosaic.core.data.schemas.event.EventSchema
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTrigger
import dev.catbit.mosaic.core.data.schemas.event.trigger.triggers.OnFailureEventTrigger
import dev.catbit.mosaic.core.data.schemas.event.trigger.triggers.OnNetworkFailureEventTrigger
import dev.catbit.mosaic.core.data.schemas.event.trigger.triggers.OnStartEventTrigger
import dev.catbit.mosaic.core.data.schemas.event.trigger.triggers.OnSuccessEventTrigger
import dev.catbit.mosaic.core.data.schemas.network.HttpMethod
import dev.catbit.mosaic.core.data.schemas.network.TimeoutsSchema
import dev.catbit.mosaic.core.serialization.serializers.AnySerializable
import dev.catbit.mosaic.core.serialization.serializers.SerializableImmutableList
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Fetches the payload of the screen this event lives in and emits it downstream, without
 * applying it. Pair it with `ChangeScreenState` to decide when and how the fetched content is
 * installed — that split is what makes custom loading and error flows possible.
 *
 * The request targets the screen's own id; [method] (default `GET`), [body], [headers] and
 * [timeouts] shape it.
 * A `GET` that carries a body, its own or one staged by
 * `SetIncomingDataToNetworkParamsHolderBody`, fails with a `GetRequestWithBodyException` before
 * anything is sent (the staged parameters are still cleared):
 * `OnFailureEventTrigger` fires with the error.
 *
 * **Navigation arguments:** the arguments the screen was opened with (the `data` of the `Navigate`
 * that opened it, or the values captured by a deep link) are sent as query parameters of the
 * request, so the same screen id and arguments always produce the same request however the entry
 * was created. Only strings, booleans and numbers are sent; lists and maps are skipped. Set
 * [sendNavigationData] to `false` to send none, or name the keys to send in [navigationDataKeys].
 * Parameters staged by the network-parameter events are applied on top and win on a shared key.
 *
 * **Cache:** the client keeps the last response of each screen. When a request fails for a reason
 * other than an HTTP error (a timeout, being offline) and a copy is cached, that copy is returned and
 * `OnSuccessEventTrigger` fires with it; the failure only reaches `OnFailureEventTrigger` when the
 * screen was never fetched with the same arguments and body. An HTTP error is never replaced by the
 * cache. While the cached copy's `ttl` (set on the server's `Screen`) is in the future, it is returned
 * without a request.
 *
 * **incomingData consumed:** not used.
 *
 * **Triggers fired:**
 * - `OnStartEventTrigger` — before the request is sent.
 * - `OnSuccessEventTrigger` — when the screen was fetched; the `ScreenModel` is passed as
 *   incomingData, ready to be handed to `ChangeScreenState`.
 * - `OnNetworkFailureEventTrigger` — when the request failed with an HTTP status **and** this
 *   event declares an event wired to that exact status; the failure is passed as incomingData.
 * - `OnFailureEventTrigger` — every other failure, and also HTTP failures with no status-specific
 *   event declared; the `Throwable` is passed as incomingData. Only one of this and the trigger
 *   above fires per failure. Failures are logged.
 */
@Immutable
@Triggers(
    [
        OnStartEventTrigger::class,
        OnSuccessEventTrigger::class,
        OnNetworkFailureEventTrigger::class,
        OnFailureEventTrigger::class,
    ]
)
@Serializable
@SerialName("GetScreen")
data class GetScreenEventSchema(
    @SerialName("id") override val id: String,
    @SerialName("trigger") override val trigger: EventTrigger,
    @SerialName("events") override val events: SerializableImmutableList<EventSchema>?,
    @SerialName("method") val method: HttpMethod = HttpMethod.GET,
    @SerialName("body") val body: AnySerializable?,
    @SerialName("headers") val headers: Map<String, String>?,
    @SerialName("timeouts") val timeouts: TimeoutsSchema? = null,
    @SerialName("sendNavigationData") val sendNavigationData: Boolean = true,
    @SerialName("navigationDataKeys") val navigationDataKeys: List<String>? = null
) : EventSchema