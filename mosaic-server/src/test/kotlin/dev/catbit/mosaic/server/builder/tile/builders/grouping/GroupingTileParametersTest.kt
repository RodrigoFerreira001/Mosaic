package dev.catbit.mosaic.server.builder.tile.builders.grouping

import dev.catbit.mosaic.core.data.schemas.color.ColorSchema
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import dev.catbit.mosaic.core.data.schemas.network.HttpMethod
import dev.catbit.mosaic.core.data.schemas.tile.TileSchema
import dev.catbit.mosaic.core.data.schemas.tile.placement.AlignmentSchema
import dev.catbit.mosaic.core.data.schemas.tile.placement.ArrangementSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.BorderStrokeSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.CardColorsSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.CardElevationSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ElevationSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.GridCellsSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.PaddingSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.RadiusSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ShapeSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.grouping.AdaptiveVisibilityTileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.grouping.BoxTileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.grouping.CardTileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.grouping.CarouselTileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.grouping.ColumnTileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.grouping.FlexBoxTileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.grouping.FlexBoxTileSchema.FlexAlignContentSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.grouping.FlexBoxTileSchema.FlexAlignItemsSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.grouping.FlexBoxTileSchema.FlexDirectionSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.grouping.FlexBoxTileSchema.FlexJustifyContentSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.grouping.FlexBoxTileSchema.FlexWrapSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.grouping.FlowRowTileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.grouping.GridTileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.grouping.GridTileSchema.GridFlowSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.grouping.GridTileSchema.GridTrackSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.grouping.HorizontalCenteredHeroCarouselTileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.grouping.LazyColumnTileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.grouping.LazyHorizontalGridTileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.grouping.LazyHorizontalStaggeredGridTileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.grouping.LazyRowTileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.grouping.LazyTilesTileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.grouping.LazyVerticalGridTileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.grouping.LazyVerticalStaggeredGridTileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.grouping.PagerTileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.grouping.PullToRefreshTileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.grouping.RowTileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.grouping.SelectionContainerTileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.grouping.ShimmerTileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.grouping.SurfaceTileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.grouping.VerticalPagerTileSchema
import dev.catbit.mosaic.server.builder.event.EventSchemaBuilderScope
import dev.catbit.mosaic.server.builder.event.builders.event.TriggerEvent
import dev.catbit.mosaic.server.builder.event.builders.networking.httpGet
import dev.catbit.mosaic.server.builder.placement.alignHorizontallyToStart
import dev.catbit.mosaic.server.builder.placement.alignToTopStart
import dev.catbit.mosaic.server.builder.placement.alignVerticallyToTop
import dev.catbit.mosaic.server.builder.placement.arrangeHorizontallyToStart
import dev.catbit.mosaic.server.builder.placement.arrangeVerticallyToTop
import dev.catbit.mosaic.server.builder.style.StyleSchemaBuilderScope
import dev.catbit.mosaic.server.builder.tile.TileSchemaBuilderScope
import dev.catbit.mosaic.server.builder.tile.builders.text.SimpleText
import dev.catbit.mosaic.server.builder.tile.gone
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.collections.immutable.persistentListOf

class GroupingTileParametersTest {

    private val events: EventSchemaBuilderScope.() -> Unit = {
        TriggerEvent(id = "tap", trigger = EventTriggers.onClick(), eventId = "save")
    }

    private val style: StyleSchemaBuilderScope.() -> Unit = { alpha(0.5f) }

    private val terms = persistentListOf("find", "me")

    private fun single(block: TileSchemaBuilderScope.() -> Unit) = TileSchemaBuilderScope().apply(block).build().single()

    @Test
    fun adaptiveVisibilityPutsEveryParameterInItsField() {
        val widthVisibilityValue = widthVisibleFromLarge()
        val heightVisibilityValue = heightVisibleUntilMedium()
        val tiles: TileSchemaBuilderScope.() -> Unit = { SimpleText(id = "tiles", text = "tiles") }
        assertEquals(
            AdaptiveVisibilityTileSchema(
                id = "t",
                tiles = TileSchemaBuilderScope().apply(tiles).build(),
                events = EventSchemaBuilderScope().apply(events).build(),
                style = StyleSchemaBuilderScope().apply(style).buildStyle(),
                searchableTerms = terms,
                visibility = TileSchema.Visibility.GONE,
                widthVisibility = widthVisibilityValue,
                heightVisibility = heightVisibilityValue
            ),
            single {
                AdaptiveVisibility(
                    id = "t",
                    events = events,
                    style = style,
                    visibility = gone(),
                    searchableTerms = terms,
                    widthVisibility = widthVisibilityValue,
                    heightVisibility = heightVisibilityValue,
                    tiles = tiles
                )
            }
        )
    }

    @Test
    fun adaptiveVisibilityWithOnlyTheRequiredParametersTakesItsDefaults() {
        val tiles: TileSchemaBuilderScope.() -> Unit = { SimpleText(id = "tiles", text = "tiles") }
        assertEquals(
            AdaptiveVisibilityTileSchema(
                id = "t",
                tiles = TileSchemaBuilderScope().apply(tiles).build(),
                events = persistentListOf(),
                style = StyleSchemaBuilderScope().buildStyle(),
                searchableTerms = null,
                visibility = TileSchema.Visibility.VISIBLE,
                widthVisibility = widthVisibleUntilExtraLarge(),
                heightVisibility = heightVisibleUntilExpanded()
            ),
            single { AdaptiveVisibility(id = "t", tiles = tiles) }
        )
    }

    @Test
    fun boxPutsEveryParameterInItsField() {
        val alignmentValue = AlignmentSchema.TwoDimensional.BottomEnd
        val tiles: TileSchemaBuilderScope.() -> Unit = { SimpleText(id = "tiles", text = "tiles") }
        assertEquals(
            BoxTileSchema(
                id = "t",
                tiles = TileSchemaBuilderScope().apply(tiles).build(),
                events = EventSchemaBuilderScope().apply(events).build(),
                style = StyleSchemaBuilderScope().apply(style).buildStyle(),
                searchableTerms = terms,
                visibility = TileSchema.Visibility.GONE,
                alignment = alignmentValue
            ),
            single {
                Box(
                    id = "t",
                    events = events,
                    style = style,
                    visibility = gone(),
                    searchableTerms = terms,
                    alignment = alignmentValue,
                    tiles = tiles
                )
            }
        )
    }

    @Test
    fun boxWithOnlyTheRequiredParametersTakesItsDefaults() {
        assertEquals(
            BoxTileSchema(
                id = "t",
                tiles = persistentListOf(),
                events = persistentListOf(),
                style = StyleSchemaBuilderScope().buildStyle(),
                searchableTerms = null,
                visibility = TileSchema.Visibility.VISIBLE,
                alignment = alignToTopStart()
            ),
            single { Box(id = "t") }
        )
    }

