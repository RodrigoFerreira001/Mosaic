package dev.catbit.mosaic.server.builder.tile.builders.inputs

import dev.catbit.mosaic.core.data.schemas.tile.style.CheckboxColorsSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ToggleableStateSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.inputs.TriStateCheckboxTileSchema
import dev.catbit.mosaic.core.data.schemas.tile.TileSchema
import dev.catbit.mosaic.core.extensions.randomId
import kotlinx.collections.immutable.toImmutableList
import dev.catbit.mosaic.server.builder.event.EventSchemaBuilderScope
import dev.catbit.mosaic.server.builder.style.StyleSchemaBuilderScope
import dev.catbit.mosaic.server.builder.tile.TileSchemaBuilder
import dev.catbit.mosaic.server.builder.tile.TileSchemaBuilderScope
import dev.catbit.mosaic.server.builder.tile.visible

internal class TriStateCheckboxTileSchemaBuilder(
    private val id: String,
    private val events: EventSchemaBuilderScope.() -> Unit,
    private val style: StyleSchemaBuilderScope.() -> Unit,
    private val searchableTerms: List<String>?,
    private val visibility: TileSchema.Visibility,
    private val state: ToggleableStateSchema,
    private val enabled: Boolean?,
    private val colors: CheckboxColorsSchema?
) : TileSchemaBuilder<TriStateCheckboxTileSchema>() {

    override fun build() = TriStateCheckboxTileSchema(
        id = id,
        events = EventSchemaBuilderScope().apply(events).build(),
        style = StyleSchemaBuilderScope().apply(style).buildStyle(),
        searchableTerms = searchableTerms?.toImmutableList(),
        visibility = visibility,
        state = state,
        enabled = enabled,
        colors = colors
    )
}

/**
 * Renders a Material 3 checkbox that can be on, off or indeterminate, in the [state] given. Draws only the box, with no
 * label, so pair it with a `SimpleText` inside a `Row` when a caption is needed. A tap advances the state locally on
 * the client (off or indeterminate becomes on, on becomes off), then dispatches `onCheck` (new state on) or
 * `onUncheck` (new state off), always followed by `onCheckChanged`, which carries the new state as incoming data. A
 * backend that wants another rule sets the state itself with `UpdateTiles` from `onCheckChanged`. The current state can
 * be read from this tile by its [id] via `GetData`.
 *
 * @param id Unique identifier of the tile. Defaults to a random id.
 * @param events Events owned by this tile, wired to its triggers (`onCheck`, `onUncheck`, `onCheckChanged`).
 * @param style Layout/appearance modifiers (size, padding, background, etc). Defaults to wrapping its content.
 * @param visibility Whether the tile is shown, hidden but occupies space, or removed from layout. Defaults to visible.
 * @param searchableTerms Terms used by an ancestor's search/filter to decide whether this tile matches. Defaults to none.
 * @param state The state drawn: [toggleableOn], [toggleableOff] or [toggleableIndeterminate]. Defaults to off.
 * @param enabled Whether the checkbox is interactive. Defaults to the Compose default, enabled.
 * @param colors Overrides of the checkbox colors, the same schema `Checkbox` uses. Every color left unset keeps the Compose default. Build with [checkboxColors]. Defaults to none.
 */
fun TileSchemaBuilderScope.TriStateCheckbox(
    id: String = randomId(),
    events: EventSchemaBuilderScope.() -> Unit = {},
    style: StyleSchemaBuilderScope.() -> Unit = {},
    visibility: TileSchema.Visibility = visible(),
    searchableTerms: List<String>? = null,
    state: ToggleableStateSchema = ToggleableStateSchema.OFF,
    enabled: Boolean? = null,
    colors: CheckboxColorsSchema? = null
) {
    addBuilder(
        TriStateCheckboxTileSchemaBuilder(
            id = id,
            events = events,
            style = style,
            searchableTerms = searchableTerms,
            visibility = visibility,
            state = state,
            enabled = enabled,
            colors = colors
        )
    )
}
