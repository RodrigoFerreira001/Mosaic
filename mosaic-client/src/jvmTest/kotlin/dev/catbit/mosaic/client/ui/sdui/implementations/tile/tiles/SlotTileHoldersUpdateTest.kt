package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles

import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.holder.BuilderScope
import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.holder.UpdateScope
import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.holder.event.EventHolderBuilderManager
import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.holder.tile.TileHolder
import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.holder.tile.TileHolderBuilder
import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.holder.tile.TileHolderBuilderManager
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.app_bars.bottom_app_bar.BottomAppBarTileHolderBuilder
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.app_bars.flexible_bottom_app_bar.FlexibleBottomAppBarTileHolderBuilder
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.app_bars.top_app_bar.TopAppBarTileHolderBuilder
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.badges.badge.BadgeTileHolderBuilder
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.buttons.icon_button.IconButtonTileHolderBuilder
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.chips.input_chip.InputChipTileHolderBuilder
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.grouping.lazy_tiles.LazyTilesTileHolderBuilder
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.grouping.pull_to_refresh.PullToRefreshTileHolderBuilder
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.image.icon.IconTileHolderBuilder
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.list.list_item.ListItemTileHolderBuilder
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.list.segmented_list_item.SegmentedListItemTileHolderBuilder
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.navigation.dismissible_navigation_drawer.DismissibleNavigationDrawerTileHolderBuilder
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.navigation.modal_navigation_drawer.ModalNavigationDrawerTileHolderBuilder
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.navigation.navigation_drawer_item.NavigationDrawerItemTileHolderBuilder
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.navigation.navigation_rail.NavigationRailTileHolderBuilder
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.navigation.permanent_navigation_drawer.PermanentNavigationDrawerTileHolderBuilder
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.navigation.wide_navigation_rail.WideNavigationRailTileHolderBuilder
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.popup.PopupTileHolderBuilder
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.search.docked_search_bar.DockedSearchBarTileHolderBuilder
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.search.expanded_full_screen_search_bar.ExpandedFullScreenSearchBarTileHolderBuilder
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.search.search_bar.SearchBarTileHolderBuilder
import dev.catbit.mosaic.core.data.schemas.icon.IconSchema
import dev.catbit.mosaic.core.data.schemas.network.HttpMethod
import dev.catbit.mosaic.core.data.schemas.tile.TileSchema
import dev.catbit.mosaic.core.data.schemas.tile.placement.AlignmentSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ListItemShapesSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.app_bars.BottomAppBarTileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.app_bars.FlexibleBottomAppBarTileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.app_bars.TopAppBarTileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.badges.BadgeTileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.buttons.IconButtonTileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.chips.InputChipTileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.grouping.LazyTilesTileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.grouping.PullToRefreshTileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.image.IconTileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.list.ListItemTileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.list.SegmentedListItemTileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.navigation.DismissibleNavigationDrawerTileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.navigation.ModalNavigationDrawerTileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.navigation.NavigationDrawerItemTileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.navigation.NavigationRailTileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.navigation.PermanentNavigationDrawerTileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.navigation.WideNavigationRailTileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.popup.PopupTileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.search.DockedSearchBarTileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.search.ExpandedFullScreenSearchBarTileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.search.SearchBarTileSchema
import dev.catbit.mosaic.core.serialization.MosaicSerializer
import kotlinx.collections.immutable.persistentListOf
import org.koin.dsl.koinApplication
import kotlin.reflect.KClass
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertTrue
import dev.catbit.mosaic.server.test.support.wrapStyle

class SlotTileHoldersUpdateTest {

    private val serializer = MosaicSerializer()

