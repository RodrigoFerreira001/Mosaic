package dev.catbit.mosaic.server.builder.tile.builders.search

import dev.catbit.mosaic.core.data.schemas.color.ColorSchema
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import dev.catbit.mosaic.core.data.schemas.icon.IconSchema.Style
import dev.catbit.mosaic.core.data.schemas.tile.TileSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.BorderStrokeSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ElevationSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.RadiusSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ShapeSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.search.DockedSearchBarTileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.search.ExpandedFullScreenSearchBarTileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.search.SearchBarTileSchema
import dev.catbit.mosaic.server.builder.event.EventSchemaBuilderScope
import dev.catbit.mosaic.server.builder.event.builders.event.TriggerEvent
import dev.catbit.mosaic.server.builder.style.StyleSchemaBuilderScope
import dev.catbit.mosaic.server.builder.tile.TileSchemaBuilderScope
import dev.catbit.mosaic.server.builder.tile.builders.text.SimpleText
import dev.catbit.mosaic.server.builder.tile.gone
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.collections.immutable.persistentListOf

class SearchTileParametersTest {

    private val events: EventSchemaBuilderScope.() -> Unit = {
        TriggerEvent(id = "tap", trigger = EventTriggers.onClick(), eventId = "save")
    }

    private val style: StyleSchemaBuilderScope.() -> Unit = { alpha(0.5f) }

    private val terms = persistentListOf("find", "me")

    private fun single(block: TileSchemaBuilderScope.() -> Unit) = TileSchemaBuilderScope().apply(block).build().single()

    @Test
    fun dockedSearchBarPutsEveryParameterInItsField() {
        val queryValue = "query"
        val placeholderValue = "placeholder"
        val leadingIcon: TileSchemaBuilderScope.() -> Unit = { SimpleText(id = "leadingIcon", text = "leadingIcon") }
        val trailingIcon: TileSchemaBuilderScope.() -> Unit = { SimpleText(id = "trailingIcon", text = "trailingIcon") }
        val clearIconStyleValue = SearchBarTileSchema.Style.SHARP
        val containerColorValue = ColorSchema.Hex("#000467")
        val dividerColorValue = ColorSchema.Hex("#000468")
        val tonalElevationValue = ElevationSchema.Dp(1129)
        val shadowElevationValue = ElevationSchema.Dp(1130)
        val suggestions: TileSchemaBuilderScope.() -> Unit = { SimpleText(id = "suggestions", text = "suggestions") }
        val expandedValue = true
        val enabledValue = false
        val shapeValue = ShapeSchema.RoundedCornerRectangle(RadiusSchema(1134, 1134, 1134, 1134))
        assertEquals(
            DockedSearchBarTileSchema(
                id = "t",
                events = EventSchemaBuilderScope().apply(events).build(),
                style = StyleSchemaBuilderScope().apply(style).buildStyle(),
                searchableTerms = terms,
                visibility = TileSchema.Visibility.GONE,
                query = queryValue,
                placeholder = placeholderValue,
                leadingIcon = TileSchemaBuilderScope().apply(leadingIcon).build().single(),
                trailingIcon = TileSchemaBuilderScope().apply(trailingIcon).build().single(),
                clearIconStyle = clearIconStyleValue,
                containerColor = containerColorValue,
                dividerColor = dividerColorValue,
                tonalElevation = tonalElevationValue,
                shadowElevation = shadowElevationValue,
                suggestions = TileSchemaBuilderScope().apply(suggestions).build(),
                expanded = expandedValue,
                enabled = enabledValue,
                shape = shapeValue
            ),
            single {
                DockedSearchBar(
                    id = "t",
                    events = events,
                    style = style,
                    visibility = gone(),
                    searchableTerms = terms,
                    query = queryValue,
                    placeholder = placeholderValue,
                    leadingIcon = leadingIcon,
                    trailingIcon = trailingIcon,
                    clearIconStyle = clearIconStyleValue,
                    containerColor = containerColorValue,
                    dividerColor = dividerColorValue,
                    tonalElevation = tonalElevationValue,
                    shadowElevation = shadowElevationValue,
                    suggestions = suggestions,
                    expanded = expandedValue,
                    enabled = enabledValue,
                    shape = shapeValue
                )
            }
        )
    }

