package dev.catbit.mosaic.core.data.schemas.tile.tiles.search

import dev.catbit.mosaic.core.data.schemas.tile.style.ShapeSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ElevationSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.BorderStrokeSchema
import dev.catbit.mosaic.core.data.schemas.color.ColorSchema
import dev.catbit.mosaic.core.data.schemas.event.trigger.triggers.OnSearchBarExpandEventTrigger
import dev.catbit.mosaic.core.data.schemas.event.trigger.triggers.OnSearchBarCollapseEventTrigger
import androidx.compose.runtime.Immutable
import dev.catbit.mosaic.core.annotations.Triggers
import dev.catbit.mosaic.core.data.schemas.event.EventSchema
import dev.catbit.mosaic.core.data.schemas.event.trigger.triggers.OnQueryChangedEventTrigger
import dev.catbit.mosaic.core.data.schemas.event.trigger.triggers.OnQueryClearedEventTrigger
import dev.catbit.mosaic.core.data.schemas.event.trigger.triggers.OnSearchEventTrigger
import dev.catbit.mosaic.core.data.schemas.tile.TileSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.StyleSchema
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import dev.catbit.mosaic.core.serialization.serializers.SerializableImmutableList

/**
 * Renders a search field: a Material `Surface` (extra-large shape, high surface
 * container color) wrapping a single-line text field showing [query], with [placeholder] when
 * empty. The keyboard's IME action is always "Search".
 *
 * **Icons:** [leadingIcon] is an arbitrary tile rendered in the leading slot. The trailing slot
 * is shared: while [query] is empty it shows [trailingIcon] (if any); as soon as [query] has
 * text it cross-fades to a built-in `clear` icon button, so a custom trailing icon is never
 * visible at the same time as the clear button.
 *
 * **Query state:** typing dispatches a local `SearchBarTileEvents.OnQueryChanged` and pressing
 * clear dispatches `OnQueryCleared`; the holder applies both to its own state, so the text
 * survives without a round trip to the server.
 *
 * **Appearance:** [shape], [containerColor], [contentColor], [tonalElevation], [shadowElevation] and [border] style the
 * field's surface, and, while the dropdown is shown, the dropdown's surface too. Each one left `null` keeps the current
 * look (the extra-large shape, the `surfaceContainerHigh` color, no elevation and no border). [contentColor] is the color of the
 * typed text, the placeholder, the icons and the suggestions; `null` uses the color that goes with a theme [containerColor]
 * and, on any other color, the theme's default text colors.
 *
 * **Suggestions:** [suggestions] is a block of child tiles drawn in a dropdown surface directly under the field, as
 * wide as the field, like a Compose `DockedSearchBar`. It is drawn only while [expanded] is `true` and [suggestions]
 * is not empty. Focusing the field of a search bar that has suggestions expands it; running a search, tapping outside
 * the dropdown or pressing Back collapses it; the server can also set [expanded] with `UpdateTiles`. The holder keeps
 * the state, so expanding and collapsing by gesture needs no round trip. The suggestion tiles can be found by their
 * ids and updated with `UpdateTiles`, for example to fill the list from the query.
 *
 * **Triggers dispatched:**
 * - `OnQueryChangedEventTrigger` — on every keystroke, with the new text as the event's incoming
 *   data. Pressing clear also fires it, with an empty string.
 * - `OnQueryClearedEventTrigger` — when the clear button is pressed, right before the
 *   query-changed trigger above.
 * - `OnSearchEventTrigger` — when the IME "Search" action is pressed, with the current [query]
 *   as the event's incoming data.
 * - `OnSearchBarExpandEventTrigger` — once each time the suggestions dropdown opens, only if an event for it is
 *   declared.
 * - `OnSearchBarCollapseEventTrigger` — once each time it closes, only if an event for it is declared.
 *
 * **Notes:** without [suggestions] the tile is only the input field. A full-screen expanded search bar is not
 * supported.
 *
 * [clearIconStyle] picks the glyph style variant — [Style.OUTLINED] (default), [Style.ROUNDED],
 * or [Style.SHARP] — for the built-in `clear` icon shown once [query] has text.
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
@SerialName("SearchBar")
data class SearchBarTileSchema(
    @SerialName("id") override val id: String,
    @SerialName("events") override val events: SerializableImmutableList<EventSchema>?,
    @SerialName("style") override val style: StyleSchema,
    @SerialName("searchableTerms") override val searchableTerms: SerializableImmutableList<String>?,
    @SerialName("visibility") override val visibility: TileSchema.Visibility,
    @SerialName("query") val query: String = "",
    @SerialName("placeholder") val placeholder: String? = null,
    @SerialName("leadingIcon") val leadingIcon: TileSchema? = null,
    @SerialName("trailingIcon") val trailingIcon: TileSchema? = null,
    @SerialName("clearIconStyle") val clearIconStyle: Style = Style.OUTLINED,
    @SerialName("shape") val shape: ShapeSchema? = null,
    @SerialName("containerColor") val containerColor: ColorSchema? = null,
    @SerialName("contentColor") val contentColor: ColorSchema? = null,
    @SerialName("tonalElevation") val tonalElevation: ElevationSchema? = null,
    @SerialName("shadowElevation") val shadowElevation: ElevationSchema? = null,
    @SerialName("border") val border: BorderStrokeSchema? = null,
    @SerialName("suggestions") val suggestions: SerializableImmutableList<TileSchema>? = null,
    @SerialName("expanded") val expanded: Boolean? = null
) : TileSchema {

    enum class Style {
        OUTLINED, ROUNDED, SHARP
    }
}
