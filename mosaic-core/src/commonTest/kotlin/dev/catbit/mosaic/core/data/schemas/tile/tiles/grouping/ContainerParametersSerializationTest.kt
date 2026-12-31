package dev.catbit.mosaic.core.data.schemas.tile.tiles.grouping

import dev.catbit.mosaic.core.data.schemas.tile.TileSchema
import dev.catbit.mosaic.core.data.schemas.tile.placement.AlignmentSchema
import dev.catbit.mosaic.core.data.schemas.tile.placement.ArrangementSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.PaddingSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.SizeSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.StyleSchema
import dev.catbit.mosaic.core.serialization.MosaicSerializer
import dev.catbit.mosaic.test.testCase
import kotlinx.collections.immutable.persistentListOf
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class ContainerParametersSerializationTest {

    private val json = MosaicSerializer().json

    private val style = StyleSchema(
        size = SizeSchema(
            width = SizeSchema.Behavior.Horizontal.Wrap,
            height = SizeSchema.Behavior.Vertical.Wrap
        )
    )

    private val padding = PaddingSchema(top = 1, end = 2, bottom = 3, start = 4)

    private fun lazyColumn(
        contentPadding: PaddingSchema? = null,
        reverseLayout: Boolean? = null,
        userScrollEnabled: Boolean? = null
    ) = LazyColumnTileSchema(
        id = "lc", tiles = persistentListOf(), events = null, style = style, searchableTerms = null,
        filterChildrenByTerm = null, visibility = TileSchema.Visibility.VISIBLE,
        arrangement = ArrangementSchema.Vertical.Top, alignment = AlignmentSchema.Horizontal.Start,
        contentPadding = contentPadding, reverseLayout = reverseLayout, userScrollEnabled = userScrollEnabled
    )

    private fun lazyRow(
        contentPadding: PaddingSchema? = null,
        reverseLayout: Boolean? = null,
        userScrollEnabled: Boolean? = null
    ) = LazyRowTileSchema(
        id = "lr", tiles = persistentListOf(), events = null, style = style, searchableTerms = null,
        filterChildrenByTerm = null, visibility = TileSchema.Visibility.VISIBLE,
        arrangement = ArrangementSchema.Horizontal.Start, alignment = AlignmentSchema.Vertical.Top,
        contentPadding = contentPadding, reverseLayout = reverseLayout, userScrollEnabled = userScrollEnabled
    )

    private fun pager(
        verticalAlignment: AlignmentSchema.Vertical? = null,
        userScrollEnabled: Boolean? = null,
        reverseLayout: Boolean? = null
    ) = PagerTileSchema(
        id = "pager", tiles = persistentListOf(), events = null, style = style, searchableTerms = null,
        visibility = TileSchema.Visibility.VISIBLE,
        verticalAlignment = verticalAlignment, userScrollEnabled = userScrollEnabled, reverseLayout = reverseLayout
    )

    private fun flowRow(
        itemVerticalAlignment: AlignmentSchema.Vertical? = null,
        maxLines: Int? = null,
        overflow: FlowRowTileSchema.FlowOverflowSchema? = null
    ) = FlowRowTileSchema(
        id = "flow", tiles = persistentListOf(), events = null, style = style, searchableTerms = null,
        filterChildrenByTerm = null, visibility = TileSchema.Visibility.VISIBLE,
        itemVerticalAlignment = itemVerticalAlignment, maxLines = maxLines, overflow = overflow
    )

    @Test
    fun untouchedTilesEncodeNoneOfTheNewKeys() = testCase {
        val table = given {
            listOf<Pair<() -> String, List<String>>>(
                { json.encodeToString(LazyColumnTileSchema.serializer(), lazyColumn()) } to listOf("contentPadding", "reverseLayout", "userScrollEnabled"),
                { json.encodeToString(LazyRowTileSchema.serializer(), lazyRow()) } to listOf("contentPadding", "reverseLayout", "userScrollEnabled"),
                { json.encodeToString(PagerTileSchema.serializer(), pager()) } to listOf("verticalAlignment", "userScrollEnabled", "reverseLayout"),
                { json.encodeToString(FlowRowTileSchema.serializer(), flowRow()) } to listOf("itemVerticalAlignment", "maxLines", "overflow")
            )
        }

        forEachCase(table) { (encode, keys) ->
            val json = whenever { encode() }

            then { assertEquals(emptyList(), keys.filter { "\"$it\"" in json }, json) }
        }
    }

    @Test
    fun everyTileRoundTripsWithItsOptionalFields() = testCase {
        val lc = given { lazyColumn(padding, true, false) }
        val lr = given { lazyRow(padding, true, false) }
        val p = given { pager(AlignmentSchema.Vertical.Bottom, false, true) }

        val f = given { flowRow(AlignmentSchema.Vertical.Center, 2, FlowRowTileSchema.FlowOverflowSchema.Visible) }

        val results = whenever {
            listOf(
                json.decodeFromString(LazyColumnTileSchema.serializer(), json.encodeToString(LazyColumnTileSchema.serializer(), lc)),
                json.decodeFromString(LazyRowTileSchema.serializer(), json.encodeToString(LazyRowTileSchema.serializer(), lr)),
                json.decodeFromString(PagerTileSchema.serializer(), json.encodeToString(PagerTileSchema.serializer(), p)),
                json.decodeFromString(FlowRowTileSchema.serializer(), json.encodeToString(FlowRowTileSchema.serializer(), f))
            )
        }

        then { assertEquals(listOf(lc, lr, p, f), results) }
    }

    @Test
    fun everyOverflowValueRoundTrips() = testCase {
        forEachCase(FlowRowTileSchema.FlowOverflowSchema.entries) { overflow ->
            val tile = given { flowRow(overflow = overflow) }

            val result = whenever { json.decodeFromString(FlowRowTileSchema.serializer(), json.encodeToString(FlowRowTileSchema.serializer(), tile)).overflow }

            then { assertEquals(overflow, result, "$overflow") }
        }
    }

    @Test
    fun payloadsWithoutTheOptionalFieldsDecode() = testCase {
        val common = given { """"tiles":[],"style":{"size":{"width":{"type":"wrap"},"height":{"type":"wrap"}}},"visibility":"VISIBLE"""" }

        val lc = given {
            json.decodeFromString(LazyColumnTileSchema.serializer(), """{"id":"a",$common,"arrangement":{"type":"Top"},"alignment":{"type":"start"}}""")
        }

        val p = given { json.decodeFromString(PagerTileSchema.serializer(), """{"id":"b",$common}""") }

        val f = whenever { json.decodeFromString(FlowRowTileSchema.serializer(), """{"id":"c",$common}""") }

        then {
            assertNull(lc.contentPadding)
            assertNull(lc.reverseLayout)
            assertNull(lc.userScrollEnabled)
            assertNull(p.verticalAlignment)
            assertNull(p.userScrollEnabled)
            assertNull(p.reverseLayout)
            assertNull(f.itemVerticalAlignment)
            assertNull(f.maxLines)
            assertNull(f.overflow)
        }
    }
}
