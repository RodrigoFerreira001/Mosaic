package dev.catbit.mosaic.core.data.schemas.tile.tiles.divider

import androidx.compose.runtime.Immutable
import dev.catbit.mosaic.core.annotations.Triggers
import dev.catbit.mosaic.core.data.schemas.color.ColorSchema
import dev.catbit.mosaic.core.data.schemas.event.EventSchema
import dev.catbit.mosaic.core.data.schemas.tile.TileSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.StyleSchema
import dev.catbit.mosaic.core.serialization.serializers.SerializableImmutableList
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Renders a Material 3 `HorizontalDivider`: a horizontal line as wide as the space its parent gives it and `thickness` dp tall, drawn in [color].
 *
 * **Appearance:** [thickness] is the line thickness in dp and [color] its color. A value left `null` keeps the Material 3
 * default (1dp, the divider color of the theme). A [thickness] of `0` draws no line.
 *
 * **Triggers dispatched:** none. The tile emits no trigger and is not clickable, so any `events` declared on it are
 * never fired.
 */
@Immutable
@Triggers([])
@Serializable
@SerialName("HorizontalDivider")
data class HorizontalDividerTileSchema(
    @SerialName("id") override val id: String,
    @SerialName("events") override val events: SerializableImmutableList<EventSchema>?,
    @SerialName("style") override val style: StyleSchema,
    @SerialName("searchableTerms") override val searchableTerms: SerializableImmutableList<String>?,
    @SerialName("visibility") override val visibility: TileSchema.Visibility,
    @SerialName("thickness") val thickness: Int? = null,
    @SerialName("color") val color: ColorSchema? = null
) : TileSchema
