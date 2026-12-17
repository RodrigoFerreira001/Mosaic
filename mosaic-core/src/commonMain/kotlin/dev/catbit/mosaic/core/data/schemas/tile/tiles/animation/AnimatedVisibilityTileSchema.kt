package dev.catbit.mosaic.core.data.schemas.tile.tiles.animation

import androidx.compose.runtime.Immutable
import dev.catbit.mosaic.core.annotations.Triggers
import dev.catbit.mosaic.core.data.schemas.animation.AnimationSpecSchema
import dev.catbit.mosaic.core.data.schemas.animation.EnterTransitionSchema
import dev.catbit.mosaic.core.data.schemas.animation.ExitTransitionSchema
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
 * Shows or hides [tiles] with enter and exit transitions, like Compose's `AnimatedVisibility`.
 * While [visible] is `true` the children are composed; while it is `false` they are not.
 * Changing [visible] from `false` to `true` runs [enter], from `true` to `false` runs [exit], and
 * the children leave composition when every exit transition has finished. An empty list means no
 * animation in that direction, and the children appear or disappear with the flag. A tile that is
 * first composed with [visible] `true` shows its children at once, without running [enter].
 *
 * **Server and events:** the tile keeps a local copy of the flag seeded from [visible]. A screen
 * update that changes [visible] replaces it. A `PlayAnimation` event addressed to the tile's `id`
 * sets it to `true`, or to `false` when the event has `reverse = true`; the other animation
 * control events do nothing on this tile.
 *
 * @property visible whether the children are shown.
 * @property enter transitions combined with `+` when the children appear.
 * @property exit transitions combined with `+` when the children disappear.
 * @property animateSize when not `null`, the measured height of the tile grows from zero on show and
 *   shrinks to zero on hide along this spec, in parallel with [enter] and [exit], so the tiles below
 *   and the parent container move progressively instead of taking the final size at once. Fade, slide
 *   and scale transitions only change how the children are drawn, never the layout; without this
 *   field (or an explicit expand and shrink in [enter] and [exit]) the layout changes on the first
 *   frame. When [enter] already holds an `ExpandIn`, or [exit] a `ShrinkOut`, none is added in that
 *   direction. Defaults to `null`.
 * @property tiles the children shown and hidden.
 *
 * **Triggers dispatched:**
 * - `OnDisplayEventTrigger` — once, when the tile first enters composition.
 * - `OnAnimationStartEventTrigger` — when an enter or exit transition starts.
 * - `OnAnimationEndEventTrigger` — when that transition finishes.
 * - `OnAnimationCancelEventTrigger` — when a transition is interrupted by another change of the
 *   flag, or the tile leaves composition while one runs.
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
@SerialName("AnimatedVisibility")
data class AnimatedVisibilityTileSchema(
    @SerialName("id") override val id: String,
    @SerialName("events") override val events: SerializableImmutableList<EventSchema>?,
    @SerialName("style") override val style: StyleSchema,
    @SerialName("searchableTerms") override val searchableTerms: SerializableImmutableList<String>?,
    @SerialName("visibility") override val visibility: TileSchema.Visibility,
    @SerialName("visible") val visible: Boolean = true,
    @SerialName("enter") val enter: SerializableImmutableList<EnterTransitionSchema>,
    @SerialName("exit") val exit: SerializableImmutableList<ExitTransitionSchema>,
    @SerialName("animateSize") val animateSize: AnimationSpecSchema? = null,
    @SerialName("tiles") val tiles: SerializableImmutableList<TileSchema>,
) : TileSchema
