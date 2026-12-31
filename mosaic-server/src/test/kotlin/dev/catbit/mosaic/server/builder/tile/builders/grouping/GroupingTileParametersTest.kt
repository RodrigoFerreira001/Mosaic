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
import dev.catbit.mosaic.test.testCase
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
    fun adaptiveVisibilityPutsEveryParameterInItsField() = testCase {
        val widthVisibilityValue = given { widthVisibleFromLarge() }
        val heightVisibilityValue = given { heightVisibleUntilMedium() }

        val tiles: TileSchemaBuilderScope.() -> Unit = given { { SimpleText(id = "tiles", text = "tiles") } }

        val built = whenever {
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
        }

        then {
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
                built
            )
        }
    }

    @Test
    fun adaptiveVisibilityWithOnlyTheRequiredParametersTakesItsDefaults() = testCase {
        val tiles: TileSchemaBuilderScope.() -> Unit = given { { SimpleText(id = "tiles", text = "tiles") } }

        val result = whenever { single { AdaptiveVisibility(id = "t", tiles = tiles) } }

        then {
            assertEquals(AdaptiveVisibilityTileSchema(
                    id = "t",
                    tiles = TileSchemaBuilderScope().apply(tiles).build(),
                    events = persistentListOf(),
                    style = StyleSchemaBuilderScope().buildStyle(),
                    searchableTerms = null,
                    visibility = TileSchema.Visibility.VISIBLE,
                    widthVisibility = widthVisibleUntilExtraLarge(),
                    heightVisibility = heightVisibleUntilExpanded()
                ), result)
        }
    }

    @Test
    fun boxPutsEveryParameterInItsField() = testCase {
        val alignmentValue = given { AlignmentSchema.TwoDimensional.BottomEnd }
        val tiles: TileSchemaBuilderScope.() -> Unit = given { { SimpleText(id = "tiles", text = "tiles") } }

        val result = whenever {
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
        }

        then {
            assertEquals(BoxTileSchema(
                    id = "t",
                    tiles = TileSchemaBuilderScope().apply(tiles).build(),
                    events = EventSchemaBuilderScope().apply(events).build(),
                    style = StyleSchemaBuilderScope().apply(style).buildStyle(),
                    searchableTerms = terms,
                    visibility = TileSchema.Visibility.GONE,
                    alignment = alignmentValue
                ), result)
        }
    }

    @Test
    fun boxWithOnlyTheRequiredParametersTakesItsDefaults() = testCase {
        val result = whenever { single { Box(id = "t") } }

        then {
            assertEquals(BoxTileSchema(
                    id = "t",
                    tiles = persistentListOf(),
                    events = persistentListOf(),
                    style = StyleSchemaBuilderScope().buildStyle(),
                    searchableTerms = null,
                    visibility = TileSchema.Visibility.VISIBLE,
                    alignment = alignToTopStart()
                ), result)
        }
    }

    @Test
    fun cardPutsEveryParameterInItsField() = testCase {
        val kindValue = given { CardTileSchema.Kind.OUTLINED }
        val shapeValue = given { ShapeSchema.RoundedCornerRectangle(RadiusSchema(390, 390, 390, 390)) }
        val colorsValue = given { CardColorsSchema(containerColor = ColorSchema.Hex("#000187")) }
        val elevationValue = given { CardElevationSchema(defaultElevation = ElevationSchema.Dp(392)) }
        val borderValue = given { BorderStrokeSchema(color = ColorSchema.Hex("#000189"), thickness = 393) }
        val enabledValue = given { false }
        val tiles: TileSchemaBuilderScope.() -> Unit = given { { SimpleText(id = "tiles", text = "tiles") } }

        val result = whenever {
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
        }

        then {
            assertEquals(CardTileSchema(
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
                ), result)
        }
    }

    @Test
    fun cardWithOnlyTheRequiredParametersTakesItsDefaults() = testCase {
        val tiles: TileSchemaBuilderScope.() -> Unit = given { { SimpleText(id = "tiles", text = "tiles") } }

        val result = whenever { single { Card(id = "t", tiles = tiles) } }

        then {
            assertEquals(CardTileSchema(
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
                ), result)
        }
    }

    @Test
    fun carouselPutsEveryParameterInItsField() = testCase {
        val typeValue = given { uncontained(itemWidth = 401) }
        val itemSpacingValue = given { 402 }
        val contentPaddingValue = given { 403 }
        val userScrollEnabledValue = given { false }

        val tiles: TileSchemaBuilderScope.() -> Unit = given { { SimpleText(id = "tiles", text = "tiles") } }

        val built = whenever {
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
        }

        then {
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
                built
            )
        }
    }

    @Test
    fun carouselWithOnlyTheRequiredParametersTakesItsDefaults() = testCase {
        val typeValue = given { uncontained(itemWidth = 401) }

        val tiles: TileSchemaBuilderScope.() -> Unit = given { { SimpleText(id = "tiles", text = "tiles") } }

        val built = whenever { single { Carousel(id = "t", type = typeValue, tiles = tiles) } }

        then {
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
                built
            )
        }
    }

    @Test
    fun columnPutsEveryParameterInItsField() = testCase {
        val filterChildrenByTermValue = given { "filterChildrenByTerm" }
        val arrangementValue = given { ArrangementSchema.HorizontalOrVertical.SpaceAround }
        val alignmentValue = given { AlignmentSchema.Horizontal.End }
        val scrollableValue = given { true }
        val tiles: TileSchemaBuilderScope.() -> Unit = given { { SimpleText(id = "tiles", text = "tiles") } }

        val result = whenever {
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
        }

        then {
            assertEquals(ColumnTileSchema(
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
                ), result)
        }
    }

    @Test
    fun columnWithOnlyTheRequiredParametersTakesItsDefaults() = testCase {
        val tiles: TileSchemaBuilderScope.() -> Unit = given { { SimpleText(id = "tiles", text = "tiles") } }

        val result = whenever { single { Column(id = "t", tiles = tiles) } }

        then {
            assertEquals(ColumnTileSchema(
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
                ), result)
        }
    }

    @Test
    fun flexBoxPutsEveryParameterInItsField() = testCase {
        val filterChildrenByTermValue = given { "filterChildrenByTerm" }
        val directionValue = given { FlexDirectionSchema.ColumnReverse }
        val justifyContentValue = given { FlexJustifyContentSchema.SpaceEvenly }
        val alignItemsValue = given { FlexAlignItemsSchema.Baseline }
        val alignContentValue = given { FlexAlignContentSchema.SpaceAround }
        val wrapValue = given { FlexWrapSchema.WrapReverse }
        val columnGapValue = given { 427 }
        val rowGapValue = given { 428 }
        val tiles: TileSchemaBuilderScope.() -> Unit = given { { SimpleText(id = "tiles", text = "tiles") } }

        val result = whenever {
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
        }

        then {
            assertEquals(FlexBoxTileSchema(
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
                ), result)
        }
    }

    @Test
    fun flexBoxWithOnlyTheRequiredParametersTakesItsDefaults() = testCase {
        val tiles: TileSchemaBuilderScope.() -> Unit = given { { SimpleText(id = "tiles", text = "tiles") } }

        val result = whenever { single { FlexBox(id = "t", tiles = tiles) } }

        then {
            assertEquals(FlexBoxTileSchema(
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
                ), result)
        }
    }

    @Test
    fun flowRowPutsEveryParameterInItsField() = testCase {
        val filterChildrenByTermValue = given { "filterChildrenByTerm" }
        val horizontalArrangementValue = given { ArrangementSchema.HorizontalOrVertical.SpaceAround }
        val verticalArrangementValue = given { ArrangementSchema.HorizontalOrVertical.SpaceAround }
        val maxItemsInEachRowValue = given { 438 }
        val itemVerticalAlignmentValue = given { AlignmentSchema.Vertical.Bottom }
        val maxLinesValue = given { 440 }
        val overflowValue = given { FlowRowTileSchema.FlowOverflowSchema.Visible }
        val tiles: TileSchemaBuilderScope.() -> Unit = given { { SimpleText(id = "tiles", text = "tiles") } }

        val result = whenever {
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
        }

        then {
            assertEquals(FlowRowTileSchema(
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
                ), result)
        }
    }

    @Test
    fun flowRowWithOnlyTheRequiredParametersTakesItsDefaults() = testCase {
        val tiles: TileSchemaBuilderScope.() -> Unit = given { { SimpleText(id = "tiles", text = "tiles") } }

        val result = whenever { single { FlowRow(id = "t", tiles = tiles) } }

        then {
            assertEquals(FlowRowTileSchema(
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
                ), result)
        }
    }

    @Test
    fun gridPutsEveryParameterInItsField() = testCase {
        val filterChildrenByTermValue = given { "filterChildrenByTerm" }
        val flowValue = given { GridFlowSchema.Column }
        val columnsValue = given { persistentListOf(GridTrackSchema.Fraction(450.5f), GridTrackSchema.Auto) }
        val rowsValue = given { persistentListOf(GridTrackSchema.Fraction(451.5f), GridTrackSchema.Auto) }
        val columnGapValue = given { 452 }
        val rowGapValue = given { 453 }
        val tiles: TileSchemaBuilderScope.() -> Unit = given { { SimpleText(id = "tiles", text = "tiles") } }

        val result = whenever {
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
        }

        then {
            assertEquals(GridTileSchema(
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
                ), result)
        }
    }

    @Test
    fun gridWithOnlyTheRequiredParametersTakesItsDefaults() = testCase {
        val columnsValue = given { persistentListOf(GridTrackSchema.Fraction(450.5f), GridTrackSchema.Auto) }
        val rowsValue = given { persistentListOf(GridTrackSchema.Fraction(451.5f), GridTrackSchema.Auto) }
        val tiles: TileSchemaBuilderScope.() -> Unit = given { { SimpleText(id = "tiles", text = "tiles") } }

        val result = whenever { single { Grid(id = "t", columns = columnsValue, rows = rowsValue, tiles = tiles) } }

        then {
            assertEquals(GridTileSchema(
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
                ), result)
        }
    }

    @Test
    fun horizontalCenteredHeroCarouselPutsEveryParameterInItsField() = testCase {
        val maxItemWidthValue = given { 460 }
        val itemSpacingValue = given { 461 }
        val contentPaddingValue = given { 462 }
        val userScrollEnabledValue = given { false }
        val minSmallItemWidthValue = given { 464 }
        val maxSmallItemWidthValue = given { 465 }
        val tiles: TileSchemaBuilderScope.() -> Unit = given { { SimpleText(id = "tiles", text = "tiles") } }

        val result = whenever {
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
        }

        then {
            assertEquals(HorizontalCenteredHeroCarouselTileSchema(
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
                ), result)
        }
    }

    @Test
    fun horizontalCenteredHeroCarouselWithOnlyTheRequiredParametersTakesItsDefaults() = testCase {
        val tiles: TileSchemaBuilderScope.() -> Unit = given { { SimpleText(id = "tiles", text = "tiles") } }

        val result = whenever { single { HorizontalCenteredHeroCarousel(id = "t", tiles = tiles) } }

        then {
            assertEquals(HorizontalCenteredHeroCarouselTileSchema(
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
                ), result)
        }
    }

    @Test
    fun lazyColumnPutsEveryParameterInItsField() = testCase {
        val filterChildrenByTermValue = given { "filterChildrenByTerm" }
        val arrangementValue = given { ArrangementSchema.HorizontalOrVertical.SpaceAround }
        val alignmentValue = given { AlignmentSchema.Horizontal.End }
        val scrollThresholdValue = given { 475 }
        val considerLoadingItemAtEndOnThresholdReachedValue = given { false }
        val displayScrollbarValue = given { true }
        val contentPaddingValue = given { PaddingSchema(top = 478, end = 1478, bottom = 2478, start = 3478) }
        val reverseLayoutValue = given { true }
        val userScrollEnabledValue = given { false }
        val tiles: TileSchemaBuilderScope.() -> Unit = given { { SimpleText(id = "tiles", text = "tiles") } }

        val result = whenever {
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
        }

        then {
            assertEquals(LazyColumnTileSchema(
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
                ), result)
        }
    }

    @Test
    fun lazyColumnWithOnlyTheRequiredParametersTakesItsDefaults() = testCase {
        val tiles: TileSchemaBuilderScope.() -> Unit = given { { SimpleText(id = "tiles", text = "tiles") } }

        val result = whenever { single { LazyColumn(id = "t", tiles = tiles) } }

        then {
            assertEquals(LazyColumnTileSchema(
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
                ), result)
        }
    }

    @Test
    fun lazyHorizontalGridPutsEveryParameterInItsField() = testCase {
        val rowsValue = given { GridCellsSchema.Fixed(487) }
        val filterChildrenByTermValue = given { "filterChildrenByTerm" }
        val contentPaddingValue = given { PaddingSchema(top = 489, end = 1489, bottom = 2489, start = 3489) }
        val verticalSpacingValue = given { 490 }
        val horizontalSpacingValue = given { 491 }
        val reverseLayoutValue = given { true }
        val userScrollEnabledValue = given { false }
        val tiles: TileSchemaBuilderScope.() -> Unit = given { { SimpleText(id = "tiles", text = "tiles") } }

        val result = whenever {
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
        }

        then {
            assertEquals(LazyHorizontalGridTileSchema(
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
                ), result)
        }
    }

    @Test
    fun lazyHorizontalGridWithOnlyTheRequiredParametersTakesItsDefaults() = testCase {
        val rowsValue = given { GridCellsSchema.Fixed(487) }
        val tiles: TileSchemaBuilderScope.() -> Unit = given { { SimpleText(id = "tiles", text = "tiles") } }

        val result = whenever { single { LazyHorizontalGrid(id = "t", rows = rowsValue, tiles = tiles) } }

        then {
            assertEquals(LazyHorizontalGridTileSchema(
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
                ), result)
        }
    }

    @Test
    fun lazyHorizontalStaggeredGridPutsEveryParameterInItsField() = testCase {
        val rowsValue = given { GridCellsSchema.Fixed(500) }
        val filterChildrenByTermValue = given { "filterChildrenByTerm" }
        val contentPaddingValue = given { PaddingSchema(top = 502, end = 1502, bottom = 2502, start = 3502) }
        val verticalSpacingValue = given { 503 }
        val horizontalSpacingValue = given { 504 }
        val reverseLayoutValue = given { true }
        val userScrollEnabledValue = given { false }
        val tiles: TileSchemaBuilderScope.() -> Unit = given { { SimpleText(id = "tiles", text = "tiles") } }

        val result = whenever {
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
        }

        then {
            assertEquals(LazyHorizontalStaggeredGridTileSchema(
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
                ), result)
        }
    }

    @Test
    fun lazyHorizontalStaggeredGridWithOnlyTheRequiredParametersTakesItsDefaults() = testCase {
        val rowsValue = given { GridCellsSchema.Fixed(500) }
        val tiles: TileSchemaBuilderScope.() -> Unit = given { { SimpleText(id = "tiles", text = "tiles") } }

        val result = whenever { single { LazyHorizontalStaggeredGrid(id = "t", rows = rowsValue, tiles = tiles) } }

        then {
            assertEquals(LazyHorizontalStaggeredGridTileSchema(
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
                ), result)
        }
    }

    @Test
    fun lazyRowPutsEveryParameterInItsField() = testCase {
        val filterChildrenByTermValue = given { "filterChildrenByTerm" }
        val arrangementValue = given { ArrangementSchema.HorizontalOrVertical.SpaceAround }
        val alignmentValue = given { AlignmentSchema.Vertical.Bottom }
        val scrollThresholdValue = given { 516 }
        val considerLoadingItemAtEndOnThresholdReachedValue = given { false }
        val displayScrollbarValue = given { true }
        val contentPaddingValue = given { PaddingSchema(top = 519, end = 1519, bottom = 2519, start = 3519) }
        val reverseLayoutValue = given { true }
        val userScrollEnabledValue = given { false }
        val tiles: TileSchemaBuilderScope.() -> Unit = given { { SimpleText(id = "tiles", text = "tiles") } }

        val result = whenever {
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
        }

        then {
            assertEquals(LazyRowTileSchema(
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
                ), result)
        }
    }

    @Test
    fun lazyRowWithOnlyTheRequiredParametersTakesItsDefaults() = testCase {
        val tiles: TileSchemaBuilderScope.() -> Unit = given { { SimpleText(id = "tiles", text = "tiles") } }

        val result = whenever { single { LazyRow(id = "t", tiles = tiles) } }

        then {
            assertEquals(LazyRowTileSchema(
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
                ), result)
        }
    }

    @Test
    fun lazyTilesPutsEveryParameterInItsField() = testCase {
        val urlValue = given { "url" }
        val methodValue = given { HttpMethod.QUERY }
        val bodyValue = given { mapOf("body" to "v530") }
        val headersValue = given { mapOf("headers" to "v531") }
        val failureTiles: TileSchemaBuilderScope.() -> Unit = given { { SimpleText(id = "failureTiles", text = "failureTiles") } }
        val placeholderTiles: TileSchemaBuilderScope.() -> Unit = given { { SimpleText(id = "placeholderTiles", text = "placeholderTiles") } }

        val result = whenever {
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
        }

        then {
            assertEquals(LazyTilesTileSchema(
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
                ), result)
        }
    }

    @Test
    fun lazyTilesWithOnlyTheRequiredParametersTakesItsDefaults() = testCase {
        val urlValue = given { "url" }

        val result = whenever { single { LazyTiles(id = "t", url = urlValue) } }

        then {
            assertEquals(LazyTilesTileSchema(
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
                ), result)
        }
    }

    @Test
    fun lazyVerticalGridPutsEveryParameterInItsField() = testCase {
        val columnsValue = given { GridCellsSchema.Fixed(539) }
        val filterChildrenByTermValue = given { "filterChildrenByTerm" }
        val contentPaddingValue = given { PaddingSchema(top = 541, end = 1541, bottom = 2541, start = 3541) }
        val verticalSpacingValue = given { 542 }
        val horizontalSpacingValue = given { 543 }
        val reverseLayoutValue = given { true }
        val userScrollEnabledValue = given { false }
        val tiles: TileSchemaBuilderScope.() -> Unit = given { { SimpleText(id = "tiles", text = "tiles") } }

        val result = whenever {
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
        }

        then {
            assertEquals(LazyVerticalGridTileSchema(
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
                ), result)
        }
    }

    @Test
    fun lazyVerticalGridWithOnlyTheRequiredParametersTakesItsDefaults() = testCase {
        val columnsValue = given { GridCellsSchema.Fixed(539) }
        val tiles: TileSchemaBuilderScope.() -> Unit = given { { SimpleText(id = "tiles", text = "tiles") } }

        val result = whenever { single { LazyVerticalGrid(id = "t", columns = columnsValue, tiles = tiles) } }

        then {
            assertEquals(LazyVerticalGridTileSchema(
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
                ), result)
        }
    }

    @Test
    fun lazyVerticalStaggeredGridPutsEveryParameterInItsField() = testCase {
        val columnsValue = given { GridCellsSchema.Fixed(552) }
        val filterChildrenByTermValue = given { "filterChildrenByTerm" }
        val contentPaddingValue = given { PaddingSchema(top = 554, end = 1554, bottom = 2554, start = 3554) }
        val verticalSpacingValue = given { 555 }
        val horizontalSpacingValue = given { 556 }
        val reverseLayoutValue = given { true }
        val userScrollEnabledValue = given { false }
        val tiles: TileSchemaBuilderScope.() -> Unit = given { { SimpleText(id = "tiles", text = "tiles") } }

        val result = whenever {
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
        }

        then {
            assertEquals(LazyVerticalStaggeredGridTileSchema(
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
                ), result)
        }
    }

    @Test
    fun lazyVerticalStaggeredGridWithOnlyTheRequiredParametersTakesItsDefaults() = testCase {
        val columnsValue = given { GridCellsSchema.Fixed(552) }
        val tiles: TileSchemaBuilderScope.() -> Unit = given { { SimpleText(id = "tiles", text = "tiles") } }

        val result = whenever { single { LazyVerticalStaggeredGrid(id = "t", columns = columnsValue, tiles = tiles) } }

        then {
            assertEquals(LazyVerticalStaggeredGridTileSchema(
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
                ), result)
        }
    }

    @Test
    fun pagerPutsEveryParameterInItsField() = testCase {
        val pageSizeValue = given { pageFixed(565) }
        val pageSpacingValue = given { 566 }
        val contentPaddingValue = given { 567 }
        val beyondViewportPageCountValue = given { 568 }
        val verticalAlignmentValue = given { AlignmentSchema.Vertical.Bottom }
        val userScrollEnabledValue = given { true }
        val reverseLayoutValue = given { false }

        val tiles: TileSchemaBuilderScope.() -> Unit = given { { SimpleText(id = "tiles", text = "tiles") } }

        val built = whenever {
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
        }

        then {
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
                built
            )
        }
    }

    @Test
    fun pagerWithOnlyTheRequiredParametersTakesItsDefaults() = testCase {
        val tiles: TileSchemaBuilderScope.() -> Unit = given { { SimpleText(id = "tiles", text = "tiles") } }

        val result = whenever { single { Pager(id = "t", tiles = tiles) } }

        then {
            assertEquals(PagerTileSchema(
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
                ), result)
        }
    }

    @Test
    fun pullToRefreshPutsEveryParameterInItsField() = testCase {
        val tiles: TileSchemaBuilderScope.() -> Unit = given { { SimpleText(id = "tiles", text = "tiles") } }
        val isRefreshingValue = given { true }
        val enabledValue = given { true }
        val thresholdValue = given { 581 }
        val contentAlignmentValue = given { AlignmentSchema.TwoDimensional.BottomEnd }
        val indicator: TileSchemaBuilderScope.() -> Unit = given { { SimpleText(id = "indicator", text = "indicator") } }

        val result = whenever {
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
        }

        then {
            assertEquals(PullToRefreshTileSchema(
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
                ), result)
        }
    }

    @Test
    fun pullToRefreshWithOnlyTheRequiredParametersTakesItsDefaults() = testCase {
        val tiles: TileSchemaBuilderScope.() -> Unit = given { { SimpleText(id = "tiles", text = "tiles") } }

        val result = whenever { single { PullToRefresh(id = "t", tiles = tiles) } }

        then {
            assertEquals(PullToRefreshTileSchema(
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
                ), result)
        }
    }

    @Test
    fun rowPutsEveryParameterInItsField() = testCase {
        val filterChildrenByTermValue = given { "filterChildrenByTerm" }
        val arrangementValue = given { ArrangementSchema.HorizontalOrVertical.SpaceAround }
        val alignmentValue = given { AlignmentSchema.Vertical.Bottom }
        val scrollableValue = given { true }
        val tiles: TileSchemaBuilderScope.() -> Unit = given { { SimpleText(id = "tiles", text = "tiles") } }

        val result = whenever {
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
        }

        then {
            assertEquals(RowTileSchema(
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
                ), result)
        }
    }

    @Test
    fun rowWithOnlyTheRequiredParametersTakesItsDefaults() = testCase {
        val tiles: TileSchemaBuilderScope.() -> Unit = given { { SimpleText(id = "tiles", text = "tiles") } }

        val result = whenever { single { Row(id = "t", tiles = tiles) } }

        then {
            assertEquals(RowTileSchema(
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
                ), result)
        }
    }

    @Test
    fun selectionContainerPutsEveryParameterInItsField() = testCase {
        val tiles: TileSchemaBuilderScope.() -> Unit = given { { SimpleText(id = "tiles", text = "tiles") } }

        val result = whenever {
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
        }

        then {
            assertEquals(SelectionContainerTileSchema(
                    id = "t",
                    tiles = TileSchemaBuilderScope().apply(tiles).build(),
                    events = EventSchemaBuilderScope().apply(events).build(),
                    style = StyleSchemaBuilderScope().apply(style).buildStyle(),
                    searchableTerms = terms,
                    visibility = TileSchema.Visibility.GONE
                ), result)
        }
    }

    @Test
    fun selectionContainerWithOnlyTheRequiredParametersTakesItsDefaults() = testCase {
        val result = whenever { single { SelectionContainer(id = "t") } }

        then {
            assertEquals(SelectionContainerTileSchema(
                    id = "t",
                    tiles = persistentListOf(),
                    events = persistentListOf(),
                    style = StyleSchemaBuilderScope().buildStyle(),
                    searchableTerms = null,
                    visibility = TileSchema.Visibility.VISIBLE
                ), result)
        }
    }

    @Test
    fun shimmerPutsEveryParameterInItsField() = testCase {
        val tiles: TileSchemaBuilderScope.() -> Unit = given { { SimpleText(id = "tiles", text = "tiles") } }

        val result = whenever {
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
        }

        then {
            assertEquals(ShimmerTileSchema(
                    id = "t",
                    tiles = TileSchemaBuilderScope().apply(tiles).build(),
                    events = EventSchemaBuilderScope().apply(events).build(),
                    style = StyleSchemaBuilderScope().apply(style).buildStyle(),
                    searchableTerms = terms,
                    visibility = TileSchema.Visibility.GONE
                ), result)
        }
    }

    @Test
    fun shimmerWithOnlyTheRequiredParametersTakesItsDefaults() = testCase {
        val tiles: TileSchemaBuilderScope.() -> Unit = given { { SimpleText(id = "tiles", text = "tiles") } }

        val result = whenever { single { Shimmer(id = "t", tiles = tiles) } }

        then {
            assertEquals(ShimmerTileSchema(
                    id = "t",
                    tiles = TileSchemaBuilderScope().apply(tiles).build(),
                    events = persistentListOf(),
                    style = StyleSchemaBuilderScope().buildStyle(),
                    searchableTerms = null,
                    visibility = TileSchema.Visibility.VISIBLE
                ), result)
        }
    }

    @Test
    fun surfacePutsEveryParameterInItsField() = testCase {
        val shapeValue = given { ShapeSchema.RoundedCornerRectangle(RadiusSchema(611, 611, 611, 611)) }
        val colorValue = given { ColorSchema.Hex("#000264") }
        val contentColorValue = given { ColorSchema.Hex("#000265") }
        val tonalElevationValue = given { ElevationSchema.Dp(614) }
        val shadowElevationValue = given { ElevationSchema.Dp(615) }
        val borderValue = given { BorderStrokeSchema(color = ColorSchema.Hex("#000268"), thickness = 616) }
        val enabledValue = given { false }
        val selectedValue = given { true }
        val checkedValue = given { false }
        val tiles: TileSchemaBuilderScope.() -> Unit = given { { SimpleText(id = "tiles", text = "tiles") } }

        val result = whenever {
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
        }

        then {
            assertEquals(SurfaceTileSchema(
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
                ), result)
        }
    }

    @Test
    fun surfaceWithOnlyTheRequiredParametersTakesItsDefaults() = testCase {
        val tiles: TileSchemaBuilderScope.() -> Unit = given { { SimpleText(id = "tiles", text = "tiles") } }

        val result = whenever { single { Surface(id = "t", tiles = tiles) } }

        then {
            assertEquals(SurfaceTileSchema(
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
                ), result)
        }
    }

    @Test
    fun verticalPagerPutsEveryParameterInItsField() = testCase {
        val pageSizeValue = given { pageFixed(626) }
        val pageSpacingValue = given { 627 }
        val contentPaddingValue = given { 628 }
        val beyondViewportPageCountValue = given { 629 }
        val horizontalAlignmentValue = given { AlignmentSchema.Horizontal.End }
        val userScrollEnabledValue = given { true }
        val reverseLayoutValue = given { false }

        val tiles: TileSchemaBuilderScope.() -> Unit = given { { SimpleText(id = "tiles", text = "tiles") } }

        val built = whenever {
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
        }

        then {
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
                built
            )
        }
    }

    @Test
    fun verticalPagerWithOnlyTheRequiredParametersTakesItsDefaults() = testCase {
        val tiles: TileSchemaBuilderScope.() -> Unit = given { { SimpleText(id = "tiles", text = "tiles") } }

        val result = whenever { single { VerticalPager(id = "t", tiles = tiles) } }

        then {
            assertEquals(VerticalPagerTileSchema(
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
                ), result)
        }
    }
}
