package dev.catbit.mosaic.server.builder.tile.builders.navigation

import dev.catbit.mosaic.core.data.schemas.color.ColorSchema
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import dev.catbit.mosaic.core.data.schemas.icon.IconSchema
import dev.catbit.mosaic.core.data.schemas.icon.IconSchema.Style
import dev.catbit.mosaic.core.data.schemas.tile.TileSchema
import dev.catbit.mosaic.core.data.schemas.tile.placement.ArrangementSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ElevationSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.NavigationBarItemColorsSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.NavigationDrawerItemColorsSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.NavigationItemColorsSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.NavigationItemIconPositionSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.NavigationRailItemColorsSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.PaddingSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.RadiusSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ShapeSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.WideNavigationRailColorsSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.WindowInsetsSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.navigation.DismissibleNavigationDrawerTileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.navigation.ModalNavigationDrawerTileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.navigation.NavigationBarTileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.navigation.NavigationDrawerItemTileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.navigation.NavigationRailTileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.navigation.PermanentNavigationDrawerTileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.navigation.ShortNavigationBarTileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.navigation.TabsTileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.navigation.WideNavigationRailTileSchema
import dev.catbit.mosaic.server.builder.event.EventSchemaBuilderScope
import dev.catbit.mosaic.server.builder.event.builders.event.TriggerEvent
import dev.catbit.mosaic.server.builder.icon.icon
import dev.catbit.mosaic.server.builder.style.StyleSchemaBuilderScope
import dev.catbit.mosaic.server.builder.tile.TileSchemaBuilderScope
import dev.catbit.mosaic.server.builder.tile.builders.text.SimpleText
import dev.catbit.mosaic.server.builder.tile.gone
import dev.catbit.mosaic.test.testCase
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.collections.immutable.persistentListOf

class NavigationTileParametersTest {

    private val events: EventSchemaBuilderScope.() -> Unit = {
        TriggerEvent(id = "tap", trigger = EventTriggers.onClick(), eventId = "save")
    }

    private val style: StyleSchemaBuilderScope.() -> Unit = { alpha(0.5f) }

    private val terms = persistentListOf("find", "me")

    private fun single(block: TileSchemaBuilderScope.() -> Unit) = TileSchemaBuilderScope().apply(block).build().single()

    @Test
    fun dismissibleNavigationDrawerPutsEveryParameterInItsField() = testCase {
        val openedValue = given { true }
        val gesturesEnabledValue = given { false }
        val drawerShapeValue = given { ShapeSchema.RoundedCornerRectangle(RadiusSchema(921, 921, 921, 921)) }
        val drawerContainerColorValue = given { ColorSchema.Hex("#00039A") }
        val drawerContentColorValue = given { ColorSchema.Hex("#00039B") }
        val drawerTonalElevationValue = given { ElevationSchema.Dp(924) }
        val drawerContent: TileSchemaBuilderScope.() -> Unit = given { { SimpleText(id = "drawerContent", text = "drawerContent") } }
        val content: TileSchemaBuilderScope.() -> Unit = given { { SimpleText(id = "content", text = "content") } }

        val result = whenever {
            single {
                    DismissibleNavigationDrawer(
                        id = "t",
                        events = events,
                        style = style,
                        visibility = gone(),
                        searchableTerms = terms,
                        opened = openedValue,
                        gesturesEnabled = gesturesEnabledValue,
                        drawerShape = drawerShapeValue,
                        drawerContainerColor = drawerContainerColorValue,
                        drawerContentColor = drawerContentColorValue,
                        drawerTonalElevation = drawerTonalElevationValue,
                        drawerContent = drawerContent,
                        content = content
                    )
                }
        }

        then {
            assertEquals(DismissibleNavigationDrawerTileSchema(
                    id = "t",
                    events = EventSchemaBuilderScope().apply(events).build(),
                    style = StyleSchemaBuilderScope().apply(style).buildStyle(),
                    searchableTerms = terms,
                    visibility = TileSchema.Visibility.GONE,
                    drawerContent = TileSchemaBuilderScope().apply(drawerContent).build(),
                    content = TileSchemaBuilderScope().apply(content).build(),
                    opened = openedValue,
                    gesturesEnabled = gesturesEnabledValue,
                    drawerShape = drawerShapeValue,
                    drawerContainerColor = drawerContainerColorValue,
                    drawerContentColor = drawerContentColorValue,
                    drawerTonalElevation = drawerTonalElevationValue
                ), result)
        }
    }

