package dev.catbit.mosaic.core.data.schemas.tile.tiles.grouping

import dev.catbit.mosaic.core.data.schemas.color.ColorSchema
import dev.catbit.mosaic.core.data.schemas.tile.TileSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.BorderStrokeSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ElevationSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ShapeSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.StyleSchema
import dev.catbit.mosaic.core.serialization.MosaicSerializer
import kotlinx.collections.immutable.persistentListOf
import kotlinx.serialization.PolymorphicSerializer
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class SurfaceTileSerializationTest {

    private val json = MosaicSerializer().json
    private val tileSerializer = PolymorphicSerializer(TileSchema::class)
    private val optionalKeys = listOf(
        "shape", "color", "contentColor", "tonalElevation", "shadowElevation", "border", "enabled", "selected", "checked"
    )

    private fun surface(
        shape: ShapeSchema? = null,
        color: ColorSchema? = null,
        contentColor: ColorSchema? = null,
        tonalElevation: ElevationSchema? = null,
        shadowElevation: ElevationSchema? = null,
        border: BorderStrokeSchema? = null,
        enabled: Boolean? = null,
        selected: Boolean? = null,
        checked: Boolean? = null
    ) = SurfaceTileSchema(
        id = "s", tiles = persistentListOf(), events = null, style = StyleSchema.default(), searchableTerms = null,
        visibility = TileSchema.Visibility.VISIBLE, shape = shape, color = color, contentColor = contentColor,
        tonalElevation = tonalElevation, shadowElevation = shadowElevation, border = border, enabled = enabled,
        selected = selected, checked = checked
    )

    private fun roundTrip(tile: TileSchema) =
        json.decodeFromString(tileSerializer, json.encodeToString(tileSerializer, tile))

    @Test
    fun aSurfaceWithEveryFieldRoundTrips() {
        val tile = surface(
            shape = ShapeSchema.Circle, color = ColorSchema.Hex("#112233"), contentColor = ColorSchema.Hex("#445566"),
            tonalElevation = ElevationSchema.Dp(2), shadowElevation = ElevationSchema.Dp(8),
            border = BorderStrokeSchema(ColorSchema.Hex("#FF0000"), 2), enabled = false, selected = true, checked = false
        )

        assertEquals(tile, roundTrip(tile))
    }

    @Test
    fun anUntouchedSurfaceEncodesNoneOfTheOptionalFields() {
        val encoded = json.encodeToString(tileSerializer, surface())

        optionalKeys.forEach { assertFalse(encoded.contains("\"$it\""), "$it in $encoded") }
        assertEquals(surface(), roundTrip(surface()))
    }

    @Test
    fun theTileUsesTheComposeNameOnTheWire() {
        assertTrue(json.encodeToString(tileSerializer, surface()).contains("\"Surface\""))
    }
}
