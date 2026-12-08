package dev.catbit.mosaic.server.builder.tile.builders.buttons

import dev.catbit.mosaic.core.data.schemas.color.ColorSchema
import dev.catbit.mosaic.core.data.schemas.icon.IconSchema
import dev.catbit.mosaic.core.data.schemas.tile.TileSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.FloatingActionButtonElevationSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ShapeSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.buttons.ExtendedFloatingActionButtonTileSchema
import dev.catbit.mosaic.core.extensions.randomId
import dev.catbit.mosaic.server.builder.event.EventSchemaBuilderScope
import dev.catbit.mosaic.server.builder.style.StyleSchemaBuilderScope
import dev.catbit.mosaic.server.builder.tile.TileSchemaBuilder
import dev.catbit.mosaic.server.builder.tile.TileSchemaBuilderScope
import dev.catbit.mosaic.server.builder.tile.visible
import kotlinx.collections.immutable.toImmutableList

internal class ExtendedFloatingActionButtonTileSchemaBuilder(
    private val id: String,
    private val events: EventSchemaBuilderScope.() -> Unit,
    private val style: StyleSchemaBuilderScope.() -> Unit,
    private val searchableTerms: List<String>?,
    private val visibility: TileSchema.Visibility,
    private val text: String,
    private val icon: IconSchema?,
    private val expanded: Boolean?,
    private val size: ExtendedFloatingActionButtonTileSchema.Size,
    private val shape: ShapeSchema?,
    private val containerColor: ColorSchema?,
    private val contentColor: ColorSchema?,
    private val elevation: FloatingActionButtonElevationSchema?
) : TileSchemaBuilder<ExtendedFloatingActionButtonTileSchema>() {

    override fun build() = ExtendedFloatingActionButtonTileSchema(
        id = id,
        events = EventSchemaBuilderScope().apply(events).build(),
        style = StyleSchemaBuilderScope().apply(style).buildStyle(),
        searchableTerms = searchableTerms?.toImmutableList(),
        visibility = visibility,
        text = text,
        icon = icon,
        expanded = expanded,
        size = size,
        shape = shape,
        containerColor = containerColor,
        contentColor = contentColor,
        elevation = elevation
    )
}

/**
 * Declares an `ExtendedFloatingActionButton` tile: a floating action button with a text label.
 *
 * @param text Label of the button.
 * @param icon Icon drawn before the label. Defaults to none.
 * @param expanded `false` collapses the button to its icon (needs an [icon]). Defaults to `null`, which is `true`.
 * @param size Size of the button; use [defaultExtendedFloatingActionButton], [smallExtendedFloatingActionButton], [mediumExtendedFloatingActionButton] or [largeExtendedFloatingActionButton]. Defaults to the default size.
 * @param shape Shape of the container. Defaults to the shape of the chosen size.
 * @param containerColor Container color. Defaults to the Compose default.
 * @param contentColor Content color. Defaults to the color that contrasts with the container.
 * @param elevation Elevation per state; each state left out keeps its default.
 */
fun TileSchemaBuilderScope.ExtendedFloatingActionButton(
    id: String = randomId(),
    events: EventSchemaBuilderScope.() -> Unit = {},
    style: StyleSchemaBuilderScope.() -> Unit = {
        size(
            width = wrapHorizontally(),
            height = wrapVertically()
        )
    },
    visibility: TileSchema.Visibility = visible(),
    searchableTerms: List<String>? = null,
    text: String,
    icon: IconSchema? = null,
    expanded: Boolean? = null,
    size: ExtendedFloatingActionButtonTileSchema.Size = defaultExtendedFloatingActionButton(),
    shape: ShapeSchema? = null,
    containerColor: ColorSchema? = null,
    contentColor: ColorSchema? = null,
    elevation: FloatingActionButtonElevationSchema? = null
) {
    addBuilder(
        ExtendedFloatingActionButtonTileSchemaBuilder(
            id = id,
            events = events,
            style = style,
            searchableTerms = searchableTerms,
            visibility = visibility,
            text = text,
            icon = icon,
            expanded = expanded,
            size = size,
            shape = shape,
            containerColor = containerColor,
            contentColor = contentColor,
            elevation = elevation
        )
    )
}

fun defaultExtendedFloatingActionButton() = ExtendedFloatingActionButtonTileSchema.Size.DEFAULT

fun smallExtendedFloatingActionButton() = ExtendedFloatingActionButtonTileSchema.Size.SMALL

fun mediumExtendedFloatingActionButton() = ExtendedFloatingActionButtonTileSchema.Size.MEDIUM

fun largeExtendedFloatingActionButton() = ExtendedFloatingActionButtonTileSchema.Size.LARGE
