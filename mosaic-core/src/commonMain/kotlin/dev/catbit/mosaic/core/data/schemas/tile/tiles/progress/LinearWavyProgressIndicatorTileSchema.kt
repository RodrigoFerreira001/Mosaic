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
 * Renders a Material 3 (expressive, experimental) `LinearWavyProgressIndicator`. When [progress] is `null` the
 * indicator is indeterminate; when set, it is determinate and shows that fraction.
 *
 * **Appearance:** [color] is the wave and [trackColor] the track; [strokeWidth] and [trackStrokeWidth] are the
 * thickness of each; [stopSize] is the size of the dot at the end of the track and only applies to the determinate
 * form. Widths, [gapSize], [wavelength] and [waveSpeed] are in dp. [amplitude] is the wave height from `0f` to `1f`, constant over the progress; left `null` it keeps the Compose default, which fades the wave near the ends of a determinate indicator. [waveSpeed] defaults to [wavelength], one wavelength per second. Every value left `null` keeps the Compose default.
 *
 * **Triggers dispatched:** none. The tile emits no trigger and is not clickable.
 */
@Immutable
@Triggers([])
@Serializable
@SerialName("LinearWavyProgressIndicator")
data class LinearWavyProgressIndicatorTileSchema(
    @SerialName("id") override val id: String,
    @SerialName("events") override val events: SerializableImmutableList<EventSchema>?,
    @SerialName("style") override val style: StyleSchema,
    @SerialName("searchableTerms") override val searchableTerms: SerializableImmutableList<String>?,
    @SerialName("visibility") override val visibility: TileSchema.Visibility,
    @SerialName("progress") val progress: Float? = null,
    @SerialName("color") val color: ColorSchema? = null,
    @SerialName("trackColor") val trackColor: ColorSchema? = null,
    @SerialName("strokeWidth") val strokeWidth: Int? = null,
    @SerialName("trackStrokeWidth") val trackStrokeWidth: Int? = null,
    @SerialName("gapSize") val gapSize: Int? = null,
    @SerialName("amplitude") val amplitude: Float? = null,
    @SerialName("wavelength") val wavelength: Int? = null,
    @SerialName("waveSpeed") val waveSpeed: Int? = null,
    @SerialName("stopSize") val stopSize: Int? = null
) : TileSchema