    @Test
    fun cardPutsEveryParameterInItsField() {
        val kindValue = CardTileSchema.Kind.OUTLINED
        val shapeValue = ShapeSchema.RoundedCornerRectangle(RadiusSchema(390, 390, 390, 390))
        val colorsValue = CardColorsSchema(containerColor = ColorSchema.Hex("#000187"))
        val elevationValue = CardElevationSchema(defaultElevation = ElevationSchema.Dp(392))
        val borderValue = BorderStrokeSchema(color = ColorSchema.Hex("#000189"), thickness = 393)
        val enabledValue = false
        val tiles: TileSchemaBuilderScope.() -> Unit = { SimpleText(id = "tiles", text = "tiles") }
        assertEquals(
            CardTileSchema(
                id = "t",
                tiles = TileSchemaBuilderScope().apply(tiles).build(),
                events = EventSchemaBuilderScope().apply(events).build(),
                style = StyleSchemaBuilderScope().apply(style).buildStyle(),
                searchableTerms = terms,
                visibility = TileSchema.Visibility.GONE,
                kind = kindValue,
                shape = shapeValue,
                colors = colorsValue,
                elevation = elevationValue,
                border = borderValue,
                enabled = enabledValue
            ),
            single {
                Card(
                    id = "t",
                    events = events,
                    style = style,
                    visibility = gone(),
                    searchableTerms = terms,
                    kind = kindValue,
                    shape = shapeValue,
                    colors = colorsValue,
                    elevation = elevationValue,
                    border = borderValue,
                    enabled = enabledValue,
                    tiles = tiles
                )
            }
        )
    }

    @Test
    fun cardWithOnlyTheRequiredParametersTakesItsDefaults() {
        val tiles: TileSchemaBuilderScope.() -> Unit = { SimpleText(id = "tiles", text = "tiles") }
        assertEquals(
            CardTileSchema(
                id = "t",
                tiles = TileSchemaBuilderScope().apply(tiles).build(),
                events = persistentListOf(),
                style = StyleSchemaBuilderScope().buildStyle(),
                searchableTerms = null,
                visibility = TileSchema.Visibility.VISIBLE,
                kind = defaultCard(),
                shape = null,
                colors = null,
                elevation = null,
                border = null,
                enabled = null
            ),
            single { Card(id = "t", tiles = tiles) }
        )
    }

    @Test
    fun carouselPutsEveryParameterInItsField() {
        val typeValue = uncontained(itemWidth = 401)
        val itemSpacingValue = 402
        val contentPaddingValue = 403
        val userScrollEnabledValue = false
        val tiles: TileSchemaBuilderScope.() -> Unit = { SimpleText(id = "tiles", text = "tiles") }
        assertEquals(
            CarouselTileSchema(
                id = "t",
                tiles = TileSchemaBuilderScope().apply(tiles).build(),
                events = EventSchemaBuilderScope().apply(events).build(),
                style = StyleSchemaBuilderScope().apply(style).buildStyle(),
                searchableTerms = terms,
                visibility = TileSchema.Visibility.GONE,
                itemSpacing = itemSpacingValue,
                contentPadding = contentPaddingValue,
                userScrollEnabled = userScrollEnabledValue,
                type = typeValue
            ),
            single {
                Carousel(
                    id = "t",
                    events = events,
                    style = style,
                    visibility = gone(),
                    searchableTerms = terms,
                    type = typeValue,
                    itemSpacing = itemSpacingValue,
                    contentPadding = contentPaddingValue,
                    userScrollEnabled = userScrollEnabledValue,
                    tiles = tiles
                )
            }
        )
    }

    @Test
    fun carouselWithOnlyTheRequiredParametersTakesItsDefaults() {
        val typeValue = uncontained(itemWidth = 401)
        val tiles: TileSchemaBuilderScope.() -> Unit = { SimpleText(id = "tiles", text = "tiles") }
        assertEquals(
            CarouselTileSchema(
                id = "t",
                tiles = TileSchemaBuilderScope().apply(tiles).build(),
                events = persistentListOf(),
                style = StyleSchemaBuilderScope().buildStyle(),
                searchableTerms = null,
                visibility = TileSchema.Visibility.VISIBLE,
                itemSpacing = 0,
                contentPadding = 0,
                userScrollEnabled = true,
                type = typeValue
            ),
            single { Carousel(id = "t", type = typeValue, tiles = tiles) }
        )
    }

    @Test
    fun columnPutsEveryParameterInItsField() {
        val filterChildrenByTermValue = "filterChildrenByTerm"
        val arrangementValue = ArrangementSchema.HorizontalOrVertical.SpaceAround
        val alignmentValue = AlignmentSchema.Horizontal.End
        val scrollableValue = true
        val tiles: TileSchemaBuilderScope.() -> Unit = { SimpleText(id = "tiles", text = "tiles") }
        assertEquals(
            ColumnTileSchema(
                id = "t",
                tiles = TileSchemaBuilderScope().apply(tiles).build(),
                events = EventSchemaBuilderScope().apply(events).build(),
                style = StyleSchemaBuilderScope().apply(style).buildStyle(),
                searchableTerms = terms,
                filterChildrenByTerm = filterChildrenByTermValue,
                visibility = TileSchema.Visibility.GONE,
                arrangement = arrangementValue,
                alignment = alignmentValue,
                scrollable = scrollableValue
            ),
            single {
                Column(
                    id = "t",
                    events = events,
                    style = style,
                    visibility = gone(),
                    searchableTerms = terms,
                    filterChildrenByTerm = filterChildrenByTermValue,
                    arrangement = arrangementValue,
                    alignment = alignmentValue,
                    scrollable = scrollableValue,
                    tiles = tiles
                )
            }
        )
    }

    @Test
    fun columnWithOnlyTheRequiredParametersTakesItsDefaults() {
        val tiles: TileSchemaBuilderScope.() -> Unit = { SimpleText(id = "tiles", text = "tiles") }
        assertEquals(
            ColumnTileSchema(
                id = "t",
                tiles = TileSchemaBuilderScope().apply(tiles).build(),
                events = persistentListOf(),
                style = StyleSchemaBuilderScope().buildStyle(),
                searchableTerms = null,
                filterChildrenByTerm = null,
                visibility = TileSchema.Visibility.VISIBLE,
                arrangement = arrangeVerticallyToTop(),
                alignment = alignHorizontallyToStart(),
                scrollable = false
            ),
            single { Column(id = "t", tiles = tiles) }
        )
    }

    @Test
    fun flexBoxPutsEveryParameterInItsField() {
        val filterChildrenByTermValue = "filterChildrenByTerm"
        val directionValue = FlexDirectionSchema.ColumnReverse
        val justifyContentValue = FlexJustifyContentSchema.SpaceEvenly
        val alignItemsValue = FlexAlignItemsSchema.Baseline
        val alignContentValue = FlexAlignContentSchema.SpaceAround
        val wrapValue = FlexWrapSchema.WrapReverse
        val columnGapValue = 427
        val rowGapValue = 428
        val tiles: TileSchemaBuilderScope.() -> Unit = { SimpleText(id = "tiles", text = "tiles") }
        assertEquals(
            FlexBoxTileSchema(
                id = "t",
                tiles = TileSchemaBuilderScope().apply(tiles).build(),
                events = EventSchemaBuilderScope().apply(events).build(),
                style = StyleSchemaBuilderScope().apply(style).buildStyle(),
                searchableTerms = terms,
                filterChildrenByTerm = filterChildrenByTermValue,
                visibility = TileSchema.Visibility.GONE,
                direction = directionValue,
                justifyContent = justifyContentValue,
                alignItems = alignItemsValue,
                alignContent = alignContentValue,
                wrap = wrapValue,
                columnGap = columnGapValue,
                rowGap = rowGapValue
            ),
            single {
                FlexBox(
                    id = "t",
                    events = events,
                    style = style,
                    visibility = gone(),
                    searchableTerms = terms,
                    filterChildrenByTerm = filterChildrenByTermValue,
                    direction = directionValue,
                    justifyContent = justifyContentValue,
                    alignItems = alignItemsValue,
                    alignContent = alignContentValue,
                    wrap = wrapValue,
                    columnGap = columnGapValue,
                    rowGap = rowGapValue,
                    tiles = tiles
                )
            }
        )
    }