    private val builders: Map<KClass<out TileSchema>, TileHolderBuilder<*, *>> = mapOf(
        BadgeTileSchema::class to BadgeTileHolderBuilder,
        IconButtonTileSchema::class to IconButtonTileHolderBuilder,
        IconTileSchema::class to IconTileHolderBuilder,
        PullToRefreshTileSchema::class to PullToRefreshTileHolderBuilder,
        InputChipTileSchema::class to InputChipTileHolderBuilder,
        NavigationDrawerItemTileSchema::class to NavigationDrawerItemTileHolderBuilder,
        ListItemTileSchema::class to ListItemTileHolderBuilder,
        SegmentedListItemTileSchema::class to SegmentedListItemTileHolderBuilder,
        TopAppBarTileSchema::class to TopAppBarTileHolderBuilder,
        BottomAppBarTileSchema::class to BottomAppBarTileHolderBuilder,
        FlexibleBottomAppBarTileSchema::class to FlexibleBottomAppBarTileHolderBuilder,
        NavigationRailTileSchema::class to NavigationRailTileHolderBuilder,
        WideNavigationRailTileSchema::class to WideNavigationRailTileHolderBuilder,
        SearchBarTileSchema::class to SearchBarTileHolderBuilder,
        DockedSearchBarTileSchema::class to DockedSearchBarTileHolderBuilder,
        ExpandedFullScreenSearchBarTileSchema::class to ExpandedFullScreenSearchBarTileHolderBuilder,
        PopupTileSchema::class to PopupTileHolderBuilder,
        ModalNavigationDrawerTileSchema::class to ModalNavigationDrawerTileHolderBuilder,
        PermanentNavigationDrawerTileSchema::class to PermanentNavigationDrawerTileHolderBuilder,
        DismissibleNavigationDrawerTileSchema::class to DismissibleNavigationDrawerTileHolderBuilder,
        LazyTilesTileSchema::class to LazyTilesTileHolderBuilder
    )

    private val builderScope = BuilderScope(
        tileHolderBuilderManager = TileHolderBuilderManager(builders),
        eventHolderBuilderManager = EventHolderBuilderManager(emptyMap()),
        serializer = serializer,
        koinScope = koinApplication { }.koin.createScope<Any>("slot-holders-update-test")
    )

    private val updateScope = UpdateScope(serializer, builderScope)

    private fun badge(id: String) = BadgeTileSchema(
        id = id, events = null, style = wrapStyle, searchableTerms = null,
        visibility = TileSchema.Visibility.VISIBLE, content = null
    )

    private fun <S : TileSchema> slotOf(read: (S) -> TileSchema?): (TileSchema) -> TileSchema? {
        @Suppress("UNCHECKED_CAST")
        return { schema -> read(schema as S) }
    }

    private class Case(
        val host: String,
        val slot: String,
        val build: (slotTile: BadgeTileSchema) -> TileSchema,
        val read: (TileSchema) -> TileSchema?
    )

    private val common = Triple(wrapStyle, null, TileSchema.Visibility.VISIBLE)

    private val icon = IconSchema(name = "mail")
    private val centered = AlignmentSchema.TwoDimensional.Center
    private val noSlot = persistentListOf<TileSchema>()

