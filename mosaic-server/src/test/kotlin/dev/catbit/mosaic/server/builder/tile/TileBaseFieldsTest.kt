package dev.catbit.mosaic.server.builder.tile

import dev.catbit.mosaic.core.data.schemas.event.EventSchema
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import dev.catbit.mosaic.core.data.schemas.tile.TileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.progress.CircularProgressIndicatorTileSchema
import dev.catbit.mosaic.server.builder.event.EventSchemaBuilderScope
import dev.catbit.mosaic.server.builder.event.builders.event.TriggerEvent
import dev.catbit.mosaic.server.builder.style.StyleSchemaBuilderScope
import dev.catbit.mosaic.server.builder.animation.pulse
import dev.catbit.mosaic.server.builder.icon.icon
import dev.catbit.mosaic.server.builder.style.floatRange
import dev.catbit.mosaic.server.builder.style.listItemShapes
import dev.catbit.mosaic.server.builder.tile.builders.grouping.fixedGridCells
import dev.catbit.mosaic.server.builder.tile.builders.grouping.gridColumnFixed
import dev.catbit.mosaic.server.builder.tile.builders.grouping.gridRowFixed
import dev.catbit.mosaic.server.builder.tile.builders.grouping.multiBrowse
import dev.catbit.mosaic.server.builder.tile.builders.image.urlImageModel
import dev.catbit.mosaic.server.builder.tile.builders.inputs.selectOption
import dev.catbit.mosaic.server.builder.tile.builders.animation.AnimatedContent
import dev.catbit.mosaic.server.builder.tile.builders.animation.AnimatedTransform
import dev.catbit.mosaic.server.builder.tile.builders.animation.AnimatedVisibility
import dev.catbit.mosaic.server.builder.tile.builders.app_bars.BottomAppBar
import dev.catbit.mosaic.server.builder.tile.builders.app_bars.FlexibleBottomAppBar
import dev.catbit.mosaic.server.builder.tile.builders.app_bars.TopAppBar
import dev.catbit.mosaic.server.builder.tile.builders.badges.Badge
import dev.catbit.mosaic.server.builder.tile.builders.buttons.Button
import dev.catbit.mosaic.server.builder.tile.builders.buttons.ButtonGroup
import dev.catbit.mosaic.server.builder.tile.builders.buttons.ExtendedFloatingActionButton
import dev.catbit.mosaic.server.builder.tile.builders.buttons.FloatingActionButton
import dev.catbit.mosaic.server.builder.tile.builders.buttons.FloatingActionButtonMenu
import dev.catbit.mosaic.server.builder.tile.builders.buttons.IconButton
import dev.catbit.mosaic.server.builder.tile.builders.buttons.IconToggleButton
import dev.catbit.mosaic.server.builder.tile.builders.buttons.MultiChoiceSegmentedButtonRow
import dev.catbit.mosaic.server.builder.tile.builders.buttons.SingleChoiceSegmentedButtonRow
import dev.catbit.mosaic.server.builder.tile.builders.buttons.SplitButton
import dev.catbit.mosaic.server.builder.tile.builders.buttons.ToggleButton
import dev.catbit.mosaic.server.builder.tile.builders.chips.AssistChip
import dev.catbit.mosaic.server.builder.tile.builders.chips.FilterChip
import dev.catbit.mosaic.server.builder.tile.builders.chips.InputChip
import dev.catbit.mosaic.server.builder.tile.builders.chips.SuggestionChip
import dev.catbit.mosaic.server.builder.tile.builders.divider.HorizontalDivider
import dev.catbit.mosaic.server.builder.tile.builders.divider.VerticalDivider
import dev.catbit.mosaic.server.builder.tile.builders.grouping.AdaptiveVisibility
import dev.catbit.mosaic.server.builder.tile.builders.grouping.Box
import dev.catbit.mosaic.server.builder.tile.builders.grouping.Card
import dev.catbit.mosaic.server.builder.tile.builders.grouping.Carousel
import dev.catbit.mosaic.server.builder.tile.builders.grouping.Column
import dev.catbit.mosaic.server.builder.tile.builders.grouping.FlexBox
import dev.catbit.mosaic.server.builder.tile.builders.grouping.FlowRow
import dev.catbit.mosaic.server.builder.tile.builders.grouping.Grid
import dev.catbit.mosaic.server.builder.tile.builders.grouping.HorizontalCenteredHeroCarousel
import dev.catbit.mosaic.server.builder.tile.builders.grouping.LazyColumn
import dev.catbit.mosaic.server.builder.tile.builders.grouping.LazyHorizontalGrid
import dev.catbit.mosaic.server.builder.tile.builders.grouping.LazyHorizontalStaggeredGrid
import dev.catbit.mosaic.server.builder.tile.builders.grouping.LazyRow
import dev.catbit.mosaic.server.builder.tile.builders.grouping.LazyTiles
import dev.catbit.mosaic.server.builder.tile.builders.grouping.LazyVerticalGrid
import dev.catbit.mosaic.server.builder.tile.builders.grouping.LazyVerticalStaggeredGrid
import dev.catbit.mosaic.server.builder.tile.builders.grouping.Pager
import dev.catbit.mosaic.server.builder.tile.builders.grouping.PullToRefresh
import dev.catbit.mosaic.server.builder.tile.builders.grouping.Row
import dev.catbit.mosaic.server.builder.tile.builders.grouping.SelectionContainer
import dev.catbit.mosaic.server.builder.tile.builders.grouping.Shimmer
import dev.catbit.mosaic.server.builder.tile.builders.grouping.Surface
import dev.catbit.mosaic.server.builder.tile.builders.grouping.VerticalPager
import dev.catbit.mosaic.server.builder.tile.builders.image.AsyncImage
import dev.catbit.mosaic.server.builder.tile.builders.image.Icon
import dev.catbit.mosaic.server.builder.tile.builders.image.Image
import dev.catbit.mosaic.server.builder.tile.builders.inputs.Checkbox
import dev.catbit.mosaic.server.builder.tile.builders.inputs.DatePicker
import dev.catbit.mosaic.server.builder.tile.builders.inputs.DateRangePicker
import dev.catbit.mosaic.server.builder.tile.builders.inputs.DropdownList
import dev.catbit.mosaic.server.builder.tile.builders.inputs.RadioButton
import dev.catbit.mosaic.server.builder.tile.builders.inputs.RangeSlider
import dev.catbit.mosaic.server.builder.tile.builders.inputs.Slider
import dev.catbit.mosaic.server.builder.tile.builders.inputs.Switch
import dev.catbit.mosaic.server.builder.tile.builders.inputs.TextField
import dev.catbit.mosaic.server.builder.tile.builders.inputs.TimeInput
import dev.catbit.mosaic.server.builder.tile.builders.inputs.TimePicker
import dev.catbit.mosaic.server.builder.tile.builders.inputs.TriStateCheckbox
import dev.catbit.mosaic.server.builder.tile.builders.list.ListItem
import dev.catbit.mosaic.server.builder.tile.builders.list.SegmentedListItem
import dev.catbit.mosaic.server.builder.tile.builders.menu.Menu
import dev.catbit.mosaic.server.builder.tile.builders.navigation.DismissibleNavigationDrawer
import dev.catbit.mosaic.server.builder.tile.builders.navigation.ModalNavigationDrawer
import dev.catbit.mosaic.server.builder.tile.builders.navigation.NavigationBar
import dev.catbit.mosaic.server.builder.tile.builders.navigation.NavigationDrawerItem
import dev.catbit.mosaic.server.builder.tile.builders.navigation.NavigationRail
import dev.catbit.mosaic.server.builder.tile.builders.navigation.NestedNavigationGraph
import dev.catbit.mosaic.server.builder.tile.builders.navigation.PermanentNavigationDrawer
import dev.catbit.mosaic.server.builder.tile.builders.navigation.ShortNavigationBar
import dev.catbit.mosaic.server.builder.tile.builders.navigation.Tabs
import dev.catbit.mosaic.server.builder.tile.builders.navigation.WideNavigationRail
import dev.catbit.mosaic.server.builder.tile.builders.popup.Popup
import dev.catbit.mosaic.server.builder.tile.builders.progress.CircularProgressIndicator
import dev.catbit.mosaic.server.builder.tile.builders.progress.CircularWavyProgressIndicator
import dev.catbit.mosaic.server.builder.tile.builders.progress.ContainedLoadingIndicator
import dev.catbit.mosaic.server.builder.tile.builders.progress.LinearProgressIndicator
import dev.catbit.mosaic.server.builder.tile.builders.progress.LinearWavyProgressIndicator
import dev.catbit.mosaic.server.builder.tile.builders.progress.LoadingIndicator
import dev.catbit.mosaic.server.builder.tile.builders.search.DockedSearchBar
import dev.catbit.mosaic.server.builder.tile.builders.search.ExpandedFullScreenSearchBar
import dev.catbit.mosaic.server.builder.tile.builders.search.SearchBar
import dev.catbit.mosaic.server.builder.tile.builders.system.SystemBroadcastListener
import dev.catbit.mosaic.server.builder.tile.builders.text.RichText
import dev.catbit.mosaic.server.builder.tile.builders.text.SimpleText
import dev.catbit.mosaic.server.builder.tile.builders.tooltip.Tooltip
import dev.catbit.mosaic.test.testCase
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

