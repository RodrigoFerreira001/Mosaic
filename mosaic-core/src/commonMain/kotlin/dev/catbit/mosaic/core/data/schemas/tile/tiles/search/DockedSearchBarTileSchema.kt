package dev.catbit.mosaic.core.data.schemas.tile.tiles.search

import androidx.compose.runtime.Immutable
import dev.catbit.mosaic.core.annotations.Triggers
import dev.catbit.mosaic.core.data.schemas.color.ColorSchema
import dev.catbit.mosaic.core.data.schemas.event.EventSchema
import dev.catbit.mosaic.core.data.schemas.event.trigger.triggers.OnQueryChangedEventTrigger
import dev.catbit.mosaic.core.data.schemas.event.trigger.triggers.OnQueryClearedEventTrigger
import dev.catbit.mosaic.core.data.schemas.event.trigger.triggers.OnSearchBarCollapseEventTrigger
import dev.catbit.mosaic.core.data.schemas.event.trigger.triggers.OnSearchBarExpandEventTrigger
import dev.catbit.mosaic.core.data.schemas.event.trigger.triggers.OnSearchEventTrigger
import dev.catbit.mosaic.core.data.schemas.tile.TileSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ElevationSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ShapeSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.StyleSchema
import dev.catbit.mosaic.core.serialization.serializers.SerializableImmutableList
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Renders a native Material 3 `DockedSearchBar`: a search input that, when [expanded], drops its [suggestions] in a panel docked right under it. It is a separate tile from `SearchBar`, which is Mosaic's own search field; this one is Compose's component with its input field, divider and expand animation.
 *
 * **Query state:** typing dispatches a local event that updates the holder, so the text survives without a round trip
 * to the server; the clear button (shown once [query] has text, drawn in the [clearIconStyle] glyph style) empties it.
 * [leadingIcon] is an arbitrary tile in the leading slot; the trailing slot shows [trailingIcon] while [query] is
 * empty and the clear button once it has text.
 *
 * **Appearance:** [containerColor] and [dividerColor] are the two colors of Compose's `SearchBarColors`,
 * [tonalElevation] and [shadowElevation] its elevations, and [enabled] `false` disables the input and its clear button (`true` when
 * `null`); each left `null` keeps the Compose default.
 *
 * **Suggestions:** [suggestions] is the block of child tiles shown in the expanded panel; the server sets [expanded]
 * with `UpdateTiles` and the holder keeps the state, so expanding and collapsing by gesture needs no round trip.
 * The suggestion tiles can be found by their ids and updated with `UpdateTiles`.
 *
 * **Triggers dispatched:**
 * - `OnQueryChangedEventTrigger` — on every keystroke, with the new text as the incoming data; pressing clear also
 *   fires it, with an empty string.
 * - `OnQueryClearedEventTrigger` — when the clear button is pressed, right before the query-changed trigger above.
 * - `OnSearchEventTrigger` — when the IME "Search" action is pressed, with the current [query] as the incoming data;
 *   it also collapses the panel.
 * - `OnSearchBarExpandEventTrigger` and `OnSearchBarCollapseEventTrigger` — once each time the search bar expands or
 *   collapses, only if an event for it is declared.
 *
 * **Shape:** [shape] is the shape of the docked bar and its panel; `null` keeps `SearchBarDefaults.dockedShape`.
 */
@Immutable
@Triggers(
    [
        OnQueryChangedEventTrigger::class,
        OnQueryClearedEventTrigger::class,
        OnSearchEventTrigger::class,
        OnSearchBarExpandEventTrigger::class,
        OnSearchBarCollapseEventTrigger::class,
    ]
)
@Serializable
@SerialName("DockedSearchBar")
data class DockedSearchBarTileSchema(
    @SerialName("id") override val id: String,
    @SerialName("events") override val events: SerializableImmutableList<EventSchema>?,
    @SerialName("style") override val style: StyleSchema,
    @SerialName("searchableTerms") override val searchableTerms: SerializableImmutableList<String>?,
    @SerialName("visibility") override val visibility: TileSchema.Visibility,
    @SerialName("query") val query: String = "",
    @SerialName("placeholder") val placeholder: String? = null,
    @SerialName("leadingIcon") val leadingIcon: TileSchema? = null,
    @SerialName("trailingIcon") val trailingIcon: TileSchema? = null,
    @SerialName("clearIconStyle") val clearIconStyle: SearchBarTileSchema.Style = SearchBarTileSchema.Style.OUTLINED,
    @SerialName("containerColor") val containerColor: ColorSchema? = null,
    @SerialName("dividerColor") val dividerColor: ColorSchema? = null,
    @SerialName("tonalElevation") val tonalElevation: ElevationSchema? = null,
    @SerialName("shadowElevation") val shadowElevation: ElevationSchema? = null,
    @SerialName("suggestions") val suggestions: SerializableImmutableList<TileSchema>? = null,
    @SerialName("expanded") val expanded: Boolean? = null,
    @SerialName("enabled") val enabled: Boolean? = null,
    @SerialName("shape") val shape: ShapeSchema? = null
) : TileSchema