    private val cases: List<Case> = listOf(
        Case("IconButton", "badge", {
            IconButtonTileSchema(id = "host", events = null, style = wrapStyle, searchableTerms = null, visibility = TileSchema.Visibility.VISIBLE, icon = icon, enabled = true, badge = it)
        }, slotOf<IconButtonTileSchema> { it.badge }),
        Case("Icon", "badge", {
            IconTileSchema(id = "host", events = null, style = wrapStyle, searchableTerms = null, visibility = TileSchema.Visibility.VISIBLE, icon = icon, badge = it)
        }, slotOf<IconTileSchema> { it.badge }),
        Case("PullToRefresh", "indicator", {
            PullToRefreshTileSchema(id = "host", tiles = noSlot, events = null, style = wrapStyle, searchableTerms = null, visibility = TileSchema.Visibility.VISIBLE, indicator = it)
        }, slotOf<PullToRefreshTileSchema> { it.indicator }),
        Case("InputChip", "avatar", {
            InputChipTileSchema(id = "host", events = null, style = wrapStyle, searchableTerms = null, visibility = TileSchema.Visibility.VISIBLE, text = "t", selected = false, enabled = true, avatar = it)
        }, slotOf<InputChipTileSchema> { it.avatar }),
        Case("NavigationDrawerItem", "badge", {
            NavigationDrawerItemTileSchema(id = "host", events = null, style = wrapStyle, searchableTerms = null, visibility = TileSchema.Visibility.VISIBLE, label = "l", selected = false, badge = it)
        }, slotOf<NavigationDrawerItemTileSchema> { it.badge }),
        Case("TopAppBar", "title", {
            TopAppBarTileSchema(id = "host", events = null, style = wrapStyle, searchableTerms = null, visibility = TileSchema.Visibility.VISIBLE, title = it)
        }, slotOf<TopAppBarTileSchema> { it.title }),
        Case("TopAppBar", "navigationIcon", {
            TopAppBarTileSchema(id = "host", events = null, style = wrapStyle, searchableTerms = null, visibility = TileSchema.Visibility.VISIBLE, title = badge("title"), navigationIcon = it)
        }, slotOf<TopAppBarTileSchema> { it.navigationIcon }),
        Case("TopAppBar", "subtitle", {
            TopAppBarTileSchema(id = "host", events = null, style = wrapStyle, searchableTerms = null, visibility = TileSchema.Visibility.VISIBLE, title = badge("title"), subtitle = it)
        }, slotOf<TopAppBarTileSchema> { it.subtitle }),
        Case("TopAppBar", "action", {
            TopAppBarTileSchema(id = "host", events = null, style = wrapStyle, searchableTerms = null, visibility = TileSchema.Visibility.VISIBLE, title = badge("title"), actions = persistentListOf(it))
        }, slotOf<TopAppBarTileSchema> { it.actions?.single() }),
        Case("BottomAppBar", "action", {
            BottomAppBarTileSchema(id = "host", events = null, style = wrapStyle, searchableTerms = null, visibility = TileSchema.Visibility.VISIBLE, actions = persistentListOf(it))
        }, slotOf<BottomAppBarTileSchema> { it.actions.single() }),
        Case("BottomAppBar", "floatingActionButton", {
            BottomAppBarTileSchema(id = "host", events = null, style = wrapStyle, searchableTerms = null, visibility = TileSchema.Visibility.VISIBLE, actions = noSlot, floatingActionButton = it)
        }, slotOf<BottomAppBarTileSchema> { it.floatingActionButton }),
        Case("FlexibleBottomAppBar", "content", {
            FlexibleBottomAppBarTileSchema(id = "host", events = null, style = wrapStyle, searchableTerms = null, visibility = TileSchema.Visibility.VISIBLE, content = persistentListOf(it))
        }, slotOf<FlexibleBottomAppBarTileSchema> { it.content.single() }),
        Case("NavigationRail", "header", {
            NavigationRailTileSchema(id = "host", events = null, style = wrapStyle, searchableTerms = null, visibility = TileSchema.Visibility.VISIBLE, items = persistentListOf(), selectedItemId = "", header = it)
        }, slotOf<NavigationRailTileSchema> { it.header }),
        Case("NavigationRail", "footer", {
            NavigationRailTileSchema(id = "host", events = null, style = wrapStyle, searchableTerms = null, visibility = TileSchema.Visibility.VISIBLE, items = persistentListOf(), selectedItemId = "", footer = it)
        }, slotOf<NavigationRailTileSchema> { it.footer }),
        Case("WideNavigationRail", "header", {
            WideNavigationRailTileSchema(id = "host", events = null, style = wrapStyle, searchableTerms = null, visibility = TileSchema.Visibility.VISIBLE, items = persistentListOf(), selectedItemId = "", header = it)
        }, slotOf<WideNavigationRailTileSchema> { it.header })
    ) + listItemCases() + searchBarCases() + containerCases()

    private fun listItemCases(): List<Case> {
        val slots = listOf("overline", "supporting", "leading", "trailing")
        fun listItem(slot: String, tile: BadgeTileSchema) = ListItemTileSchema(
            id = "host", events = null, style = wrapStyle, searchableTerms = null, visibility = TileSchema.Visibility.VISIBLE,
            headline = if (slot == "headline") tile else badge("headline"),
            overline = tile.takeIf { slot == "overline" }, supporting = tile.takeIf { slot == "supporting" },
            leading = tile.takeIf { slot == "leading" }, trailing = tile.takeIf { slot == "trailing" }
        )
        fun segmented(slot: String, tile: BadgeTileSchema) = SegmentedListItemTileSchema(
            id = "host", events = null, style = wrapStyle, searchableTerms = null, visibility = TileSchema.Visibility.VISIBLE,
            headline = if (slot == "headline") tile else badge("headline"), shapes = ListItemShapesSchema(),
            overline = tile.takeIf { slot == "overline" }, supporting = tile.takeIf { slot == "supporting" },
            leading = tile.takeIf { slot == "leading" }, trailing = tile.takeIf { slot == "trailing" }
        )
        fun readList(slot: String, s: ListItemTileSchema) = when (slot) {
            "headline" -> s.headline; "overline" -> s.overline; "supporting" -> s.supporting
            "leading" -> s.leading; else -> s.trailing
        }
        fun readSegmented(slot: String, s: SegmentedListItemTileSchema) = when (slot) {
            "headline" -> s.headline; "overline" -> s.overline; "supporting" -> s.supporting
            "leading" -> s.leading; else -> s.trailing
        }
        return (listOf("headline") + slots).flatMap { slot ->
            listOf(
                Case("ListItem", slot, { listItem(slot, it) }, slotOf<ListItemTileSchema> { readList(slot, it) }),
                Case("SegmentedListItem", slot, { segmented(slot, it) }, slotOf<SegmentedListItemTileSchema> { readSegmented(slot, it) })
            )
        }
    }

