package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles

import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.holder.BuilderScope
import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.holder.UpdateScope
import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.holder.event.EventHolderBuilderManager
import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.holder.tile.TileHolder
import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.holder.tile.TileHolderBuilder
import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.holder.tile.TileHolderBuilderManager
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.badges.badge.BadgeTileHolderBuilder
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.grouping.adaptive_visibility.AdaptiveVisibilityTileHolderBuilder
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.grouping.box.BoxTileHolderBuilder
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.grouping.card.CardTileHolderBuilder
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.grouping.carousel.CarouselTileHolderBuilder
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.grouping.column.ColumnTileHolderBuilder
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.grouping.flex_box.FlexBoxTileHolderBuilder
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.grouping.flow_row.FlowRowTileHolderBuilder
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.grouping.grid.GridTileHolderBuilder
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.grouping.horizontal_centered_hero_carousel.HorizontalCenteredHeroCarouselTileHolderBuilder
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.grouping.lazy_column.LazyColumnTileHolderBuilder
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.grouping.lazy_horizontal_grid.LazyHorizontalGridTileHolderBuilder
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.grouping.lazy_horizontal_staggered_grid.LazyHorizontalStaggeredGridTileHolderBuilder
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.grouping.lazy_row.LazyRowTileHolderBuilder
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.grouping.lazy_vertical_grid.LazyVerticalGridTileHolderBuilder
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.grouping.lazy_vertical_staggered_grid.LazyVerticalStaggeredGridTileHolderBuilder
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.grouping.pager.PagerTileHolderBuilder
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.grouping.row.RowTileHolderBuilder
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.grouping.selection_container.SelectionContainerTileHolderBuilder
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.grouping.shimmer.ShimmerTileHolderBuilder
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.grouping.surface.SurfaceTileHolderBuilder
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.grouping.vertical_pager.VerticalPagerTileHolderBuilder
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.menu.MenuTileHolderBuilder
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.system.system_broadcast_listener.SystemBroadcastListenerTileHolderBuilder
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.tooltip.TooltipTileHolderBuilder
import dev.catbit.mosaic.core.data.schemas.tile.TileSchema
import dev.catbit.mosaic.core.data.schemas.tile.placement.AlignmentSchema
import dev.catbit.mosaic.core.data.schemas.tile.placement.ArrangementSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.GridCellsSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.badges.BadgeTileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.grouping.AdaptiveVisibilityTileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.grouping.BoxTileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.grouping.CardTileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.grouping.CarouselTileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.grouping.ColumnTileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.grouping.FlexBoxTileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.grouping.FlowRowTileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.grouping.GridTileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.grouping.HorizontalCenteredHeroCarouselTileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.grouping.LazyColumnTileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.grouping.LazyHorizontalGridTileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.grouping.LazyHorizontalStaggeredGridTileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.grouping.LazyRowTileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.grouping.LazyVerticalGridTileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.grouping.LazyVerticalStaggeredGridTileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.grouping.PagerTileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.grouping.RowTileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.grouping.SelectionContainerTileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.grouping.ShimmerTileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.grouping.SurfaceTileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.grouping.VerticalPagerTileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.menu.MenuTileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.system.SystemBroadcastListenerTileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.tooltip.TooltipTileSchema
import dev.catbit.mosaic.core.serialization.MosaicSerializer
import kotlin.reflect.KClass
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertTrue
import kotlinx.collections.immutable.persistentListOf
import org.koin.dsl.koinApplication
import dev.catbit.mosaic.client.test.support.wrapStyle

class ChildrenTileHoldersUpdateTest {

    private val serializer = MosaicSerializer()

