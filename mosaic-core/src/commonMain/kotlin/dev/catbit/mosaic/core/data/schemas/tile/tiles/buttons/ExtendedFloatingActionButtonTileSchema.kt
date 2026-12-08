package dev.catbit.mosaic.core.data.schemas.tile.tiles.buttons

import androidx.compose.runtime.Immutable
import dev.catbit.mosaic.core.annotations.Triggers
import dev.catbit.mosaic.core.data.schemas.color.ColorSchema
import dev.catbit.mosaic.core.data.schemas.event.EventSchema
import dev.catbit.mosaic.core.data.schemas.event.trigger.triggers.OnClickEventTrigger
import dev.catbit.mosaic.core.data.schemas.icon.IconSchema
import dev.catbit.mosaic.core.data.schemas.tile.TileSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.FloatingActionButtonElevationSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ShapeSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.StyleSchema
import dev.catbit.mosaic.core.serialization.serializers.SerializableImmutableList
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Renders a Material 3 extended floating action button: a floating action button with a text label, sized by [size]:
 * [Size.DEFAULT] → `ExtendedFloatingActionButton`, [Size.SMALL] → `SmallExtendedFloatingActionButton`,
 * [Size.MEDIUM] → `MediumExtendedFloatingActionButton`, [Size.LARGE] → `LargeExtendedFloatingActionButton`.
 *
 * **Content:** [text] is the label and [icon], when set, is drawn before it. When [expanded] is `false` the button
 * collapses to the icon only; without an [icon] there is nothing to collapse to, so the label stays. [expanded]
 * `null` keeps the Compose default (`true`).
 *
 * **Shape, colors, elevation:** [shape], [containerColor], [contentColor] and [elevation] mean what they mean on
 * `FloatingActionButton`: each left `null` keeps the Compose default of the chosen [size], and when only
 * [containerColor] is set the content color becomes the one that contrasts with it.
 *
 * **No `enabled`:** like the other floating action buttons, the composable has no `enabled` parameter; use the
 * inherited [visibility] to hide the button when its action is not available.
 *
 * **Triggers dispatched:**
 * - `OnClickEventTrigger` — fired when the button is tapped.
 */
@Immutable
@Triggers([OnClickEventTrigger::class])
@Serializable
@SerialName("ExtendedFloatingActionButton")
data class ExtendedFloatingActionButtonTileSchema(
    @SerialName("id") override val id: String,
    @SerialName("events") override val events: SerializableImmutableList<EventSchema>?,
    @SerialName("style") override val style: StyleSchema,
    @SerialName("searchableTerms") override val searchableTerms: SerializableImmutableList<String>?,
    @SerialName("visibility") override val visibility: TileSchema.Visibility,
    @SerialName("text") val text: String,
    @SerialName("icon") val icon: IconSchema? = null,
    @SerialName("expanded") val expanded: Boolean? = null,
    @SerialName("size") val size: Size = Size.DEFAULT,
    @SerialName("shape") val shape: ShapeSchema? = null,
    @SerialName("containerColor") val containerColor: ColorSchema? = null,
    @SerialName("contentColor") val contentColor: ColorSchema? = null,
    @SerialName("elevation") val elevation: FloatingActionButtonElevationSchema? = null,
) : TileSchema {

    enum class Size {
        @SerialName("default") DEFAULT,
        @SerialName("small") SMALL,
        @SerialName("medium") MEDIUM,
        @SerialName("large") LARGE
    }
}
