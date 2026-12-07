package dev.catbit.mosaic.core.data.schemas.tile.tiles.app_bars

import dev.catbit.mosaic.core.data.schemas.color.ColorSchema
import dev.catbit.mosaic.core.data.schemas.icon.IconSchema
import dev.catbit.mosaic.core.data.schemas.tile.TileSchema
import dev.catbit.mosaic.core.data.schemas.tile.placement.AlignmentSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ElevationSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.PaddingSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.SizeSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.StyleSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.TopAppBarColorsSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.WindowInsetsSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.image.IconTileSchema
import dev.catbit.mosaic.core.serialization.MosaicSerializer
import kotlinx.collections.immutable.persistentListOf
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull

class AppBarTileSchemasSerializationTest {

    private val json = MosaicSerializer().json

    private val style = StyleSchema(
        size = SizeSchema(SizeSchema.Behavior.Horizontal.Wrap, SizeSchema.Behavior.Vertical.Wrap)
    )

    private fun icon(id: String) = IconTileSchema(
        id = id, events = null, style = style, searchableTerms = null,
        visibility = TileSchema.Visibility.VISIBLE, icon = IconSchema(name = "star")
    )

    private fun top(
        colors: TopAppBarColorsSchema? = null,
        containerInsets: WindowInsetsSchema? = null,
        expandedHeight: Int? = null,
        collapsedHeight: Int? = null,
        contentPadding: PaddingSchema? = null,
        subtitle: TileSchema? = null,
        titleHorizontalAlignment: AlignmentSchema.Horizontal? = null,
        scrollBehavior: TopAppBarTileSchema.TopAppBarScrollBehaviorSchema? = null
    ) = TopAppBarTileSchema(
        id = "top", events = null, style = style, searchableTerms = null,
        visibility = TileSchema.Visibility.VISIBLE, title = icon("title"),
        colors = colors, containerInsets = containerInsets, expandedHeight = expandedHeight,
        collapsedHeight = collapsedHeight, contentPadding = contentPadding, subtitle = subtitle,
        titleHorizontalAlignment = titleHorizontalAlignment, scrollBehavior = scrollBehavior
    )

    private fun bottom(
        containerColor: ColorSchema? = null,
        contentColor: ColorSchema? = null,
        tonalElevation: ElevationSchema? = null,
        contentPadding: PaddingSchema? = null,
        containerInsets: WindowInsetsSchema? = null
    ) = BottomAppBarTileSchema(
        id = "bottom", events = null, style = style, searchableTerms = null,
        visibility = TileSchema.Visibility.VISIBLE, actions = persistentListOf(icon("a")),
        containerColor = containerColor, contentColor = contentColor, tonalElevation = tonalElevation,
        contentPadding = contentPadding, containerInsets = containerInsets
    )

    private fun encode(t: TopAppBarTileSchema) = json.encodeToString(TopAppBarTileSchema.serializer(), t)
    private fun encode(t: BottomAppBarTileSchema) = json.encodeToString(BottomAppBarTileSchema.serializer(), t)

    @Test
    fun untouchedBarsEncodeNoneOfTheNewKeys() {
        listOf("colors", "containerInsets", "expandedHeight", "collapsedHeight", "contentPadding", "subtitle", "titleHorizontalAlignment", "scrollBehavior")
            .forEach { assertFalse(encode(top()).contains("\"$it\""), it) }
        listOf("containerColor", "contentColor", "tonalElevation", "contentPadding", "containerInsets")
            .forEach { assertFalse(encode(bottom()).contains("\"$it\""), it) }
    }

    @Test
    fun aTopBarWithEveryNewFieldRoundTrips() {
        val t = top(
            colors = TopAppBarColorsSchema(containerColor = ColorSchema.Hex("#112233")),
            containerInsets = WindowInsetsSchema.StatusBar,
            expandedHeight = 80, collapsedHeight = 56,
            contentPadding = PaddingSchema(top = 1, end = 2, bottom = 3, start = 4),
            subtitle = icon("sub"),
            titleHorizontalAlignment = AlignmentSchema.Horizontal.Center,
            scrollBehavior = TopAppBarTileSchema.TopAppBarScrollBehaviorSchema.EXIT_UNTIL_COLLAPSED
        )

        assertEquals(t, json.decodeFromString(TopAppBarTileSchema.serializer(), encode(t)))
    }

    @Test
    fun everyScrollBehaviorRoundTrips() {
        TopAppBarTileSchema.TopAppBarScrollBehaviorSchema.entries.forEach {
            val t = top(scrollBehavior = it)
            assertEquals(it, json.decodeFromString(TopAppBarTileSchema.serializer(), encode(t)).scrollBehavior)
        }
    }

    @Test
    fun aBottomBarWithEveryNewFieldRoundTrips() {
        val b = bottom(
            ColorSchema.Hex("#112233"), ColorSchema.Hex("#445566"), ElevationSchema.Dp(6),
            PaddingSchema(top = 1, end = 2, bottom = 3, start = 4), WindowInsetsSchema.NavigationBar
        )

        assertEquals(b, json.decodeFromString(BottomAppBarTileSchema.serializer(), encode(b)))
    }

    @Test
    fun barsWrittenBeforeTheFieldsStillDecode() {
        val common = """"style":{"size":{"width":{"type":"wrap"},"height":{"type":"wrap"}}},"visibility":"VISIBLE""""
        val title = """{"type":"Icon","id":"t",$common,"icon":{"name":"star"}}"""

        val t = json.decodeFromString(TopAppBarTileSchema.serializer(), """{"id":"a",$common,"title":$title}""")
        val b = json.decodeFromString(BottomAppBarTileSchema.serializer(), """{"id":"b",$common,"actions":[]}""")

        listOf(t.colors, t.containerInsets, t.expandedHeight, t.collapsedHeight, t.contentPadding, t.subtitle, t.titleHorizontalAlignment, t.scrollBehavior)
            .forEach { assertNull(it) }
        listOf(b.containerColor, b.contentColor, b.tonalElevation, b.contentPadding, b.containerInsets).forEach { assertNull(it) }
    }
}
