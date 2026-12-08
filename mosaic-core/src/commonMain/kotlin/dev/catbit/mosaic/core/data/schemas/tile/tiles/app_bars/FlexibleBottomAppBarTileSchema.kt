package dev.catbit.mosaic.core.data.schemas.tile.tiles.app_bars

import androidx.compose.runtime.Immutable
import dev.catbit.mosaic.core.annotations.Triggers
import dev.catbit.mosaic.core.data.schemas.color.ColorSchema
import dev.catbit.mosaic.core.data.schemas.event.EventSchema
import dev.catbit.mosaic.core.data.schemas.tile.TileSchema
import dev.catbit.mosaic.core.data.schemas.tile.placement.ArrangementSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.PaddingSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.StyleSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.WindowInsetsSchema
import dev.catbit.mosaic.core.serialization.serializers.SerializableImmutableList
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Renders a Material 3 (expressive, experimental) `FlexibleBottomAppBar`: a bottom bar whose [content] tiles are laid
 * out freely in a row, unlike `BottomAppBar`, which has a fixed actions area and a docked floating action button.
 *
 * **Appearance:** every field below is optional and, when `null`, keeps the Compose default. [containerColor] and
 * [contentColor] color the bar, [contentPadding] pads the content, [horizontalArrangement] places the content tiles
 * along the row, [expandedHeight] is the bar height in dp and [containerInsets] its own window insets.
 *
 * **Triggers dispatched:** none. The bar itself emits no trigger and is not clickable; wire events on the content
 * tiles instead.
 */
@Immutable
@Triggers([])
@Serializable
@SerialName("FlexibleBottomAppBar")
data class FlexibleBottomAppBarTileSchema(
    @SerialName("id") override val id: String,
    @SerialName("events") override val events: SerializableImmutableList<EventSchema>?,
    @SerialName("style") override val style: StyleSchema,
    @SerialName("searchableTerms") override val searchableTerms: SerializableImmutableList<String>?,
    @SerialName("visibility") override val visibility: TileSchema.Visibility,
    @SerialName("content") val content: SerializableImmutableList<TileSchema>,
    @SerialName("containerColor") val containerColor: ColorSchema? = null,
    @SerialName("contentColor") val contentColor: ColorSchema? = null,
    @SerialName("contentPadding") val contentPadding: PaddingSchema? = null,
    @SerialName("horizontalArrangement") val horizontalArrangement: ArrangementSchema.Horizontal? = null,
    @SerialName("expandedHeight") val expandedHeight: Int? = null,
    @SerialName("containerInsets") val containerInsets: WindowInsetsSchema? = null
) : TileSchema
