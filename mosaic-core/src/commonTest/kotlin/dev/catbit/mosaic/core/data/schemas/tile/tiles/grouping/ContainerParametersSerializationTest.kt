package dev.catbit.mosaic.core.data.schemas.tile.tiles.grouping

import dev.catbit.mosaic.core.data.schemas.tile.TileSchema
import dev.catbit.mosaic.core.data.schemas.tile.placement.AlignmentSchema
import dev.catbit.mosaic.core.data.schemas.tile.placement.ArrangementSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.PaddingSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.SizeSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.StyleSchema
import dev.catbit.mosaic.core.serialization.MosaicSerializer
import kotlinx.collections.immutable.persistentListOf
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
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

    private fun assertKeysAbsent(text: String, vararg keys: String) =
        keys.forEach { assertFalse(text.contains("\"$it\""), "$it in $text") }

    @Test
    fun untouchedTilesEncodeNoneOfTheNewKeys() {
        assertKeysAbsent(json.encodeToString(LazyColumnTileSchema.serializer(), lazyColumn()), "contentPadding", "reverseLayout", "userScrollEnabled")
        assertKeysAbsent(json.encodeToString(LazyRowTileSchema.serializer(), lazyRow()), "contentPadding", "reverseLayout", "userScrollEnabled")
        assertKeysAbsent(json.encodeToString(PagerTileSchema.serializer(), pager()), "verticalAlignment", "userScrollEnabled", "reverseLayout")
        assertKeysAbsent(json.encodeToString(FlowRowTileSchema.serializer(), flowRow()), "itemVerticalAlignment", "maxLines", "overflow")
    }

    @Test
    fun everyTileRoundTripsWithItsNewFields() {
        val lc = lazyColumn(padding, true, false)
        val lr = lazyRow(padding, true, false)
        val p = pager(AlignmentSchema.Vertical.Bottom, false, true)
        val f = flowRow(AlignmentSchema.Vertical.Center, 2, FlowRowTileSchema.FlowOverflowSchema.Visible)

        assertEquals(lc, json.decodeFromString(LazyColumnTileSchema.serializer(), json.encodeToString(LazyColumnTileSchema.serializer(), lc)))
        assertEquals(lr, json.decodeFromString(LazyRowTileSchema.serializer(), json.encodeToString(LazyRowTileSchema.serializer(), lr)))
        assertEquals(p, json.decodeFromString(PagerTileSchema.serializer(), json.encodeToString(PagerTileSchema.serializer(), p)))
        assertEquals(f, json.decodeFromString(FlowRowTileSchema.serializer(), json.encodeToString(FlowRowTileSchema.serializer(), f)))
    }

    @Test
    fun everyOverflowValueRoundTrips() {
        FlowRowTileSchema.FlowOverflowSchema.entries.forEach { overflow ->
            val tile = flowRow(overflow = overflow)

            assertEquals(overflow, json.decodeFromString(FlowRowTileSchema.serializer(), json.encodeToString(FlowRowTileSchema.serializer(), tile)).overflow)
        }
    }

    @Test
    fun payloadsWrittenBeforeTheFieldsStillDecode() {
        val common = """"tiles":[],"style":{"size":{"width":{"type":"wrap"},"height":{"type":"wrap"}}},"visibility":"VISIBLE""""

        val lc = json.decodeFromString(LazyColumnTileSchema.serializer(), """{"id":"a",$common,"arrangement":{"type":"Top"},"alignment":{"type":"start"}}""")
        val p = json.decodeFromString(PagerTileSchema.serializer(), """{"id":"b",$common}""")
        val f = json.decodeFromString(FlowRowTileSchema.serializer(), """{"id":"c",$common}""")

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
