package dev.catbit.mosaic.server.builder.tile.builders.app_bars

import dev.catbit.mosaic.core.data.schemas.color.ColorSchema
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import dev.catbit.mosaic.core.data.schemas.tile.TileSchema
import dev.catbit.mosaic.core.data.schemas.tile.placement.AlignmentSchema
import dev.catbit.mosaic.core.data.schemas.tile.placement.ArrangementSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ElevationSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.PaddingSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.TopAppBarColorsSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.WindowInsetsSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.app_bars.BottomAppBarTileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.app_bars.FlexibleBottomAppBarTileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.app_bars.TopAppBarTileSchema
import dev.catbit.mosaic.server.builder.event.EventSchemaBuilderScope
import dev.catbit.mosaic.server.builder.event.builders.event.TriggerEvent
import dev.catbit.mosaic.server.builder.style.StyleSchemaBuilderScope
import dev.catbit.mosaic.server.builder.tile.TileSchemaBuilderScope
import dev.catbit.mosaic.server.builder.tile.builders.text.SimpleText
import dev.catbit.mosaic.server.builder.tile.gone
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.collections.immutable.persistentListOf

class AppBarsTileParametersTest {

    private val events: EventSchemaBuilderScope.() -> Unit = {
        TriggerEvent(id = "tap", trigger = EventTriggers.onClick(), eventId = "save")
    }

    private val style: StyleSchemaBuilderScope.() -> Unit = { alpha(0.5f) }

    private val terms = persistentListOf("find", "me")

    private fun single(block: TileSchemaBuilderScope.() -> Unit) = TileSchemaBuilderScope().apply(block).build().single()

    @Test
    fun bottomAppBarPutsEveryParameterInItsField() {
        val floatingActionButton: TileSchemaBuilderScope.() -> Unit = { SimpleText(id = "floatingActionButton", text = "floatingActionButton") }
        val containerColorValue = ColorSchema.Hex("#000075")
        val contentColorValue = ColorSchema.Hex("#000076")
        val tonalElevationValue = ElevationSchema.Dp(119)
        val contentPaddingValue = PaddingSchema(top = 120, end = 1120, bottom = 2120, start = 3120)
        val containerInsetsValue = WindowInsetsSchema.Ime
        val actions: TileSchemaBuilderScope.() -> Unit = { SimpleText(id = "actions", text = "actions") }
        assertEquals(
            BottomAppBarTileSchema(
                id = "t",
                events = EventSchemaBuilderScope().apply(events).build(),
                style = StyleSchemaBuilderScope().apply(style).buildStyle(),
                searchableTerms = terms,
                visibility = TileSchema.Visibility.GONE,
                actions = TileSchemaBuilderScope().apply(actions).build(),
                floatingActionButton = TileSchemaBuilderScope().apply(floatingActionButton).build().single(),
                containerColor = containerColorValue,
                contentColor = contentColorValue,
                tonalElevation = tonalElevationValue,
                contentPadding = contentPaddingValue,
                containerInsets = containerInsetsValue
            ),
            single {
                BottomAppBar(
                    id = "t",
                    events = events,
                    style = style,
                    visibility = gone(),
                    searchableTerms = terms,
                    floatingActionButton = floatingActionButton,
                    containerColor = containerColorValue,
                    contentColor = contentColorValue,
                    tonalElevation = tonalElevationValue,
                    contentPadding = contentPaddingValue,
                    containerInsets = containerInsetsValue,
                    actions = actions
                )
            }
        )
    }

    @Test
    fun bottomAppBarWithOnlyTheRequiredParametersTakesItsDefaults() {
        assertEquals(
            BottomAppBarTileSchema(
                id = "t",
                events = persistentListOf(),
                style = StyleSchemaBuilderScope().buildStyle(),
                searchableTerms = null,
                visibility = TileSchema.Visibility.VISIBLE,
                actions = persistentListOf(),
                floatingActionButton = null,
                containerColor = null,
                contentColor = null,
                tonalElevation = null,
                contentPadding = null,
                containerInsets = null
            ),
            single { BottomAppBar(id = "t") }
        )
    }

    @Test
    fun flexibleBottomAppBarPutsEveryParameterInItsField() {
        val containerColorValue = ColorSchema.Hex("#000080")
        val contentColorValue = ColorSchema.Hex("#000081")
        val contentPaddingValue = PaddingSchema(top = 130, end = 1130, bottom = 2130, start = 3130)
        val horizontalArrangementValue = ArrangementSchema.HorizontalOrVertical.SpaceAround
        val expandedHeightValue = 132
        val containerInsetsValue = WindowInsetsSchema.Ime
        val content: TileSchemaBuilderScope.() -> Unit = { SimpleText(id = "content", text = "content") }
        assertEquals(
            FlexibleBottomAppBarTileSchema(
                id = "t",
                events = EventSchemaBuilderScope().apply(events).build(),
                style = StyleSchemaBuilderScope().apply(style).buildStyle(),
                searchableTerms = terms,
                visibility = TileSchema.Visibility.GONE,
                content = TileSchemaBuilderScope().apply(content).build(),
                containerColor = containerColorValue,
                contentColor = contentColorValue,
                contentPadding = contentPaddingValue,
                horizontalArrangement = horizontalArrangementValue,
                expandedHeight = expandedHeightValue,
                containerInsets = containerInsetsValue
            ),
            single {
                FlexibleBottomAppBar(
                    id = "t",
                    events = events,
                    style = style,
                    visibility = gone(),
                    searchableTerms = terms,
                    containerColor = containerColorValue,
                    contentColor = contentColorValue,
                    contentPadding = contentPaddingValue,
                    horizontalArrangement = horizontalArrangementValue,
                    expandedHeight = expandedHeightValue,
                    containerInsets = containerInsetsValue,
                    content = content
                )
            }
        )
    }

