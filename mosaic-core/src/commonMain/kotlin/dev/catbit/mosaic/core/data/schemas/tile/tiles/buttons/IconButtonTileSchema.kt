package dev.catbit.mosaic.core.data.schemas.tile.tiles.buttons

import androidx.compose.runtime.Immutable
import dev.catbit.mosaic.core.annotations.Triggers
import dev.catbit.mosaic.core.data.schemas.event.EventSchema
import dev.catbit.mosaic.core.data.schemas.event.trigger.triggers.OnClickEventTrigger
import dev.catbit.mosaic.core.data.schemas.icon.IconSchema
import dev.catbit.mosaic.core.data.schemas.tile.TileSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.BorderStrokeSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.IconButtonColorsSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ShapeSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.StyleSchema
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import dev.catbit.mosaic.core.serialization.serializers.SerializableImmutableList

/**
 * Renders a Material 3 icon button. The concrete composable is picked by [buttonType]:
 * [Type.DEFAULT] → `IconButton`, [Type.FILLED] → `FilledIconButton`, [Type.FILLED_TONAL] →
 * `FilledTonalIconButton`, [Type.OUTLINED] → `OutlinedIconButton`.
 *
 * **Content:** when [loading] is `true` the button shows a 24dp `CircularProgressIndicator`
 * (2dp stroke, round cap, tinted with `LocalContentColor`); otherwise it renders [icon] with
 * its color, size and style applied.
 *
 * **Colors:** [colors] overrides the container, content, disabled container and disabled content colors. Each one
 * that is set replaces the matching color of the selected variant's own default colors (`iconButtonColors()`,
 * `filledIconButtonColors()`, `filledTonalIconButtonColors()` or `outlinedIconButtonColors()`); every one left
 * `null` keeps that default.
 *
 * **Shape:** [shape] is any [ShapeSchema] and applies to all four variants. When `null` the variant keeps its
 * default shape (`IconButtonDefaults.standardShape`, `filledShape` or `outlinedShape`).
 *
 * **Border:** [border] is the button's own border, drawn along its [shape]. Only the outlined variant takes a
 * border in Compose, so it replaces that variant's default outline and has no effect on the other three. It is
 * not `style.border`, which wraps the whole tile box and takes its corners from its own radius.
 *
 * **Enabled state:** the button is interactive only when [enabled] is `true` **and** [loading]
 * is `false` — the two are combined into the single `enabled` the Material composable receives,
 * so a loading button is disabled for real: it takes Material's disabled colors and is reported
 * as disabled to accessibility services. A slow action therefore cannot be submitted twice.
 *
 * **Badge:** [badge] is an optional tile (typically a `Badge`) drawn at the top end of the button's icon, as a
 * Compose `BadgedBox` does, overlapping the icon without enlarging the button; tapping the button still fires its
 * events. It is a child tile: it can be found by its id and updated with `UpdateTiles`. It is not drawn while
 * [loading] is `true`.
 *
 * **Triggers dispatched:**
 * - `OnClickEventTrigger` — fired when the button is tapped while interactive.
 */
@Immutable
@Triggers([OnClickEventTrigger::class])
@Serializable
@SerialName("IconButton")
data class IconButtonTileSchema(
    @SerialName("id") override val id: String,
    @SerialName("events") override val events: SerializableImmutableList<EventSchema>?,
    @SerialName("style") override val style: StyleSchema,
    @SerialName("searchableTerms") override val searchableTerms: SerializableImmutableList<String>?,
    @SerialName("visibility") override val visibility: TileSchema.Visibility,
    @SerialName("icon") val icon: IconSchema,
    @SerialName("buttonType") val buttonType: Type = Type.DEFAULT,
    @SerialName("loading") val loading: Boolean = false,
    @SerialName("enabled") val enabled: Boolean,
    @SerialName("colors") val colors: IconButtonColorsSchema? = null,
    @SerialName("shape") val shape: ShapeSchema? = null,
    @SerialName("border") val border: BorderStrokeSchema? = null,
    @SerialName("badge") val badge: TileSchema? = null,
) : TileSchema {

    enum class Type {
        DEFAULT,
        FILLED,
        FILLED_TONAL,
        OUTLINED,
    }
}
