package dev.catbit.mosaic.core.data.schemas.tile.tiles.divider

import dev.catbit.mosaic.core.data.schemas.color.ColorSchema
import dev.catbit.mosaic.core.data.schemas.tile.TileSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.StyleSchema
import dev.catbit.mosaic.core.serialization.MosaicSerializer
import dev.catbit.mosaic.test.testCase
import kotlinx.serialization.PolymorphicSerializer
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse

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
    fun eachDividerRoundTripsWithEveryField() = testCase {
        val h = given { horizontal(4, ColorSchema.Hex("#112233")) }

        val v = given { vertical(2, ColorSchema.Hex("#445566")) }

        val results = whenever { listOf(roundTrip(h), roundTrip(v)) }

        then { assertEquals(listOf(h, v), results) }
    }

    @Test
    fun anUntouchedDividerEncodesNeitherField() = testCase {
        forEachCase(listOf(horizontal(), vertical())) { divider ->
            val encoded = whenever { json.encodeToString(tileSerializer, divider) }

            then {
                assertFalse(encoded.contains("\"thickness\""), encoded)
                assertFalse(encoded.contains("\"color\""), encoded)
                assertEquals(divider, roundTrip(divider), "$divider")
            }
        }
    }

    @Test
    fun theTilesUseTheComposeNamesOnTheWire() = testCase {
        val results = whenever {
            listOf(
                json.encodeToString(tileSerializer, horizontal()).contains("\"HorizontalDivider\""),
                json.encodeToString(tileSerializer, vertical()).contains("\"VerticalDivider\"")
            )
        }

        then { assertEquals(listOf(true, true), results) }
    }
}