    @Test
    fun flexBoxWithOnlyTheRequiredParametersTakesItsDefaults() {
        val tiles: TileSchemaBuilderScope.() -> Unit = { SimpleText(id = "tiles", text = "tiles") }
        assertEquals(
            FlexBoxTileSchema(
                id = "t",
                tiles = TileSchemaBuilderScope().apply(tiles).build(),
                events = persistentListOf(),
                style = StyleSchemaBuilderScope().buildStyle(),
                searchableTerms = null,
                filterChildrenByTerm = null,
                visibility = TileSchema.Visibility.VISIBLE,
                direction = flexDirectionRow(),
                justifyContent = flexJustifyStart(),
                alignItems = flexAlignItemsStart(),
                alignContent = flexAlignContentStart(),
                wrap = flexNoWrap(),
                columnGap = 0,
                rowGap = 0
            ),
            single { FlexBox(id = "t", tiles = tiles) }
        )
    }

    @Test
    fun flowRowPutsEveryParameterInItsField() {
        val filterChildrenByTermValue = "filterChildrenByTerm"
        val horizontalArrangementValue = ArrangementSchema.HorizontalOrVertical.SpaceAround
        val verticalArrangementValue = ArrangementSchema.HorizontalOrVertical.SpaceAround
        val maxItemsInEachRowValue = 438
        val itemVerticalAlignmentValue = AlignmentSchema.Vertical.Bottom
        val maxLinesValue = 440
        val overflowValue = FlowRowTileSchema.FlowOverflowSchema.Visible
        val tiles: TileSchemaBuilderScope.() -> Unit = { SimpleText(id = "tiles", text = "tiles") }
        assertEquals(
            FlowRowTileSchema(
                id = "t",
                tiles = TileSchemaBuilderScope().apply(tiles).build(),
                events = EventSchemaBuilderScope().apply(events).build(),
                style = StyleSchemaBuilderScope().apply(style).buildStyle(),
                searchableTerms = terms,
                filterChildrenByTerm = filterChildrenByTermValue,
                visibility = TileSchema.Visibility.GONE,
                horizontalArrangement = horizontalArrangementValue,
                verticalArrangement = verticalArrangementValue,
                maxItemsInEachRow = maxItemsInEachRowValue,
                itemVerticalAlignment = itemVerticalAlignmentValue,
                maxLines = maxLinesValue,
                overflow = overflowValue
            ),
            single {
                FlowRow(
                    id = "t",
                    events = events,
                    style = style,
                    visibility = gone(),
                    searchableTerms = terms,
                    filterChildrenByTerm = filterChildrenByTermValue,
                    horizontalArrangement = horizontalArrangementValue,
                    verticalArrangement = verticalArrangementValue,
                    maxItemsInEachRow = maxItemsInEachRowValue,
                    itemVerticalAlignment = itemVerticalAlignmentValue,
                    maxLines = maxLinesValue,
                    overflow = overflowValue,
                    tiles = tiles
                )
            }
        )
    }

    @Test
    fun flowRowWithOnlyTheRequiredParametersTakesItsDefaults() {
        val tiles: TileSchemaBuilderScope.() -> Unit = { SimpleText(id = "tiles", text = "tiles") }
        assertEquals(
            FlowRowTileSchema(
                id = "t",
                tiles = TileSchemaBuilderScope().apply(tiles).build(),
                events = persistentListOf(),
                style = StyleSchemaBuilderScope().buildStyle(),
                searchableTerms = null,
                filterChildrenByTerm = null,
                visibility = TileSchema.Visibility.VISIBLE,
                horizontalArrangement = arrangeHorizontallyToStart(),
                verticalArrangement = arrangeVerticallyToTop(),
                maxItemsInEachRow = Int.MAX_VALUE,
                itemVerticalAlignment = null,
                maxLines = null,
                overflow = null
            ),
            single { FlowRow(id = "t", tiles = tiles) }
        )
    }

    @Test
    fun gridPutsEveryParameterInItsField() {
        val filterChildrenByTermValue = "filterChildrenByTerm"
        val flowValue = GridFlowSchema.Column
        val columnsValue = persistentListOf(GridTrackSchema.Fraction(450.5f), GridTrackSchema.Auto)
        val rowsValue = persistentListOf(GridTrackSchema.Fraction(451.5f), GridTrackSchema.Auto)
        val columnGapValue = 452
        val rowGapValue = 453
        val tiles: TileSchemaBuilderScope.() -> Unit = { SimpleText(id = "tiles", text = "tiles") }
        assertEquals(
            GridTileSchema(
                id = "t",
                tiles = TileSchemaBuilderScope().apply(tiles).build(),
                events = EventSchemaBuilderScope().apply(events).build(),
                style = StyleSchemaBuilderScope().apply(style).buildStyle(),
                searchableTerms = terms,
                filterChildrenByTerm = filterChildrenByTermValue,
                visibility = TileSchema.Visibility.GONE,
                columns = columnsValue,
                rows = rowsValue,
                columnGap = columnGapValue,
                rowGap = rowGapValue,
                flow = flowValue
            ),
            single {
                Grid(
                    id = "t",
                    events = events,
                    style = style,
                    visibility = gone(),
                    searchableTerms = terms,
                    filterChildrenByTerm = filterChildrenByTermValue,
                    flow = flowValue,
                    columns = columnsValue,
                    rows = rowsValue,
                    columnGap = columnGapValue,
                    rowGap = rowGapValue,
                    tiles = tiles
                )
            }
        )
    }

    @Test
    fun gridWithOnlyTheRequiredParametersTakesItsDefaults() {
        val columnsValue = persistentListOf(GridTrackSchema.Fraction(450.5f), GridTrackSchema.Auto)
        val rowsValue = persistentListOf(GridTrackSchema.Fraction(451.5f), GridTrackSchema.Auto)
        val tiles: TileSchemaBuilderScope.() -> Unit = { SimpleText(id = "tiles", text = "tiles") }
        assertEquals(
            GridTileSchema(
                id = "t",
                tiles = TileSchemaBuilderScope().apply(tiles).build(),
                events = persistentListOf(),
                style = StyleSchemaBuilderScope().buildStyle(),
                searchableTerms = null,
                filterChildrenByTerm = null,
                visibility = TileSchema.Visibility.VISIBLE,
                columns = columnsValue,
                rows = rowsValue,
                columnGap = 0,
                rowGap = 0,
                flow = flowGridThroughRows()
            ),
            single { Grid(id = "t", columns = columnsValue, rows = rowsValue, tiles = tiles) }
        )
    }