    @Test
    fun dockedSearchBarWithOnlyTheRequiredParametersTakesItsDefaults() {
        assertEquals(
            DockedSearchBarTileSchema(
                id = "t",
                events = persistentListOf(),
                style = StyleSchemaBuilderScope().buildStyle(),
                searchableTerms = null,
                visibility = TileSchema.Visibility.VISIBLE,
                query = "",
                placeholder = null,
                leadingIcon = null,
                trailingIcon = null,
                clearIconStyle = outlinedSearchBarClearIcon(),
                containerColor = null,
                dividerColor = null,
                tonalElevation = null,
                shadowElevation = null,
                suggestions = null,
                expanded = null,
                enabled = null,
                shape = null
            ),
            single { DockedSearchBar(id = "t") }
        )
    }

    @Test
    fun expandedFullScreenSearchBarPutsEveryParameterInItsField() {
        val queryValue = "query"
        val placeholderValue = "placeholder"
        val leadingIcon: TileSchemaBuilderScope.() -> Unit = { SimpleText(id = "leadingIcon", text = "leadingIcon") }
        val trailingIcon: TileSchemaBuilderScope.() -> Unit = { SimpleText(id = "trailingIcon", text = "trailingIcon") }
        val clearIconStyleValue = SearchBarTileSchema.Style.SHARP
        val containerColorValue = ColorSchema.Hex("#000479")
        val dividerColorValue = ColorSchema.Hex("#00047A")
        val tonalElevationValue = ElevationSchema.Dp(1147)
        val shadowElevationValue = ElevationSchema.Dp(1148)
        val suggestions: TileSchemaBuilderScope.() -> Unit = { SimpleText(id = "suggestions", text = "suggestions") }
        val expandedValue = true
        val enabledValue = false
        val collapsedShapeValue = ShapeSchema.RoundedCornerRectangle(RadiusSchema(1152, 1152, 1152, 1152))
        val dismissOnBackPressValue = true
        val dismissOnClickOutsideValue = false
        assertEquals(
            ExpandedFullScreenSearchBarTileSchema(
                id = "t",
                events = EventSchemaBuilderScope().apply(events).build(),
                style = StyleSchemaBuilderScope().apply(style).buildStyle(),
                searchableTerms = terms,
                visibility = TileSchema.Visibility.GONE,
                query = queryValue,
                placeholder = placeholderValue,
                leadingIcon = TileSchemaBuilderScope().apply(leadingIcon).build().single(),
                trailingIcon = TileSchemaBuilderScope().apply(trailingIcon).build().single(),
                clearIconStyle = clearIconStyleValue,
                containerColor = containerColorValue,
                dividerColor = dividerColorValue,
                tonalElevation = tonalElevationValue,
                shadowElevation = shadowElevationValue,
                suggestions = TileSchemaBuilderScope().apply(suggestions).build(),
                expanded = expandedValue,
                enabled = enabledValue,
                collapsedShape = collapsedShapeValue,
                dismissOnBackPress = dismissOnBackPressValue,
                dismissOnClickOutside = dismissOnClickOutsideValue
            ),
            single {
                ExpandedFullScreenSearchBar(
                    id = "t",
                    events = events,
                    style = style,
                    visibility = gone(),
                    searchableTerms = terms,
                    query = queryValue,
                    placeholder = placeholderValue,
                    leadingIcon = leadingIcon,
                    trailingIcon = trailingIcon,
                    clearIconStyle = clearIconStyleValue,
                    containerColor = containerColorValue,
                    dividerColor = dividerColorValue,
                    tonalElevation = tonalElevationValue,
                    shadowElevation = shadowElevationValue,
                    suggestions = suggestions,
                    expanded = expandedValue,
                    enabled = enabledValue,
                    collapsedShape = collapsedShapeValue,
                    dismissOnBackPress = dismissOnBackPressValue,
                    dismissOnClickOutside = dismissOnClickOutsideValue
                )
            }
        )
    }