    private fun searchBarCases(): List<Case> = listOf("leadingIcon", "trailingIcon", "suggestion").flatMap { slot ->
        fun leading(t: BadgeTileSchema) = t.takeIf { slot == "leadingIcon" }
        fun trailing(t: BadgeTileSchema) = t.takeIf { slot == "trailingIcon" }
        fun suggestions(t: BadgeTileSchema) = persistentListOf<TileSchema>(t).takeIf { slot == "suggestion" }
        listOf(
            Case("SearchBar", slot, {
                SearchBarTileSchema(id = "host", events = null, style = wrapStyle, searchableTerms = null, visibility = TileSchema.Visibility.VISIBLE, leadingIcon = leading(it), trailingIcon = trailing(it), suggestions = suggestions(it))
            }, slotOf<SearchBarTileSchema> { s -> s.leadingIcon.takeIf { slot == "leadingIcon" } ?: s.trailingIcon.takeIf { slot == "trailingIcon" } ?: s.suggestions?.single() }),
            Case("DockedSearchBar", slot, {
                DockedSearchBarTileSchema(id = "host", events = null, style = wrapStyle, searchableTerms = null, visibility = TileSchema.Visibility.VISIBLE, leadingIcon = leading(it), trailingIcon = trailing(it), suggestions = suggestions(it))
            }, slotOf<DockedSearchBarTileSchema> { s -> s.leadingIcon.takeIf { slot == "leadingIcon" } ?: s.trailingIcon.takeIf { slot == "trailingIcon" } ?: s.suggestions?.single() }),
            Case("ExpandedFullScreenSearchBar", slot, {
                ExpandedFullScreenSearchBarTileSchema(id = "host", events = null, style = wrapStyle, searchableTerms = null, visibility = TileSchema.Visibility.VISIBLE, leadingIcon = leading(it), trailingIcon = trailing(it), suggestions = suggestions(it))
            }, slotOf<ExpandedFullScreenSearchBarTileSchema> { s -> s.leadingIcon.takeIf { slot == "leadingIcon" } ?: s.trailingIcon.takeIf { slot == "trailingIcon" } ?: s.suggestions?.single() })
        )
    }