    @Test
    fun horizontalCenteredHeroCarouselPutsEveryParameterInItsField() {
        val maxItemWidthValue = 460
        val itemSpacingValue = 461
        val contentPaddingValue = 462
        val userScrollEnabledValue = false
        val minSmallItemWidthValue = 464
        val maxSmallItemWidthValue = 465
        val tiles: TileSchemaBuilderScope.() -> Unit = { SimpleText(id = "tiles", text = "tiles") }
        assertEquals(
            HorizontalCenteredHeroCarouselTileSchema(
                id = "t",
                tiles = TileSchemaBuilderScope().apply(tiles).build(),
                events = EventSchemaBuilderScope().apply(events).build(),
                style = StyleSchemaBuilderScope().apply(style).buildStyle(),
                searchableTerms = terms,
                visibility = TileSchema.Visibility.GONE,
                maxItemWidth = maxItemWidthValue,
                itemSpacing = itemSpacingValue,
                contentPadding = contentPaddingValue,
                userScrollEnabled = userScrollEnabledValue,
                minSmallItemWidth = minSmallItemWidthValue,
                maxSmallItemWidth = maxSmallItemWidthValue
            ),
            single {
                HorizontalCenteredHeroCarousel(
                    id = "t",
                    events = events,
                    style = style,
                    visibility = gone(),
                    searchableTerms = terms,
                    maxItemWidth = maxItemWidthValue,
                    itemSpacing = itemSpacingValue,
                    contentPadding = contentPaddingValue,
                    userScrollEnabled = userScrollEnabledValue,
                    minSmallItemWidth = minSmallItemWidthValue,
                    maxSmallItemWidth = maxSmallItemWidthValue,
                    tiles = tiles
                )
            }
        )
    }

    @Test
    fun horizontalCenteredHeroCarouselWithOnlyTheRequiredParametersTakesItsDefaults() {
        val tiles: TileSchemaBuilderScope.() -> Unit = { SimpleText(id = "tiles", text = "tiles") }
        assertEquals(
            HorizontalCenteredHeroCarouselTileSchema(
                id = "t",
                tiles = TileSchemaBuilderScope().apply(tiles).build(),
                events = persistentListOf(),
                style = StyleSchemaBuilderScope().buildStyle(),
                searchableTerms = null,
                visibility = TileSchema.Visibility.VISIBLE,
                maxItemWidth = null,
                itemSpacing = 0,
                contentPadding = 0,
                userScrollEnabled = true,
                minSmallItemWidth = null,
                maxSmallItemWidth = null
            ),
            single { HorizontalCenteredHeroCarousel(id = "t", tiles = tiles) }
        )
    }

    @Test
    fun lazyColumnPutsEveryParameterInItsField() {
        val filterChildrenByTermValue = "filterChildrenByTerm"
        val arrangementValue = ArrangementSchema.HorizontalOrVertical.SpaceAround
        val alignmentValue = AlignmentSchema.Horizontal.End
        val scrollThresholdValue = 475
        val considerLoadingItemAtEndOnThresholdReachedValue = false
        val displayScrollbarValue = true
        val contentPaddingValue = PaddingSchema(top = 478, end = 1478, bottom = 2478, start = 3478)
        val reverseLayoutValue = true
        val userScrollEnabledValue = false
        val tiles: TileSchemaBuilderScope.() -> Unit = { SimpleText(id = "tiles", text = "tiles") }
        assertEquals(
            LazyColumnTileSchema(
                id = "t",
                tiles = TileSchemaBuilderScope().apply(tiles).build(),
                events = EventSchemaBuilderScope().apply(events).build(),
                style = StyleSchemaBuilderScope().apply(style).buildStyle(),
                searchableTerms = terms,
                filterChildrenByTerm = filterChildrenByTermValue,
                visibility = TileSchema.Visibility.GONE,
                arrangement = arrangementValue,
                alignment = alignmentValue,
                scrollThreshold = scrollThresholdValue,
                considerLoadingItemAtEndOnThresholdReached = considerLoadingItemAtEndOnThresholdReachedValue,
                displayScrollbar = displayScrollbarValue,
                contentPadding = contentPaddingValue,
                reverseLayout = reverseLayoutValue,
                userScrollEnabled = userScrollEnabledValue
            ),
            single {
                LazyColumn(
                    id = "t",
                    events = events,
                    style = style,
                    visibility = gone(),
                    searchableTerms = terms,
                    filterChildrenByTerm = filterChildrenByTermValue,
                    arrangement = arrangementValue,
                    alignment = alignmentValue,
                    scrollThreshold = scrollThresholdValue,
                    considerLoadingItemAtEndOnThresholdReached = considerLoadingItemAtEndOnThresholdReachedValue,
                    displayScrollbar = displayScrollbarValue,
                    contentPadding = contentPaddingValue,
                    reverseLayout = reverseLayoutValue,
                    userScrollEnabled = userScrollEnabledValue,
                    tiles = tiles
                )
            }
        )
    }

    @Test
    fun lazyColumnWithOnlyTheRequiredParametersTakesItsDefaults() {
        val tiles: TileSchemaBuilderScope.() -> Unit = { SimpleText(id = "tiles", text = "tiles") }
        assertEquals(
            LazyColumnTileSchema(
                id = "t",
                tiles = TileSchemaBuilderScope().apply(tiles).build(),
                events = persistentListOf(),
                style = StyleSchemaBuilderScope().buildStyle(),
                searchableTerms = null,
                filterChildrenByTerm = null,
                visibility = TileSchema.Visibility.VISIBLE,
                arrangement = arrangeVerticallyToTop(),
                alignment = alignHorizontallyToStart(),
                scrollThreshold = null,
                considerLoadingItemAtEndOnThresholdReached = true,
                displayScrollbar = false,
                contentPadding = null,
                reverseLayout = null,
                userScrollEnabled = null
            ),
            single { LazyColumn(id = "t", tiles = tiles) }
        )
    }

    @Test
    fun lazyHorizontalGridPutsEveryParameterInItsField() {
        val rowsValue = GridCellsSchema.Fixed(487)
        val filterChildrenByTermValue = "filterChildrenByTerm"
        val contentPaddingValue = PaddingSchema(top = 489, end = 1489, bottom = 2489, start = 3489)
        val verticalSpacingValue = 490
        val horizontalSpacingValue = 491
        val reverseLayoutValue = true
        val userScrollEnabledValue = false
        val tiles: TileSchemaBuilderScope.() -> Unit = { SimpleText(id = "tiles", text = "tiles") }
        assertEquals(
            LazyHorizontalGridTileSchema(
                id = "t",
                tiles = TileSchemaBuilderScope().apply(tiles).build(),
                events = EventSchemaBuilderScope().apply(events).build(),
                style = StyleSchemaBuilderScope().apply(style).buildStyle(),
                searchableTerms = terms,
                visibility = TileSchema.Visibility.GONE,
                rows = rowsValue,
                filterChildrenByTerm = filterChildrenByTermValue,
                contentPadding = contentPaddingValue,
                verticalSpacing = verticalSpacingValue,
                horizontalSpacing = horizontalSpacingValue,
                reverseLayout = reverseLayoutValue,
                userScrollEnabled = userScrollEnabledValue
            ),
            single {
                LazyHorizontalGrid(
                    id = "t",
                    events = events,
                    style = style,
                    visibility = gone(),
                    searchableTerms = terms,
                    rows = rowsValue,
                    filterChildrenByTerm = filterChildrenByTermValue,
                    contentPadding = contentPaddingValue,
                    verticalSpacing = verticalSpacingValue,
                    horizontalSpacing = horizontalSpacingValue,
                    reverseLayout = reverseLayoutValue,
                    userScrollEnabled = userScrollEnabledValue,
                    tiles = tiles
                )
            }
        )
    }

