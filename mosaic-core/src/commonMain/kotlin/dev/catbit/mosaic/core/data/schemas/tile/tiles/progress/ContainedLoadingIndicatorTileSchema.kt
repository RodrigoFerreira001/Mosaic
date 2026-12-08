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
 * Renders a Material 3 (expressive, experimental) `ContainedLoadingIndicator`: the `LoadingIndicator` drawn on a
 * container. When [progress] is `null` it is indeterminate; when set, it is determinate and shows that fraction.
 *
 * **Appearance:** [containerColor] and [indicatorColor] are the container and the indicator colors and
 * [containerShape] the shape of the container; each left `null` keeps the Compose default. The morphing polygons are
 * not serializable and keep the Compose defaults of the form in use.
 *
 * **Triggers dispatched:** none. The tile emits no trigger and is not clickable.
 */
@Immutable
@Triggers([])
@Serializable
@SerialName("ContainedLoadingIndicator")
data class ContainedLoadingIndicatorTileSchema(
    @SerialName("id") override val id: String,
    @SerialName("events") override val events: SerializableImmutableList<EventSchema>?,
    @SerialName("style") override val style: StyleSchema,
    @SerialName("searchableTerms") override val searchableTerms: SerializableImmutableList<String>?,
    @SerialName("visibility") override val visibility: TileSchema.Visibility,
    @SerialName("progress") val progress: Float? = null,
    @SerialName("containerColor") val containerColor: ColorSchema? = null,
    @SerialName("indicatorColor") val indicatorColor: ColorSchema? = null,
    @SerialName("containerShape") val containerShape: ShapeSchema? = null
) : TileSchema