    @Test
    fun flexibleBottomAppBarWithOnlyTheRequiredParametersTakesItsDefaults() {
        val contentColorValue = ColorSchema.Hex("#000081")
        val contentPaddingValue = PaddingSchema(top = 130, end = 1130, bottom = 2130, start = 3130)
        val content: TileSchemaBuilderScope.() -> Unit = { SimpleText(id = "content", text = "content") }
        assertEquals(
            FlexibleBottomAppBarTileSchema(
                id = "t",
                events = persistentListOf(),
                style = StyleSchemaBuilderScope().buildStyle(),
                searchableTerms = null,
                visibility = TileSchema.Visibility.VISIBLE,
                content = TileSchemaBuilderScope().apply(content).build(),
                containerColor = null,
                contentColor = null,
                contentPadding = null,
                horizontalArrangement = null,
                expandedHeight = null,
                containerInsets = null
            ),
            single { FlexibleBottomAppBar(id = "t", content = content) }
        )
    }

    @Test
    fun topAppBarPutsEveryParameterInItsField() {
        val navigationIcon: TileSchemaBuilderScope.() -> Unit = { SimpleText(id = "navigationIcon", text = "navigationIcon") }
        val actions: TileSchemaBuilderScope.() -> Unit = { SimpleText(id = "actions", text = "actions") }
        val barStyleValue = TopAppBarTileSchema.TopAppBarStyle.LARGE
        val colorsValue = TopAppBarColorsSchema(containerColor = ColorSchema.Hex("#00008F"))
        val containerInsetsValue = WindowInsetsSchema.Ime
        val expandedHeightValue = 145
        val collapsedHeightValue = 146
        val contentPaddingValue = PaddingSchema(top = 147, end = 1147, bottom = 2147, start = 3147)
        val subtitle: TileSchemaBuilderScope.() -> Unit = { SimpleText(id = "subtitle", text = "subtitle") }
        val titleHorizontalAlignmentValue = AlignmentSchema.Horizontal.End
        val scrollBehaviorValue = TopAppBarTileSchema.TopAppBarScrollBehaviorSchema.EXIT_UNTIL_COLLAPSED
        val title: TileSchemaBuilderScope.() -> Unit = { SimpleText(id = "title", text = "title") }
        assertEquals(
            TopAppBarTileSchema(
                id = "t",
                events = EventSchemaBuilderScope().apply(events).build(),
                style = StyleSchemaBuilderScope().apply(style).buildStyle(),
                searchableTerms = terms,
                visibility = TileSchema.Visibility.GONE,
                title = TileSchemaBuilderScope().apply(title).build().single(),
                navigationIcon = TileSchemaBuilderScope().apply(navigationIcon).build().single(),
                actions = TileSchemaBuilderScope().apply(actions).build(),
                barStyle = barStyleValue,
                colors = colorsValue,
                containerInsets = containerInsetsValue,
                expandedHeight = expandedHeightValue,
                collapsedHeight = collapsedHeightValue,
                contentPadding = contentPaddingValue,
                subtitle = TileSchemaBuilderScope().apply(subtitle).build().single(),
                titleHorizontalAlignment = titleHorizontalAlignmentValue,
                scrollBehavior = scrollBehaviorValue
            ),
            single {
                TopAppBar(
                    id = "t",
                    events = events,
                    style = style,
                    visibility = gone(),
                    searchableTerms = terms,
                    navigationIcon = navigationIcon,
                    actions = actions,
                    barStyle = barStyleValue,
                    colors = colorsValue,
                    containerInsets = containerInsetsValue,
                    expandedHeight = expandedHeightValue,
                    collapsedHeight = collapsedHeightValue,
                    contentPadding = contentPaddingValue,
                    subtitle = subtitle,
                    titleHorizontalAlignment = titleHorizontalAlignmentValue,
                    scrollBehavior = scrollBehaviorValue,
                    title = title
                )
            }
        )
    }

    @Test
    fun topAppBarWithOnlyTheRequiredParametersTakesItsDefaults() {
        val titleHorizontalAlignmentValue = AlignmentSchema.Horizontal.End
        val title: TileSchemaBuilderScope.() -> Unit = { SimpleText(id = "title", text = "title") }
        assertEquals(
            TopAppBarTileSchema(
                id = "t",
                events = persistentListOf(),
                style = StyleSchemaBuilderScope().buildStyle(),
                searchableTerms = null,
                visibility = TileSchema.Visibility.VISIBLE,
                title = TileSchemaBuilderScope().apply(title).build().single(),
                navigationIcon = null,
                actions = null,
                barStyle = defaultTopAppBar(),
                colors = null,
                containerInsets = null,
                expandedHeight = null,
                collapsedHeight = null,
                contentPadding = null,
                subtitle = null,
                titleHorizontalAlignment = null,
                scrollBehavior = null
            ),
            single { TopAppBar(id = "t", title = title) }
        )
    }
}