    @Test
    fun dismissibleNavigationDrawerWithOnlyTheRequiredParametersTakesItsDefaults() = testCase {
        val drawerContentColorValue = given { ColorSchema.Hex("#00039B") }
        val drawerContent: TileSchemaBuilderScope.() -> Unit = given { { SimpleText(id = "drawerContent", text = "drawerContent") } }
        val content: TileSchemaBuilderScope.() -> Unit = given { { SimpleText(id = "content", text = "content") } }

        val result = whenever { single { DismissibleNavigationDrawer(id = "t", drawerContent = drawerContent, content = content) } }

        then {
            assertEquals(DismissibleNavigationDrawerTileSchema(
                    id = "t",
                    events = persistentListOf(),
                    style = StyleSchemaBuilderScope().buildStyle(),
                    searchableTerms = null,
                    visibility = TileSchema.Visibility.VISIBLE,
                    drawerContent = TileSchemaBuilderScope().apply(drawerContent).build(),
                    content = TileSchemaBuilderScope().apply(content).build(),
                    opened = null,
                    gesturesEnabled = null,
                    drawerShape = null,
                    drawerContainerColor = null,
                    drawerContentColor = null,
                    drawerTonalElevation = null
                ), result)
        }
    }

    @Test
    fun modalNavigationDrawerPutsEveryParameterInItsField() = testCase {
        val openedValue = given { true }
        val gesturesEnabledValue = given { false }
        val scrimColorValue = given { ColorSchema.Hex("#0003A6") }
        val drawerShapeValue = given { ShapeSchema.RoundedCornerRectangle(RadiusSchema(935, 935, 935, 935)) }
        val drawerContainerColorValue = given { ColorSchema.Hex("#0003A8") }
        val drawerContentColorValue = given { ColorSchema.Hex("#0003A9") }
        val drawerTonalElevationValue = given { ElevationSchema.Dp(938) }
        val drawerContent: TileSchemaBuilderScope.() -> Unit = given { { SimpleText(id = "drawerContent", text = "drawerContent") } }
        val content: TileSchemaBuilderScope.() -> Unit = given { { SimpleText(id = "content", text = "content") } }

        val result = whenever {
            single {
                    ModalNavigationDrawer(
                        id = "t",
                        events = events,
                        style = style,
                        visibility = gone(),
                        searchableTerms = terms,
                        opened = openedValue,
                        gesturesEnabled = gesturesEnabledValue,
                        scrimColor = scrimColorValue,
                        drawerShape = drawerShapeValue,
                        drawerContainerColor = drawerContainerColorValue,
                        drawerContentColor = drawerContentColorValue,
                        drawerTonalElevation = drawerTonalElevationValue,
                        drawerContent = drawerContent,
                        content = content
                    )
                }
        }

        then {
            assertEquals(ModalNavigationDrawerTileSchema(
                    id = "t",
                    events = EventSchemaBuilderScope().apply(events).build(),
                    style = StyleSchemaBuilderScope().apply(style).buildStyle(),
                    searchableTerms = terms,
                    visibility = TileSchema.Visibility.GONE,
                    drawerContent = TileSchemaBuilderScope().apply(drawerContent).build(),
                    content = TileSchemaBuilderScope().apply(content).build(),
                    opened = openedValue,
                    gesturesEnabled = gesturesEnabledValue,
                    scrimColor = scrimColorValue,
                    drawerShape = drawerShapeValue,
                    drawerContainerColor = drawerContainerColorValue,
                    drawerContentColor = drawerContentColorValue,
                    drawerTonalElevation = drawerTonalElevationValue
                ), result)
        }
    }