    private val builders: Map<KClass<out TileSchema>, TileHolderBuilder<*, *>> = mapOf(
        BadgeTileSchema::class to BadgeTileHolderBuilder,
        AdaptiveVisibilityTileSchema::class to AdaptiveVisibilityTileHolderBuilder,
        BoxTileSchema::class to BoxTileHolderBuilder,
        CardTileSchema::class to CardTileHolderBuilder,
        CarouselTileSchema::class to CarouselTileHolderBuilder,
        ColumnTileSchema::class to ColumnTileHolderBuilder,
        FlexBoxTileSchema::class to FlexBoxTileHolderBuilder,
        FlowRowTileSchema::class to FlowRowTileHolderBuilder,
        GridTileSchema::class to GridTileHolderBuilder,
        HorizontalCenteredHeroCarouselTileSchema::class to HorizontalCenteredHeroCarouselTileHolderBuilder,
        LazyColumnTileSchema::class to LazyColumnTileHolderBuilder,
        LazyHorizontalGridTileSchema::class to LazyHorizontalGridTileHolderBuilder,
        LazyHorizontalStaggeredGridTileSchema::class to LazyHorizontalStaggeredGridTileHolderBuilder,
        LazyRowTileSchema::class to LazyRowTileHolderBuilder,
        LazyVerticalGridTileSchema::class to LazyVerticalGridTileHolderBuilder,
        LazyVerticalStaggeredGridTileSchema::class to LazyVerticalStaggeredGridTileHolderBuilder,
        PagerTileSchema::class to PagerTileHolderBuilder,
        RowTileSchema::class to RowTileHolderBuilder,
        SelectionContainerTileSchema::class to SelectionContainerTileHolderBuilder,
        ShimmerTileSchema::class to ShimmerTileHolderBuilder,
        SurfaceTileSchema::class to SurfaceTileHolderBuilder,
        VerticalPagerTileSchema::class to VerticalPagerTileHolderBuilder,
        MenuTileSchema::class to MenuTileHolderBuilder,
        SystemBroadcastListenerTileSchema::class to SystemBroadcastListenerTileHolderBuilder,
        TooltipTileSchema::class to TooltipTileHolderBuilder
    )

    private val builderScope = BuilderScope(
        tileHolderBuilderManager = TileHolderBuilderManager(builders),
        eventHolderBuilderManager = EventHolderBuilderManager(emptyMap()),
        serializer = serializer,
        koinScope = koinApplication { }.koin.createScope<Any>("children-holders-update-test")
    )

    private val updateScope = UpdateScope(serializer, builderScope)

    private fun child() = BadgeTileSchema(
        id = "child", events = null, style = wrapStyle, searchableTerms = null,
        visibility = TileSchema.Visibility.VISIBLE, content = null
    )

    private class Case(val host: String, val build: (BadgeTileSchema) -> TileSchema, val read: (TileSchema) -> List<TileSchema>)

