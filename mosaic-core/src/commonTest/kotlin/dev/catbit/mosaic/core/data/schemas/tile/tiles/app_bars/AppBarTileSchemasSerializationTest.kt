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
import dev.catbit.mosaic.test.testCase
import kotlinx.collections.immutable.persistentListOf
import kotlin.test.Test
import kotlin.test.assertEquals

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
    fun untouchedBarsEncodeNoneOfTheNewKeys() = testCase {
        val table = given {
            listOf<Pair<() -> String, List<String>>>(
                { encode(top()) } to listOf("colors", "containerInsets", "expandedHeight", "collapsedHeight", "contentPadding", "subtitle", "titleHorizontalAlignment", "scrollBehavior"),
                { encode(bottom()) } to listOf("containerColor", "contentColor", "tonalElevation", "contentPadding", "containerInsets")
            )
        }

        forEachCase(table) { (encode, keys) ->
            val json = whenever { encode() }

            then { assertEquals(emptyList(), keys.filter { "\"$it\"" in json }, json) }
        }
    }

    @Test
    fun aTopBarWithEveryNewFieldRoundTrips() = testCase {
        val t = given {
            top(
                colors = TopAppBarColorsSchema(containerColor = ColorSchema.Hex("#112233")),
                containerInsets = WindowInsetsSchema.StatusBar,
                expandedHeight = 80, collapsedHeight = 56,
                contentPadding = PaddingSchema(top = 1, end = 2, bottom = 3, start = 4),
                subtitle = icon("sub"),
                titleHorizontalAlignment = AlignmentSchema.Horizontal.Center,
                scrollBehavior = TopAppBarTileSchema.TopAppBarScrollBehaviorSchema.EXIT_UNTIL_COLLAPSED
            )
        }

        val result = whenever { json.decodeFromString(TopAppBarTileSchema.serializer(), encode(t)) }

        then { assertEquals(t, result) }
    }

    @Test
    fun everyScrollBehaviorRoundTrips() = testCase {
        forEachCase(TopAppBarTileSchema.TopAppBarScrollBehaviorSchema.entries) { behavior ->
            val t = given { top(scrollBehavior = behavior) }

            val result = whenever { json.decodeFromString(TopAppBarTileSchema.serializer(), encode(t)).scrollBehavior }

            then { assertEquals(behavior, result, "$behavior") }
        }
    }

    @Test
    fun aBottomBarWithEveryNewFieldRoundTrips() = testCase {
        val b = given {
            bottom(
                ColorSchema.Hex("#112233"), ColorSchema.Hex("#445566"), ElevationSchema.Dp(6),
                PaddingSchema(top = 1, end = 2, bottom = 3, start = 4), WindowInsetsSchema.NavigationBar
            )
        }

        val result = whenever { json.decodeFromString(BottomAppBarTileSchema.serializer(), encode(b)) }

        then { assertEquals(b, result) }
    }

    @Test
    fun barsWithoutTheOptionalFieldsDecode() = testCase {
        val common = given { """"style":{"size":{"width":{"type":"wrap"},"height":{"type":"wrap"}}},"visibility":"VISIBLE"""" }
        val title = given { """{"type":"Icon","id":"t",$common,"icon":{"name":"star"}}""" }

        val (t, b) = whenever {
            Pair(
                json.decodeFromString(TopAppBarTileSchema.serializer(), """{"id":"a",$common,"title":$title}"""),
                json.decodeFromString(BottomAppBarTileSchema.serializer(), """{"id":"b",$common,"actions":[]}""")
            )
        }

        then {
            val optional = listOf(
                t.colors, t.containerInsets, t.expandedHeight, t.collapsedHeight, t.contentPadding, t.subtitle,
                t.titleHorizontalAlignment, t.scrollBehavior, b.containerColor, b.contentColor, b.tonalElevation, b.contentPadding,
                b.containerInsets
            )
            assertEquals(List(13) { null }, optional)
        }
    }
}