    @Test
    fun lazyHorizontalGridWithOnlyTheRequiredParametersTakesItsDefaults() {
        val rowsValue = GridCellsSchema.Fixed(487)
        val tiles: TileSchemaBuilderScope.() -> Unit = { SimpleText(id = "tiles", text = "tiles") }
        assertEquals(
            LazyHorizontalGridTileSchema(
                id = "t",
                tiles = TileSchemaBuilderScope().apply(tiles).build(),
                events = persistentListOf(),
                style = StyleSchemaBuilderScope().buildStyle(),
                searchableTerms = null,
                visibility = TileSchema.Visibility.VISIBLE,
                rows = rowsValue,
                filterChildrenByTerm = null,
                contentPadding = null,
                verticalSpacing = null,
                horizontalSpacing = null,
                reverseLayout = null,
                userScrollEnabled = null
            ),
            single { LazyHorizontalGrid(id = "t", rows = rowsValue, tiles = tiles) }
        )
    }

    @Test
    fun lazyHorizontalStaggeredGridPutsEveryParameterInItsField() {
        val rowsValue = GridCellsSchema.Fixed(500)
        val filterChildrenByTermValue = "filterChildrenByTerm"
        val contentPaddingValue = PaddingSchema(top = 502, end = 1502, bottom = 2502, start = 3502)
        val verticalSpacingValue = 503
        val horizontalSpacingValue = 504
        val reverseLayoutValue = true
        val userScrollEnabledValue = false
        val tiles: TileSchemaBuilderScope.() -> Unit = { SimpleText(id = "tiles", text = "tiles") }
        assertEquals(
            LazyHorizontalStaggeredGridTileSchema(
                id = "t",
                tiles = TileSchemaBuilderScope().apply(tiles).build(),
                events = EventSchemaBuilderScope().apply(events).build(),
                style = StyleSchemaBuilderScope().apply(style).buildStyle(),
                searchableTerms = terms,
                visibility = TileSchema.Visibility.GONE,
                rows = rowsValue,
                filterChildrenByTerm = filterChildrenByTermValue,
                contentPadding = contentPaddingValue,
                verticalSpacing = verticalSpacingValue,
                horizontalSpacing = horizontalSpacingValue,
                reverseLayout = reverseLayoutValue,
                userScrollEnabled = userScrollEnabledValue
            ),
            single {
                LazyHorizontalStaggeredGrid(
                    id = "t",
                    events = events,
                    style = style,
                    visibility = gone(),
                    searchableTerms = terms,
                    rows = rowsValue,
                    filterChildrenByTerm = filterChildrenByTermValue,
                    contentPadding = contentPaddingValue,
                    verticalSpacing = verticalSpacingValue,
                    horizontalSpacing = horizontalSpacingValue,
                    reverseLayout = reverseLayoutValue,
                    userScrollEnabled = userScrollEnabledValue,
                    tiles = tiles
                )
            }
        )
    }

    @Test
    fun lazyHorizontalStaggeredGridWithOnlyTheRequiredParametersTakesItsDefaults() {
        val rowsValue = GridCellsSchema.Fixed(500)
        val tiles: TileSchemaBuilderScope.() -> Unit = { SimpleText(id = "tiles", text = "tiles") }
        assertEquals(
            LazyHorizontalStaggeredGridTileSchema(
                id = "t",
                tiles = TileSchemaBuilderScope().apply(tiles).build(),
                events = persistentListOf(),
                style = StyleSchemaBuilderScope().buildStyle(),
                searchableTerms = null,
                visibility = TileSchema.Visibility.VISIBLE,
                rows = rowsValue,
                filterChildrenByTerm = null,
                contentPadding = null,
                verticalSpacing = null,
                horizontalSpacing = null,
                reverseLayout = null,
                userScrollEnabled = null
            ),
            single { LazyHorizontalStaggeredGrid(id = "t", rows = rowsValue, tiles = tiles) }
        )
    }

    @Test
    fun lazyRowPutsEveryParameterInItsField() {
        val filterChildrenByTermValue = "filterChildrenByTerm"
        val arrangementValue = ArrangementSchema.HorizontalOrVertical.SpaceAround
        val alignmentValue = AlignmentSchema.Vertical.Bottom
        val scrollThresholdValue = 516
        val considerLoadingItemAtEndOnThresholdReachedValue = false
        val displayScrollbarValue = true
        val contentPaddingValue = PaddingSchema(top = 519, end = 1519, bottom = 2519, start = 3519)
        val reverseLayoutValue = true
        val userScrollEnabledValue = false
        val tiles: TileSchemaBuilderScope.() -> Unit = { SimpleText(id = "tiles", text = "tiles") }
        assertEquals(
            LazyRowTileSchema(
                id = "t",
                tiles = TileSchemaBuilderScope().apply(tiles).build(),
                events = EventSchemaBuilderScope().apply(events).build(),
                style = StyleSchemaBuilderScope().apply(style).buildStyle(),
                searchableTerms = terms,
                filterChildrenByTerm = filterChildrenByTermValue,
                visibility = TileSchema.Visibility.GONE,
                arrangement = arrangementValue,
                alignment = alignmentValue,
                scrollThreshold = scrollThresholdValue,
                considerLoadingItemAtEndOnThresholdReached = considerLoadingItemAtEndOnThresholdReachedValue,
                displayScrollbar = displayScrollbarValue,
                contentPadding = contentPaddingValue,
                reverseLayout = reverseLayoutValue,
                userScrollEnabled = userScrollEnabledValue
            ),
            single {
                LazyRow(
                    id = "t",
                    events = events,
                    style = style,
                    visibility = gone(),
                    searchableTerms = terms,
                    filterChildrenByTerm = filterChildrenByTermValue,
                    arrangement = arrangementValue,
                    alignment = alignmentValue,
                    scrollThreshold = scrollThresholdValue,
                    considerLoadingItemAtEndOnThresholdReached = considerLoadingItemAtEndOnThresholdReachedValue,
                    displayScrollbar = displayScrollbarValue,
                    contentPadding = contentPaddingValue,
                    reverseLayout = reverseLayoutValue,
                    userScrollEnabled = userScrollEnabledValue,
                    tiles = tiles
                )
            }
        )
    }

    @Test
    fun lazyRowWithOnlyTheRequiredParametersTakesItsDefaults() {
        val tiles: TileSchemaBuilderScope.() -> Unit = { SimpleText(id = "tiles", text = "tiles") }
        assertEquals(
            LazyRowTileSchema(
                id = "t",
                tiles = TileSchemaBuilderScope().apply(tiles).build(),
                events = persistentListOf(),
                style = StyleSchemaBuilderScope().buildStyle(),
                searchableTerms = null,
                filterChildrenByTerm = null,
                visibility = TileSchema.Visibility.VISIBLE,
                arrangement = arrangeHorizontallyToStart(),
                alignment = alignVerticallyToTop(),
                scrollThreshold = null,
                considerLoadingItemAtEndOnThresholdReached = true,
                displayScrollbar = false,
                contentPadding = null,
                reverseLayout = null,
                userScrollEnabled = null
            ),
            single { LazyRow(id = "t", tiles = tiles) }
        )
    }