    @Test
    fun modalNavigationDrawerWithOnlyTheRequiredParametersTakesItsDefaults() = testCase {
        val drawerContentColorValue = given { ColorSchema.Hex("#0003A9") }
        val drawerContent: TileSchemaBuilderScope.() -> Unit = given { { SimpleText(id = "drawerContent", text = "drawerContent") } }
        val content: TileSchemaBuilderScope.() -> Unit = given { { SimpleText(id = "content", text = "content") } }

        val result = whenever { single { ModalNavigationDrawer(id = "t", drawerContent = drawerContent, content = content) } }

        then {
            assertEquals(ModalNavigationDrawerTileSchema(
                    id = "t",
                    events = persistentListOf(),
                    style = StyleSchemaBuilderScope().buildStyle(),
                    searchableTerms = null,
                    visibility = TileSchema.Visibility.VISIBLE,
                    drawerContent = TileSchemaBuilderScope().apply(drawerContent).build(),
                    content = TileSchemaBuilderScope().apply(content).build(),
                    opened = null,
                    gesturesEnabled = null,
                    scrimColor = null,
                    drawerShape = null,
                    drawerContainerColor = null,
                    drawerContentColor = null,
                    drawerTonalElevation = null
                ), result)
        }
    }

    @Test
    fun navigationBarPutsEveryParameterInItsField() = testCase {
        val selectedItemIdValue = given { "selectedItemId" }
        val containerColorValue = given { ColorSchema.Hex("#0003B3") }
        val contentColorValue = given { ColorSchema.Hex("#0003B4") }
        val tonalElevationValue = given { ElevationSchema.Dp(949) }
        val containerInsetsValue = given { WindowInsetsSchema.Ime }
        val colorsValue = given { NavigationBarItemColorsSchema(selectedIconColor = ColorSchema.Hex("#0003B7")) }
        val alwaysShowLabelValue = given { true }
        val items: NavigationBarItemSchemaBuilderScope.() -> Unit = given { { item(id = "barA", icon = icon("bar")) } }

        val result = whenever {
            single {
                    NavigationBar(
                        id = "t",
                        events = events,
                        style = style,
                        visibility = gone(),
                        searchableTerms = terms,
                        selectedItemId = selectedItemIdValue,
                        containerColor = containerColorValue,
                        contentColor = contentColorValue,
                        tonalElevation = tonalElevationValue,
                        containerInsets = containerInsetsValue,
                        colors = colorsValue,
                        alwaysShowLabel = alwaysShowLabelValue,
                        items = items
                    )
                }
        }

        then {
            assertEquals(NavigationBarTileSchema(
                    id = "t",
                    events = EventSchemaBuilderScope().apply(events).build(),
                    style = StyleSchemaBuilderScope().apply(style).buildStyle(),
                    searchableTerms = terms,
                    visibility = TileSchema.Visibility.GONE,
                    items = NavigationBarItemSchemaBuilderScope().apply(items).build(),
                    selectedItemId = selectedItemIdValue,
                    containerColor = containerColorValue,
                    contentColor = contentColorValue,
                    tonalElevation = tonalElevationValue,
                    containerInsets = containerInsetsValue,
                    colors = colorsValue,
                    alwaysShowLabel = alwaysShowLabelValue
                ), result)
        }
    }

    @Test
    fun navigationBarWithOnlyTheRequiredParametersTakesItsDefaults() = testCase {
        val selectedItemIdValue = given { "selectedItemId" }
        val items: NavigationBarItemSchemaBuilderScope.() -> Unit = given { { item(id = "barA", icon = icon("bar")) } }

        val result = whenever { single { NavigationBar(id = "t", selectedItemId = selectedItemIdValue, items = items) } }

        then {
            assertEquals(NavigationBarTileSchema(
                    id = "t",
                    events = persistentListOf(),
                    style = StyleSchemaBuilderScope().buildStyle(),
                    searchableTerms = null,
                    visibility = TileSchema.Visibility.VISIBLE,
                    items = NavigationBarItemSchemaBuilderScope().apply(items).build(),
                    selectedItemId = selectedItemIdValue,
                    containerColor = null,
                    contentColor = null,
                    tonalElevation = null,
                    containerInsets = null,
                    colors = null,
                    alwaysShowLabel = null
                ), result)
        }
    }

