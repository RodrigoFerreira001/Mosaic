package dev.catbit.mosaic.core.data.schemas.tile.style

import dev.catbit.mosaic.core.data.schemas.color.ColorSchema
import dev.catbit.mosaic.core.serialization.MosaicSerializer
import dev.catbit.mosaic.test.testCase
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.jsonObject
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull

class StyleEffectsSerializationTest {

    private val json = MosaicSerializer().json
    private val base = StyleSchema.default()
    private val newKeys = listOf("alpha", "rotate", "scale", "translate", "shadow", "aspectRatio", "zIndex")

    private fun roundTrip(style: StyleSchema) =
        json.decodeFromString(StyleSchema.serializer(), json.encodeToString(StyleSchema.serializer(), style))

    @Test
    fun anUntouchedStyleEncodesNoOptionalFields() = testCase {
        val encoded = whenever { json.encodeToString(StyleSchema.serializer(), base) }

        then { newKeys.forEach { assertFalse(encoded.contains("\"$it\""), "$it in $encoded") } }
    }

    @Test
    fun aStyleWithEveryFieldRoundTrips() = testCase {
        val style = given {
            base.copy(
                alpha = 0.5f, rotate = 45f, scale = ScaleSchema(2f, 0.5f), translate = TranslateSchema(20, 10),
                shadow = ShadowSchema(ElevationSchema.Dp(8), ShapeSchema.Circle, false, ColorSchema.Hex("#112233"), ColorSchema.Hex("#445566")),
                aspectRatio = AspectRatioSchema(1.5f, true), zIndex = 2f
            )
        }

        val result = whenever { roundTrip(style) }

        then { assertEquals(style, result) }
    }

    @Test
    fun theSmallSchemasKeepTheirDefaults() = testCase {
        val defaults = whenever {
            listOf(
                ScaleSchema(2f).y,
                json.decodeFromString(TranslateSchema.serializer(), "{}"),
                AspectRatioSchema(1f).matchHeightConstraintsFirst,
                ShadowSchema(ElevationSchema.Dp(1)).shape
            )
        }

        then { assertEquals(listOf(null, TranslateSchema(0, 0), null, null), defaults) }
    }

    @Test
    fun aStyleWithoutTheOptionalFieldsDecodesWithNone() = testCase {
        val written = given { json.parseToJsonElement(json.encodeToString(StyleSchema.serializer(), base)).jsonObject }

        val old = whenever { json.decodeFromJsonElement(StyleSchema.serializer(), JsonObject(written.filterKeys { it !in newKeys })) }

        then {
            assertNull(old.alpha)
            assertNull(old.rotate)
            assertNull(old.scale)
            assertNull(old.translate)
            assertNull(old.shadow)
            assertNull(old.aspectRatio)
            assertNull(old.zIndex)
        }
    }
}