    private fun containerCases(): List<Case> = listOf(
        Case("Popup", "anchor", { popup(anchor = it) }, slotOf<PopupTileSchema> { it.tiles.single() }),
        Case("Popup", "popupTile", { popup(content = it) }, slotOf<PopupTileSchema> { it.popupTiles.single() }),
        Case("ModalNavigationDrawer", "drawerContent", {
            ModalNavigationDrawerTileSchema(id = "host", events = null, style = wrapStyle, searchableTerms = null, visibility = TileSchema.Visibility.VISIBLE, drawerContent = persistentListOf(it), content = noSlot)
        }, slotOf<ModalNavigationDrawerTileSchema> { it.drawerContent.single() }),
        Case("ModalNavigationDrawer", "content", {
            ModalNavigationDrawerTileSchema(id = "host", events = null, style = wrapStyle, searchableTerms = null, visibility = TileSchema.Visibility.VISIBLE, drawerContent = noSlot, content = persistentListOf(it))
        }, slotOf<ModalNavigationDrawerTileSchema> { it.content.single() }),
        Case("PermanentNavigationDrawer", "drawerContent", {
            PermanentNavigationDrawerTileSchema(id = "host", events = null, style = wrapStyle, searchableTerms = null, visibility = TileSchema.Visibility.VISIBLE, drawerContent = persistentListOf(it), content = noSlot)
        }, slotOf<PermanentNavigationDrawerTileSchema> { it.drawerContent.single() }),
        Case("PermanentNavigationDrawer", "content", {
            PermanentNavigationDrawerTileSchema(id = "host", events = null, style = wrapStyle, searchableTerms = null, visibility = TileSchema.Visibility.VISIBLE, drawerContent = noSlot, content = persistentListOf(it))
        }, slotOf<PermanentNavigationDrawerTileSchema> { it.content.single() }),
        Case("DismissibleNavigationDrawer", "drawerContent", {
            DismissibleNavigationDrawerTileSchema(id = "host", events = null, style = wrapStyle, searchableTerms = null, visibility = TileSchema.Visibility.VISIBLE, drawerContent = persistentListOf(it), content = noSlot)
        }, slotOf<DismissibleNavigationDrawerTileSchema> { it.drawerContent.single() }),
        Case("DismissibleNavigationDrawer", "content", {
            DismissibleNavigationDrawerTileSchema(id = "host", events = null, style = wrapStyle, searchableTerms = null, visibility = TileSchema.Visibility.VISIBLE, drawerContent = noSlot, content = persistentListOf(it))
        }, slotOf<DismissibleNavigationDrawerTileSchema> { it.content.single() }),
        Case("LazyTiles", "placeholderTile", { lazy(placeholder = it) }, slotOf<LazyTilesTileSchema> { it.placeholderTiles.single() }),
        Case("LazyTiles", "failureTile", { lazy(failure = it) }, slotOf<LazyTilesTileSchema> { it.failureTiles.single() })
    )

    private fun popup(anchor: BadgeTileSchema? = null, content: BadgeTileSchema? = null) = PopupTileSchema(
        id = "host", events = null, style = wrapStyle, searchableTerms = null, visibility = TileSchema.Visibility.VISIBLE,
        tiles = listOfNotNull<TileSchema>(anchor).let { persistentListOf(*it.toTypedArray()) },
        popupTiles = listOfNotNull<TileSchema>(content).let { persistentListOf(*it.toTypedArray()) },
        expanded = false, alignment = centered, offsetX = 0, offsetY = 0,
        focusable = false, dismissOnBackPress = true, dismissOnClickOutside = true
    )

    private fun lazy(placeholder: BadgeTileSchema? = null, failure: BadgeTileSchema? = null) = LazyTilesTileSchema(
        id = "host", events = null, style = wrapStyle, searchableTerms = null, visibility = TileSchema.Visibility.VISIBLE,
        placeholderTiles = listOfNotNull<TileSchema>(placeholder).let { persistentListOf(*it.toTypedArray()) },
        failureTiles = listOfNotNull<TileSchema>(failure).let { persistentListOf(*it.toTypedArray()) },
        url = "u", method = HttpMethod.GET, body = null, headers = null
    )

    @Suppress("UNCHECKED_CAST")
    private fun holderOf(schema: TileSchema): TileHolder<TileSchema> {
        val builder = builders.getValue(schema::class) as TileHolderBuilder<TileSchema, TileHolder<TileSchema>>
        return with(builderScope) { with(builder) { build(schema) } }
    }

    @Test
    fun anUpdateOnASlotTileReachesTheSchemaReadFromItsHost() {
        val failures = cases.mapNotNull { case ->
            runCatching {
                val host = holderOf(case.build(badge("slot")))
                assertFalse(host.isDirty(), "fresh holder should be clean")
                val slot = assertNotNull(host.getTileHolder("slot"), "slot not found by id")
                with(slot) {
                    updateScope.update(mapOf("content" to "updated"))
                    markAsDirty()
                }
                assertTrue(host.isDirty(), "host not dirty")
                val read = assertNotNull(case.read(host.get()), "slot missing in schema read back")
                assertEquals("updated", (read as BadgeTileSchema).content, "stale content")
            }.exceptionOrNull()?.let { "${case.host}.${case.slot}: ${it.message ?: it::class.simpleName}" }
        }

        assertTrue(failures.isEmpty(), "Slots whose update did not reach the host:\n" + failures.joinToString("\n"))
    }

    @Test
    fun everySlotHostIsCovered() {
        assertEquals(builders.size - 1, cases.map { it.host }.toSet().size)
    }
}