    @Test
    fun navigationDrawerItemPutsEveryParameterInItsField() = testCase {
        val labelValue = given { "label" }
        val selectedValue = given { false }
        val iconValue = given { IconSchema(name = "icon", color = null, size = 961, style = IconSchema.Style.SHARP) }
        val badge: TileSchemaBuilderScope.() -> Unit = given { { SimpleText(id = "badge", text = "badge") } }
        val shapeValue = given { ShapeSchema.RoundedCornerRectangle(RadiusSchema(963, 963, 963, 963)) }
        val colorsValue = given { NavigationDrawerItemColorsSchema(selectedContainerColor = ColorSchema.Hex("#0003C4")) }
        val screenIdValue = given { "screenId" }
        val navigatorIdValue = given { "navigatorId" }

        val result = whenever {
            single {
                    NavigationDrawerItem(
                        id = "t",
                        events = events,
                        style = style,
                        visibility = gone(),
                        searchableTerms = terms,
                        label = labelValue,
                        selected = selectedValue,
                        icon = iconValue,
                        badge = badge,
                        shape = shapeValue,
                        colors = colorsValue,
                        screenId = screenIdValue,
                        navigatorId = navigatorIdValue
                    )
                }
        }

        then {
            assertEquals(NavigationDrawerItemTileSchema(
                    id = "t",
                    events = EventSchemaBuilderScope().apply(events).build(),
                    style = StyleSchemaBuilderScope().apply(style).buildStyle(),
                    searchableTerms = terms,
                    visibility = TileSchema.Visibility.GONE,
                    label = labelValue,
                    selected = selectedValue,
                    icon = iconValue,
                    badge = TileSchemaBuilderScope().apply(badge).build().single(),
                    shape = shapeValue,
                    colors = colorsValue,
                    screenId = screenIdValue,
                    navigatorId = navigatorIdValue
                ), result)
        }
    }

    @Test
    fun navigationDrawerItemWithOnlyTheRequiredParametersTakesItsDefaults() = testCase {
        val labelValue = given { "label" }
        val selectedValue = given { false }

        val result = whenever { single { NavigationDrawerItem(id = "t", label = labelValue, selected = selectedValue) } }

        then {
            assertEquals(NavigationDrawerItemTileSchema(
                    id = "t",
                    events = persistentListOf(),
                    style = StyleSchemaBuilderScope().buildStyle(),
                    searchableTerms = null,
                    visibility = TileSchema.Visibility.VISIBLE,
                    label = labelValue,
                    selected = selectedValue,
                    icon = null,
                    badge = null,
                    shape = null,
                    colors = null,
                    screenId = null,
                    navigatorId = null
                ), result)
        }
    }