    private val cases: List<Case> = listOf(
        Case("AdaptiveVisibility", { AdaptiveVisibilityTileSchema(id = "host", tiles = persistentListOf(it), events = null, style = wrapStyle, searchableTerms = null, visibility = TileSchema.Visibility.VISIBLE, widthVisibility = AdaptiveVisibilityTileSchema.WidthVisibility.VisibleFrom(AdaptiveVisibilityTileSchema.WidthBreakpoint.Compact), heightVisibility = AdaptiveVisibilityTileSchema.HeightVisibility.VisibleFrom(AdaptiveVisibilityTileSchema.HeightBreakpoint.Compact)) }, { (it as AdaptiveVisibilityTileSchema).tiles }),
        Case("Box", { BoxTileSchema(id = "host", tiles = persistentListOf(it), events = null, style = wrapStyle, searchableTerms = null, visibility = TileSchema.Visibility.VISIBLE, alignment = AlignmentSchema.TwoDimensional.Center) }, { (it as BoxTileSchema).tiles }),
        Case("Card", { CardTileSchema(id = "host", tiles = persistentListOf(it), events = null, style = wrapStyle, searchableTerms = null, visibility = TileSchema.Visibility.VISIBLE, kind = CardTileSchema.Kind.DEFAULT) }, { (it as CardTileSchema).tiles }),
        Case("Carousel", { CarouselTileSchema(type = CarouselTileSchema.CarouselTypeSchema.Uncontained(100), id = "host", tiles = persistentListOf(it), events = null, style = wrapStyle, searchableTerms = null, visibility = TileSchema.Visibility.VISIBLE) }, { (it as CarouselTileSchema).tiles }),
        Case("Column", { ColumnTileSchema(id = "host", tiles = persistentListOf(it), events = null, style = wrapStyle, searchableTerms = null, visibility = TileSchema.Visibility.VISIBLE, filterChildrenByTerm = null, arrangement = ArrangementSchema.Vertical.Top, alignment = AlignmentSchema.Horizontal.Start) }, { (it as ColumnTileSchema).tiles }),
        Case("FlexBox", { FlexBoxTileSchema(id = "host", tiles = persistentListOf(it), events = null, style = wrapStyle, searchableTerms = null, visibility = TileSchema.Visibility.VISIBLE, filterChildrenByTerm = null) }, { (it as FlexBoxTileSchema).tiles }),
        Case("FlowRow", { FlowRowTileSchema(id = "host", tiles = persistentListOf(it), events = null, style = wrapStyle, searchableTerms = null, visibility = TileSchema.Visibility.VISIBLE, filterChildrenByTerm = null) }, { (it as FlowRowTileSchema).tiles }),
        Case("Grid", { GridTileSchema(id = "host", tiles = persistentListOf(it), events = null, style = wrapStyle, searchableTerms = null, visibility = TileSchema.Visibility.VISIBLE, filterChildrenByTerm = null, columns = persistentListOf(GridTileSchema.GridTrackSchema.Auto)) }, { (it as GridTileSchema).tiles }),
        Case("HorizontalCenteredHeroCarousel", { HorizontalCenteredHeroCarouselTileSchema(id = "host", tiles = persistentListOf(it), events = null, style = wrapStyle, searchableTerms = null, visibility = TileSchema.Visibility.VISIBLE) }, { (it as HorizontalCenteredHeroCarouselTileSchema).tiles }),
        Case("LazyColumn", { LazyColumnTileSchema(id = "host", tiles = persistentListOf(it), events = null, style = wrapStyle, searchableTerms = null, visibility = TileSchema.Visibility.VISIBLE, filterChildrenByTerm = null, arrangement = ArrangementSchema.Vertical.Top, alignment = AlignmentSchema.Horizontal.Start) }, { (it as LazyColumnTileSchema).tiles }),
        Case("LazyHorizontalGrid", { LazyHorizontalGridTileSchema(id = "host", tiles = persistentListOf(it), events = null, style = wrapStyle, searchableTerms = null, visibility = TileSchema.Visibility.VISIBLE, rows = GridCellsSchema.Fixed(1)) }, { (it as LazyHorizontalGridTileSchema).tiles }),
        Case("LazyHorizontalStaggeredGrid", { LazyHorizontalStaggeredGridTileSchema(id = "host", tiles = persistentListOf(it), events = null, style = wrapStyle, searchableTerms = null, visibility = TileSchema.Visibility.VISIBLE, rows = GridCellsSchema.Fixed(1)) }, { (it as LazyHorizontalStaggeredGridTileSchema).tiles }),
        Case("LazyRow", { LazyRowTileSchema(id = "host", tiles = persistentListOf(it), events = null, style = wrapStyle, searchableTerms = null, visibility = TileSchema.Visibility.VISIBLE, filterChildrenByTerm = null, arrangement = ArrangementSchema.Horizontal.Start, alignment = AlignmentSchema.Vertical.Top) }, { (it as LazyRowTileSchema).tiles }),
        Case("LazyVerticalGrid", { LazyVerticalGridTileSchema(id = "host", tiles = persistentListOf(it), events = null, style = wrapStyle, searchableTerms = null, visibility = TileSchema.Visibility.VISIBLE, columns = GridCellsSchema.Fixed(1)) }, { (it as LazyVerticalGridTileSchema).tiles }),
        Case("LazyVerticalStaggeredGrid", { LazyVerticalStaggeredGridTileSchema(id = "host", tiles = persistentListOf(it), events = null, style = wrapStyle, searchableTerms = null, visibility = TileSchema.Visibility.VISIBLE, columns = GridCellsSchema.Fixed(1)) }, { (it as LazyVerticalStaggeredGridTileSchema).tiles }),
        Case("Pager", { PagerTileSchema(id = "host", tiles = persistentListOf(it), events = null, style = wrapStyle, searchableTerms = null, visibility = TileSchema.Visibility.VISIBLE) }, { (it as PagerTileSchema).tiles }),
        Case("Row", { RowTileSchema(id = "host", tiles = persistentListOf(it), events = null, style = wrapStyle, searchableTerms = null, visibility = TileSchema.Visibility.VISIBLE, filterChildrenByTerm = null, arrangement = ArrangementSchema.Horizontal.Start, alignment = AlignmentSchema.Vertical.Top) }, { (it as RowTileSchema).tiles }),
        Case("SelectionContainer", { SelectionContainerTileSchema(id = "host", tiles = persistentListOf(it), events = null, style = wrapStyle, searchableTerms = null, visibility = TileSchema.Visibility.VISIBLE) }, { (it as SelectionContainerTileSchema).tiles }),
        Case("Shimmer", { ShimmerTileSchema(id = "host", tiles = persistentListOf(it), events = null, style = wrapStyle, searchableTerms = null, visibility = TileSchema.Visibility.VISIBLE) }, { (it as ShimmerTileSchema).tiles }),
        Case("Surface", { SurfaceTileSchema(id = "host", tiles = persistentListOf(it), events = null, style = wrapStyle, searchableTerms = null, visibility = TileSchema.Visibility.VISIBLE) }, { (it as SurfaceTileSchema).tiles }),
        Case("VerticalPager", { VerticalPagerTileSchema(id = "host", tiles = persistentListOf(it), events = null, style = wrapStyle, searchableTerms = null, visibility = TileSchema.Visibility.VISIBLE) }, { (it as VerticalPagerTileSchema).tiles }),
        Case("Menu", { MenuTileSchema(id = "host", tiles = persistentListOf(it), events = null, style = wrapStyle, searchableTerms = null, visibility = TileSchema.Visibility.VISIBLE, items = persistentListOf(), expanded = false) }, { (it as MenuTileSchema).tiles }),
        Case("SystemBroadcastListener", { SystemBroadcastListenerTileSchema(id = "host", tiles = persistentListOf(it), events = null, style = wrapStyle, searchableTerms = null, visibility = TileSchema.Visibility.VISIBLE) }, { (it as SystemBroadcastListenerTileSchema).tiles }),
        Case("Tooltip", { TooltipTileSchema(id = "host", tiles = persistentListOf(it), events = null, style = wrapStyle, searchableTerms = null, visibility = TileSchema.Visibility.VISIBLE, text = "t", position = TooltipTileSchema.Position.ABOVE, spacing = null, showCaret = true, maxWidth = null, shape = null, contentColor = null, containerColor = null) }, { (it as TooltipTileSchema).tiles })
    )

