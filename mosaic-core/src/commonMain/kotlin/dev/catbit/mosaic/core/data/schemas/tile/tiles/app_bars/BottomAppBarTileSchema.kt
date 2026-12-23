package dev.catbit.mosaic.core.data.schemas.tile.tiles.app_bars

import dev.catbit.mosaic.core.data.schemas.tile.style.WindowInsetsSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.PaddingSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ElevationSchema
import dev.catbit.mosaic.core.data.schemas.color.ColorSchema
import androidx.compose.runtime.Immutable
import dev.catbit.mosaic.core.annotations.Triggers
import dev.catbit.mosaic.core.data.schemas.event.EventSchema
import dev.catbit.mosaic.core.data.schemas.tile.TileSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.StyleSchema
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import dev.catbit.mosaic.core.serialization.serializers.SerializableImmutableList

/**
 * Renders a Material 3 `BottomAppBar` with [actions] laid out in a `RowScope` on the leading
 * side and an optional [floatingActionButton] docked at the trailing edge (any tile, typically
 * a `FloatingActionButton`). Each action can use a horizontal weight and a vertical align.
 *
 * **Appearance:** every field below is optional and, when `null`, keeps the Compose default. [containerColor] and
 * [contentColor] color the bar (the content color follows the container color when `null`), [tonalElevation]
 * tints it only when that color is the theme's `surface` and draws no shadow, [contentPadding] the padding around its content, and [containerInsets] its own window insets: the
 * bar's background extends under the system area and its content sits above it, unlike `style.windowInsets`, which
 * pads outside the tile.
 *
 * **Triggers dispatched:** none. The bar itself emits no trigger and is not clickable, so any
 * `events` declared on it are never fired — wire events on the action tiles instead.
 */
@Immutable
@Triggers([])
@Serializable
@SerialName("BottomAppBar")
data class BottomAppBarTileSchema(
    @SerialName("id") override val id: String,
    @SerialName("events") override val events: SerializableImmutableList<EventSchema>?,
    @SerialName("style") override val style: StyleSchema,
    @SerialName("searchableTerms") override val searchableTerms: SerializableImmutableList<String>?,
    @SerialName("visibility") override val visibility: TileSchema.Visibility,
    @SerialName("actions") val actions: SerializableImmutableList<TileSchema>,
    @SerialName("floatingActionButton") val floatingActionButton: TileSchema? = null,
    @SerialName("containerColor") val containerColor: ColorSchema? = null,
    @SerialName("contentColor") val contentColor: ColorSchema? = null,
    @SerialName("tonalElevation") val tonalElevation: ElevationSchema? = null,
    @SerialName("contentPadding") val contentPadding: PaddingSchema? = null,
    @SerialName("containerInsets") val containerInsets: WindowInsetsSchema? = null
) : TileSchema