package dev.catbit.mosaic.core.data.schemas.tile.tiles.progress

import dev.catbit.mosaic.core.data.schemas.color.ColorSchema
import dev.catbit.mosaic.core.data.schemas.tile.TileSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.SizeSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.StrokeCapSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.StyleSchema
import dev.catbit.mosaic.core.serialization.MosaicSerializer
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull

class ProgressIndicatorSchemasSerializationTest {

    private val json = MosaicSerializer().json

    private val style = StyleSchema(
        size = SizeSchema(SizeSchema.Behavior.Horizontal.Wrap, SizeSchema.Behavior.Vertical.Wrap)
    )

    private fun circular(full: Boolean) = CircularProgressIndicatorTileSchema(
        id = "c", events = null, style = style, searchableTerms = null,
        visibility = TileSchema.Visibility.VISIBLE, progress = 0.4f,
        color = ColorSchema.Hex("#FF0000").takeIf { full },
        trackColor = ColorSchema.Hex("#00FF00").takeIf { full },
        strokeWidth = 8.takeIf { full },
        strokeCap = StrokeCapSchema.SQUARE.takeIf { full }
    )

    private fun linear(full: Boolean) = LinearProgressIndicatorTileSchema(
        id = "l", events = null, style = style, searchableTerms = null,
        visibility = TileSchema.Visibility.VISIBLE,
        color = ColorSchema.Hex("#FF0000").takeIf { full },
        trackColor = ColorSchema.Hex("#00FF00").takeIf { full },
        strokeCap = StrokeCapSchema.BUTT.takeIf { full }
    )

    private fun enc(t: CircularProgressIndicatorTileSchema) = json.encodeToString(CircularProgressIndicatorTileSchema.serializer(), t)
    private fun enc(t: LinearProgressIndicatorTileSchema) = json.encodeToString(LinearProgressIndicatorTileSchema.serializer(), t)

    @Test
    fun untouchedTilesEncodeNoneOfTheNewKeys() {
        listOf("color", "trackColor", "strokeWidth", "strokeCap").forEach { assertFalse(enc(circular(false)).contains("\"$it\""), it) }
        listOf("color", "trackColor", "strokeCap").forEach { assertFalse(enc(linear(false)).contains("\"$it\""), it) }
    }

    @Test
    fun tilesWithEveryNewFieldRoundTrip() {
        assertEquals(circular(true), json.decodeFromString(CircularProgressIndicatorTileSchema.serializer(), enc(circular(true))))
        assertEquals(linear(true), json.decodeFromString(LinearProgressIndicatorTileSchema.serializer(), enc(linear(true))))
    }

    @Test
    fun everyStrokeCapRoundTrips() {
        StrokeCapSchema.entries.forEach {
            val t = linear(false).copy(strokeCap = it)
            assertEquals(it, json.decodeFromString(LinearProgressIndicatorTileSchema.serializer(), enc(t)).strokeCap)
        }
    }

    @Test
    fun tilesWrittenBeforeTheFieldsStillDecode() {
        val common = """"style":{"size":{"width":{"type":"wrap"},"height":{"type":"wrap"}}},"visibility":"VISIBLE""""

        val c = json.decodeFromString(CircularProgressIndicatorTileSchema.serializer(), """{"id":"c",$common,"progress":0.5}""")
        val l = json.decodeFromString(LinearProgressIndicatorTileSchema.serializer(), """{"id":"l",$common}""")

        listOf(c.color, c.trackColor, c.strokeWidth, c.strokeCap, l.color, l.trackColor, l.strokeCap).forEach { assertNull(it) }
    }
}
