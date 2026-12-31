package dev.catbit.mosaic.core.data.schemas.tile.style

import dev.catbit.mosaic.core.serialization.MosaicSerializer
import dev.catbit.mosaic.test.testCase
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
    fun anUntouchedStyleEncodesNoBlur() = testCase {
        val result = whenever { json.encodeToString(StyleSchema.serializer(), base).contains("\"blur\"") }

        then { assertFalse(result) }
    }

    @Test
    fun everyRadiusVariantRoundTrips() = testCase {
        forEachCase(listOf(
            BlurRadiusSchema.Uniform(8),
            BlurRadiusSchema.Uniform(12, 2),
            BlurRadiusSchema.VerticalGradient(stops),
            BlurRadiusSchema.HorizontalGradient(stops),
            BlurRadiusSchema.LinearGradient(stops, OffsetSchema(4, 6), OffsetSchema(100, 80)),
            BlurRadiusSchema.LinearGradient(stops),
            BlurRadiusSchema.RadialGradient(stops, OffsetSchema(40, 40), 60),
            BlurRadiusSchema.RadialGradient(stops)
        )) { radius ->
            val style = given { base.copy(blur = BlurSchema(radius)) }

            val result = whenever { roundTrip(style) }

            then { assertEquals(style, result, radius.toString()) }
        }
    }

    @Test
    fun everyEdgeTreatmentRoundTrips() = testCase {
        forEachCase(listOf(
            null,
            BlurEdgeTreatmentSchema.Rectangle,
            BlurEdgeTreatmentSchema.Unbounded,
            BlurEdgeTreatmentSchema.Shape(ShapeSchema.Circle)
        )) { edge ->
            val style = given { base.copy(blur = BlurSchema(BlurRadiusSchema.Uniform(4), edge)) }

            val result = whenever { roundTrip(style) }

            then { assertEquals(style, result, edge.toString()) }
        }
    }

    @Test
    fun theVariantsCarryTheirWireNames() = testCase {
        val encoded = whenever {
            json.encodeToString(
                StyleSchema.serializer(),
                base.copy(blur = BlurSchema(BlurRadiusSchema.VerticalGradient(stops), BlurEdgeTreatmentSchema.Unbounded))
            )
        }

        then {
            assertTrue(encoded.contains("\"vertical_gradient\""), encoded)
            assertTrue(encoded.contains("\"unbounded\""), encoded)
        }
    }

    @Test
    fun theSmallFieldsKeepTheirDefaults() = testCase {
        val defaults = whenever {
            mapOf(
                "edgeTreatment" to BlurSchema(BlurRadiusSchema.Uniform(1)).edgeTreatment,
                "radiusY" to BlurRadiusSchema.Uniform(1).radiusY,
                "start of a line" to BlurRadiusSchema.LinearGradient(stops).start,
                "end of a line" to BlurRadiusSchema.LinearGradient(stops).end,
                "center" to BlurRadiusSchema.RadialGradient(stops).center,
                "fallOffRadius" to BlurRadiusSchema.RadialGradient(stops).fallOffRadius
            )
        }

        then {
            assertEquals(
                mapOf(
                    "edgeTreatment" to null, "radiusY" to null, "start of a line" to OffsetSchema.Zero,
                    "end of a line" to null, "center" to null, "fallOffRadius" to null
                ),
                defaults
            )
        }
    }

    @Test
    fun aStyleWrittenBeforeBlurDecodesWithNone() = testCase {
        val written = given { json.parseToJsonElement(json.encodeToString(StyleSchema.serializer(), base)).jsonObject }

        val old = whenever { json.decodeFromJsonElement(StyleSchema.serializer(), JsonObject(written.filterKeys { it != "blur" })) }

        then { assertNull(old.blur) }
    }
}