class TileBaseFieldsTest {

    private val events: EventSchemaBuilderScope.() -> Unit = {
        TriggerEvent(id = "tap", trigger = EventTriggers.onClick(), eventId = "save")
    }

    private val style: StyleSchemaBuilderScope.() -> Unit = { alpha(0.5f) }

    private val terms = listOf("find", "me")

    @Test
    fun everyTileDslPutsTheBaseFieldsOnItsSchema() = testCase {
        val tiles = whenever {
            TileSchemaBuilderScope().apply {
                AnimatedContent(id = "t0", events = events, style = style, searchableTerms = terms, visibility = gone(), currentKey = "a", contents = {})
                AnimatedTransform(id = "t1", events = events, style = style, searchableTerms = terms, visibility = gone()) {}
                AnimatedTransform(pulse(), id = "t2", events = events, style = style, searchableTerms = terms, visibility = gone()) {}
                AnimatedVisibility(id = "t3", events = events, style = style, searchableTerms = terms, visibility = gone()) {}
                BottomAppBar(id = "t4", events = events, style = style, searchableTerms = terms, visibility = gone())
                FlexibleBottomAppBar(id = "t5", events = events, style = style, searchableTerms = terms, visibility = gone(), content = {})
                TopAppBar(id = "t6", events = events, style = style, searchableTerms = terms, visibility = gone(), title = { SimpleText(text = "Inbox") })
                Badge(id = "t7", events = events, style = style, searchableTerms = terms, visibility = gone())
                ButtonGroup(id = "t8", events = events, style = style, searchableTerms = terms, visibility = gone(), items = {})
                Button(id = "t9", events = events, style = style, searchableTerms = terms, visibility = gone(), text = "Save")
                ExtendedFloatingActionButton(id = "t10", events = events, style = style, searchableTerms = terms, visibility = gone(), text = "Compose")
                FloatingActionButtonMenu(id = "t11", events = events, style = style, searchableTerms = terms, visibility = gone(), icon = icon("add"), items = {})
                FloatingActionButton(id = "t12", events = events, style = style, searchableTerms = terms, visibility = gone(), icon = icon("add"))
                IconButton(id = "t13", events = events, style = style, searchableTerms = terms, visibility = gone(), icon = icon("menu"))
                IconToggleButton(id = "t14", events = events, style = style, searchableTerms = terms, visibility = gone(), icon = icon("star"), checked = true)
                MultiChoiceSegmentedButtonRow(id = "t15", events = events, style = style, searchableTerms = terms, visibility = gone(), items = {})
                SingleChoiceSegmentedButtonRow(id = "t16", events = events, style = style, searchableTerms = terms, visibility = gone(), items = {})
                SplitButton(id = "t17", events = events, style = style, searchableTerms = terms, visibility = gone(), text = "Send", items = {})
                ToggleButton(id = "t18", events = events, style = style, searchableTerms = terms, visibility = gone(), checked = false)
                AssistChip(id = "t19", events = events, style = style, searchableTerms = terms, visibility = gone(), text = "Help")
                FilterChip(id = "t20", events = events, style = style, searchableTerms = terms, visibility = gone(), text = "Open")
                InputChip(id = "t21", events = events, style = style, searchableTerms = terms, visibility = gone(), text = "Ana")
                SuggestionChip(id = "t22", events = events, style = style, searchableTerms = terms, visibility = gone(), text = "Today")
                HorizontalDivider(id = "t23", events = events, style = style, searchableTerms = terms, visibility = gone())
                VerticalDivider(id = "t24", events = events, style = style, searchableTerms = terms, visibility = gone())
                AdaptiveVisibility(id = "t25", events = events, style = style, searchableTerms = terms, visibility = gone()) {}
                Box(id = "t26", events = events, style = style, searchableTerms = terms, visibility = gone())
                Card(id = "t27", events = events, style = style, searchableTerms = terms, visibility = gone()) {}
                Carousel(id = "t28", events = events, style = style, searchableTerms = terms, visibility = gone(), type = multiBrowse(preferredItemWidth = 120)) {}
                Column(id = "t29", events = events, style = style, searchableTerms = terms, visibility = gone()) {}
                FlexBox(id = "t30", events = events, style = style, searchableTerms = terms, visibility = gone()) {}
                FlowRow(id = "t31", events = events, style = style, searchableTerms = terms, visibility = gone()) {}
                Grid(id = "t32", events = events, style = style, searchableTerms = terms, visibility = gone(), columns = listOf(gridColumnFixed(40)), rows = listOf(gridRowFixed(20))) {}
                HorizontalCenteredHeroCarousel(id = "t33", events = events, style = style, searchableTerms = terms, visibility = gone()) {}
                LazyColumn(id = "t34", events = events, style = style, searchableTerms = terms, visibility = gone()) {}
                LazyHorizontalGrid(id = "t35", events = events, style = style, searchableTerms = terms, visibility = gone(), rows = fixedGridCells(2)) {}
                LazyHorizontalStaggeredGrid(id = "t36", events = events, style = style, searchableTerms = terms, visibility = gone(), rows = fixedGridCells(3)) {}
                LazyRow(id = "t37", events = events, style = style, searchableTerms = terms, visibility = gone()) {}
                LazyTiles(id = "t38", events = events, style = style, searchableTerms = terms, visibility = gone(), url = "https://a.test/tiles")
                LazyVerticalGrid(id = "t39", events = events, style = style, searchableTerms = terms, visibility = gone(), columns = fixedGridCells(4)) {}
                LazyVerticalStaggeredGrid(id = "t40", events = events, style = style, searchableTerms = terms, visibility = gone(), columns = fixedGridCells(5)) {}
                Pager(id = "t41", events = events, style = style, searchableTerms = terms, visibility = gone()) {}
                PullToRefresh(id = "t42", events = events, style = style, searchableTerms = terms, visibility = gone(), tiles = {})
                Row(id = "t43", events = events, style = style, searchableTerms = terms, visibility = gone()) {}
                SelectionContainer(id = "t44", events = events, style = style, searchableTerms = terms, visibility = gone())
                Shimmer(id = "t45", events = events, style = style, searchableTerms = terms, visibility = gone()) {}
                Surface(id = "t46", events = events, style = style, searchableTerms = terms, visibility = gone()) {}
                VerticalPager(id = "t47", events = events, style = style, searchableTerms = terms, visibility = gone()) {}
                AsyncImage(id = "t48", events = events, style = style, searchableTerms = terms, visibility = gone(), model = urlImageModel("https://a.test/a.png"))
                Icon(id = "t49", events = events, style = style, searchableTerms = terms, visibility = gone(), icon = icon("home"))
                Image(id = "t50", events = events, style = style, searchableTerms = terms, visibility = gone(), resourceName = "logo")
                Checkbox(id = "t51", events = events, style = style, searchableTerms = terms, visibility = gone())
                DatePicker(id = "t52", events = events, style = style, searchableTerms = terms, visibility = gone(), confirmLabel = "OK", cancelLabel = "Cancel")
                DateRangePicker(id = "t53", events = events, style = style, searchableTerms = terms, visibility = gone())
                DropdownList(id = "t54", events = events, style = style, searchableTerms = terms, visibility = gone(), options = listOf(selectOption(id = "a", label = "A")), selectedOptionId = "a")
                RadioButton(id = "t55", events = events, style = style, searchableTerms = terms, visibility = gone(), groupId = "plan")
                RangeSlider(id = "t56", events = events, style = style, searchableTerms = terms, visibility = gone(), value = floatRange(0.2f, 0.8f))
                Slider(id = "t57", events = events, style = style, searchableTerms = terms, visibility = gone())
                Switch(id = "t58", events = events, style = style, searchableTerms = terms, visibility = gone())
                TextField(id = "t59", events = events, style = style, searchableTerms = terms, visibility = gone())
                TimeInput(id = "t60", events = events, style = style, searchableTerms = terms, visibility = gone())
                TimePicker(id = "t61", events = events, style = style, searchableTerms = terms, visibility = gone(), confirmLabel = "OK", cancelLabel = "Cancel")
                TriStateCheckbox(id = "t62", events = events, style = style, searchableTerms = terms, visibility = gone())
                ListItem(id = "t63", events = events, style = style, searchableTerms = terms, visibility = gone(), headline = { SimpleText(text = "Row") })
                SegmentedListItem(id = "t64", events = events, style = style, searchableTerms = terms, visibility = gone(), shapes = listItemShapes(), headline = { SimpleText(text = "Row") })
                Menu(id = "t65", events = events, style = style, searchableTerms = terms, visibility = gone(), items = {}, tiles = {})
                DismissibleNavigationDrawer(id = "t66", events = events, style = style, searchableTerms = terms, visibility = gone(), drawerContent = {}, content = {})
                ModalNavigationDrawer(id = "t67", events = events, style = style, searchableTerms = terms, visibility = gone(), drawerContent = {}, content = {})
                NavigationBar(id = "t68", events = events, style = style, searchableTerms = terms, visibility = gone(), selectedItemId = "home", items = {})
                NavigationDrawerItem(id = "t69", events = events, style = style, searchableTerms = terms, visibility = gone(), label = "Inbox", selected = true)
                NavigationRail(id = "t70", events = events, style = style, searchableTerms = terms, visibility = gone(), selectedItemId = "home", items = {})
                NestedNavigationGraph(id = "t71", events = events, style = style, searchableTerms = terms, visibility = gone(), navigatorId = "inner", startEntryId = "start", entries = {})
                PermanentNavigationDrawer(id = "t72", events = events, style = style, searchableTerms = terms, visibility = gone(), drawerContent = {}, content = {})
                ShortNavigationBar(id = "t73", events = events, style = style, searchableTerms = terms, visibility = gone(), selectedItemId = "home", items = {})
                Tabs(id = "t74", events = events, style = style, searchableTerms = terms, visibility = gone(), selectedTabId = "one", tabItems = {})
                WideNavigationRail(id = "t75", events = events, style = style, searchableTerms = terms, visibility = gone(), selectedItemId = "home", items = {})
                Popup(id = "t76", events = events, style = style, searchableTerms = terms, visibility = gone(), tiles = {}, popupTiles = {})
                CircularProgressIndicator(id = "t77", events = events, style = style, searchableTerms = terms, visibility = gone())
                CircularWavyProgressIndicator(id = "t78", events = events, style = style, searchableTerms = terms, visibility = gone())
                ContainedLoadingIndicator(id = "t79", events = events, style = style, searchableTerms = terms, visibility = gone())
                LinearProgressIndicator(id = "t80", events = events, style = style, searchableTerms = terms, visibility = gone())
                LinearWavyProgressIndicator(id = "t81", events = events, style = style, searchableTerms = terms, visibility = gone())
                LoadingIndicator(id = "t82", events = events, style = style, searchableTerms = terms, visibility = gone())
                DockedSearchBar(id = "t83", events = events, style = style, searchableTerms = terms, visibility = gone())
                ExpandedFullScreenSearchBar(id = "t84", events = events, style = style, searchableTerms = terms, visibility = gone())
                SearchBar(id = "t85", events = events, style = style, searchableTerms = terms, visibility = gone())
                SystemBroadcastListener(id = "t86", events = events, style = style, searchableTerms = terms, visibility = gone()) {}
                RichText(text = "Hello", id = "t87", events = events, style = style, searchableTerms = terms, visibility = gone())
                RichText(id = "t88", events = events, style = style, searchableTerms = terms, visibility = gone(), content = { append("Hi") })
                SimpleText(id = "t89", events = events, style = style, searchableTerms = terms, visibility = gone(), text = "Hello")
                Tooltip(id = "t90", events = events, style = style, searchableTerms = terms, visibility = gone(), text = "Tip") {}
            }.build()
        }

        then {
            val expectedEvents = EventSchemaBuilderScope().apply(events).build()
            val expectedStyle = StyleSchemaBuilderScope().apply(style).buildStyle()
            assertEquals(91, tiles.size)
            tiles.forEachIndexed { index, tile ->
                val name = tile::class.simpleName
                assertEquals("t$index", tile.id, name)
                assertEquals<List<EventSchema>?>(expectedEvents, tile.events, name)
                assertEquals(expectedStyle, tile.style, name)
                assertEquals<List<String>?>(terms, tile.searchableTerms, name)
                assertEquals(TileSchema.Visibility.GONE, tile.visibility, name)
            }
        }
    }

