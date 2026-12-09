package dev.catbit.mosaic.core.data.schemas.tile.tiles.buttons

import androidx.compose.runtime.Immutable
import dev.catbit.mosaic.core.annotations.Triggers
import dev.catbit.mosaic.core.data.schemas.event.EventSchema
import dev.catbit.mosaic.core.data.schemas.event.trigger.triggers.OnClickEventTrigger
import dev.catbit.mosaic.core.data.schemas.icon.IconSchema
import dev.catbit.mosaic.core.data.schemas.tile.TileSchema
import dev.catbit.mosaic.core.data.schemas.color.ColorSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.FloatingActionButtonElevationSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ShapeSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.StyleSchema
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import dev.catbit.mosaic.core.serialization.serializers.SerializableImmutableList

/**
 * Renders a Material 3 floating action button sized by [size], using the Material 3 names:
 * [Size.SMALL] → `SmallFloatingActionButton` (40dp), [Size.STANDARD] → `FloatingActionButton` (56dp),
 * [Size.EXPRESSIVE_MEDIUM] → `MediumFloatingActionButton` (80dp, experimental), [Size.LARGE] →
 * `LargeFloatingActionButton` (96dp). [Size.DEFAULT] and [Size.MEDIUM] are the original names, kept so existing
 * JSON keeps rendering the same: [Size.DEFAULT] is [Size.SMALL] and [Size.MEDIUM] is [Size.STANDARD] (56dp, not the
 * 80dp Material 3 medium). Renders [icon] with its color, size and style applied.
 *
 * **Shape:** [shape] is any [ShapeSchema] for the container. When `null` each size keeps its own default shape
 * (`FloatingActionButtonDefaults.smallShape`, `shape`, `mediumShape` or `largeShape`).
 *
 * **Colors:** [containerColor] and [contentColor] are passed straight to the composable, because Compose has no
 * colors type for the FAB. When [containerColor] is `null` the FAB keeps its default container color. When
 * [contentColor] is `null` it is the color Compose picks to contrast with the container color in use, so setting
 * only [containerColor] also changes the content color to stay readable.
 *
 * **Elevation:** [elevation] overrides the default, pressed, focused and hovered elevations; a state left `null`
 * keeps the default of the floating action button.
 *
 * **No `enabled`/`loading`:** the Material 3 FAB composables intentionally have no `enabled`
 * parameter — per Material Design guidance, a FAB represents a screen's primary action, and a
 * disabled-but-visible FAB fights that emphasis. Use this tile's inherited [visibility] to hide
 * the FAB entirely when its action isn't currently available, instead of disabling it in place.
 *
 * **Triggers dispatched:**
 * - `OnClickEventTrigger` — fired when the FAB is tapped.
 */
@Immutable
@Triggers([OnClickEventTrigger::class])
@Serializable
@SerialName("FloatingActionButton")
data class FloatingActionButtonTileSchema(
    @SerialName("id") override val id: String,
    @SerialName("events") override val events: SerializableImmutableList<EventSchema>?,
    @SerialName("style") override val style: StyleSchema,
    @SerialName("searchableTerms") override val searchableTerms: SerializableImmutableList<String>?,
    @SerialName("visibility") override val visibility: TileSchema.Visibility,
    @SerialName("icon") val icon: IconSchema,
    @SerialName("size") val size: Size,
    @SerialName("shape") val shape: ShapeSchema? = null,
    @SerialName("containerColor") val containerColor: ColorSchema? = null,
    @SerialName("contentColor") val contentColor: ColorSchema? = null,
    @SerialName("elevation") val elevation: FloatingActionButtonElevationSchema? = null,
) : TileSchema {

    enum class Size {
        DEFAULT, MEDIUM, LARGE, SMALL, STANDARD, EXPRESSIVE_MEDIUM
    }
}
