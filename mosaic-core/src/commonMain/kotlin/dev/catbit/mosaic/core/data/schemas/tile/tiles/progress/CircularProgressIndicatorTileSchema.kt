package dev.catbit.mosaic.core.data.schemas.tile.tiles.progress

import dev.catbit.mosaic.core.data.schemas.tile.style.StrokeCapSchema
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
 * Renders a Material 3 `CircularProgressIndicator`. When [progress] is `null` the indicator is
 * indeterminate (endless spinner); when set, it is determinate and shows that fraction, where
 * `0f` is empty and `1f` is complete.
 *
 * **Appearance:** [color] is the moving part and [trackColor] the track behind it; [strokeWidth] is the ring's thickness in dp and
 * [strokeCap] how the ends of the stroke are drawn. A value left `null` keeps the Compose default of the form in use,
 * determinate ([progress] set) or indeterminate, because those defaults differ (the track color and the cap).
 *
 * **Triggers dispatched:** none. The tile emits no trigger and is not clickable, so any `events`
 * declared on it are never fired.
 *
 * **Notes:** drive a determinate indicator by pushing new [progress] values with `UpdateTiles`.
 */
@Immutable
@Triggers([])
@Serializable
@SerialName("CircularProgressIndicator")
data class CircularProgressIndicatorTileSchema(
    @SerialName("id") override val id: String,
    @SerialName("events") override val events: SerializableImmutableList<EventSchema>?,
    @SerialName("style") override val style: StyleSchema,
    @SerialName("searchableTerms") override val searchableTerms: SerializableImmutableList<String>?,
    @SerialName("visibility") override val visibility: TileSchema.Visibility,
    @SerialName("progress") val progress: Float? = null,
    @SerialName("color") val color: ColorSchema? = null,
    @SerialName("trackColor") val trackColor: ColorSchema? = null,
    @SerialName("strokeWidth") val strokeWidth: Int? = null,
    @SerialName("strokeCap") val strokeCap: StrokeCapSchema? = null
) : TileSchema
