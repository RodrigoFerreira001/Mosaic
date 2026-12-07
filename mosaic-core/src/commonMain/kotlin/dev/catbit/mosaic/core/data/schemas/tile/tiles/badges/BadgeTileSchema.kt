package dev.catbit.mosaic.core.data.schemas.tile.tiles.badges

import dev.catbit.mosaic.core.data.schemas.color.ColorSchema
import androidx.compose.runtime.Immutable
import dev.catbit.mosaic.core.annotations.Triggers
import dev.catbit.mosaic.core.data.schemas.event.trigger.triggers.OnClickEventTrigger
import dev.catbit.mosaic.core.data.schemas.event.trigger.triggers.OnLongPressEventTrigger
import dev.catbit.mosaic.core.data.schemas.event.EventSchema
import dev.catbit.mosaic.core.data.schemas.tile.TileSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.StyleSchema
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import dev.catbit.mosaic.core.serialization.serializers.SerializableImmutableList

/**
 * Renders a Material 3 `Badge`. When [content] is non-null it is rendered as the badge's text
 * label and the badge takes its larger, pill-shaped form; when `null` the badge is the small
 * empty dot.
 *
 * **Colors:** [containerColor] and [contentColor] color the badge; a color left `null` keeps the Compose default,
 * and the content color follows the container color. [Icon] and [IconButton] can carry a badge as their `badge`
 * slot, drawn at their top end.
 *
 * **Triggers dispatched:**
 * - `OnClickEventTrigger` — when tapped, only if an event for it is declared.
 * - `OnLongPressEventTrigger` — when long pressed, only if an event for it is declared.
 *
 * **Interaction:** the tile becomes tappable when it declares an event for the matching trigger — `OnClick`
 * on a tap, `OnLongPress` on a long press — and only then, so a tile with neither renders exactly as it always
 * did, with no click target. Set a content description when a tile is made tappable, so a screen reader can name it.
 *
 * **Notes:** this tile is a standalone badge, not a `BadgedBox` — it does not attach itself to a
 * sibling. Position it yourself, e.g. inside a `Box` aligned over the tile it decorates.
 */
@Immutable
@Triggers([OnClickEventTrigger::class, OnLongPressEventTrigger::class])
@Serializable
@SerialName("Badge")
data class BadgeTileSchema(
    @SerialName("id") override val id: String,
    @SerialName("events") override val events: SerializableImmutableList<EventSchema>?,
    @SerialName("style") override val style: StyleSchema,
    @SerialName("searchableTerms") override val searchableTerms: SerializableImmutableList<String>?,
    @SerialName("visibility") override val visibility: TileSchema.Visibility,
    @SerialName("content") val content: String? = null,
    @SerialName("containerColor") val containerColor: ColorSchema? = null,
    @SerialName("contentColor") val contentColor: ColorSchema? = null
) : TileSchema