    @Test
    fun navigationRailPutsEveryParameterInItsField() = testCase {
        val selectedItemIdValue = given { "selectedItemId" }
        val header: TileSchemaBuilderScope.() -> Unit = given { { SimpleText(id = "header", text = "header") } }
        val footer: TileSchemaBuilderScope.() -> Unit = given { { SimpleText(id = "footer", text = "footer") } }
        val containerColorValue = given { ColorSchema.Hex("#0003CF") }
        val contentColorValue = given { ColorSchema.Hex("#0003D0") }
        val containerInsetsValue = given { WindowInsetsSchema.Ime }
        val colorsValue = given { NavigationRailItemColorsSchema(selectedIconColor = ColorSchema.Hex("#0003D2")) }
        val alwaysShowLabelValue = given { true }
        val items: NavigationRailItemSchemaBuilderScope.() -> Unit = given { { addItem(id = "railA", icon = icon("rail")) } }

        val result = whenever {
            single {
                    NavigationRail(
                        id = "t",
                        events = events,
                        style = style,
                        visibility = gone(),
                        searchableTerms = terms,
                        selectedItemId = selectedItemIdValue,
                        header = header,
                        footer = footer,
                        containerColor = containerColorValue,
                        contentColor = contentColorValue,
                        containerInsets = containerInsetsValue,
                        colors = colorsValue,
                        alwaysShowLabel = alwaysShowLabelValue,
                        items = items
                    )
                }
        }

        then {
            assertEquals(NavigationRailTileSchema(
                    id = "t",
                    events = EventSchemaBuilderScope().apply(events).build(),
                    style = StyleSchemaBuilderScope().apply(style).buildStyle(),
                    searchableTerms = terms,
                    visibility = TileSchema.Visibility.GONE,
                    items = NavigationRailItemSchemaBuilderScope().apply(items).build(),
                    selectedItemId = selectedItemIdValue,
                    header = TileSchemaBuilderScope().apply(header).build().single(),
                    footer = TileSchemaBuilderScope().apply(footer).build().single(),
                    containerColor = containerColorValue,
                    contentColor = contentColorValue,
                    containerInsets = containerInsetsValue,
                    colors = colorsValue,
                    alwaysShowLabel = alwaysShowLabelValue
                ), result)
        }
    }

    @Test
    fun navigationRailWithOnlyTheRequiredParametersTakesItsDefaults() = testCase {
        val selectedItemIdValue = given { "selectedItemId" }
        val items: NavigationRailItemSchemaBuilderScope.() -> Unit = given { { addItem(id = "railA", icon = icon("rail")) } }

        val result = whenever { single { NavigationRail(id = "t", selectedItemId = selectedItemIdValue, items = items) } }

        then {
            assertEquals(NavigationRailTileSchema(
                    id = "t",
                    events = persistentListOf(),
                    style = StyleSchemaBuilderScope().buildStyle(),
                    searchableTerms = null,
                    visibility = TileSchema.Visibility.VISIBLE,
                    items = NavigationRailItemSchemaBuilderScope().apply(items).build(),
                    selectedItemId = selectedItemIdValue,
                    header = null,
                    footer = null,
                    containerColor = null,
                    contentColor = null,
                    containerInsets = null,
                    colors = null,
                    alwaysShowLabel = null
                ), result)
        }
    }

    @Test
    fun permanentNavigationDrawerPutsEveryParameterInItsField() = testCase {
        val drawerShapeValue = given { ShapeSchema.RoundedCornerRectangle(RadiusSchema(986, 986, 986, 986)) }
        val drawerContainerColorValue = given { ColorSchema.Hex("#0003DB") }
        val drawerContentColorValue = given { ColorSchema.Hex("#0003DC") }
        val drawerTonalElevationValue = given { ElevationSchema.Dp(989) }
        val drawerContent: TileSchemaBuilderScope.() -> Unit = given { { SimpleText(id = "drawerContent", text = "drawerContent") } }
        val content: TileSchemaBuilderScope.() -> Unit = given { { SimpleText(id = "content", text = "content") } }

        val result = whenever {
            single {
                    PermanentNavigationDrawer(
                        id = "t",
                        events = events,
                        style = style,
                        visibility = gone(),
                        searchableTerms = terms,
                        drawerShape = drawerShapeValue,
                        drawerContainerColor = drawerContainerColorValue,
                        drawerContentColor = drawerContentColorValue,
                        drawerTonalElevation = drawerTonalElevationValue,
                        drawerContent = drawerContent,
                        content = content
                    )
                }
        }

        then {
            assertEquals(PermanentNavigationDrawerTileSchema(
                    id = "t",
                    events = EventSchemaBuilderScope().apply(events).build(),
                    style = StyleSchemaBuilderScope().apply(style).buildStyle(),
                    searchableTerms = terms,
                    visibility = TileSchema.Visibility.GONE,
                    drawerContent = TileSchemaBuilderScope().apply(drawerContent).build(),
                    content = TileSchemaBuilderScope().apply(content).build(),
                    drawerShape = drawerShapeValue,
                    drawerContainerColor = drawerContainerColorValue,
                    drawerContentColor = drawerContentColorValue,
                    drawerTonalElevation = drawerTonalElevationValue
                ), result)
        }
    }

