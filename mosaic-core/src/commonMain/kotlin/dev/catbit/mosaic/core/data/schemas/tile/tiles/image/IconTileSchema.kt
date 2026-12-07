package dev.catbit.mosaic.core.data.schemas.tile.tiles.image

import androidx.compose.runtime.Immutable
import dev.catbit.mosaic.core.annotations.Triggers
import dev.catbit.mosaic.core.data.schemas.event.trigger.triggers.OnClickEventTrigger
import dev.catbit.mosaic.core.data.schemas.event.trigger.triggers.OnLongPressEventTrigger
import dev.catbit.mosaic.core.data.schemas.event.EventSchema
import dev.catbit.mosaic.core.data.schemas.icon.IconSchema
import dev.catbit.mosaic.core.data.schemas.tile.TileSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.StyleSchema
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import dev.catbit.mosaic.core.serialization.serializers.SerializableImmutableList

/**
 * Renders a single Material Symbol described by [icon], honouring its name, color, size and
 * style. This is the standalone icon tile — [style] is applied to the icon's own layout node.
 *
 * [contentDescription] is the text assistive technology reads for the icon; `null` leaves the icon
 * without a description, as before.
 *
 * **Badge:** [badge] is an optional tile (typically a `Badge`) drawn at the top end of the icon, as a Compose
 * `BadgedBox` does, overlapping the icon without enlarging the tile. It is a child tile: it can be found by its
 * id and updated with `UpdateTiles`.
 *
 * **Triggers dispatched:**
 * - `OnClickEventTrigger` — when tapped, only if an event for it is declared.
 * - `OnLongPressEventTrigger` — when long pressed, only if an event for it is declared.
 *
 * **Interaction:** the tile becomes tappable when it declares an event for the matching trigger — `OnClick`
 * on a tap, `OnLongPress` on a long press — and only then, so a tile with neither renders exactly as it always
 * did, with no click target. Set a content description when a tile is made tappable, so a screen reader can name it. Use `IconButton` for a tappable icon with the Material button styling.
 */
@Immutable
@Triggers([OnClickEventTrigger::class, OnLongPressEventTrigger::class])
@Serializable
@SerialName("Icon")
data class IconTileSchema(
    override val id: String,
    override val events: SerializableImmutableList<EventSchema>?,
    override val style: StyleSchema,
    override val searchableTerms: SerializableImmutableList<String>?,
    override val visibility: TileSchema.Visibility,
    val icon: IconSchema,
    val contentDescription: String? = null,
    val badge: TileSchema? = null
) : TileSchema
