package dev.catbit.mosaic.server.builder.tile.builders.buttons

import dev.catbit.mosaic.core.data.schemas.icon.IconSchema
import dev.catbit.mosaic.core.data.schemas.tile.TileSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.BorderStrokeSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.IconToggleButtonColorsSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ShapeSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.buttons.IconToggleButtonTileSchema
import dev.catbit.mosaic.core.extensions.randomId
import dev.catbit.mosaic.server.builder.event.EventSchemaBuilderScope
import dev.catbit.mosaic.server.builder.style.StyleSchemaBuilderScope
import dev.catbit.mosaic.server.builder.tile.TileSchemaBuilder
import dev.catbit.mosaic.server.builder.tile.TileSchemaBuilderScope
import dev.catbit.mosaic.server.builder.tile.visible
import kotlinx.collections.immutable.toImmutableList

internal class IconToggleButtonTileSchemaBuilder(
    private val id: String,
    private val events: EventSchemaBuilderScope.() -> Unit,
    private val style: StyleSchemaBuilderScope.() -> Unit,
    private val searchableTerms: List<String>?,
    private val visibility: TileSchema.Visibility,
    private val icon: IconSchema,
    private val checked: Boolean,
    private val checkedIcon: IconSchema?,
    private val enabled: Boolean?,
    private val buttonType: IconToggleButtonTileSchema.Type,
    private val colors: IconToggleButtonColorsSchema?,
    private val shape: ShapeSchema?,
    private val border: BorderStrokeSchema?
) : TileSchemaBuilder<IconToggleButtonTileSchema>() {

    override fun build() = IconToggleButtonTileSchema(
        id = id,
        events = EventSchemaBuilderScope().apply(events).build(),
        style = StyleSchemaBuilderScope().apply(style).buildStyle(),
        searchableTerms = searchableTerms?.toImmutableList(),
        visibility = visibility,
        icon = icon,
        checked = checked,
        checkedIcon = checkedIcon,
        enabled = enabled,
        buttonType = buttonType,
        colors = colors,
        shape = shape,
        border = border
    )
}

/**
 * Declares an `IconToggleButton` tile: a Material 3 icon button that keeps an on/off state.
 *
 * @param icon Icon drawn unchecked, and checked too when [checkedIcon] is `null`.
 * @param checked Current state; a tap flips it in the client. Fires `onCheck`/`onUncheck` and `onCheckChanged`.
 * @param checkedIcon Icon drawn while checked. Defaults to `null`, which draws [icon].
 * @param enabled `false` makes the button ignore taps. Defaults to `null`, which is `true`.
 * @param buttonType Variant; use [defaultIconToggleButton], [filledIconToggleButton], [filledTonalIconToggleButton] or [outlinedIconToggleButton]. Defaults to the default one.
 * @param colors Color overrides; see [iconToggleButtonColors]. Defaults to the colors of the variant.
 * @param shape Shape of the container. Defaults to the shape of the variant.
 * @param border Outline of the outlined variant. Defaults to the outline Compose draws.
 */
fun TileSchemaBuilderScope.IconToggleButton(
    id: String = randomId(),
    events: EventSchemaBuilderScope.() -> Unit = {},
    style: StyleSchemaBuilderScope.() -> Unit = {},
    visibility: TileSchema.Visibility = visible(),
    searchableTerms: List<String>? = null,
    icon: IconSchema,
    checked: Boolean,
    checkedIcon: IconSchema? = null,
    enabled: Boolean? = null,
    buttonType: IconToggleButtonTileSchema.Type = defaultIconToggleButton(),
    colors: IconToggleButtonColorsSchema? = null,
    shape: ShapeSchema? = null,
    border: BorderStrokeSchema? = null
) {
    addBuilder(
        IconToggleButtonTileSchemaBuilder(
            id = id,
            events = events,
            style = style,
            searchableTerms = searchableTerms,
            visibility = visibility,
            icon = icon,
            checked = checked,
            checkedIcon = checkedIcon,
            enabled = enabled,
            buttonType = buttonType,
            colors = colors,
            shape = shape,
            border = border
        )
    )
}

fun defaultIconToggleButton() = IconToggleButtonTileSchema.Type.DEFAULT

fun filledIconToggleButton() = IconToggleButtonTileSchema.Type.FILLED

fun filledTonalIconToggleButton() = IconToggleButtonTileSchema.Type.FILLED_TONAL

fun outlinedIconToggleButton() = IconToggleButtonTileSchema.Type.OUTLINED
