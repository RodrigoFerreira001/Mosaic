package dev.catbit.mosaic.core.data.schemas.tile.tiles.tooltip

import dev.catbit.mosaic.core.data.schemas.tile.style.ElevationSchema
import dev.catbit.mosaic.core.data.schemas.event.trigger.triggers.OnTooltipDismissEventTrigger
import androidx.compose.runtime.Immutable
import dev.catbit.mosaic.core.annotations.Triggers
import dev.catbit.mosaic.core.data.schemas.color.ColorSchema
import dev.catbit.mosaic.core.data.schemas.event.EventSchema
import dev.catbit.mosaic.core.data.schemas.tile.TileSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ShapeSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.StyleSchema
import dev.catbit.mosaic.core.serialization.serializers.SerializableImmutableList
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Wraps [tiles] in a Material 3 `TooltipBox` that shows a `PlainTooltip` with [text]. The
 * tooltip is driven entirely by the platform's own gestures (long press on touch, hover on
 * pointer devices) through a remembered tooltip state — the server neither opens nor observes
 * it.
 *
 * **Appearance:** [position] maps onto the Compose `TooltipAnchorPosition` of the same name and
 * [spacing] (dp) sets the gap from the anchor, defaulting to Material's own spacing when `null`.
 * [showCaret] toggles the little pointer arrow, and [maxWidth], [shape], [contentColor] and
 * [containerColor] each override the corresponding `TooltipDefaults` value when non-null.
 *
 * [tonalElevation] and [shadowElevation] raise the tooltip surface (none when `null`).
 *
 * **Input behavior:** [enableUserInput] `false` stops a long press, a hover or a keyboard focus on the anchor from
 * showing the tooltip (`true` when `null`). [focusable] `true` makes the tooltip consume touch while shown and move
 * accessibility focus into it (`false` when `null`), and [hasAction] tells Material that the tooltip contains an
 * action, which forces it focusable for assistive technology (`false` when `null`). Material applies both only on
 * Android; on the other platforms the tooltip never takes the input.
 *
 * **Triggers dispatched:**
 * - `OnTooltipDismissEventTrigger` — fired when the user taps outside the tooltip while it is shown, which dismisses
 *   it, and only if an event for it is declared. A tooltip that goes away on its own, a moment after a long
 *   press or when the pointer leaves the anchor, does not fire it.
 *
 * Any other `events` declared on the tile are never fired — wire events on the wrapped tiles instead.
 *
 * **Notes:** [style] and [visibility] apply to the `TooltipBox` itself — that is, to the anchor
 * — not to the tooltip surface, whose look is controlled by the fields above. Only plain
 * tooltips are supported; there is no rich tooltip variant with a title and actions.
 */
@Immutable
@Triggers([OnTooltipDismissEventTrigger::class])
@Serializable
@SerialName("Tooltip")
data class TooltipTileSchema(
    @SerialName("id") override val id: String,
    @SerialName("events") override val events: SerializableImmutableList<EventSchema>?,
    @SerialName("style") override val style: StyleSchema,
    @SerialName("searchableTerms") override val searchableTerms: SerializableImmutableList<String>?,
    @SerialName("visibility") override val visibility: TileSchema.Visibility,
    @SerialName("tiles") val tiles: SerializableImmutableList<TileSchema>,
    @SerialName("text") val text: String,
    @SerialName("position") val position: Position,
    @SerialName("spacing") val spacing: Int?,
    @SerialName("showCaret") val showCaret: Boolean,
    @SerialName("maxWidth") val maxWidth: Int?,
    @SerialName("shape") val shape: ShapeSchema?,
    @SerialName("contentColor") val contentColor: ColorSchema?,
    @SerialName("containerColor") val containerColor: ColorSchema?,
    @SerialName("tonalElevation") val tonalElevation: ElevationSchema? = null,
    @SerialName("shadowElevation") val shadowElevation: ElevationSchema? = null,
    @SerialName("focusable") val focusable: Boolean? = null,
    @SerialName("enableUserInput") val enableUserInput: Boolean? = null,
    @SerialName("hasAction") val hasAction: Boolean? = null
) : TileSchema {

    @Serializable
    enum class Position {
        @SerialName("above") ABOVE,
        @SerialName("below") BELOW,
        @SerialName("left") LEFT,
        @SerialName("right") RIGHT,
        @SerialName("start") START,
        @SerialName("end") END
    }
}
