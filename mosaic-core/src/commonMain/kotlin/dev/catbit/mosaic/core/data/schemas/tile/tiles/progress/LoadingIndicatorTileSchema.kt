package dev.catbit.mosaic.core.data.schemas.tile.tiles.progress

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
 * Renders a Material 3 (expressive, experimental) `LoadingIndicator`: a shape that morphs while it loads. When
 * [progress] is `null` it is indeterminate (keeps morphing); when set, it is determinate and shows that fraction,
 * where `0f` is empty and `1f` is complete.
 *
 * **Appearance:** [color] is the indicator color; left `null` it keeps the Compose default. The morphing polygons
 * are not serializable and keep the Compose defaults of the form in use.
 *
 * **Triggers dispatched:** none. The tile emits no trigger and is not clickable.
 *
 * **Notes:** drive a determinate indicator by pushing new [progress] values with `UpdateTiles`.
 */
@Immutable
@Triggers([])
@Serializable
@SerialName("LoadingIndicator")
data class LoadingIndicatorTileSchema(
    @SerialName("id") override val id: String,
    @SerialName("events") override val events: SerializableImmutableList<EventSchema>?,
    @SerialName("style") override val style: StyleSchema,
    @SerialName("searchableTerms") override val searchableTerms: SerializableImmutableList<String>?,
    @SerialName("visibility") override val visibility: TileSchema.Visibility,
    @SerialName("progress") val progress: Float? = null,
    @SerialName("color") val color: ColorSchema? = null
) : TileSchema
