package dev.catbit.mosaic.core.data.schemas.tile.tiles.grouping

import androidx.compose.runtime.Immutable
import dev.catbit.mosaic.core.annotations.Triggers
import dev.catbit.mosaic.core.data.schemas.event.EventSchema
import dev.catbit.mosaic.core.data.schemas.event.trigger.triggers.OnClickEventTrigger
import dev.catbit.mosaic.core.data.schemas.event.trigger.triggers.OnDisplayEventTrigger
import dev.catbit.mosaic.core.data.schemas.event.trigger.triggers.OnLongPressEventTrigger
import dev.catbit.mosaic.core.data.schemas.tile.TileSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.BorderStrokeSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.CardColorsSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.CardElevationSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ShapeSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.StyleSchema
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import dev.catbit.mosaic.core.serialization.serializers.SerializableImmutableList

/**
 * Renders a Material 3 card hosting [tiles] in a `ColumnScope`. [kind] picks the composable:
 * [Kind.DEFAULT] → `Card`, [Kind.ELEVATED] → `ElevatedCard`, [Kind.OUTLINED] → `OutlinedCard`.
 *
 * **Appearance:** every field is optional and, when `null`, the card keeps the default Compose picks for its
 * [kind]. [shape] is the card's `shape` (`CardDefaults.shape`, `elevatedShape` or `outlinedShape` when
 * `null`). [colors] and [elevation] are applied over the defaults of the [kind], so setting one color or one
 * state changes only that one. [border] is the card's `BorderStroke`: the outlined kind draws it instead of its
 * default outline, the default kind draws it when set, and the elevated kind ignores it.
 *
 * **Clickability:** the card is clickable only when it declares an event. With no event it is a plain card, with
 * no ripple, click action or button role. With `OnClick` it is the clickable `Card`, and [enabled] (`true` when
 * `null`) turns the click off and applies the disabled colors and elevation. With `OnLongPress` it is a plain
 * card whose surface also reacts to a long press, and a tap does nothing unless `OnClick` is declared too.
 * [enabled] has no effect on a card with no event. **Changed in 2.0.0:** before it, every card was clickable,
 * with ripple and button semantics, even when it declared no event.
 *
 * **Child scope:** the card publishes its `ColumnScope` as a CompositionLocal (and clears the
 * lazy-item and box scopes), so children are stacked vertically and can use column scope modifiers.
 *
 * **Triggers dispatched:**
 * - `OnDisplayEventTrigger` — fired once when the tile enters composition (keyed by tile id).
 * - `OnClickEventTrigger` — fired when the card is tapped, but **only if** an `OnClick` event is declared.
 * - `OnLongPressEventTrigger` — fired when the card is long-pressed, but **only if** an `OnLongPress`
 *   event is declared.
 */
@Immutable
@Triggers(
    [
        OnDisplayEventTrigger::class,
        OnClickEventTrigger::class,
        OnLongPressEventTrigger::class,
    ]
)
@Serializable
@SerialName("Card")
data class CardTileSchema(
    @SerialName("id") override val id: String,
    @SerialName("tiles") val tiles: SerializableImmutableList<TileSchema>,
    @SerialName("events") override val events: SerializableImmutableList<EventSchema>?,
    @SerialName("style") override val style: StyleSchema,
    @SerialName("searchableTerms") override val searchableTerms: SerializableImmutableList<String>?,
    @SerialName("visibility") override val visibility: TileSchema.Visibility,
    @SerialName("kind") val kind: Kind,
    @SerialName("shape") val shape: ShapeSchema? = null,
    @SerialName("colors") val colors: CardColorsSchema? = null,
    @SerialName("elevation") val elevation: CardElevationSchema? = null,
    @SerialName("border") val border: BorderStrokeSchema? = null,
    @SerialName("enabled") val enabled: Boolean? = null,
) : TileSchema {

    enum class Kind {
        DEFAULT, ELEVATED, OUTLINED
    }
}