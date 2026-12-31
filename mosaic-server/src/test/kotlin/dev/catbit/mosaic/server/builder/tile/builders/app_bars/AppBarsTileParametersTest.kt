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
import dev.catbit.mosaic.test.testCase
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
    fun bottomAppBarPutsEveryParameterInItsField() = testCase {
        val floatingActionButton: TileSchemaBuilderScope.() -> Unit = given { { SimpleText(id = "floatingActionButton", text = "floatingActionButton") } }
        val containerColorValue = given { ColorSchema.Hex("#000075") }
        val contentColorValue = given { ColorSchema.Hex("#000076") }
        val tonalElevationValue = given { ElevationSchema.Dp(119) }
        val contentPaddingValue = given { PaddingSchema(top = 120, end = 1120, bottom = 2120, start = 3120) }
        val containerInsetsValue = given { WindowInsetsSchema.Ime }
        val actions: TileSchemaBuilderScope.() -> Unit = given { { SimpleText(id = "actions", text = "actions") } }

        val result = whenever {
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
        }

        then {
            assertEquals(BottomAppBarTileSchema(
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
                ), result)
        }
    }

    @Test
    fun bottomAppBarWithOnlyTheRequiredParametersTakesItsDefaults() = testCase {
        val result = whenever { single { BottomAppBar(id = "t") } }

        then {
            assertEquals(BottomAppBarTileSchema(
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
                ), result)
        }
    }

    @Test
    fun flexibleBottomAppBarPutsEveryParameterInItsField() = testCase {
        val containerColorValue = given { ColorSchema.Hex("#000080") }
        val contentColorValue = given { ColorSchema.Hex("#000081") }
        val contentPaddingValue = given { PaddingSchema(top = 130, end = 1130, bottom = 2130, start = 3130) }
        val horizontalArrangementValue = given { ArrangementSchema.HorizontalOrVertical.SpaceAround }
        val expandedHeightValue = given { 132 }
        val containerInsetsValue = given { WindowInsetsSchema.Ime }
        val content: TileSchemaBuilderScope.() -> Unit = given { { SimpleText(id = "content", text = "content") } }

        val result = whenever {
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
        }

        then {
            assertEquals(FlexibleBottomAppBarTileSchema(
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
                ), result)
        }
    }

    @Test
    fun flexibleBottomAppBarWithOnlyTheRequiredParametersTakesItsDefaults() = testCase {
        val contentColorValue = given { ColorSchema.Hex("#000081") }
        val contentPaddingValue = given { PaddingSchema(top = 130, end = 1130, bottom = 2130, start = 3130) }
        val content: TileSchemaBuilderScope.() -> Unit = given { { SimpleText(id = "content", text = "content") } }

        val result = whenever { single { FlexibleBottomAppBar(id = "t", content = content) } }

        then {
            assertEquals(FlexibleBottomAppBarTileSchema(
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
                ), result)
        }
    }

    @Test
    fun topAppBarPutsEveryParameterInItsField() = testCase {
        val navigationIcon: TileSchemaBuilderScope.() -> Unit = given { { SimpleText(id = "navigationIcon", text = "navigationIcon") } }
        val actions: TileSchemaBuilderScope.() -> Unit = given { { SimpleText(id = "actions", text = "actions") } }
        val barStyleValue = given { TopAppBarTileSchema.TopAppBarStyle.LARGE }
        val colorsValue = given { TopAppBarColorsSchema(containerColor = ColorSchema.Hex("#00008F")) }
        val containerInsetsValue = given { WindowInsetsSchema.Ime }
        val expandedHeightValue = given { 145 }
        val collapsedHeightValue = given { 146 }
        val contentPaddingValue = given { PaddingSchema(top = 147, end = 1147, bottom = 2147, start = 3147) }
        val subtitle: TileSchemaBuilderScope.() -> Unit = given { { SimpleText(id = "subtitle", text = "subtitle") } }
        val titleHorizontalAlignmentValue = given { AlignmentSchema.Horizontal.End }
        val scrollBehaviorValue = given { TopAppBarTileSchema.TopAppBarScrollBehaviorSchema.EXIT_UNTIL_COLLAPSED }
        val title: TileSchemaBuilderScope.() -> Unit = given { { SimpleText(id = "title", text = "title") } }

        val result = whenever {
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
        }

        then {
            assertEquals(TopAppBarTileSchema(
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
                ), result)
        }
    }

    @Test
    fun topAppBarWithOnlyTheRequiredParametersTakesItsDefaults() = testCase {
        val titleHorizontalAlignmentValue = given { AlignmentSchema.Horizontal.End }
        val title: TileSchemaBuilderScope.() -> Unit = given { { SimpleText(id = "title", text = "title") } }

        val result = whenever { single { TopAppBar(id = "t", title = title) } }

        then {
            assertEquals(TopAppBarTileSchema(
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
                ), result)
        }
    }
}
