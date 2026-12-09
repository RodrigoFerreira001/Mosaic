package dev.catbit.mosaic.core.data.schemas.tile.style

import dev.catbit.mosaic.core.serialization.MosaicSerializer
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.jsonObject
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class BlurSerializationTest {

    private val json = MosaicSerializer().json
    private val base = StyleSchema.default()
    private val stops = listOf(BlurStopSchema(0f, 0), BlurStopSchema(1f, 16))

    private fun roundTrip(style: StyleSchema) =
        json.decodeFromString(StyleSchema.serializer(), json.encodeToString(StyleSchema.serializer(), style))

    @Test
    fun anUntouchedStyleEncodesNoBlur() {
        assertFalse(json.encodeToString(StyleSchema.serializer(), base).contains("\"blur\""))
    }

    @Test
    fun everyRadiusVariantRoundTrips() {
        listOf(
            BlurRadiusSchema.Uniform(8),
            BlurRadiusSchema.Uniform(12, 2),
            BlurRadiusSchema.VerticalGradient(stops),
            BlurRadiusSchema.HorizontalGradient(stops),
            BlurRadiusSchema.LinearGradient(stops, OffsetSchema(4, 6), OffsetSchema(100, 80)),
            BlurRadiusSchema.LinearGradient(stops),
            BlurRadiusSchema.RadialGradient(stops, OffsetSchema(40, 40), 60),
            BlurRadiusSchema.RadialGradient(stops)
        ).forEach { radius ->
            val style = base.copy(blur = BlurSchema(radius))

            assertEquals(style, roundTrip(style), radius.toString())
        }
    }

    @Test
    fun everyEdgeTreatmentRoundTrips() {
        listOf(
            null,
            BlurEdgeTreatmentSchema.Rectangle,
            BlurEdgeTreatmentSchema.Unbounded,
            BlurEdgeTreatmentSchema.Shape(ShapeSchema.Circle)
        ).forEach { edge ->
            val style = base.copy(blur = BlurSchema(BlurRadiusSchema.Uniform(4), edge))

            assertEquals(style, roundTrip(style), edge.toString())
        }
    }

    @Test
    fun theVariantsCarryTheirWireNames() {
        val encoded = json.encodeToString(
            StyleSchema.serializer(),
            base.copy(blur = BlurSchema(BlurRadiusSchema.VerticalGradient(stops), BlurEdgeTreatmentSchema.Unbounded))
        )

        assertTrue(encoded.contains("\"vertical_gradient\""), encoded)
        assertTrue(encoded.contains("\"unbounded\""), encoded)
    }

    @Test
    fun theSmallFieldsKeepTheirDefaults() {
        assertNull(BlurSchema(BlurRadiusSchema.Uniform(1)).edgeTreatment)
        assertNull(BlurRadiusSchema.Uniform(1).radiusY)
        assertNull(BlurRadiusSchema.LinearGradient(stops).end)
        assertEquals(OffsetSchema.Zero, BlurRadiusSchema.LinearGradient(stops).start)
        assertNull(BlurRadiusSchema.RadialGradient(stops).center)
        assertNull(BlurRadiusSchema.RadialGradient(stops).fallOffRadius)
    }

    @Test
    fun aStyleWrittenBeforeBlurDecodesWithNone() {
        val written = json.parseToJsonElement(json.encodeToString(StyleSchema.serializer(), base)).jsonObject
        val old = json.decodeFromJsonElement(StyleSchema.serializer(), JsonObject(written.filterKeys { it != "blur" }))

        assertNull(old.blur)
    }
}