    @Test
    fun permanentNavigationDrawerWithOnlyTheRequiredParametersTakesItsDefaults() = testCase {
        val drawerContentColorValue = given { ColorSchema.Hex("#0003DC") }
        val drawerContent: TileSchemaBuilderScope.() -> Unit = given { { SimpleText(id = "drawerContent", text = "drawerContent") } }
        val content: TileSchemaBuilderScope.() -> Unit = given { { SimpleText(id = "content", text = "content") } }

        val result = whenever { single { PermanentNavigationDrawer(id = "t", drawerContent = drawerContent, content = content) } }

        then {
            assertEquals(PermanentNavigationDrawerTileSchema(
                    id = "t",
                    events = persistentListOf(),
                    style = StyleSchemaBuilderScope().buildStyle(),
                    searchableTerms = null,
                    visibility = TileSchema.Visibility.VISIBLE,
                    drawerContent = TileSchemaBuilderScope().apply(drawerContent).build(),
                    content = TileSchemaBuilderScope().apply(content).build(),
                    drawerShape = null,
                    drawerContainerColor = null,
                    drawerContentColor = null,
                    drawerTonalElevation = null
                ), result)
        }
    }

    @Test
    fun shortNavigationBarPutsEveryParameterInItsField() = testCase {
        val selectedItemIdValue = given { "selectedItemId" }
        val itemColorsValue = given { NavigationItemColorsSchema(selectedIconColor = ColorSchema.Hex("#0003E6")) }
        val containerInsetsValue = given { WindowInsetsSchema.Ime }
        val iconPositionValue = given { NavigationItemIconPositionSchema.START }
        val containerColorValue = given { ColorSchema.Hex("#0003E9") }
        val contentColorValue = given { ColorSchema.Hex("#0003EA") }
        val arrangementValue = given { ShortNavigationBarTileSchema.Arrangement.CENTERED }
        val items: ShortNavigationBarItemSchemaBuilderScope.() -> Unit = given { { addItem(id = "shortA", icon = icon("short")) } }

        val result = whenever {
            single {
                    ShortNavigationBar(
                        id = "t",
                        events = events,
                        style = style,
                        visibility = gone(),
                        searchableTerms = terms,
                        selectedItemId = selectedItemIdValue,
                        itemColors = itemColorsValue,
                        containerInsets = containerInsetsValue,
                        iconPosition = iconPositionValue,
                        containerColor = containerColorValue,
                        contentColor = contentColorValue,
                        arrangement = arrangementValue,
                        items = items
                    )
                }
        }

        then {
            assertEquals(ShortNavigationBarTileSchema(
                    id = "t",
                    events = EventSchemaBuilderScope().apply(events).build(),
                    style = StyleSchemaBuilderScope().apply(style).buildStyle(),
                    searchableTerms = terms,
                    visibility = TileSchema.Visibility.GONE,
                    items = ShortNavigationBarItemSchemaBuilderScope().apply(items).build(),
                    selectedItemId = selectedItemIdValue,
                    containerColor = containerColorValue,
                    contentColor = contentColorValue,
                    containerInsets = containerInsetsValue,
                    arrangement = arrangementValue,
                    iconPosition = iconPositionValue,
                    itemColors = itemColorsValue
                ), result)
        }
    }

    @Test
    fun shortNavigationBarWithOnlyTheRequiredParametersTakesItsDefaults() = testCase {
        val selectedItemIdValue = given { "selectedItemId" }
        val items: ShortNavigationBarItemSchemaBuilderScope.() -> Unit = given { { addItem(id = "shortA", icon = icon("short")) } }

        val result = whenever { single { ShortNavigationBar(id = "t", selectedItemId = selectedItemIdValue, items = items) } }

        then {
            assertEquals(ShortNavigationBarTileSchema(
                    id = "t",
                    events = persistentListOf(),
                    style = StyleSchemaBuilderScope().buildStyle(),
                    searchableTerms = null,
                    visibility = TileSchema.Visibility.VISIBLE,
                    items = ShortNavigationBarItemSchemaBuilderScope().apply(items).build(),
                    selectedItemId = selectedItemIdValue,
                    containerColor = null,
                    contentColor = null,
                    containerInsets = null,
                    arrangement = null,
                    iconPosition = null,
                    itemColors = null
                ), result)
        }
    }

