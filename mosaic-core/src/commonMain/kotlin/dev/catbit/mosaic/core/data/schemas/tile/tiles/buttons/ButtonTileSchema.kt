package dev.catbit.mosaic.core.data.schemas.tile.tiles.buttons

import androidx.compose.runtime.Immutable
import dev.catbit.mosaic.core.annotations.Triggers
import dev.catbit.mosaic.core.data.schemas.event.EventSchema
import dev.catbit.mosaic.core.data.schemas.event.trigger.triggers.OnClickEventTrigger
import dev.catbit.mosaic.core.data.schemas.icon.IconSchema
import dev.catbit.mosaic.core.data.schemas.tile.TileSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.BorderStrokeSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ButtonColorsSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ButtonElevationSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.PaddingSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ShapeSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.StyleSchema
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import dev.catbit.mosaic.core.serialization.serializers.SerializableImmutableList

/**
 * Renders a Material 3 button. The concrete composable is picked by [buttonType]:
 * [Type.FILLED] → `Button`, [Type.ELEVATED] → `ElevatedButton`, [Type.FILLED_TONAL] →
 * `FilledTonalButton`, [Type.OUTLINED] → `OutlinedButton`, [Type.TEXT] → `TextButton`.
 *
 * **Content:** when [loading] is `true` the button shows a 24dp `CircularProgressIndicator`
 * (2dp stroke, round cap, tinted with `LocalContentColor`) instead of its normal content.
 * Otherwise it renders [text] together with the optional [icon], ordered by [iconPosition]
 * ([IconPosition.START] → icon, 8dp spacer, text; [IconPosition.END] → text, 8dp spacer, icon).
 *
 * **Shape:** [shape] is any [ShapeSchema] and is the shape of the button's container. When it is `null`
 * the button keeps the default shape of its variant (`ButtonDefaults.shape` and its siblings), which is
 * fully rounded. For the square corners the former `SQUARE` value gave, use the medium theme shape token.
 *
 * **Colors:** [colors] overrides the container, content, disabled container and disabled content colors. Each
 * one that is set replaces the matching color of the selected variant's own default colors
 * (`ButtonDefaults.buttonColors()`, `elevatedButtonColors()`, `filledTonalButtonColors()`,
 * `outlinedButtonColors()` or `textButtonColors()`); every one left `null` keeps that default.
 *
 * **Elevation:** [elevation] overrides the default, pressed, focused, hovered and disabled elevations. A state
 * left `null` keeps the default of the selected variant. The outlined and text variants have no elevation by
 * default, so for them a state left `null` is `0`.
 *
 * **Border:** [border] is the button's own border, drawn along its [shape], and replaces the default outline of
 * the outlined variant. It is not `style.border`, which wraps the whole tile box and takes its corners from its
 * own radius.
 *
 * **Content padding:** [contentPadding] replaces the space between the button's container edge and its
 * content. It is not `style.padding`, which sits outside the container. When `null` the variant keeps its
 * default content padding.
 *
 * **Enabled state:** the button is interactive only when [enabled] is `true` **and** [loading]
 * is `false` — the two are combined into the single `enabled` the Material button receives, so
 * a loading button is disabled for real: it takes Material's disabled colors and is reported as
 * disabled to accessibility services. A slow action therefore cannot be submitted twice.
 *
 * **Triggers dispatched:**
 * - `OnClickEventTrigger` — fired when the button is tapped while interactive.
 */
@Immutable
@Triggers([OnClickEventTrigger::class])
@Serializable
@SerialName("Button")
data class ButtonTileSchema(
    @SerialName("id") override val id: String,
    @SerialName("events") override val events: SerializableImmutableList<EventSchema>?,
    @SerialName("style") override val style: StyleSchema,
    @SerialName("searchableTerms") override val searchableTerms: SerializableImmutableList<String>?,
    @SerialName("visibility") override val visibility: TileSchema.Visibility,
    @SerialName("text") val text: String,
    @SerialName("icon") val icon: IconSchema? = null,
    @SerialName("buttonType") val buttonType: Type = Type.FILLED,
    @SerialName("shape") val shape: ShapeSchema? = null,
    @SerialName("loading") val loading: Boolean = false,
    @SerialName("enabled") val enabled: Boolean = true,
    @SerialName("iconPosition") val iconPosition: IconPosition = IconPosition.START,
    @SerialName("colors") val colors: ButtonColorsSchema? = null,
    @SerialName("elevation") val elevation: ButtonElevationSchema? = null,
    @SerialName("border") val border: BorderStrokeSchema? = null,
    @SerialName("contentPadding") val contentPadding: PaddingSchema? = null
) : TileSchema {

    enum class Type {
        FILLED,
        ELEVATED,
        FILLED_TONAL,
        OUTLINED,
        TEXT
    }

    enum class IconPosition {
        START, END
    }
}