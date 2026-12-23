package dev.catbit.mosaic.server.builder.tile.builders.buttons

import dev.catbit.mosaic.core.data.schemas.color.ColorSchema
import dev.catbit.mosaic.core.data.schemas.icon.IconSchema
import dev.catbit.mosaic.core.data.schemas.tile.TileSchema
import dev.catbit.mosaic.core.data.schemas.tile.placement.AlignmentSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.buttons.FloatingActionButtonMenuTileSchema
import dev.catbit.mosaic.core.extensions.randomId
import dev.catbit.mosaic.server.builder.GenericBuilder
import dev.catbit.mosaic.server.builder.GenericBuilderScope
import dev.catbit.mosaic.server.builder.event.EventSchemaBuilderScope
import dev.catbit.mosaic.server.builder.style.StyleSchemaBuilderScope
import dev.catbit.mosaic.server.builder.tile.TileSchemaBuilder
import dev.catbit.mosaic.server.builder.tile.TileSchemaBuilderScope
import dev.catbit.mosaic.server.builder.tile.visible
import kotlinx.collections.immutable.toImmutableList

internal class FloatingActionButtonMenuTileSchemaBuilder(
    private val id: String,
    private val events: EventSchemaBuilderScope.() -> Unit,
    private val style: StyleSchemaBuilderScope.() -> Unit,
    private val searchableTerms: List<String>?,
    private val visibility: TileSchema.Visibility,
    private val icon: IconSchema,
    private val items: FabMenuItemSchemaBuilderScope.() -> Unit,
    private val checkedIcon: IconSchema?,
    private val expanded: Boolean?,
    private val itemsAlignment: AlignmentSchema.Horizontal?,
    private val buttonContainerColor: ColorSchema?,
    private val buttonCheckedContainerColor: ColorSchema?,
    private val size: FloatingActionButtonMenuTileSchema.Size?
) : TileSchemaBuilder<FloatingActionButtonMenuTileSchema>() {

    override fun build() = FloatingActionButtonMenuTileSchema(
        id = id,
        events = EventSchemaBuilderScope().apply(events).build(),
        style = StyleSchemaBuilderScope().apply(style).buildStyle(),
        searchableTerms = searchableTerms?.toImmutableList(),
        visibility = visibility,
        icon = icon,
        items = FabMenuItemSchemaBuilderScope().apply(items).build(),
        checkedIcon = checkedIcon,
        expanded = expanded,
        itemsAlignment = itemsAlignment,
        buttonContainerColor = buttonContainerColor,
        buttonCheckedContainerColor = buttonCheckedContainerColor,
        size = size
    )
}

/**
 * Declares a `FloatingActionButtonMenu` tile: a Material 3 (expressive, experimental) toggle button that opens a menu
 * of labeled action items.
 *
 * @param icon Icon of the toggle button while the menu is closed. Its `color` defaults to the Compose one; its `size` is ignored, because the button animates it.
 * @param checkedIcon Icon of the toggle button while open. Defaults to `null`, which is the `close` icon. Its `color` and `size` work as those of `icon`.
 * @param expanded `true` opens the menu. A tap on the toggle changes it in the client. Defaults to `null`, which is closed.
 * @param itemsAlignment Horizontal alignment of the items. Defaults to `null`, which is the end.
 * @param buttonContainerColor Toggle button color while closed. Defaults to the Compose color.
 * @param buttonCheckedContainerColor Toggle button color while open. Defaults to the Compose color.
 * @param size Toggle button size; use `defaultFabMenuSize()`, `mediumFabMenuSize()` or `largeFabMenuSize()`. Defaults to the default size.
 * @param items Declares the menu entries with `item`; a tap fires `onFabMenuItemClick` with the id.
 */
fun TileSchemaBuilderScope.FloatingActionButtonMenu(
    id: String = randomId(),
    events: EventSchemaBuilderScope.() -> Unit = {},
    style: StyleSchemaBuilderScope.() -> Unit = {},
    visibility: TileSchema.Visibility = visible(),
    searchableTerms: List<String>? = null,
    icon: IconSchema,
    checkedIcon: IconSchema? = null,
    expanded: Boolean? = null,
    itemsAlignment: AlignmentSchema.Horizontal? = null,
    buttonContainerColor: ColorSchema? = null,
    buttonCheckedContainerColor: ColorSchema? = null,
    size: FloatingActionButtonMenuTileSchema.Size? = null,
    items: FabMenuItemSchemaBuilderScope.() -> Unit
) {
    addBuilder(
        FloatingActionButtonMenuTileSchemaBuilder(
            id = id,
            events = events,
            style = style,
            searchableTerms = searchableTerms,
            visibility = visibility,
            icon = icon,
            items = items,
            checkedIcon = checkedIcon,
            expanded = expanded,
            itemsAlignment = itemsAlignment,
            buttonContainerColor = buttonContainerColor,
            buttonCheckedContainerColor = buttonCheckedContainerColor,
            size = size
        )
    )
}

fun defaultFabMenuSize() = FloatingActionButtonMenuTileSchema.Size.DEFAULT

fun mediumFabMenuSize() = FloatingActionButtonMenuTileSchema.Size.MEDIUM

fun largeFabMenuSize() = FloatingActionButtonMenuTileSchema.Size.LARGE

class FabMenuItemSchemaBuilder(
    private val id: String,
    private val label: String,
    private val icon: IconSchema,
    private val containerColor: ColorSchema?,
    private val contentColor: ColorSchema?
) : GenericBuilder<FloatingActionButtonMenuTileSchema.FabMenuItem>() {

    override fun build() = FloatingActionButtonMenuTileSchema.FabMenuItem(
        id = id,
        label = label,
        icon = icon,
        containerColor = containerColor,
        contentColor = contentColor
    )
}

class FabMenuItemSchemaBuilderScope :
    GenericBuilderScope<FloatingActionButtonMenuTileSchema.FabMenuItem, FabMenuItemSchemaBuilder>() {

    /**
     * Declares one entry of a `FloatingActionButtonMenu`.
     *
     * @param id Identifier carried by `onFabMenuItemClick` when tapped.
     * @param label Text of the entry.
     * @param icon Icon of the entry.
     * @param containerColor Color of the entry. Defaults to the Compose color.
     * @param contentColor Color of the entry content. Defaults to the color that contrasts with the container.
     */
    fun item(
        id: String,
        label: String,
        icon: IconSchema,
        containerColor: ColorSchema? = null,
        contentColor: ColorSchema? = null
    ) {
        addBuilder(FabMenuItemSchemaBuilder(id, label, icon, containerColor, contentColor))
    }
}