    @Test
    fun tabsPutsEveryParameterInItsField() = testCase {
        val selectedTabIdValue = given { "selectedTabId" }
        val tabTypeValue = given { TabsTileSchema.Type.SECONDARY }
        val scrollableValue = given { true }
        val containerColorValue = given { ColorSchema.Hex("#0003F5") }
        val contentColorValue = given { ColorSchema.Hex("#0003F6") }
        val selectedContentColorValue = given { ColorSchema.Hex("#0003F7") }
        val unselectedContentColorValue = given { ColorSchema.Hex("#0003F8") }
        val indicatorValue = given { tabIndicator(color = ColorSchema.Hex("#0003F9"), width = 1017, height = 3, shape = null) }
        val dividerValue = given { tabDivider(visible = false, color = ColorSchema.Hex("#0003FA"), thickness = 1018) }
        val iconPositionValue = given { TabsTileSchema.IconPosition.START }
        val edgePaddingValue = given { 1020 }
        val minTabWidthValue = given { 1021 }

        val tabItems: TabItemSchemaBuilderScope.() -> Unit = whenever { { addTab(id = "tabA", label = "Tab A") } }

        then {
            assertEquals(
                TabsTileSchema(
                    id = "t",
                    events = EventSchemaBuilderScope().apply(events).build(),
                    style = StyleSchemaBuilderScope().apply(style).buildStyle(),
                    searchableTerms = terms,
                    visibility = TileSchema.Visibility.GONE,
                    selectedTabId = selectedTabIdValue,
                    tabItems = TabItemSchemaBuilderScope().apply(tabItems).build(),
                    tabType = tabTypeValue,
                    scrollable = scrollableValue,
                    containerColor = containerColorValue,
                    contentColor = contentColorValue,
                    selectedContentColor = selectedContentColorValue,
                    unselectedContentColor = unselectedContentColorValue,
                    indicator = indicatorValue,
                    divider = dividerValue,
                    iconPosition = iconPositionValue,
                    edgePadding = edgePaddingValue,
                    minTabWidth = minTabWidthValue
                ),
                single {
                    Tabs(
                        id = "t",
                        events = events,
                        style = style,
                        visibility = gone(),
                        searchableTerms = terms,
                        selectedTabId = selectedTabIdValue,
                        tabType = tabTypeValue,
                        scrollable = scrollableValue,
                        containerColor = containerColorValue,
                        contentColor = contentColorValue,
                        selectedContentColor = selectedContentColorValue,
                        unselectedContentColor = unselectedContentColorValue,
                        indicator = indicatorValue,
                        divider = dividerValue,
                        iconPosition = iconPositionValue,
                        edgePadding = edgePaddingValue,
                        minTabWidth = minTabWidthValue,
                        tabItems = tabItems
                    )
                }
            )
        }
    }

    @Test
    fun tabsWithOnlyTheRequiredParametersTakesItsDefaults() = testCase {
        val selectedTabIdValue = given { "selectedTabId" }
        val tabItems: TabItemSchemaBuilderScope.() -> Unit = given { { addTab(id = "tabA", label = "Tab A") } }

        val result = whenever { single { Tabs(id = "t", selectedTabId = selectedTabIdValue, tabItems = tabItems) } }

        then {
            assertEquals(TabsTileSchema(
                    id = "t",
                    events = persistentListOf(),
                    style = StyleSchemaBuilderScope().buildStyle(),
                    searchableTerms = null,
                    visibility = TileSchema.Visibility.VISIBLE,
                    selectedTabId = selectedTabIdValue,
                    tabItems = TabItemSchemaBuilderScope().apply(tabItems).build(),
                    tabType = primaryTabs(),
                    scrollable = false,
                    containerColor = null,
                    contentColor = null,
                    selectedContentColor = null,
                    unselectedContentColor = null,
                    indicator = null,
                    divider = null,
                    iconPosition = null,
                    edgePadding = null,
                    minTabWidth = null
                ), result)
        }
    }

