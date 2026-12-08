package dev.catbit.mosaic.server.builder.tile.builders.buttons

import dev.catbit.mosaic.core.data.schemas.icon.IconSchema
import dev.catbit.mosaic.core.data.schemas.tile.TileSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.BorderStrokeSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ButtonElevationSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.PaddingSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ToggleButtonColorsSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ToggleButtonShapesSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.buttons.ToggleButtonTileSchema
import dev.catbit.mosaic.core.extensions.randomId
import dev.catbit.mosaic.server.builder.event.EventSchemaBuilderScope
import dev.catbit.mosaic.server.builder.style.StyleSchemaBuilderScope
import dev.catbit.mosaic.server.builder.tile.TileSchemaBuilder
import dev.catbit.mosaic.server.builder.tile.TileSchemaBuilderScope
import dev.catbit.mosaic.server.builder.tile.visible
import kotlinx.collections.immutable.toImmutableList

internal class ToggleButtonTileSchemaBuilder(
    private val id: String,
    private val events: EventSchemaBuilderScope.() -> Unit,
    private val style: StyleSchemaBuilderScope.() -> Unit,
    private val searchableTerms: List<String>?,
    private val visibility: TileSchema.Visibility,
    private val checked: Boolean,
    private val text: String?,
    private val icon: IconSchema?,
    private val enabled: Boolean?,
    private val buttonType: ToggleButtonTileSchema.Type,
    private val shapes: ToggleButtonShapesSchema?,
    private val colors: ToggleButtonColorsSchema?,
    private val elevation: ButtonElevationSchema?,
    private val border: BorderStrokeSchema?,
    private val contentPadding: PaddingSchema?
) : TileSchemaBuilder<ToggleButtonTileSchema>() {

    override fun build() = ToggleButtonTileSchema(
        id = id,
        events = EventSchemaBuilderScope().apply(events).build(),
        style = StyleSchemaBuilderScope().apply(style).buildStyle(),
        searchableTerms = searchableTerms?.toImmutableList(),
        visibility = visibility,
        checked = checked,
        text = text,
        icon = icon,
        enabled = enabled,
        buttonType = buttonType,
        shapes = shapes,
        colors = colors,
        elevation = elevation,
        border = border,
        contentPadding = contentPadding
    )
}

/**
 * Declares a `ToggleButton` tile: a Material 3 (expressive, experimental) button that keeps an on/off state.
 *
 * @param checked Current state; a tap flips it in the client. Fires `onCheck`/`onUncheck` and `onCheckChanged`.
 * @param text Label. Defaults to none.
 * @param icon Icon drawn before the label. Defaults to none.
 * @param enabled `false` makes the button ignore taps. Defaults to `null`, which is `true`.
 * @param buttonType Variant; use [defaultToggleButton], [elevatedToggleButton], [tonalToggleButton] or [outlinedToggleButton]. Defaults to the default one.
 * @param shapes Resting, pressed and checked shapes; see [toggleButtonShapes]. Defaults to the Compose shapes.
 * @param colors Color overrides; see [toggleButtonColors]. Defaults to the colors of the variant.
 * @param elevation Elevation per state, as on `Button`. Defaults to the elevation of the variant.
 * @param border Outline. Defaults to the outline of the variant.
 * @param contentPadding Inner padding. Defaults to the Compose padding.
 */
fun TileSchemaBuilderScope.ToggleButton(
    id: String = randomId(),
    events: EventSchemaBuilderScope.() -> Unit = {},
    style: StyleSchemaBuilderScope.() -> Unit = {},
    visibility: TileSchema.Visibility = visible(),
    searchableTerms: List<String>? = null,
    checked: Boolean,
    text: String? = null,
    icon: IconSchema? = null,
    enabled: Boolean? = null,
    buttonType: ToggleButtonTileSchema.Type = defaultToggleButton(),
    shapes: ToggleButtonShapesSchema? = null,
    colors: ToggleButtonColorsSchema? = null,
    elevation: ButtonElevationSchema? = null,
    border: BorderStrokeSchema? = null,
    contentPadding: PaddingSchema? = null
) {
    addBuilder(
        ToggleButtonTileSchemaBuilder(
            id = id,
            events = events,
            style = style,
            searchableTerms = searchableTerms,
            visibility = visibility,
            checked = checked,
            text = text,
            icon = icon,
            enabled = enabled,
            buttonType = buttonType,
            shapes = shapes,
            colors = colors,
            elevation = elevation,
            border = border,
            contentPadding = contentPadding
        )
    )
}

fun defaultToggleButton() = ToggleButtonTileSchema.Type.DEFAULT

fun elevatedToggleButton() = ToggleButtonTileSchema.Type.ELEVATED

fun tonalToggleButton() = ToggleButtonTileSchema.Type.TONAL

fun outlinedToggleButton() = ToggleButtonTileSchema.Type.OUTLINED
