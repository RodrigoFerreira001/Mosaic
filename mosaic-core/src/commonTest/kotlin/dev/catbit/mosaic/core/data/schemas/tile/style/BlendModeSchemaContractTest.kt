package dev.catbit.mosaic.core.data.schemas.tile.style

import dev.catbit.mosaic.core.test.Contract
import dev.catbit.mosaic.test.testCase
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.serialization.serializer

class BlendModeSchemaContractTest {

    @Test
    fun blendModeSchemaTravelsUnderItsWireNames() = testCase {
        val wire = whenever { Contract.enumWire(serializer<BlendModeSchema>(), BlendModeSchema.entries) }

        then {
            assertEquals(
                mapOf(
                    BlendModeSchema.CLEAR to "CLEAR",
                    BlendModeSchema.SRC to "SRC",
                    BlendModeSchema.DST to "DST",
                    BlendModeSchema.SRC_OVER to "SRC_OVER",
                    BlendModeSchema.DST_OVER to "DST_OVER",
                    BlendModeSchema.SRC_IN to "SRC_IN",
                    BlendModeSchema.DST_IN to "DST_IN",
                    BlendModeSchema.SRC_OUT to "SRC_OUT",
                    BlendModeSchema.DST_OUT to "DST_OUT",
                    BlendModeSchema.SRC_ATOP to "SRC_ATOP",
                    BlendModeSchema.DST_ATOP to "DST_ATOP",
                    BlendModeSchema.XOR to "XOR",
                    BlendModeSchema.PLUS to "PLUS",
                    BlendModeSchema.MODULATE to "MODULATE",
                    BlendModeSchema.SCREEN to "SCREEN",
                    BlendModeSchema.OVERLAY to "OVERLAY",
                    BlendModeSchema.DARKEN to "DARKEN",
                    BlendModeSchema.LIGHTEN to "LIGHTEN",
                    BlendModeSchema.COLOR_DODGE to "COLOR_DODGE",
                    BlendModeSchema.COLOR_BURN to "COLOR_BURN",
                    BlendModeSchema.HARDLIGHT to "HARDLIGHT",
                    BlendModeSchema.SOFTLIGHT to "SOFTLIGHT",
                    BlendModeSchema.DIFFERENCE to "DIFFERENCE",
                    BlendModeSchema.EXCLUSION to "EXCLUSION",
                    BlendModeSchema.MULTIPLY to "MULTIPLY",
                    BlendModeSchema.HUE to "HUE",
                    BlendModeSchema.SATURATION to "SATURATION",
                    BlendModeSchema.COLOR to "COLOR",
                    BlendModeSchema.LUMINOSITY to "LUMINOSITY"
                ),
                wire.names
            )
            assertEquals(BlendModeSchema.entries, wire.decoded)
        }
    }
}