    @Test
    fun wideNavigationRailPutsEveryParameterInItsField() = testCase {
        val selectedItemIdValue = given { "selectedItemId" }
        val itemColorsValue = given { NavigationItemColorsSchema(selectedIconColor = ColorSchema.Hex("#000405")) }
        val containerInsetsValue = given { WindowInsetsSchema.Ime }
        val iconPositionValue = given { NavigationItemIconPositionSchema.START }
        val expandedValue = given { false }
        val header: TileSchemaBuilderScope.() -> Unit = given { { SimpleText(id = "header", text = "header") } }
        val shapeValue = given { ShapeSchema.RoundedCornerRectangle(RadiusSchema(1034, 1034, 1034, 1034)) }
        val colorsValue = given { WideNavigationRailColorsSchema(containerColor = ColorSchema.Hex("#00040B")) }
        val arrangementValue = given { ArrangementSchema.HorizontalOrVertical.SpaceAround }
        val contentPaddingValue = given { PaddingSchema(top = 1037, end = 2037, bottom = 3037, start = 4037) }
        val items: WideNavigationRailItemSchemaBuilderScope.() -> Unit = given { { addItem(id = "wideA", icon = icon("wide")) } }

        val result = whenever {
            single {
                    WideNavigationRail(
                        id = "t",
                        events = events,
                        style = style,
                        visibility = gone(),
                        searchableTerms = terms,
                        selectedItemId = selectedItemIdValue,
                        itemColors = itemColorsValue,
                        containerInsets = containerInsetsValue,
                        iconPosition = iconPositionValue,
                        expanded = expandedValue,
                        header = header,
                        shape = shapeValue,
                        colors = colorsValue,
                        arrangement = arrangementValue,
                        contentPadding = contentPaddingValue,
                        items = items
                    )
                }
        }

        then {
            assertEquals(WideNavigationRailTileSchema(
                    id = "t",
                    events = EventSchemaBuilderScope().apply(events).build(),
                    style = StyleSchemaBuilderScope().apply(style).buildStyle(),
                    searchableTerms = terms,
                    visibility = TileSchema.Visibility.GONE,
                    items = WideNavigationRailItemSchemaBuilderScope().apply(items).build(),
                    selectedItemId = selectedItemIdValue,
                    expanded = expandedValue,
                    header = TileSchemaBuilderScope().apply(header).build().single(),
                    shape = shapeValue,
                    colors = colorsValue,
                    itemColors = itemColorsValue,
                    containerInsets = containerInsetsValue,
                    arrangement = arrangementValue,
                    contentPadding = contentPaddingValue,
                    iconPosition = iconPositionValue
                ), result)
        }
    }

    @Test
    fun wideNavigationRailWithOnlyTheRequiredParametersTakesItsDefaults() = testCase {
        val selectedItemIdValue = given { "selectedItemId" }
        val items: WideNavigationRailItemSchemaBuilderScope.() -> Unit = given { { addItem(id = "wideA", icon = icon("wide")) } }

        val result = whenever { single { WideNavigationRail(id = "t", selectedItemId = selectedItemIdValue, items = items) } }

        then {
            assertEquals(WideNavigationRailTileSchema(
                    id = "t",
                    events = persistentListOf(),
                    style = StyleSchemaBuilderScope().buildStyle(),
                    searchableTerms = null,
                    visibility = TileSchema.Visibility.VISIBLE,
                    items = WideNavigationRailItemSchemaBuilderScope().apply(items).build(),
                    selectedItemId = selectedItemIdValue,
                    expanded = null,
                    header = null,
                    shape = null,
                    colors = null,
                    itemColors = null,
                    containerInsets = null,
                    arrangement = null,
                    contentPadding = null,
                    iconPosition = null
                ), result)
        }
    }
}
