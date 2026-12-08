package dev.catbit.mosaic.core.data.schemas.tile.tiles.divider

import dev.catbit.mosaic.core.data.schemas.color.ColorSchema
import dev.catbit.mosaic.core.data.schemas.tile.TileSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.StyleSchema
import dev.catbit.mosaic.core.serialization.MosaicSerializer
import kotlinx.serialization.PolymorphicSerializer
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class DividerTilesSerializationTest {

    private val json = MosaicSerializer().json
    private val tileSerializer = PolymorphicSerializer(TileSchema::class)

    private fun horizontal(thickness: Int? = null, color: ColorSchema? = null) = HorizontalDividerTileSchema(
        id = "h", events = null, style = StyleSchema.default(), searchableTerms = null,
        visibility = TileSchema.Visibility.VISIBLE, thickness = thickness, color = color
    )

    private fun vertical(thickness: Int? = null, color: ColorSchema? = null) = VerticalDividerTileSchema(
        id = "v", events = null, style = StyleSchema.default(), searchableTerms = null,
        visibility = TileSchema.Visibility.VISIBLE, thickness = thickness, color = color
    )

    private fun roundTrip(tile: TileSchema) =
        json.decodeFromString(tileSerializer, json.encodeToString(tileSerializer, tile))

    @Test
    fun eachDividerRoundTripsWithEveryField() {
        val h = horizontal(4, ColorSchema.Hex("#112233"))
        val v = vertical(2, ColorSchema.Hex("#445566"))

        assertEquals(h, roundTrip(h))
        assertEquals(v, roundTrip(v))
    }

    @Test
    fun anUntouchedDividerEncodesNeitherField() {
        listOf(horizontal(), vertical()).forEach {
            val encoded = json.encodeToString(tileSerializer, it)
            assertFalse(encoded.contains("\"thickness\""), encoded)
            assertFalse(encoded.contains("\"color\""), encoded)
            assertEquals(it, roundTrip(it))
        }
    }

    @Test
    fun theTilesUseTheComposeNamesOnTheWire() {
        assertTrue(json.encodeToString(tileSerializer, horizontal()).contains("\"HorizontalDivider\""))
        assertTrue(json.encodeToString(tileSerializer, vertical()).contains("\"VerticalDivider\""))
    }
}
