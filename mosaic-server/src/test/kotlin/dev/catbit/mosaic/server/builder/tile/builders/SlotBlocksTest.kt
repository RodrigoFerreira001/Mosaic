package dev.catbit.mosaic.server.builder.tile.builders

import dev.catbit.mosaic.core.data.schemas.tile.TileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.app_bars.BottomAppBarTileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.app_bars.TopAppBarTileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.buttons.IconButtonTileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.chips.InputChipTileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.grouping.PullToRefreshTileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.image.IconTileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.list.ListItemTileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.list.SegmentedListItemTileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.navigation.NavigationDrawerItemTileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.navigation.NavigationRailTileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.navigation.WideNavigationRailTileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.search.DockedSearchBarTileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.search.ExpandedFullScreenSearchBarTileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.search.SearchBarTileSchema
import dev.catbit.mosaic.server.builder.icon.icon
import dev.catbit.mosaic.server.builder.style.listItemShapes
import dev.catbit.mosaic.server.builder.tile.TileSchemaBuilderScope
import dev.catbit.mosaic.server.builder.tile.builders.app_bars.BottomAppBar
import dev.catbit.mosaic.server.builder.tile.builders.app_bars.TopAppBar
import dev.catbit.mosaic.server.builder.tile.builders.buttons.IconButton
import dev.catbit.mosaic.server.builder.tile.builders.chips.InputChip
import dev.catbit.mosaic.server.builder.tile.builders.grouping.PullToRefresh
import dev.catbit.mosaic.server.builder.tile.builders.image.Icon
import dev.catbit.mosaic.server.builder.tile.builders.list.ListItem
import dev.catbit.mosaic.server.builder.tile.builders.list.SegmentedListItem
import dev.catbit.mosaic.server.builder.tile.builders.navigation.NavigationDrawerItem
import dev.catbit.mosaic.server.builder.tile.builders.navigation.NavigationRail
import dev.catbit.mosaic.server.builder.tile.builders.navigation.WideNavigationRail
import dev.catbit.mosaic.server.builder.tile.builders.search.DockedSearchBar
import dev.catbit.mosaic.server.builder.tile.builders.search.ExpandedFullScreenSearchBar
import dev.catbit.mosaic.server.builder.tile.builders.search.SearchBar
import dev.catbit.mosaic.server.builder.tile.builders.text.SimpleText
import dev.catbit.mosaic.test.testCase
import kotlin.test.Test
import kotlin.test.assertEquals

class SlotBlocksTest {

    private val twoTiles: TileSchemaBuilderScope.() -> Unit = {
        SimpleText(id = "first", text = "first")
        SimpleText(id = "last", text = "last")
    }

    private inline fun <reified T : TileSchema> single(block: TileSchemaBuilderScope.() -> Unit) =
        TileSchemaBuilderScope().apply(block).build().single() as T

    @Test
    fun aSlotGivenSeveralTilesKeepsTheLastOneOnEveryTile() = testCase {
        val topAppBar = given { single<TopAppBarTileSchema> { TopAppBar(title = twoTiles, navigationIcon = twoTiles, subtitle = twoTiles) } }
        val bottomAppBar = given { single<BottomAppBarTileSchema> { BottomAppBar(floatingActionButton = twoTiles) } }
        val iconButton = given { single<IconButtonTileSchema> { IconButton(icon = icon("add"), badge = twoTiles) } }
        val iconTile = given { single<IconTileSchema> { Icon(icon = icon("add"), badge = twoTiles) } }
        val inputChip = given { single<InputChipTileSchema> { InputChip(text = "Chip", avatar = twoTiles) } }
        val pullToRefresh = given { single<PullToRefreshTileSchema> { PullToRefresh(indicator = twoTiles) {} } }

        val listItem = given {
            single<ListItemTileSchema> {
                ListItem(overline = twoTiles, supporting = twoTiles, leading = twoTiles, trailing = twoTiles, headline = twoTiles)
            }
        }

        val segmented = given {
            single<SegmentedListItemTileSchema> {
                SegmentedListItem(shapes = listItemShapes(), overline = twoTiles, supporting = twoTiles, leading = twoTiles, trailing = twoTiles, headline = twoTiles)
            }
        }

        val drawerItem = given { single<NavigationDrawerItemTileSchema> { NavigationDrawerItem(label = "Inbox", selected = false, badge = twoTiles) } }
        val rail = given { single<NavigationRailTileSchema> { NavigationRail(selectedItemId = "a", header = twoTiles, footer = twoTiles, items = {}) } }
        val wideRail = given { single<WideNavigationRailTileSchema> { WideNavigationRail(selectedItemId = "a", header = twoTiles, items = {}) } }
        val search = given { single<SearchBarTileSchema> { SearchBar(leadingIcon = twoTiles, trailingIcon = twoTiles) } }
        val docked = given { single<DockedSearchBarTileSchema> { DockedSearchBar(leadingIcon = twoTiles, trailingIcon = twoTiles) } }

        val fullScreen = given {
            single<ExpandedFullScreenSearchBarTileSchema> { ExpandedFullScreenSearchBar(leadingIcon = twoTiles, trailingIcon = twoTiles) }
        }

        val slots = whenever {
            listOf(
                topAppBar.title, topAppBar.navigationIcon, topAppBar.subtitle, bottomAppBar.floatingActionButton,
                iconButton.badge, iconTile.badge, inputChip.avatar, pullToRefresh.indicator,
                listItem.headline, listItem.overline, listItem.supporting, listItem.leading, listItem.trailing,
                segmented.headline, segmented.overline, segmented.supporting, segmented.leading, segmented.trailing,
                drawerItem.badge, rail.header, rail.footer, wideRail.header,
                search.leadingIcon, search.trailingIcon, docked.leadingIcon, docked.trailingIcon,
                fullScreen.leadingIcon, fullScreen.trailingIcon
            )
        }

        then { assertEquals(List(slots.size) { "last" }, slots.map { it?.id }) }
    }

    @Test
    fun theTrailingBlockOfAPullToRefreshIsItsContent() = testCase {
        val tile = whenever { single<PullToRefreshTileSchema> { PullToRefresh { SimpleText(id = "content", text = "content") } } }

        then {
            assertEquals(listOf("content"), tile.tiles.map { it.id })
            assertEquals(null, tile.indicator)
        }
    }
}
