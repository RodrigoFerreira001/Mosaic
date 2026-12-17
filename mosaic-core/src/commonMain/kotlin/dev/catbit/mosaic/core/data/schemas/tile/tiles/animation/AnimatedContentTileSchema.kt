package dev.catbit.mosaic.core.data.schemas.tile.tiles.animation

import androidx.compose.runtime.Immutable
import dev.catbit.mosaic.core.annotations.Triggers
import dev.catbit.mosaic.core.data.schemas.animation.AnimationSpecSchema
import dev.catbit.mosaic.core.data.schemas.animation.ContentTransitionSchema
import dev.catbit.mosaic.core.data.schemas.event.EventSchema
import dev.catbit.mosaic.core.data.schemas.event.trigger.triggers.OnAnimationCancelEventTrigger
import dev.catbit.mosaic.core.data.schemas.event.trigger.triggers.OnAnimationEndEventTrigger
import dev.catbit.mosaic.core.data.schemas.event.trigger.triggers.OnAnimationStartEventTrigger
import dev.catbit.mosaic.core.data.schemas.event.trigger.triggers.OnDisplayEventTrigger
import dev.catbit.mosaic.core.data.schemas.tile.TileSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.StyleSchema
import dev.catbit.mosaic.core.serialization.serializers.SerializableImmutableList
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Swaps its content by key with a transition, like Compose's `AnimatedContent`. It holds a list
 * of [contents], each a key with its own tiles, and renders the entry whose key equals
 * [currentKey]. When [currentKey] changes to another existing key the old entry leaves and the new
 * one enters with [transition]; a crossfade is a fade in plus a fade out. A screen update that sets
 * [currentKey] to the value it already has runs no transition.
 *
 * **Edge cases:** when [currentKey] matches no entry the tile renders nothing and logs a warning;
 * when two entries share a key the first one is used. Empty enter and exit lists replace the content
 * at once. The control events of the animation family do nothing on this tile.
 *
 * @property currentKey key of the entry to show.
 * @property contents the keyed entries.
 * @property transition enter and exit transitions of the swap.
 * @property animateSize when not `null`, the measured size of the tile animates along this spec from
 *   the size of the outgoing entry to the size of the incoming one, so the tiles below follow
 *   progressively. Without it the size changes at once even if [transition] fades or slides.
 *   Defaults to `null`.
 *
 * **Triggers dispatched:**
 * - `OnDisplayEventTrigger` — once, when the tile first enters composition.
 * - `OnAnimationStartEventTrigger` — when a swap starts.
 * - `OnAnimationEndEventTrigger` — when it finishes.
 * - `OnAnimationCancelEventTrigger` — when a swap is interrupted by another change of
 *   [currentKey].
 */
@Immutable
@Triggers(
    [
        OnDisplayEventTrigger::class,
        OnAnimationStartEventTrigger::class,
        OnAnimationEndEventTrigger::class,
        OnAnimationCancelEventTrigger::class,
    ]
)
@Serializable
@SerialName("AnimatedContent")
data class AnimatedContentTileSchema(
    @SerialName("id") override val id: String,
    @SerialName("events") override val events: SerializableImmutableList<EventSchema>?,
    @SerialName("style") override val style: StyleSchema,
    @SerialName("searchableTerms") override val searchableTerms: SerializableImmutableList<String>?,
    @SerialName("visibility") override val visibility: TileSchema.Visibility,
    @SerialName("currentKey") val currentKey: String,
    @SerialName("contents") val contents: SerializableImmutableList<Entry>,
    @SerialName("transition") val transition: ContentTransitionSchema = ContentTransitionSchema(),
    @SerialName("animateSize") val animateSize: AnimationSpecSchema? = null,
) : TileSchema {

    /** One keyed slot of an [AnimatedContentTileSchema]. */
    @Immutable
    @Serializable
    data class Entry(
        @SerialName("key") val key: String,
        @SerialName("tiles") val tiles: SerializableImmutableList<TileSchema>,
    )
}
