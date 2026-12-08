package dev.catbit.mosaic.server.builder.tile.builders.frontb

import dev.catbit.mosaic.core.data.schemas.color.ColorSchema
import dev.catbit.mosaic.core.data.schemas.tile.TileSchema
import dev.catbit.mosaic.core.data.schemas.tile.placement.AlignmentSchema
import dev.catbit.mosaic.core.data.schemas.tile.placement.ArrangementSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.GridCellsSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.NavigationItemIconPositionSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.app_bars.FlexibleBottomAppBarTileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.buttons.ButtonGroupTileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.buttons.ExtendedFloatingActionButtonTileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.buttons.FloatingActionButtonMenuTileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.buttons.IconToggleButtonTileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.buttons.MultiChoiceSegmentedButtonRowTileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.buttons.SingleChoiceSegmentedButtonRowTileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.buttons.SplitButtonTileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.buttons.ToggleButtonTileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.grouping.HorizontalCenteredHeroCarouselTileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.grouping.LazyHorizontalGridTileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.grouping.LazyHorizontalStaggeredGridTileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.grouping.LazyVerticalGridTileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.grouping.LazyVerticalStaggeredGridTileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.grouping.VerticalPagerTileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.inputs.DateRangePickerTileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.inputs.TimeInputTileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.navigation.DismissibleNavigationDrawerTileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.navigation.ModalNavigationDrawerTileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.navigation.NavigationDrawerItemTileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.navigation.PermanentNavigationDrawerTileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.navigation.ShortNavigationBarTileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.navigation.WideNavigationRailTileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.progress.CircularWavyProgressIndicatorTileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.progress.ContainedLoadingIndicatorTileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.progress.LinearWavyProgressIndicatorTileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.progress.LoadingIndicatorTileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.search.DockedSearchBarTileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.search.ExpandedFullScreenSearchBarTileSchema
import dev.catbit.mosaic.core.serialization.MosaicSerializer
import dev.catbit.mosaic.server.builder.color.color
import dev.catbit.mosaic.server.builder.color.themeColorPrimary
import dev.catbit.mosaic.server.builder.icon.icon
import dev.catbit.mosaic.server.builder.placement.alignHorizontallyToStart
import dev.catbit.mosaic.server.builder.placement.alignVerticallyToCenter
import dev.catbit.mosaic.server.builder.placement.arrangeHorizontallySpacedBy
import dev.catbit.mosaic.server.builder.placement.arrangeVerticallyToBottom
import dev.catbit.mosaic.server.builder.style.circleShape
import dev.catbit.mosaic.server.builder.style.navigationItemColors
import dev.catbit.mosaic.server.builder.style.navigationItemIconPositionStart
import dev.catbit.mosaic.server.builder.style.paddingValues
import dev.catbit.mosaic.server.builder.style.segmentedButtonColors
import dev.catbit.mosaic.server.builder.style.toggleButtonColors
import dev.catbit.mosaic.server.builder.tile.TileSchemaBuilderScope
import dev.catbit.mosaic.server.builder.tile.builders.app_bars.FlexibleBottomAppBar
import dev.catbit.mosaic.server.builder.tile.builders.buttons.ButtonGroup
import dev.catbit.mosaic.server.builder.tile.builders.buttons.ExtendedFloatingActionButton
import dev.catbit.mosaic.server.builder.tile.builders.buttons.FloatingActionButtonMenu
import dev.catbit.mosaic.server.builder.tile.builders.buttons.IconToggleButton
import dev.catbit.mosaic.server.builder.tile.builders.buttons.MultiChoiceSegmentedButtonRow
import dev.catbit.mosaic.server.builder.tile.builders.buttons.SingleChoiceSegmentedButtonRow
import dev.catbit.mosaic.server.builder.tile.builders.buttons.SplitButton
import dev.catbit.mosaic.server.builder.tile.builders.buttons.ToggleButton
import dev.catbit.mosaic.server.builder.tile.builders.buttons.filledIconToggleButton
import dev.catbit.mosaic.server.builder.tile.builders.buttons.largeExtendedFloatingActionButton
import dev.catbit.mosaic.server.builder.tile.builders.buttons.largeFabMenuSize
import dev.catbit.mosaic.server.builder.tile.builders.buttons.outlinedSplitButton
import dev.catbit.mosaic.server.builder.tile.builders.buttons.outlinedToggleButton
import dev.catbit.mosaic.server.builder.tile.builders.buttons.smallSplitButton
import dev.catbit.mosaic.server.builder.tile.builders.grouping.HorizontalCenteredHeroCarousel
import dev.catbit.mosaic.server.builder.tile.builders.grouping.LazyHorizontalGrid
import dev.catbit.mosaic.server.builder.tile.builders.grouping.LazyHorizontalStaggeredGrid
import dev.catbit.mosaic.server.builder.tile.builders.grouping.LazyVerticalGrid
import dev.catbit.mosaic.server.builder.tile.builders.grouping.LazyVerticalStaggeredGrid
import dev.catbit.mosaic.server.builder.tile.builders.grouping.VerticalPager
import dev.catbit.mosaic.server.builder.tile.builders.grouping.adaptiveGridCells
import dev.catbit.mosaic.server.builder.tile.builders.grouping.fixedGridCells
import dev.catbit.mosaic.server.builder.tile.builders.grouping.pageFixed
import dev.catbit.mosaic.server.builder.tile.builders.inputs.DateRangePicker
import dev.catbit.mosaic.server.builder.tile.builders.inputs.TimeInput
import dev.catbit.mosaic.server.builder.tile.builders.inputs.dateRangePickerYearRange
import dev.catbit.mosaic.server.builder.tile.builders.inputs.inputDateRangePickerMode
import dev.catbit.mosaic.server.builder.tile.builders.navigation.DismissibleNavigationDrawer
import dev.catbit.mosaic.server.builder.tile.builders.navigation.ModalNavigationDrawer
import dev.catbit.mosaic.server.builder.tile.builders.navigation.NavigationDrawerItem
import dev.catbit.mosaic.server.builder.tile.builders.navigation.PermanentNavigationDrawer
import dev.catbit.mosaic.server.builder.tile.builders.navigation.ShortNavigationBar
import dev.catbit.mosaic.server.builder.tile.builders.navigation.WideNavigationRail
import dev.catbit.mosaic.server.builder.tile.builders.navigation.shortNavigationBarCentered
import dev.catbit.mosaic.server.builder.tile.builders.progress.CircularWavyProgressIndicator
import dev.catbit.mosaic.server.builder.tile.builders.progress.ContainedLoadingIndicator
import dev.catbit.mosaic.server.builder.tile.builders.progress.LinearWavyProgressIndicator
import dev.catbit.mosaic.server.builder.tile.builders.progress.LoadingIndicator
import dev.catbit.mosaic.server.builder.tile.builders.search.DockedSearchBar
import dev.catbit.mosaic.server.builder.tile.builders.search.ExpandedFullScreenSearchBar
import dev.catbit.mosaic.server.builder.tile.builders.search.roundedSearchBarClearIcon
import dev.catbit.mosaic.server.builder.tile.builders.text.SimpleText
import kotlinx.serialization.PolymorphicSerializer
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class FrontBRestTileBuildersTest {

    private val json = MosaicSerializer().json
    private val tileSerializer = PolymorphicSerializer(TileSchema::class)
    private val tint = color(themeColorPrimary())

    private fun build(block: TileSchemaBuilderScope.() -> Unit) = TileSchemaBuilderScope().apply(block).build().single()

    private fun roundTrips(tile: TileSchema) {
        val encoded = json.encodeToString(tileSerializer, tile)
        assertEquals(tile, json.decodeFromString(tileSerializer, encoded))
    }

    private fun encoded(tile: TileSchema) = json.encodeToString(tileSerializer, tile)

    @Test
    fun anUntouchedExtendedFabHasOnlyItsText() {
        val t = build { ExtendedFloatingActionButton(text = "Go") } as ExtendedFloatingActionButtonTileSchema

        assertEquals("Go", t.text)
        listOf(t.icon, t.expanded, t.shape, t.containerColor, t.contentColor, t.elevation).forEach { assertNull(it) }
        assertEquals(ExtendedFloatingActionButtonTileSchema.Size.DEFAULT, t.size)
        assertFalse(encoded(t).contains("null"))
    }

    @Test
    fun everyExtendedFabParameterReachesTheSchema() {
        val t = build {
            ExtendedFloatingActionButton(
                text = "Go", icon = icon("add"), expanded = false, size = largeExtendedFloatingActionButton(),
                shape = circleShape(), containerColor = tint, contentColor = tint
            )
        } as ExtendedFloatingActionButtonTileSchema

        assertEquals(icon("add"), t.icon)
        assertEquals(false, t.expanded)
        assertEquals(ExtendedFloatingActionButtonTileSchema.Size.LARGE, t.size)
        assertEquals(tint, t.containerColor)
        roundTrips(t)
    }

    @Test
    fun everyIconToggleButtonParameterReachesTheSchema() {
        val t = build {
            IconToggleButton(icon = icon("star"), checked = true, checkedIcon = icon("star_fill"), enabled = false, buttonType = filledIconToggleButton(), shape = circleShape())
        } as IconToggleButtonTileSchema

        assertEquals(true, t.checked)
        assertEquals(icon("star_fill"), t.checkedIcon)
        assertEquals(false, t.enabled)
        assertEquals(IconToggleButtonTileSchema.Type.FILLED, t.buttonType)
        roundTrips(t)
    }

    @Test
    fun everyToggleButtonParameterReachesTheSchema() {
        val colors = toggleButtonColors(checkedContainerColor = tint)
        val t = build {
            ToggleButton(checked = false, text = "T", icon = icon("home"), enabled = true, buttonType = outlinedToggleButton(), colors = colors)
        } as ToggleButtonTileSchema

        assertEquals("T", t.text)
        assertEquals(ToggleButtonTileSchema.Type.OUTLINED, t.buttonType)
        assertEquals(colors, t.colors)
        roundTrips(t)
    }

    @Test
    fun aButtonGroupKeepsItsItemsInOrderWithTheirKind() {
        val t = build {
            ButtonGroup(expandedRatio = 0.2f, arrangement = arrangeHorizontallySpacedBy(4), verticalAlignment = alignVerticallyToCenter()) {
                clickableItem(id = "a", label = "A", weight = 2f)
                toggleableItem(id = "b", label = "B", checked = true, enabled = false)
            }
        } as ButtonGroupTileSchema

        assertEquals(listOf("a", "b"), t.items.map { it.id })
        assertNull(t.items[0].checked)
        assertEquals(true, t.items[1].checked)
        assertEquals(0.2f, t.expandedRatio)
        roundTrips(t)
    }

    @Test
    fun theSegmentedRowsKeepTheirItemsAndSelection() {
        val colors = segmentedButtonColors(activeContainerColor = tint)
        val single = build {
            SingleChoiceSegmentedButtonRow(selectedItemId = "b", space = -1) {
                item(id = "a", label = "A")
                item(id = "b", icon = icon("home"), enabled = false, colors = colors)
            }
        } as SingleChoiceSegmentedButtonRowTileSchema
        val multi = build {
            MultiChoiceSegmentedButtonRow(checkedItemIds = listOf("a")) { item(id = "a", label = "A") }
        } as MultiChoiceSegmentedButtonRowTileSchema

        assertEquals("b", single.selectedItemId)
        assertEquals(listOf("a", "b"), single.items.map { it.id })
        assertEquals(listOf("a"), multi.checkedItemIds?.toList())
        roundTrips(single)
        roundTrips(multi)
    }

    @Test
    fun everySplitButtonParameterReachesTheSchema() {
        val t = build {
            SplitButton(text = "Save", icon = icon("save"), buttonType = outlinedSplitButton(), size = smallSplitButton(), enabled = false) {
                item(id = "x", label = "X", icon = icon("home"), enabled = false)
            }
        } as SplitButtonTileSchema

        assertEquals(SplitButtonTileSchema.Type.OUTLINED, t.buttonType)
        assertEquals(false, t.enabled)
        assertEquals(listOf("x"), t.items.map { it.id })
        roundTrips(t)
    }

    @Test
    fun everyFabMenuParameterReachesTheSchema() {
        val t = build {
            FloatingActionButtonMenu(
                icon = icon("add"), checkedIcon = icon("close"), expanded = true, itemsAlignment = alignHorizontallyToStart(),
                buttonContainerColor = tint, buttonCheckedContainerColor = tint, size = largeFabMenuSize()
            ) { item(id = "p", label = "P", icon = icon("home"), containerColor = tint, contentColor = tint) }
        } as FloatingActionButtonMenuTileSchema

        assertEquals(true, t.expanded)
        assertEquals(AlignmentSchema.Horizontal.Start, t.itemsAlignment)
        assertEquals(FloatingActionButtonMenuTileSchema.Size.LARGE, t.size)
        assertEquals(tint, t.items.single().containerColor)
        roundTrips(t)
    }

    @Test
    fun theLoadingAndWavyIndicatorsCarryEveryParameter() {
        val loading = build { LoadingIndicator(progress = 0.4f, color = tint) } as LoadingIndicatorTileSchema
        val contained = build {
            ContainedLoadingIndicator(progress = 0.4f, containerColor = tint, indicatorColor = tint, containerShape = circleShape())
        } as ContainedLoadingIndicatorTileSchema
        val circular = build {
            CircularWavyProgressIndicator(progress = 0.5f, color = tint, trackColor = tint, strokeWidth = 4, trackStrokeWidth = 3, gapSize = 2, amplitude = 0.5f, wavelength = 20, waveSpeed = 10)
        } as CircularWavyProgressIndicatorTileSchema
        val linear = build {
            LinearWavyProgressIndicator(progress = 0.5f, color = tint, trackColor = tint, strokeWidth = 4, trackStrokeWidth = 3, gapSize = 2, amplitude = 0.5f, wavelength = 20, waveSpeed = 10, stopSize = 5)
        } as LinearWavyProgressIndicatorTileSchema

        assertEquals(0.4f, loading.progress)
        assertEquals(tint, contained.indicatorColor)
        assertEquals(20, circular.wavelength)
        assertEquals(5, linear.stopSize)
        listOf<TileSchema>(loading, contained, circular, linear).forEach { roundTrips(it) }
    }

    @Test
    fun anUntouchedIndicatorHasNoProgress() {
        val t = build { LoadingIndicator() } as LoadingIndicatorTileSchema

        assertNull(t.progress)
        assertNull(t.color)
        assertFalse(encoded(t).contains("progress"))
    }

    @Test
    fun theDateRangePickerAndTimeInputCarryEveryParameter() {
        val range = build {
            DateRangePicker(
                startDate = "2026-03-02", endDate = "2026-03-08", displayMode = inputDateRangePickerMode(),
                yearRange = dateRangePickerYearRange(2026, 2027), title = "T", headline = "H", showModeToggle = false
            )
        } as DateRangePickerTileSchema
        val time = build { TimeInput(time = "14:30", is24Hour = false) } as TimeInputTileSchema

        assertEquals("2026-03-02", range.startDate)
        assertEquals(DateRangePickerTileSchema.DisplayMode.INPUT, range.displayMode)
        assertEquals(false, range.showModeToggle)
        assertEquals("14:30", time.time)
        assertEquals(false, time.is24Hour)
        roundTrips(range)
        roundTrips(time)
    }

    @Test
    fun theCollectionTilesCarryEveryParameter() {
        val pager = build {
            VerticalPager(pageSize = pageFixed(60), pageSpacing = 8, contentPadding = 4, beyondViewportPageCount = 1, userScrollEnabled = false, reverseLayout = true) {
                SimpleText(text = "a")
            }
        } as VerticalPagerTileSchema
        val grid = build {
            LazyVerticalGrid(columns = adaptiveGridCells(80), contentPadding = paddingValues(all = 4), verticalSpacing = 2, horizontalSpacing = 3, reverseLayout = true, userScrollEnabled = false) {
                SimpleText(text = "a")
            }
        } as LazyVerticalGridTileSchema
        val horizontal = build { LazyHorizontalGrid(rows = fixedGridCells(2)) { SimpleText(text = "a") } } as LazyHorizontalGridTileSchema
        val staggered = build { LazyVerticalStaggeredGrid(columns = fixedGridCells(2)) { SimpleText(text = "a") } } as LazyVerticalStaggeredGridTileSchema
        val horizontalStaggered = build { LazyHorizontalStaggeredGrid(rows = fixedGridCells(2)) { SimpleText(text = "a") } } as LazyHorizontalStaggeredGridTileSchema
        val hero = build {
            HorizontalCenteredHeroCarousel(maxItemWidth = 200, itemSpacing = 8, contentPadding = 4, userScrollEnabled = false, minSmallItemWidth = 40, maxSmallItemWidth = 56) {
                SimpleText(text = "a")
            }
        } as HorizontalCenteredHeroCarouselTileSchema

        assertEquals(true, pager.reverseLayout)
        assertEquals(1, pager.beyondViewportPageCount)
        assertEquals(GridCellsSchema.Adaptive(80), grid.columns)
        assertEquals(GridCellsSchema.Fixed(2), horizontal.rows)
        assertEquals(GridCellsSchema.Fixed(2), staggered.columns)
        assertEquals(GridCellsSchema.Fixed(2), horizontalStaggered.rows)
        assertEquals(200, hero.maxItemWidth)
        listOf<TileSchema>(pager, grid, horizontal, staggered, horizontalStaggered, hero).forEach { roundTrips(it) }
    }

    @Test
    fun theSearchBarsCarryEveryParameter() {
        val docked = build {
            DockedSearchBar(
                query = "q", placeholder = "p", leadingIcon = { SimpleText(text = "l") }, trailingIcon = { SimpleText(text = "t") },
                clearIconStyle = roundedSearchBarClearIcon(), containerColor = tint, dividerColor = tint, expanded = true, enabled = false,
                shape = circleShape(), suggestions = { SimpleText(text = "s") }
            )
        } as DockedSearchBarTileSchema
        val full = build {
            ExpandedFullScreenSearchBar(
                query = "q", collapsedShape = circleShape(), dismissOnBackPress = false, dismissOnClickOutside = false,
                suggestions = { SimpleText(text = "s") }
            )
        } as ExpandedFullScreenSearchBarTileSchema

        assertEquals("q", docked.query)
        assertEquals(true, docked.expanded)
        assertEquals(1, docked.suggestions?.size)
        assertEquals(false, full.dismissOnBackPress)
        roundTrips(docked)
        roundTrips(full)
    }

    @Test
    fun theDrawersCarryTheirContentAndState() {
        val modal = build {
            ModalNavigationDrawer(opened = true, gesturesEnabled = false, scrimColor = tint, drawerShape = circleShape(), drawerContainerColor = tint,
                drawerContent = { NavigationDrawerItem(label = "a", selected = true) }, content = { SimpleText(text = "c") })
        } as ModalNavigationDrawerTileSchema
        val dismissible = build {
            DismissibleNavigationDrawer(opened = true, drawerContent = { NavigationDrawerItem(label = "a", selected = false) }, content = { SimpleText(text = "c") })
        } as DismissibleNavigationDrawerTileSchema
        val permanent = build {
            PermanentNavigationDrawer(drawerContent = { NavigationDrawerItem(label = "a", selected = false) }, content = { SimpleText(text = "c") })
        } as PermanentNavigationDrawerTileSchema
        val item = build {
            NavigationDrawerItem(label = "a", selected = true, icon = icon("home"), badge = { SimpleText(text = "1") }, shape = circleShape())
        } as NavigationDrawerItemTileSchema

        assertEquals(true, modal.opened)
        assertEquals(false, modal.gesturesEnabled)
        assertEquals(1, modal.drawerContent.size)
        assertEquals(1, dismissible.content.size)
        assertEquals(1, permanent.drawerContent.size)
        assertTrue(item.badge != null)
        listOf<TileSchema>(modal, dismissible, permanent, item).forEach { roundTrips(it) }
    }

    @Test
    fun theNavigationBarAndRailCarryTheirItems() {
        val colors = navigationItemColors(selectedIndicatorColor = tint)
        val bar = build {
            ShortNavigationBar(selectedItemId = "a", itemColors = colors, iconPosition = navigationItemIconPositionStart(), arrangement = shortNavigationBarCentered(), containerColor = tint) {
                addItem(id = "a", icon = icon("home"), label = "A", badgeText = "")
            }
        } as ShortNavigationBarTileSchema
        val rail = build {
            WideNavigationRail(selectedItemId = "a", expanded = true, header = { SimpleText(text = "h") }, itemColors = colors, arrangement = arrangeVerticallyToBottom(), contentPadding = paddingValues(all = 8)) {
                addItem(id = "a", icon = icon("home"), label = "A", enabled = false, selectedIcon = icon("house"))
            }
        } as WideNavigationRailTileSchema

        assertEquals(NavigationItemIconPositionSchema.START, bar.iconPosition)
        assertEquals(ShortNavigationBarTileSchema.Arrangement.CENTERED, bar.arrangement)
        assertEquals("", bar.items.single().badgeText)
        assertEquals(true, rail.expanded)
        assertTrue(rail.header != null)
        assertEquals(ArrangementSchema.Vertical.Bottom, rail.arrangement)
        assertEquals(false, rail.items.single().enabled)
        roundTrips(bar)
        roundTrips(rail)
    }

    @Test
    fun theFlexibleBottomAppBarCarriesEveryParameter() {
        val t = build {
            FlexibleBottomAppBar(containerColor = tint, contentColor = tint, contentPadding = paddingValues(all = 4), expandedHeight = 96) {
                SimpleText(text = "a")
            }
        } as FlexibleBottomAppBarTileSchema

        assertEquals(96, t.expandedHeight)
        assertEquals(1, t.content.size)
        roundTrips(t)
    }

    @Test
    fun theColorSchemaIsHandedThroughUntouched() {
        val t = build { LoadingIndicator(color = tint) } as LoadingIndicatorTileSchema

        assertTrue(t.color is ColorSchema.Theme)
    }
}