    @Test
    fun expandedFullScreenSearchBarWithOnlyTheRequiredParametersTakesItsDefaults() {
        assertEquals(
            ExpandedFullScreenSearchBarTileSchema(
                id = "t",
                events = persistentListOf(),
                style = StyleSchemaBuilderScope().buildStyle(),
                searchableTerms = null,
                visibility = TileSchema.Visibility.VISIBLE,
                query = "",
                placeholder = null,
                leadingIcon = null,
                trailingIcon = null,
                clearIconStyle = outlinedSearchBarClearIcon(),
                containerColor = null,
                dividerColor = null,
                tonalElevation = null,
                shadowElevation = null,
                suggestions = null,
                expanded = null,
                enabled = null,
                collapsedShape = null,
                dismissOnBackPress = null,
                dismissOnClickOutside = null
            ),
            single { ExpandedFullScreenSearchBar(id = "t") }
        )
    }

    @Test
    fun searchBarPutsEveryParameterInItsField() {
        val queryValue = "query"
        val placeholderValue = "placeholder"
        val leadingIcon: TileSchemaBuilderScope.() -> Unit = { SimpleText(id = "leadingIcon", text = "leadingIcon") }
        val trailingIcon: TileSchemaBuilderScope.() -> Unit = { SimpleText(id = "trailingIcon", text = "trailingIcon") }
        val clearIconStyleValue = SearchBarTileSchema.Style.SHARP
        val shapeValue = ShapeSchema.RoundedCornerRectangle(RadiusSchema(1165, 1165, 1165, 1165))
        val containerColorValue = ColorSchema.Hex("#00048E")
        val contentColorValue = ColorSchema.Hex("#00048F")
        val tonalElevationValue = ElevationSchema.Dp(1168)
        val shadowElevationValue = ElevationSchema.Dp(1169)
        val borderValue = BorderStrokeSchema(color = ColorSchema.Hex("#000492"), thickness = 1170)
        val suggestions: TileSchemaBuilderScope.() -> Unit = { SimpleText(id = "suggestions", text = "suggestions") }
        val expandedValue = true
        assertEquals(
            SearchBarTileSchema(
                id = "t",
                events = EventSchemaBuilderScope().apply(events).build(),
                style = StyleSchemaBuilderScope().apply(style).buildStyle(),
                searchableTerms = terms,
                visibility = TileSchema.Visibility.GONE,
                query = queryValue,
                placeholder = placeholderValue,
                leadingIcon = TileSchemaBuilderScope().apply(leadingIcon).build().single(),
                trailingIcon = TileSchemaBuilderScope().apply(trailingIcon).build().single(),
                clearIconStyle = clearIconStyleValue,
                shape = shapeValue,
                containerColor = containerColorValue,
                contentColor = contentColorValue,
                tonalElevation = tonalElevationValue,
                shadowElevation = shadowElevationValue,
                border = borderValue,
                suggestions = TileSchemaBuilderScope().apply(suggestions).build(),
                expanded = expandedValue
            ),
            single {
                SearchBar(
                    id = "t",
                    events = events,
                    style = style,
                    visibility = gone(),
                    searchableTerms = terms,
                    query = queryValue,
                    placeholder = placeholderValue,
                    leadingIcon = leadingIcon,
                    trailingIcon = trailingIcon,
                    clearIconStyle = clearIconStyleValue,
                    shape = shapeValue,
                    containerColor = containerColorValue,
                    contentColor = contentColorValue,
                    tonalElevation = tonalElevationValue,
                    shadowElevation = shadowElevationValue,
                    border = borderValue,
                    suggestions = suggestions,
                    expanded = expandedValue
                )
            }
        )
    }

    @Test
    fun searchBarWithOnlyTheRequiredParametersTakesItsDefaults() {
        assertEquals(
            SearchBarTileSchema(
                id = "t",
                events = persistentListOf(),
                style = StyleSchemaBuilderScope().buildStyle(),
                searchableTerms = null,
                visibility = TileSchema.Visibility.VISIBLE,
                query = "",
                placeholder = null,
                leadingIcon = null,
                trailingIcon = null,
                clearIconStyle = outlinedSearchBarClearIcon(),
                shape = null,
                containerColor = null,
                contentColor = null,
                tonalElevation = null,
                shadowElevation = null,
                border = null,
                suggestions = null,
                expanded = null
            ),
            single { SearchBar(id = "t") }
        )
    }
}
