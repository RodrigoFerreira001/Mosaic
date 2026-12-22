package dev.catbit.mosaic.core.data.schemas.event.events.navigation

import androidx.compose.runtime.Immutable
import dev.catbit.mosaic.core.annotations.Triggers
import dev.catbit.mosaic.core.data.schemas.event.EventSchema
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTrigger
import dev.catbit.mosaic.core.data.schemas.event.trigger.triggers.OnFailureEventTrigger
import dev.catbit.mosaic.core.data.schemas.event.trigger.triggers.OnSuccessEventTrigger
import dev.catbit.mosaic.core.serialization.serializers.AnySerializable
import dev.catbit.mosaic.core.serialization.serializers.SerializableImmutableList
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Navigates the graph registered under [navigatorId] to [destination], pushing it onto the back
 * stack.
 *
 * **Navigation data:** the destination receives the event's incomingData merged with [data], with
 * [data] winning on key collision. Only map-shaped incomingData contributes, and its `null` values
 * are dropped — navigation arguments are never null. [data] itself takes no `null` value: the DSL
 * does not compile one, and a `null` in the JSON makes the event fail to decode. The destination's `GetScreen`/
 * `RefreshScreen` sends these arguments as query parameters of its request, so there is no need to
 * stage values before navigating.
 *
 * **Back stack:** when [popUpTo] is set, entries are popped up to
 * [PopUpTo.destination] before the new one is pushed, inclusive or not according to
 * [PopUpTo.inclusive]; a [PopUpTo.destination] that is not in the back stack pops nothing.
 *
 * **Single top:** with [launchSingleTop] (default `true`), navigating to the screen that is already
 * the current entry does nothing at all: nothing is pushed, [popUpTo] is not applied, the new
 * navigation data is not delivered, and `OnSuccessEventTrigger` still fires. With `false`, a new
 * entry of the same screen is pushed on top of it, with its own navigation data.
 *
 * **incomingData consumed:** merged into the destination's navigation data when it is a map.
 *
 * **Triggers fired:**
 * - `OnSuccessEventTrigger` — when the navigation was performed. No data is passed downstream.
 * - `OnFailureEventTrigger` — when no navigator is registered under [navigatorId], or the graph of
 *   that navigator does not declare [destination]; nothing is pushed, no data is passed and the
 *   error is logged.
 */
@Immutable
@Triggers(
    [
        OnSuccessEventTrigger::class,
        OnFailureEventTrigger::class,
    ]
)
@Serializable
@SerialName("Navigate")
data class NavigateEventSchema(
    @SerialName("id") override val id: String,
    @SerialName("trigger") override val trigger: EventTrigger,
    @SerialName("events") override val events: SerializableImmutableList<EventSchema>?,
    @SerialName("destination") val destination: String,
    @SerialName("navigatorId") val navigatorId: String,
    @SerialName("popUpTo") val popUpTo: PopUpTo?,
    @SerialName("launchSingleTop") val launchSingleTop: Boolean = true,
    @SerialName("data") val data: Map<String, AnySerializable>?
) : EventSchema {

    @Serializable
    data class PopUpTo(
        @SerialName("destination") val destination: String,
        @SerialName("inclusive") val inclusive: Boolean
    )
}