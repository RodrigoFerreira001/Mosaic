package dev.catbit.mosaic.server.builder.tile.builders.buttons

import dev.catbit.mosaic.core.data.schemas.icon.IconSchema
import dev.catbit.mosaic.core.data.schemas.tile.TileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.buttons.SplitButtonTileSchema
import dev.catbit.mosaic.core.extensions.randomId
import dev.catbit.mosaic.server.builder.GenericBuilder
import dev.catbit.mosaic.server.builder.GenericBuilderScope
import dev.catbit.mosaic.server.builder.event.EventSchemaBuilderScope
import dev.catbit.mosaic.server.builder.style.StyleSchemaBuilderScope
import dev.catbit.mosaic.server.builder.tile.TileSchemaBuilder
import dev.catbit.mosaic.server.builder.tile.TileSchemaBuilderScope
import dev.catbit.mosaic.server.builder.tile.visible
import kotlinx.collections.immutable.toImmutableList

internal class SplitButtonTileSchemaBuilder(
    private val id: String,
    private val events: EventSchemaBuilderScope.() -> Unit,
    private val style: StyleSchemaBuilderScope.() -> Unit,
    private val searchableTerms: List<String>?,
    private val visibility: TileSchema.Visibility,
    private val text: String,
    private val items: SplitButtonItemSchemaBuilderScope.() -> Unit,
    private val icon: IconSchema?,
    private val buttonType: SplitButtonTileSchema.Type,
    private val size: SplitButtonTileSchema.Size,
    private val enabled: Boolean?
) : TileSchemaBuilder<SplitButtonTileSchema>() {

    override fun build() = SplitButtonTileSchema(
        id = id,
        events = EventSchemaBuilderScope().apply(events).build(),
        style = StyleSchemaBuilderScope().apply(style).buildStyle(),
        searchableTerms = searchableTerms?.toImmutableList(),
        visibility = visibility,
        text = text,
        items = SplitButtonItemSchemaBuilderScope().apply(items).build(),
        icon = icon,
        buttonType = buttonType,
        size = size,
        enabled = enabled
    )
}

/**
 * Declares a `SplitButton` tile: a Material 3 (expressive, experimental) button with a primary action and a menu of
 * related actions.
 *
 * @param text Label of the leading button. Fires `onClick` when tapped.
 * @param icon Icon drawn before the label; it takes the room of its own `size`. Without a `size` it gets the one of the button size (the `icon()` helper sets 24). Defaults to none.
 * @param buttonType Variant; use [filledSplitButton], [tonalSplitButton], [elevatedSplitButton] or [outlinedSplitButton]. Defaults to filled.
 * @param size Size; use [extraSmallSplitButton], [smallSplitButton], [mediumSplitButton], [largeSplitButton] or [extraLargeSplitButton]. Defaults to small.
 * @param enabled `false` disables both buttons. Defaults to `null`, which is `true`.
 * @param items Declares the menu entries with `item`; a tap fires `onSplitButtonItemClick` with the id.
 */
fun TileSchemaBuilderScope.SplitButton(
    id: String = randomId(),
    events: EventSchemaBuilderScope.() -> Unit = {},
    style: StyleSchemaBuilderScope.() -> Unit = {},
    visibility: TileSchema.Visibility = visible(),
    searchableTerms: List<String>? = null,
    text: String,
    icon: IconSchema? = null,
    buttonType: SplitButtonTileSchema.Type = filledSplitButton(),
    size: SplitButtonTileSchema.Size = smallSplitButton(),
    enabled: Boolean? = null,
    items: SplitButtonItemSchemaBuilderScope.() -> Unit
) {
    addBuilder(
        SplitButtonTileSchemaBuilder(
            id = id,
            events = events,
            style = style,
            searchableTerms = searchableTerms,
            visibility = visibility,
            text = text,
            items = items,
            icon = icon,
            buttonType = buttonType,
            size = size,
            enabled = enabled
        )
    )
}

fun filledSplitButton() = SplitButtonTileSchema.Type.FILLED

fun tonalSplitButton() = SplitButtonTileSchema.Type.TONAL

fun elevatedSplitButton() = SplitButtonTileSchema.Type.ELEVATED

fun outlinedSplitButton() = SplitButtonTileSchema.Type.OUTLINED

fun extraSmallSplitButton() = SplitButtonTileSchema.Size.EXTRA_SMALL

fun smallSplitButton() = SplitButtonTileSchema.Size.SMALL

fun mediumSplitButton() = SplitButtonTileSchema.Size.MEDIUM

fun largeSplitButton() = SplitButtonTileSchema.Size.LARGE

fun extraLargeSplitButton() = SplitButtonTileSchema.Size.EXTRA_LARGE

class SplitButtonItemSchemaBuilder(
    private val id: String,
    private val label: String,
    private val icon: IconSchema?,
    private val enabled: Boolean?
) : GenericBuilder<SplitButtonTileSchema.SplitButtonItem>() {

    override fun build() = SplitButtonTileSchema.SplitButtonItem(
        id = id,
        label = label,
        icon = icon,
        enabled = enabled
    )
}

class SplitButtonItemSchemaBuilderScope :
    GenericBuilderScope<SplitButtonTileSchema.SplitButtonItem, SplitButtonItemSchemaBuilder>() {

    /**
     * Declares one entry of the menu of a `SplitButton`.
     *
     * @param id Identifier carried by `onSplitButtonItemClick` when this entry is tapped.
     * @param label Text of the entry.
     * @param icon Icon drawn before the label. Defaults to none.
     * @param enabled `false` turns the entry off: it fires nothing. Defaults to `null`, which is `true`.
     */
    fun item(
        id: String,
        label: String,
        icon: IconSchema? = null,
        enabled: Boolean? = null
    ) {
        addBuilder(SplitButtonItemSchemaBuilder(id, label, icon, enabled))
    }
}
