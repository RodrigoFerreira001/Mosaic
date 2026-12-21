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
    fun dismissibleNavigationDrawerPutsEveryParameterInItsField() {
        val openedValue = true
        val gesturesEnabledValue = false
        val drawerShapeValue = ShapeSchema.RoundedCornerRectangle(RadiusSchema(921, 921, 921, 921))
        val drawerContainerColorValue = ColorSchema.Hex("#00039A")
        val drawerContentColorValue = ColorSchema.Hex("#00039B")
        val drawerTonalElevationValue = ElevationSchema.Dp(924)
        val drawerContent: TileSchemaBuilderScope.() -> Unit = { SimpleText(id = "drawerContent", text = "drawerContent") }
        val content: TileSchemaBuilderScope.() -> Unit = { SimpleText(id = "content", text = "content") }
        assertEquals(
            DismissibleNavigationDrawerTileSchema(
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
            ),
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
        )
    }

    @Test
    fun dismissibleNavigationDrawerWithOnlyTheRequiredParametersTakesItsDefaults() {
        val drawerContentColorValue = ColorSchema.Hex("#00039B")
        val drawerContent: TileSchemaBuilderScope.() -> Unit = { SimpleText(id = "drawerContent", text = "drawerContent") }
        val content: TileSchemaBuilderScope.() -> Unit = { SimpleText(id = "content", text = "content") }
        assertEquals(
            DismissibleNavigationDrawerTileSchema(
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
            ),
            single { DismissibleNavigationDrawer(id = "t", drawerContent = drawerContent, content = content) }
        )
    }

    @Test
    fun modalNavigationDrawerPutsEveryParameterInItsField() {
        val openedValue = true
        val gesturesEnabledValue = false
        val scrimColorValue = ColorSchema.Hex("#0003A6")
        val drawerShapeValue = ShapeSchema.RoundedCornerRectangle(RadiusSchema(935, 935, 935, 935))
        val drawerContainerColorValue = ColorSchema.Hex("#0003A8")
        val drawerContentColorValue = ColorSchema.Hex("#0003A9")
        val drawerTonalElevationValue = ElevationSchema.Dp(938)
        val drawerContent: TileSchemaBuilderScope.() -> Unit = { SimpleText(id = "drawerContent", text = "drawerContent") }
        val content: TileSchemaBuilderScope.() -> Unit = { SimpleText(id = "content", text = "content") }
        assertEquals(
            ModalNavigationDrawerTileSchema(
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
            ),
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
        )
    }

    @Test
    fun modalNavigationDrawerWithOnlyTheRequiredParametersTakesItsDefaults() {
        val drawerContentColorValue = ColorSchema.Hex("#0003A9")
        val drawerContent: TileSchemaBuilderScope.() -> Unit = { SimpleText(id = "drawerContent", text = "drawerContent") }
        val content: TileSchemaBuilderScope.() -> Unit = { SimpleText(id = "content", text = "content") }
        assertEquals(
            ModalNavigationDrawerTileSchema(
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
            ),
            single { ModalNavigationDrawer(id = "t", drawerContent = drawerContent, content = content) }
        )
    }

    @Test
    fun navigationBarPutsEveryParameterInItsField() {
        val selectedItemIdValue = "selectedItemId"
        val containerColorValue = ColorSchema.Hex("#0003B3")
        val contentColorValue = ColorSchema.Hex("#0003B4")
        val tonalElevationValue = ElevationSchema.Dp(949)
        val containerInsetsValue = WindowInsetsSchema.Ime
        val colorsValue = NavigationBarItemColorsSchema(selectedIconColor = ColorSchema.Hex("#0003B7"))
        val alwaysShowLabelValue = true
        val items: NavigationBarItemSchemaBuilderScope.() -> Unit = { item(id = "barA", icon = icon("bar")) }
        assertEquals(
            NavigationBarTileSchema(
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
            ),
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
        )
    }

    @Test
    fun navigationBarWithOnlyTheRequiredParametersTakesItsDefaults() {
        val selectedItemIdValue = "selectedItemId"
        val items: NavigationBarItemSchemaBuilderScope.() -> Unit = { item(id = "barA", icon = icon("bar")) }
        assertEquals(
            NavigationBarTileSchema(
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
            ),
            single { NavigationBar(id = "t", selectedItemId = selectedItemIdValue, items = items) }
        )
    }

    @Test
    fun navigationDrawerItemPutsEveryParameterInItsField() {
        val labelValue = "label"
        val selectedValue = false
        val iconValue = IconSchema(name = "icon", color = null, size = 961, style = IconSchema.Style.SHARP)
        val badge: TileSchemaBuilderScope.() -> Unit = { SimpleText(id = "badge", text = "badge") }
        val shapeValue = ShapeSchema.RoundedCornerRectangle(RadiusSchema(963, 963, 963, 963))
        val colorsValue = NavigationDrawerItemColorsSchema(selectedContainerColor = ColorSchema.Hex("#0003C4"))
        val screenIdValue = "screenId"
        val navigatorIdValue = "navigatorId"
        assertEquals(
            NavigationDrawerItemTileSchema(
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
            ),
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
        )
    }

    @Test
    fun navigationDrawerItemWithOnlyTheRequiredParametersTakesItsDefaults() {
        val labelValue = "label"
        val selectedValue = false
        assertEquals(
            NavigationDrawerItemTileSchema(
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
            ),
            single { NavigationDrawerItem(id = "t", label = labelValue, selected = selectedValue) }
        )
    }

    @Test
    fun navigationRailPutsEveryParameterInItsField() {
        val selectedItemIdValue = "selectedItemId"
        val header: TileSchemaBuilderScope.() -> Unit = { SimpleText(id = "header", text = "header") }
        val footer: TileSchemaBuilderScope.() -> Unit = { SimpleText(id = "footer", text = "footer") }
        val containerColorValue = ColorSchema.Hex("#0003CF")
        val contentColorValue = ColorSchema.Hex("#0003D0")
        val containerInsetsValue = WindowInsetsSchema.Ime
        val colorsValue = NavigationRailItemColorsSchema(selectedIconColor = ColorSchema.Hex("#0003D2"))
        val alwaysShowLabelValue = true
        val items: NavigationRailItemSchemaBuilderScope.() -> Unit = { addItem(id = "railA", icon = icon("rail")) }
        assertEquals(
            NavigationRailTileSchema(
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
            ),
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
        )
    }

    @Test
    fun navigationRailWithOnlyTheRequiredParametersTakesItsDefaults() {
        val selectedItemIdValue = "selectedItemId"
        val items: NavigationRailItemSchemaBuilderScope.() -> Unit = { addItem(id = "railA", icon = icon("rail")) }
        assertEquals(
            NavigationRailTileSchema(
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
            ),
            single { NavigationRail(id = "t", selectedItemId = selectedItemIdValue, items = items) }
        )
    }

    @Test
    fun permanentNavigationDrawerPutsEveryParameterInItsField() {
        val drawerShapeValue = ShapeSchema.RoundedCornerRectangle(RadiusSchema(986, 986, 986, 986))
        val drawerContainerColorValue = ColorSchema.Hex("#0003DB")
        val drawerContentColorValue = ColorSchema.Hex("#0003DC")
        val drawerTonalElevationValue = ElevationSchema.Dp(989)
        val drawerContent: TileSchemaBuilderScope.() -> Unit = { SimpleText(id = "drawerContent", text = "drawerContent") }
        val content: TileSchemaBuilderScope.() -> Unit = { SimpleText(id = "content", text = "content") }
        assertEquals(
            PermanentNavigationDrawerTileSchema(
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
            ),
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
        )
    }

    @Test
    fun permanentNavigationDrawerWithOnlyTheRequiredParametersTakesItsDefaults() {
        val drawerContentColorValue = ColorSchema.Hex("#0003DC")
        val drawerContent: TileSchemaBuilderScope.() -> Unit = { SimpleText(id = "drawerContent", text = "drawerContent") }
        val content: TileSchemaBuilderScope.() -> Unit = { SimpleText(id = "content", text = "content") }
        assertEquals(
            PermanentNavigationDrawerTileSchema(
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
            ),
            single { PermanentNavigationDrawer(id = "t", drawerContent = drawerContent, content = content) }
        )
    }

    @Test
    fun shortNavigationBarPutsEveryParameterInItsField() {
        val selectedItemIdValue = "selectedItemId"
        val itemColorsValue = NavigationItemColorsSchema(selectedIconColor = ColorSchema.Hex("#0003E6"))
        val containerInsetsValue = WindowInsetsSchema.Ime
        val iconPositionValue = NavigationItemIconPositionSchema.START
        val containerColorValue = ColorSchema.Hex("#0003E9")
        val contentColorValue = ColorSchema.Hex("#0003EA")
        val arrangementValue = ShortNavigationBarTileSchema.Arrangement.CENTERED
        val items: ShortNavigationBarItemSchemaBuilderScope.() -> Unit = { addItem(id = "shortA", icon = icon("short")) }
        assertEquals(
            ShortNavigationBarTileSchema(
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
            ),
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
        )
    }

    @Test
    fun shortNavigationBarWithOnlyTheRequiredParametersTakesItsDefaults() {
        val selectedItemIdValue = "selectedItemId"
        val items: ShortNavigationBarItemSchemaBuilderScope.() -> Unit = { addItem(id = "shortA", icon = icon("short")) }
        assertEquals(
            ShortNavigationBarTileSchema(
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
            ),
            single { ShortNavigationBar(id = "t", selectedItemId = selectedItemIdValue, items = items) }
        )
    }

    @Test
    fun tabsPutsEveryParameterInItsField() {
        val selectedTabIdValue = "selectedTabId"
        val tabTypeValue = TabsTileSchema.Type.SECONDARY
        val scrollableValue = true
        val containerColorValue = ColorSchema.Hex("#0003F5")
        val contentColorValue = ColorSchema.Hex("#0003F6")
        val selectedContentColorValue = ColorSchema.Hex("#0003F7")
        val unselectedContentColorValue = ColorSchema.Hex("#0003F8")
        val indicatorValue = tabIndicator(color = ColorSchema.Hex("#0003F9"), width = 1017, height = 3, shape = null)
        val dividerValue = tabDivider(visible = false, color = ColorSchema.Hex("#0003FA"), thickness = 1018)
        val iconPositionValue = TabsTileSchema.IconPosition.START
        val edgePaddingValue = 1020
        val minTabWidthValue = 1021
        val tabItems: TabItemSchemaBuilderScope.() -> Unit = { addTab(id = "tabA", label = "Tab A") }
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

    @Test
    fun tabsWithOnlyTheRequiredParametersTakesItsDefaults() {
        val selectedTabIdValue = "selectedTabId"
        val tabItems: TabItemSchemaBuilderScope.() -> Unit = { addTab(id = "tabA", label = "Tab A") }
        assertEquals(
            TabsTileSchema(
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
            ),
            single { Tabs(id = "t", selectedTabId = selectedTabIdValue, tabItems = tabItems) }
        )
    }

    @Test
    fun wideNavigationRailPutsEveryParameterInItsField() {
        val selectedItemIdValue = "selectedItemId"
        val itemColorsValue = NavigationItemColorsSchema(selectedIconColor = ColorSchema.Hex("#000405"))
        val containerInsetsValue = WindowInsetsSchema.Ime
        val iconPositionValue = NavigationItemIconPositionSchema.START
        val expandedValue = false
        val header: TileSchemaBuilderScope.() -> Unit = { SimpleText(id = "header", text = "header") }
        val shapeValue = ShapeSchema.RoundedCornerRectangle(RadiusSchema(1034, 1034, 1034, 1034))
        val colorsValue = WideNavigationRailColorsSchema(containerColor = ColorSchema.Hex("#00040B"))
        val arrangementValue = ArrangementSchema.HorizontalOrVertical.SpaceAround
        val contentPaddingValue = PaddingSchema(top = 1037, end = 2037, bottom = 3037, start = 4037)
        val items: WideNavigationRailItemSchemaBuilderScope.() -> Unit = { addItem(id = "wideA", icon = icon("wide")) }
        assertEquals(
            WideNavigationRailTileSchema(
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
            ),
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
        )
    }

    @Test
    fun wideNavigationRailWithOnlyTheRequiredParametersTakesItsDefaults() {
        val selectedItemIdValue = "selectedItemId"
        val items: WideNavigationRailItemSchemaBuilderScope.() -> Unit = { addItem(id = "wideA", icon = icon("wide")) }
        assertEquals(
            WideNavigationRailTileSchema(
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
            ),
            single { WideNavigationRail(id = "t", selectedItemId = selectedItemIdValue, items = items) }
        )
    }
}
