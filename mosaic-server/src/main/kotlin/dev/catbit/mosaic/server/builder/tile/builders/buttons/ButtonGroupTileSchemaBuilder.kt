package dev.catbit.mosaic.server.builder.tile.builders.buttons

import dev.catbit.mosaic.core.data.schemas.icon.IconSchema
import dev.catbit.mosaic.core.data.schemas.tile.TileSchema
import dev.catbit.mosaic.core.data.schemas.tile.placement.AlignmentSchema
import dev.catbit.mosaic.core.data.schemas.tile.placement.ArrangementSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.buttons.ButtonGroupTileSchema
import dev.catbit.mosaic.core.extensions.randomId
import dev.catbit.mosaic.server.builder.GenericBuilder
import dev.catbit.mosaic.server.builder.GenericBuilderScope
import dev.catbit.mosaic.server.builder.event.EventSchemaBuilderScope
import dev.catbit.mosaic.server.builder.style.StyleSchemaBuilderScope
import dev.catbit.mosaic.server.builder.tile.TileSchemaBuilder
import dev.catbit.mosaic.server.builder.tile.TileSchemaBuilderScope
import dev.catbit.mosaic.server.builder.tile.visible
import kotlinx.collections.immutable.toImmutableList

internal class ButtonGroupTileSchemaBuilder(
    private val id: String,
    private val events: EventSchemaBuilderScope.() -> Unit,
    private val style: StyleSchemaBuilderScope.() -> Unit,
    private val searchableTerms: List<String>?,
    private val visibility: TileSchema.Visibility,
    private val items: ButtonGroupItemSchemaBuilderScope.() -> Unit,
    private val expandedRatio: Float?,
    private val arrangement: ArrangementSchema.Horizontal?,
    private val verticalAlignment: AlignmentSchema.Vertical?
) : TileSchemaBuilder<ButtonGroupTileSchema>() {

    override fun build() = ButtonGroupTileSchema(
        id = id,
        events = EventSchemaBuilderScope().apply(events).build(),
        style = StyleSchemaBuilderScope().apply(style).buildStyle(),
        searchableTerms = searchableTerms?.toImmutableList(),
        visibility = visibility,
        items = ButtonGroupItemSchemaBuilderScope().apply(items).build(),
        expandedRatio = expandedRatio,
        arrangement = arrangement,
        verticalAlignment = verticalAlignment
    )
}

/**
 * Declares a `ButtonGroup` tile: a Material 3 (expressive, experimental) row of buttons that overflows into a menu.
 *
 * @param expandedRatio How much the pressed item grows; `0f` disables the animation. Defaults to `null`, the Compose default (`0.15f`).
 * @param arrangement Horizontal placement of the items. Defaults to the Compose default.
 * @param verticalAlignment Vertical alignment of an item shorter than the others. Defaults to the Compose default (top). With a fixed or fill height every item is stretched to it, so it has no effect.
 * @param items Declares the items with `clickableItem` and `toggleableItem`; the ones that do not fit go to the overflow menu.
 */
fun TileSchemaBuilderScope.ButtonGroup(
    id: String = randomId(),
    events: EventSchemaBuilderScope.() -> Unit = {},
    style: StyleSchemaBuilderScope.() -> Unit = {},
    visibility: TileSchema.Visibility = visible(),
    searchableTerms: List<String>? = null,
    expandedRatio: Float? = null,
    arrangement: ArrangementSchema.Horizontal? = null,
    verticalAlignment: AlignmentSchema.Vertical? = null,
    items: ButtonGroupItemSchemaBuilderScope.() -> Unit
) {
    addBuilder(
        ButtonGroupTileSchemaBuilder(
            id = id,
            events = events,
            style = style,
            searchableTerms = searchableTerms,
            visibility = visibility,
            items = items,
            expandedRatio = expandedRatio,
            arrangement = arrangement,
            verticalAlignment = verticalAlignment
        )
    )
}

class ButtonGroupItemSchemaBuilder(
    private val id: String,
    private val label: String,
    private val icon: IconSchema?,
    private val checked: Boolean?,
    private val weight: Float?,
    private val enabled: Boolean?
) : GenericBuilder<ButtonGroupTileSchema.ButtonGroupItem>() {

    override fun build() = ButtonGroupTileSchema.ButtonGroupItem(
        id = id,
        label = label,
        icon = icon,
        checked = checked,
        weight = weight,
        enabled = enabled
    )
}

class ButtonGroupItemSchemaBuilderScope :
    GenericBuilderScope<ButtonGroupTileSchema.ButtonGroupItem, ButtonGroupItemSchemaBuilder>() {

    /**
     * Declares a clickable item of a `ButtonGroup`.
     *
     * @param id Identifier carried by `onButtonGroupItemClick` when this item is tapped.
     * @param label Text of the button.
     * @param icon Icon drawn before the label. Defaults to none.
     * @param weight Relative width of the item. Defaults to `null`, which sizes it by its content.
     * @param enabled `false` turns the item off: it fires nothing. Defaults to `null`, which is `true`.
     */
    fun clickableItem(
        id: String,
        label: String,
        icon: IconSchema? = null,
        weight: Float? = null,
        enabled: Boolean? = null
    ) {
        addBuilder(ButtonGroupItemSchemaBuilder(id, label, icon, null, weight, enabled))
    }

    /**
     * Declares a toggleable item of a `ButtonGroup`, which keeps its checked state in the client.
     *
     * @param id Identifier carried by `onButtonGroupItemClick` when this item is tapped.
     * @param label Text of the button.
     * @param checked Current state; a tap flips it. Fires `onCheck`/`onUncheck` and `onCheckChanged` with the id as data.
     * @param icon Icon drawn before the label. Defaults to none.
     * @param weight Relative width of the item. Defaults to `null`, which sizes it by its content.
     * @param enabled `false` turns the item off: it fires nothing. Defaults to `null`, which is `true`.
     */
    fun toggleableItem(
        id: String,
        label: String,
        checked: Boolean,
        icon: IconSchema? = null,
        weight: Float? = null,
        enabled: Boolean? = null
    ) {
        addBuilder(ButtonGroupItemSchemaBuilder(id, label, icon, checked, weight, enabled))
    }
}
