package dev.catbit.mosaic.server.builder.style

import dev.catbit.mosaic.core.data.schemas.color.ColorSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.AspectRatioSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ElevationSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ScaleSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ShadowSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ShapeSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.TranslateSchema
import dev.catbit.mosaic.test.testCase
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class StyleSchemaBuilderEffectsTest {

    private fun style(block: StyleSchemaBuilderScope.() -> Unit) = StyleSchemaBuilderScope().apply(block).buildStyle()

    @Test
    fun anUntouchedStyleHasNoOptionalFields() = testCase {
        val s = whenever { style { } }

        then { listOf(s.alpha, s.rotate, s.scale, s.translate, s.shadow, s.aspectRatio, s.zIndex).forEach { assertNull(it) } }
    }

    @Test
    fun eachSetterReachesTheSchema() = testCase {
        val s = whenever {
            style {
                alpha(0.5f)
                rotate(45f)
                scale(2f)
                translate(x = 20, y = 10)
                shadow(elevation(8), circleShape(), false, ColorSchema.Hex("#112233"), ColorSchema.Hex("#445566"))
                aspectRatio(1.5f, true)
                zIndex(3f)
            }
        }

        then {
            assertEquals(0.5f, s.alpha)
            assertEquals(45f, s.rotate)
            assertEquals(ScaleSchema(2f, null), s.scale)
            assertEquals(TranslateSchema(20, 10), s.translate)
            assertEquals(ShadowSchema(ElevationSchema.Dp(8), ShapeSchema.Circle, false, ColorSchema.Hex("#112233"), ColorSchema.Hex("#445566")), s.shadow)
            assertEquals(AspectRatioSchema(1.5f, true), s.aspectRatio)
            assertEquals(3f, s.zIndex)
        }
    }

    @Test
    fun theDefaultsOfTheSmallSetters() = testCase {
        val s = whenever { style { scale(2f, 0.5f); translate(); shadow(elevation(2)); aspectRatio(1f) } }

        then {
            assertEquals(ScaleSchema(2f, 0.5f), s.scale)
            assertEquals(TranslateSchema(0, 0), s.translate)
            assertNull(s.shadow?.shape)
            assertNull(s.shadow?.clip)
            assertNull(s.aspectRatio?.matchHeightConstraintsFirst)
        }
    }

    @Test
    fun theNewSettersLeaveTheRestOfTheStyleAlone() = testCase {
        val s = whenever { style { alpha(0.5f); matchParentSize() } }

        then {
            assertEquals(true, s.matchParentSize)
            assertNull(s.margin)
        }
    }

    @Test
    fun theLastCallWins() = testCase {
        val result = whenever { style { alpha(0.9f); alpha(0.2f) }.alpha }

        then { assertEquals(0.2f, result) }
    }
}