    @Test
    fun lazyTilesPutsEveryParameterInItsField() {
        val urlValue = "url"
        val methodValue = HttpMethod.QUERY
        val bodyValue = mapOf("body" to "v530")
        val headersValue = mapOf("headers" to "v531")
        val failureTiles: TileSchemaBuilderScope.() -> Unit = { SimpleText(id = "failureTiles", text = "failureTiles") }
        val placeholderTiles: TileSchemaBuilderScope.() -> Unit = { SimpleText(id = "placeholderTiles", text = "placeholderTiles") }
        assertEquals(
            LazyTilesTileSchema(
                id = "t",
                events = EventSchemaBuilderScope().apply(events).build(),
                style = StyleSchemaBuilderScope().apply(style).buildStyle(),
                searchableTerms = terms,
                visibility = TileSchema.Visibility.GONE,
                tiles = null,
                placeholderTiles = TileSchemaBuilderScope().apply(placeholderTiles).build(),
                failureTiles = TileSchemaBuilderScope().apply(failureTiles).build(),
                isFailureState = false,
                url = urlValue,
                method = methodValue,
                body = bodyValue,
                headers = headersValue
            ),
            single {
                LazyTiles(
                    id = "t",
                    events = events,
                    style = style,
                    visibility = gone(),
                    searchableTerms = terms,
                    url = urlValue,
                    method = methodValue,
                    body = bodyValue,
                    headers = headersValue,
                    failureTiles = failureTiles,
                    placeholderTiles = placeholderTiles
                )
            }
        )
    }

    @Test
    fun lazyTilesWithOnlyTheRequiredParametersTakesItsDefaults() {
        val urlValue = "url"
        assertEquals(
            LazyTilesTileSchema(
                id = "t",
                events = persistentListOf(),
                style = StyleSchemaBuilderScope().buildStyle(),
                searchableTerms = null,
                visibility = TileSchema.Visibility.VISIBLE,
                tiles = null,
                placeholderTiles = persistentListOf(),
                failureTiles = persistentListOf(),
                isFailureState = false,
                url = urlValue,
                method = httpGet(),
                body = null,
                headers = null
            ),
            single { LazyTiles(id = "t", url = urlValue) }
        )
    }

    @Test
    fun lazyVerticalGridPutsEveryParameterInItsField() {
        val columnsValue = GridCellsSchema.Fixed(539)
        val filterChildrenByTermValue = "filterChildrenByTerm"
        val contentPaddingValue = PaddingSchema(top = 541, end = 1541, bottom = 2541, start = 3541)
        val verticalSpacingValue = 542
        val horizontalSpacingValue = 543
        val reverseLayoutValue = true
        val userScrollEnabledValue = false
        val tiles: TileSchemaBuilderScope.() -> Unit = { SimpleText(id = "tiles", text = "tiles") }
        assertEquals(
            LazyVerticalGridTileSchema(
                id = "t",
                tiles = TileSchemaBuilderScope().apply(tiles).build(),
                events = EventSchemaBuilderScope().apply(events).build(),
                style = StyleSchemaBuilderScope().apply(style).buildStyle(),
                searchableTerms = terms,
                visibility = TileSchema.Visibility.GONE,
                columns = columnsValue,
                filterChildrenByTerm = filterChildrenByTermValue,
                contentPadding = contentPaddingValue,
                verticalSpacing = verticalSpacingValue,
                horizontalSpacing = horizontalSpacingValue,
                reverseLayout = reverseLayoutValue,
                userScrollEnabled = userScrollEnabledValue
            ),
            single {
                LazyVerticalGrid(
                    id = "t",
                    events = events,
                    style = style,
                    visibility = gone(),
                    searchableTerms = terms,
                    columns = columnsValue,
                    filterChildrenByTerm = filterChildrenByTermValue,
                    contentPadding = contentPaddingValue,
                    verticalSpacing = verticalSpacingValue,
                    horizontalSpacing = horizontalSpacingValue,
                    reverseLayout = reverseLayoutValue,
                    userScrollEnabled = userScrollEnabledValue,
                    tiles = tiles
                )
            }
        )
    }

    @Test
    fun lazyVerticalGridWithOnlyTheRequiredParametersTakesItsDefaults() {
        val columnsValue = GridCellsSchema.Fixed(539)
        val tiles: TileSchemaBuilderScope.() -> Unit = { SimpleText(id = "tiles", text = "tiles") }
        assertEquals(
            LazyVerticalGridTileSchema(
                id = "t",
                tiles = TileSchemaBuilderScope().apply(tiles).build(),
                events = persistentListOf(),
                style = StyleSchemaBuilderScope().buildStyle(),
                searchableTerms = null,
                visibility = TileSchema.Visibility.VISIBLE,
                columns = columnsValue,
                filterChildrenByTerm = null,
                contentPadding = null,
                verticalSpacing = null,
                horizontalSpacing = null,
                reverseLayout = null,
                userScrollEnabled = null
            ),
            single { LazyVerticalGrid(id = "t", columns = columnsValue, tiles = tiles) }
        )
    }

    @Test
    fun lazyVerticalStaggeredGridPutsEveryParameterInItsField() {
        val columnsValue = GridCellsSchema.Fixed(552)
        val filterChildrenByTermValue = "filterChildrenByTerm"
        val contentPaddingValue = PaddingSchema(top = 554, end = 1554, bottom = 2554, start = 3554)
        val verticalSpacingValue = 555
        val horizontalSpacingValue = 556
        val reverseLayoutValue = true
        val userScrollEnabledValue = false
        val tiles: TileSchemaBuilderScope.() -> Unit = { SimpleText(id = "tiles", text = "tiles") }
        assertEquals(
            LazyVerticalStaggeredGridTileSchema(
                id = "t",
                tiles = TileSchemaBuilderScope().apply(tiles).build(),
                events = EventSchemaBuilderScope().apply(events).build(),
                style = StyleSchemaBuilderScope().apply(style).buildStyle(),
                searchableTerms = terms,
                visibility = TileSchema.Visibility.GONE,
                columns = columnsValue,
                filterChildrenByTerm = filterChildrenByTermValue,
                contentPadding = contentPaddingValue,
                verticalSpacing = verticalSpacingValue,
                horizontalSpacing = horizontalSpacingValue,
                reverseLayout = reverseLayoutValue,
                userScrollEnabled = userScrollEnabledValue
            ),
            single {
                LazyVerticalStaggeredGrid(
                    id = "t",
                    events = events,
                    style = style,
                    visibility = gone(),
                    searchableTerms = terms,
                    columns = columnsValue,
                    filterChildrenByTerm = filterChildrenByTermValue,
                    contentPadding = contentPaddingValue,
                    verticalSpacing = verticalSpacingValue,
                    horizontalSpacing = horizontalSpacingValue,
                    reverseLayout = reverseLayoutValue,
                    userScrollEnabled = userScrollEnabledValue,
                    tiles = tiles
                )
            }
        )
    }

    @Test
    fun lazyVerticalStaggeredGridWithOnlyTheRequiredParametersTakesItsDefaults() {
        val columnsValue = GridCellsSchema.Fixed(552)
        val tiles: TileSchemaBuilderScope.() -> Unit = { SimpleText(id = "tiles", text = "tiles") }
        assertEquals(
            LazyVerticalStaggeredGridTileSchema(
                id = "t",
                tiles = TileSchemaBuilderScope().apply(tiles).build(),
                events = persistentListOf(),
                style = StyleSchemaBuilderScope().buildStyle(),
                searchableTerms = null,
                visibility = TileSchema.Visibility.VISIBLE,
                columns = columnsValue,
                filterChildrenByTerm = null,
                contentPadding = null,
                verticalSpacing = null,
                horizontalSpacing = null,
                reverseLayout = null,
                userScrollEnabled = null
            ),
            single { LazyVerticalStaggeredGrid(id = "t", columns = columnsValue, tiles = tiles) }
        )
    }

