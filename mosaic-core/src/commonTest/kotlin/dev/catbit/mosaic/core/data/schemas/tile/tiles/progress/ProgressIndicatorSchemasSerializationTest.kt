package dev.catbit.mosaic.core.data.schemas.tile.tiles.progress

import dev.catbit.mosaic.core.data.schemas.color.ColorSchema
import dev.catbit.mosaic.core.data.schemas.tile.TileSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.SizeSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.StrokeCapSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.StyleSchema
import dev.catbit.mosaic.core.serialization.MosaicSerializer
import dev.catbit.mosaic.test.testCase
import kotlin.test.Test
import kotlin.test.assertEquals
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
    fun untouchedTilesEncodeNoneOfTheNewKeys() = testCase {
        val table = given {
            listOf<Pair<() -> String, List<String>>>(
                { enc(circular(false)) } to listOf("color", "trackColor", "strokeWidth", "strokeCap"),
                { enc(linear(false)) } to listOf("color", "trackColor", "strokeCap")
            )
        }

        forEachCase(table) { (encode, keys) ->
            val json = whenever { encode() }

            then { assertEquals(emptyList(), keys.filter { "\"$it\"" in json }, json) }
        }
    }

    @Test
    fun tilesWithEveryNewFieldRoundTrip() = testCase {
        val results = whenever {
            listOf(
                json.decodeFromString(CircularProgressIndicatorTileSchema.serializer(), enc(circular(true))),
                json.decodeFromString(LinearProgressIndicatorTileSchema.serializer(), enc(linear(true)))
            )
        }

        then { assertEquals(listOf(circular(true), linear(true)), results) }
    }

    @Test
    fun everyStrokeCapRoundTrips() = testCase {
        forEachCase(StrokeCapSchema.entries) { cap ->
            val t = given { linear(false).copy(strokeCap = cap) }

            val result = whenever { json.decodeFromString(LinearProgressIndicatorTileSchema.serializer(), enc(t)).strokeCap }

            then { assertEquals(cap, result, "$cap") }
        }
    }

    @Test
    fun tilesWithoutTheOptionalFieldsDecode() = testCase {
        val common = given { """"style":{"size":{"width":{"type":"wrap"},"height":{"type":"wrap"}}},"visibility":"VISIBLE"""" }
        val c = given { json.decodeFromString(CircularProgressIndicatorTileSchema.serializer(), """{"id":"c",$common,"progress":0.5}""") }

        val l = whenever { json.decodeFromString(LinearProgressIndicatorTileSchema.serializer(), """{"id":"l",$common}""") }

        then { listOf(c.color, c.trackColor, c.strokeWidth, c.strokeCap, l.color, l.trackColor, l.strokeCap).forEach { assertNull(it) } }
    }
}