    @Test
    fun withOnlyTheRequiredParametersEveryTileIsVisibleUnstyledAndHasARandomIdNoEventsAndNoSearchTerms() = testCase {
        val tiles = whenever {
            TileSchemaBuilderScope().apply {
                AnimatedContent(currentKey = "a", contents = {})
                AnimatedTransform() {}
                AnimatedTransform(pulse()) {}
                AnimatedVisibility() {}
                BottomAppBar()
                FlexibleBottomAppBar(content = {})
                TopAppBar(title = { SimpleText(text = "Inbox") })
                Badge()
                ButtonGroup(items = {})
                Button(text = "Save")
                ExtendedFloatingActionButton(text = "Compose")
                FloatingActionButtonMenu(icon = icon("add"), items = {})
                FloatingActionButton(icon = icon("add"))
                IconButton(icon = icon("menu"))
                IconToggleButton(icon = icon("star"), checked = true)
                MultiChoiceSegmentedButtonRow(items = {})
                SingleChoiceSegmentedButtonRow(items = {})
                SplitButton(text = "Send", items = {})
                ToggleButton(checked = false)
                AssistChip(text = "Help")
                FilterChip(text = "Open")
                InputChip(text = "Ana")
                SuggestionChip(text = "Today")
                HorizontalDivider()
                VerticalDivider()
                AdaptiveVisibility() {}
                Box()
                Card() {}
                Carousel(type = multiBrowse(preferredItemWidth = 120)) {}
                Column() {}
                FlexBox() {}
                FlowRow() {}
                Grid(columns = listOf(gridColumnFixed(40)), rows = listOf(gridRowFixed(20))) {}
                HorizontalCenteredHeroCarousel() {}
                LazyColumn() {}
                LazyHorizontalGrid(rows = fixedGridCells(2)) {}
                LazyHorizontalStaggeredGrid(rows = fixedGridCells(3)) {}
                LazyRow() {}
                LazyTiles(url = "https://a.test/tiles")
                LazyVerticalGrid(columns = fixedGridCells(4)) {}
                LazyVerticalStaggeredGrid(columns = fixedGridCells(5)) {}
                Pager() {}
                PullToRefresh(tiles = {})
                Row() {}
                SelectionContainer()
                Shimmer() {}
                Surface() {}
                VerticalPager() {}
                AsyncImage(model = urlImageModel("https://a.test/a.png"))
                Icon(icon = icon("home"))
                Image(resourceName = "logo")
                Checkbox()
                DatePicker(confirmLabel = "OK", cancelLabel = "Cancel")
                DateRangePicker()
                DropdownList(options = listOf(selectOption(id = "a", label = "A")), selectedOptionId = "a")
                RadioButton(groupId = "plan")
                RangeSlider(value = floatRange(0.2f, 0.8f))
                Slider()
                Switch()
                TextField()
                TimeInput()
                TimePicker(confirmLabel = "OK", cancelLabel = "Cancel")
                TriStateCheckbox()
                ListItem(headline = { SimpleText(text = "Row") })
                SegmentedListItem(shapes = listItemShapes(), headline = { SimpleText(text = "Row") })
                Menu(items = {}, tiles = {})
                DismissibleNavigationDrawer(drawerContent = {}, content = {})
                ModalNavigationDrawer(drawerContent = {}, content = {})
                NavigationBar(selectedItemId = "home", items = {})
                NavigationDrawerItem(label = "Inbox", selected = true)
                NavigationRail(selectedItemId = "home", items = {})
                NestedNavigationGraph(navigatorId = "inner", startEntryId = "start", entries = {})
                PermanentNavigationDrawer(drawerContent = {}, content = {})
                ShortNavigationBar(selectedItemId = "home", items = {})
                Tabs(selectedTabId = "one", tabItems = {})
                WideNavigationRail(selectedItemId = "home", items = {})
                Popup(tiles = {}, popupTiles = {})
                CircularProgressIndicator()
                CircularWavyProgressIndicator()
                ContainedLoadingIndicator()
                LinearProgressIndicator()
                LinearWavyProgressIndicator()
                LoadingIndicator()
                DockedSearchBar()
                ExpandedFullScreenSearchBar()
                SearchBar()
                SystemBroadcastListener() {}
                RichText(text = "Hello")
                RichText(content = { append("Hi") })
                SimpleText(text = "Hello")
                Tooltip(text = "Tip") {}
            }.build()
        }

        then {
            val emptyStyle = StyleSchemaBuilderScope().buildStyle()
            val circleStyle = StyleSchemaBuilderScope().apply { size(width = fixedHorizontally(48), height = fixedVertically(48)) }.buildStyle()
            assertEquals(91, tiles.size)
            assertEquals(tiles.size, tiles.map { it.id }.toSet().size)

            val (circles, others) = tiles.partition { it is CircularProgressIndicatorTileSchema }
            assertEquals(listOf(circleStyle), circles.map { it.style }, "only the circular progress has a size of its own")
            others.forEach { assertEquals(emptyStyle, it.style, it::class.simpleName) }

            tiles.forEach { tile ->
                val name = tile::class.simpleName
                assertTrue(tile.id.isNotBlank(), name)
                assertEquals<List<EventSchema>?>(emptyList(), tile.events, name)
                assertNull(tile.searchableTerms, name)
                assertEquals(TileSchema.Visibility.VISIBLE, tile.visibility, name)
            }
        }
    }
}