    @Test
    fun pagerPutsEveryParameterInItsField() {
        val pageSizeValue = pageFixed(565)
        val pageSpacingValue = 566
        val contentPaddingValue = 567
        val beyondViewportPageCountValue = 568
        val verticalAlignmentValue = AlignmentSchema.Vertical.Bottom
        val userScrollEnabledValue = true
        val reverseLayoutValue = false
        val tiles: TileSchemaBuilderScope.() -> Unit = { SimpleText(id = "tiles", text = "tiles") }
        assertEquals(
            PagerTileSchema(
                id = "t",
                tiles = TileSchemaBuilderScope().apply(tiles).build(),
                events = EventSchemaBuilderScope().apply(events).build(),
                style = StyleSchemaBuilderScope().apply(style).buildStyle(),
                searchableTerms = terms,
                visibility = TileSchema.Visibility.GONE,
                pageSize = pageSizeValue,
                pageSpacing = pageSpacingValue,
                contentPadding = contentPaddingValue,
                beyondViewportPageCount = beyondViewportPageCountValue,
                verticalAlignment = verticalAlignmentValue,
                userScrollEnabled = userScrollEnabledValue,
                reverseLayout = reverseLayoutValue
            ),
            single {
                Pager(
                    id = "t",
                    events = events,
                    style = style,
                    visibility = gone(),
                    searchableTerms = terms,
                    pageSize = pageSizeValue,
                    pageSpacing = pageSpacingValue,
                    contentPadding = contentPaddingValue,
                    beyondViewportPageCount = beyondViewportPageCountValue,
                    verticalAlignment = verticalAlignmentValue,
                    userScrollEnabled = userScrollEnabledValue,
                    reverseLayout = reverseLayoutValue,
                    tiles = tiles
                )
            }
        )
    }

    @Test
    fun pagerWithOnlyTheRequiredParametersTakesItsDefaults() {
        val tiles: TileSchemaBuilderScope.() -> Unit = { SimpleText(id = "tiles", text = "tiles") }
        assertEquals(
            PagerTileSchema(
                id = "t",
                tiles = TileSchemaBuilderScope().apply(tiles).build(),
                events = persistentListOf(),
                style = StyleSchemaBuilderScope().buildStyle(),
                searchableTerms = null,
                visibility = TileSchema.Visibility.VISIBLE,
                pageSize = pageFill(),
                pageSpacing = 0,
                contentPadding = 0,
                beyondViewportPageCount = 0,
                verticalAlignment = null,
                userScrollEnabled = null,
                reverseLayout = null
            ),
            single { Pager(id = "t", tiles = tiles) }
        )
    }

    @Test
    fun pullToRefreshPutsEveryParameterInItsField() {
        val tiles: TileSchemaBuilderScope.() -> Unit = { SimpleText(id = "tiles", text = "tiles") }
        val isRefreshingValue = true
        val enabledValue = true
        val thresholdValue = 581
        val contentAlignmentValue = AlignmentSchema.TwoDimensional.BottomEnd
        val indicator: TileSchemaBuilderScope.() -> Unit = { SimpleText(id = "indicator", text = "indicator") }
        assertEquals(
            PullToRefreshTileSchema(
                id = "t",
                tiles = TileSchemaBuilderScope().apply(tiles).build(),
                events = EventSchemaBuilderScope().apply(events).build(),
                style = StyleSchemaBuilderScope().apply(style).buildStyle(),
                searchableTerms = terms,
                visibility = TileSchema.Visibility.GONE,
                isRefreshing = isRefreshingValue,
                enabled = enabledValue,
                threshold = thresholdValue,
                contentAlignment = contentAlignmentValue,
                indicator = TileSchemaBuilderScope().apply(indicator).build().single()
            ),
            single {
                PullToRefresh(
                    id = "t",
                    tiles = tiles,
                    events = events,
                    style = style,
                    visibility = gone(),
                    searchableTerms = terms,
                    isRefreshing = isRefreshingValue,
                    enabled = enabledValue,
                    threshold = thresholdValue,
                    contentAlignment = contentAlignmentValue,
                    indicator = indicator
                )
            }
        )
    }

    @Test
    fun pullToRefreshWithOnlyTheRequiredParametersTakesItsDefaults() {
        val tiles: TileSchemaBuilderScope.() -> Unit = { SimpleText(id = "tiles", text = "tiles") }
        assertEquals(
            PullToRefreshTileSchema(
                id = "t",
                tiles = TileSchemaBuilderScope().apply(tiles).build(),
                events = persistentListOf(),
                style = StyleSchemaBuilderScope().buildStyle(),
                searchableTerms = null,
                visibility = TileSchema.Visibility.VISIBLE,
                isRefreshing = false,
                enabled = null,
                threshold = null,
                contentAlignment = null,
                indicator = null
            ),
            single { PullToRefresh(id = "t", tiles = tiles) }
        )
    }

    @Test
    fun rowPutsEveryParameterInItsField() {
        val filterChildrenByTermValue = "filterChildrenByTerm"
        val arrangementValue = ArrangementSchema.HorizontalOrVertical.SpaceAround
        val alignmentValue = AlignmentSchema.Vertical.Bottom
        val scrollableValue = true
        val tiles: TileSchemaBuilderScope.() -> Unit = { SimpleText(id = "tiles", text = "tiles") }
        assertEquals(
            RowTileSchema(
                id = "t",
                tiles = TileSchemaBuilderScope().apply(tiles).build(),
                events = EventSchemaBuilderScope().apply(events).build(),
                style = StyleSchemaBuilderScope().apply(style).buildStyle(),
                searchableTerms = terms,
                filterChildrenByTerm = filterChildrenByTermValue,
                visibility = TileSchema.Visibility.GONE,
                arrangement = arrangementValue,
                alignment = alignmentValue,
                scrollable = scrollableValue
            ),
            single {
                Row(
                    id = "t",
                    events = events,
                    style = style,
                    visibility = gone(),
                    searchableTerms = terms,
                    filterChildrenByTerm = filterChildrenByTermValue,
                    arrangement = arrangementValue,
                    alignment = alignmentValue,
                    scrollable = scrollableValue,
                    tiles = tiles
                )
            }
        )
    }

    @Test
    fun rowWithOnlyTheRequiredParametersTakesItsDefaults() {
        val tiles: TileSchemaBuilderScope.() -> Unit = { SimpleText(id = "tiles", text = "tiles") }
        assertEquals(
            RowTileSchema(
                id = "t",
                tiles = TileSchemaBuilderScope().apply(tiles).build(),
                events = persistentListOf(),
                style = StyleSchemaBuilderScope().buildStyle(),
                searchableTerms = null,
                filterChildrenByTerm = null,
                visibility = TileSchema.Visibility.VISIBLE,
                arrangement = arrangeHorizontallyToStart(),
                alignment = alignVerticallyToTop(),
                scrollable = false
            ),
            single { Row(id = "t", tiles = tiles) }
        )
    }

    @Test
    fun selectionContainerPutsEveryParameterInItsField() {
        val tiles: TileSchemaBuilderScope.() -> Unit = { SimpleText(id = "tiles", text = "tiles") }
        assertEquals(
            SelectionContainerTileSchema(
                id = "t",
                tiles = TileSchemaBuilderScope().apply(tiles).build(),
                events = EventSchemaBuilderScope().apply(events).build(),
                style = StyleSchemaBuilderScope().apply(style).buildStyle(),
                searchableTerms = terms,
                visibility = TileSchema.Visibility.GONE
            ),
            single {
                SelectionContainer(
                    id = "t",
                    events = events,
                    style = style,
                    visibility = gone(),
                    searchableTerms = terms,
                    tiles = tiles
                )
            }
        )
    }

