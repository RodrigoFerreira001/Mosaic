package dev.catbit.mosaic.core.data.schemas.tile.style

import dev.catbit.mosaic.core.data.schemas.color.ColorSchema
import dev.catbit.mosaic.core.serialization.MosaicSerializer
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
    fun anUntouchedStyleEncodesNoneOfTheNewFields() {
        val encoded = json.encodeToString(StyleSchema.serializer(), base)

        newKeys.forEach { assertFalse(encoded.contains("\"$it\""), "$it in $encoded") }
    }

    @Test
    fun aStyleWithEveryFieldRoundTrips() {
        val style = base.copy(
            alpha = 0.5f, rotate = 45f, scale = ScaleSchema(2f, 0.5f), translate = TranslateSchema(20, 10),
            shadow = ShadowSchema(ElevationSchema.Dp(8), ShapeSchema.Circle, false, ColorSchema.Hex("#112233"), ColorSchema.Hex("#445566")),
            aspectRatio = AspectRatioSchema(1.5f, true), zIndex = 2f
        )

        assertEquals(style, roundTrip(style))
    }

    @Test
    fun theSmallSchemasKeepTheirDefaults() {
        assertNull(ScaleSchema(2f).y)
        assertEquals(TranslateSchema(0, 0), json.decodeFromString(TranslateSchema.serializer(), "{}"))
        assertNull(AspectRatioSchema(1f).matchHeightConstraintsFirst)
        assertNull(ShadowSchema(ElevationSchema.Dp(1)).shape)
    }

    @Test
    fun aStyleWrittenBeforeTheFieldsDecodesWithNone() {
        val written = json.parseToJsonElement(json.encodeToString(StyleSchema.serializer(), base)).jsonObject
        val old = json.decodeFromJsonElement(StyleSchema.serializer(), JsonObject(written.filterKeys { it !in newKeys }))

        assertNull(old.alpha); assertNull(old.rotate); assertNull(old.scale); assertNull(old.translate)
        assertNull(old.shadow); assertNull(old.aspectRatio); assertNull(old.zIndex)
    }
}