    @Suppress("UNCHECKED_CAST")
    private fun holderOf(schema: TileSchema): TileHolder<TileSchema> {
        val builder = builders.getValue(schema::class) as TileHolderBuilder<TileSchema, TileHolder<TileSchema>>
        return with(builderScope) { with(builder) { build(schema) } }
    }

    @Test
    fun anUpdateOnAChildTileReachesTheSchemaReadFromItsContainer() {
        val failures = cases.mapNotNull { case ->
            runCatching {
                val host = holderOf(case.build(child()))
                assertFalse(host.isDirty(), "fresh holder should be clean")
                val childHolder = assertNotNull(host.getTileHolder("child"), "child not found by id")
                with(childHolder) {
                    updateScope.update(mapOf("content" to "updated"))
                    markAsDirty()
                }
                assertTrue(host.isDirty(), "host not dirty")
                val read = case.read(host.get()).single()
                assertEquals("updated", (read as BadgeTileSchema).content, "stale content")
            }.exceptionOrNull()?.let { "${case.host}: ${it.message ?: it::class.simpleName}" }
        }

        assertTrue(failures.isEmpty(), "Containers whose child update did not reach them:\n" + failures.joinToString("\n"))
    }

    @Test
    fun everyContainerWithChildrenIsCovered() {
        assertEquals(builders.size - 1, cases.map { it.host }.toSet().size)
    }
}