    @Test
    fun selectionContainerWithOnlyTheRequiredParametersTakesItsDefaults() {
        assertEquals(
            SelectionContainerTileSchema(
                id = "t",
                tiles = persistentListOf(),
                events = persistentListOf(),
                style = StyleSchemaBuilderScope().buildStyle(),
                searchableTerms = null,
                visibility = TileSchema.Visibility.VISIBLE
            ),
            single { SelectionContainer(id = "t") }
        )
    }

    @Test
    fun shimmerPutsEveryParameterInItsField() {
        val tiles: TileSchemaBuilderScope.() -> Unit = { SimpleText(id = "tiles", text = "tiles") }
        assertEquals(
            ShimmerTileSchema(
                id = "t",
                tiles = TileSchemaBuilderScope().apply(tiles).build(),
                events = EventSchemaBuilderScope().apply(events).build(),
                style = StyleSchemaBuilderScope().apply(style).buildStyle(),
                searchableTerms = terms,
                visibility = TileSchema.Visibility.GONE
            ),
            single {
                Shimmer(
                    id = "t",
                    events = events,
                    style = style,
                    visibility = gone(),
                    searchableTerms = terms,
                    tiles = tiles
                )
            }
        )
    }

    @Test
    fun shimmerWithOnlyTheRequiredParametersTakesItsDefaults() {
        val tiles: TileSchemaBuilderScope.() -> Unit = { SimpleText(id = "tiles", text = "tiles") }
        assertEquals(
            ShimmerTileSchema(
                id = "t",
                tiles = TileSchemaBuilderScope().apply(tiles).build(),
                events = persistentListOf(),
                style = StyleSchemaBuilderScope().buildStyle(),
                searchableTerms = null,
                visibility = TileSchema.Visibility.VISIBLE
            ),
            single { Shimmer(id = "t", tiles = tiles) }
        )
    }

    @Test
    fun surfacePutsEveryParameterInItsField() {
        val shapeValue = ShapeSchema.RoundedCornerRectangle(RadiusSchema(611, 611, 611, 611))
        val colorValue = ColorSchema.Hex("#000264")
        val contentColorValue = ColorSchema.Hex("#000265")
        val tonalElevationValue = ElevationSchema.Dp(614)
        val shadowElevationValue = ElevationSchema.Dp(615)
        val borderValue = BorderStrokeSchema(color = ColorSchema.Hex("#000268"), thickness = 616)
        val enabledValue = false
        val selectedValue = true
        val checkedValue = false
        val tiles: TileSchemaBuilderScope.() -> Unit = { SimpleText(id = "tiles", text = "tiles") }
        assertEquals(
            SurfaceTileSchema(
                id = "t",
                tiles = TileSchemaBuilderScope().apply(tiles).build(),
                events = EventSchemaBuilderScope().apply(events).build(),
                style = StyleSchemaBuilderScope().apply(style).buildStyle(),
                searchableTerms = terms,
                visibility = TileSchema.Visibility.GONE,
                shape = shapeValue,
                color = colorValue,
                contentColor = contentColorValue,
                tonalElevation = tonalElevationValue,
                shadowElevation = shadowElevationValue,
                border = borderValue,
                enabled = enabledValue,
                selected = selectedValue,
                checked = checkedValue
            ),
            single {
                Surface(
                    id = "t",
                    events = events,
                    style = style,
                    visibility = gone(),
                    searchableTerms = terms,
                    shape = shapeValue,
                    color = colorValue,
                    contentColor = contentColorValue,
                    tonalElevation = tonalElevationValue,
                    shadowElevation = shadowElevationValue,
                    border = borderValue,
                    enabled = enabledValue,
                    selected = selectedValue,
                    checked = checkedValue,
                    tiles = tiles
                )
            }
        )
    }

    @Test
    fun surfaceWithOnlyTheRequiredParametersTakesItsDefaults() {
        val tiles: TileSchemaBuilderScope.() -> Unit = { SimpleText(id = "tiles", text = "tiles") }
        assertEquals(
            SurfaceTileSchema(
                id = "t",
                tiles = TileSchemaBuilderScope().apply(tiles).build(),
                events = persistentListOf(),
                style = StyleSchemaBuilderScope().buildStyle(),
                searchableTerms = null,
                visibility = TileSchema.Visibility.VISIBLE,
                shape = null,
                color = null,
                contentColor = null,
                tonalElevation = null,
                shadowElevation = null,
                border = null,
                enabled = null,
                selected = null,
                checked = null
            ),
            single { Surface(id = "t", tiles = tiles) }
        )
    }

    @Test
    fun verticalPagerPutsEveryParameterInItsField() {
        val pageSizeValue = pageFixed(626)
        val pageSpacingValue = 627
        val contentPaddingValue = 628
        val beyondViewportPageCountValue = 629
        val horizontalAlignmentValue = AlignmentSchema.Horizontal.End
        val userScrollEnabledValue = true
        val reverseLayoutValue = false
        val tiles: TileSchemaBuilderScope.() -> Unit = { SimpleText(id = "tiles", text = "tiles") }
        assertEquals(
            VerticalPagerTileSchema(
                id = "t",
                tiles = TileSchemaBuilderScope().apply(tiles).build(),
                events = EventSchemaBuilderScope().apply(events).build(),
                style = StyleSchemaBuilderScope().apply(style).buildStyle(),
                searchableTerms = terms,
                visibility = TileSchema.Visibility.GONE,
                pageSize = pageSizeValue,
                pageSpacing = pageSpacingValue,
                contentPadding = contentPaddingValue,
                beyondViewportPageCount = beyondViewportPageCountValue,
                horizontalAlignment = horizontalAlignmentValue,
                userScrollEnabled = userScrollEnabledValue,
                reverseLayout = reverseLayoutValue
            ),
            single {
                VerticalPager(
                    id = "t",
                    events = events,
                    style = style,
                    visibility = gone(),
                    searchableTerms = terms,
                    pageSize = pageSizeValue,
                    pageSpacing = pageSpacingValue,
                    contentPadding = contentPaddingValue,
                    beyondViewportPageCount = beyondViewportPageCountValue,
                    horizontalAlignment = horizontalAlignmentValue,
                    userScrollEnabled = userScrollEnabledValue,
                    reverseLayout = reverseLayoutValue,
                    tiles = tiles
                )
            }
        )
    }

    @Test
    fun verticalPagerWithOnlyTheRequiredParametersTakesItsDefaults() {
        val tiles: TileSchemaBuilderScope.() -> Unit = { SimpleText(id = "tiles", text = "tiles") }
        assertEquals(
            VerticalPagerTileSchema(
                id = "t",
                tiles = TileSchemaBuilderScope().apply(tiles).build(),
                events = persistentListOf(),
                style = StyleSchemaBuilderScope().buildStyle(),
                searchableTerms = null,
                visibility = TileSchema.Visibility.VISIBLE,
                pageSize = pageFill(),
                pageSpacing = 0,
                contentPadding = 0,
                beyondViewportPageCount = 0,
                horizontalAlignment = null,
                userScrollEnabled = null,
                reverseLayout = null
            ),
            single { VerticalPager(id = "t", tiles = tiles) }
        )
    }
}
