package dev.catbit.mosaic.core.data.schemas.tile.style

import dev.catbit.mosaic.core.data.schemas.color.ColorSchema
import dev.catbit.mosaic.core.data.schemas.tile.placement.AlignmentSchema
import dev.catbit.mosaic.core.test.Contract
import dev.catbit.mosaic.test.testCase
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.collections.immutable.persistentListOf

class StyleSchemaContractTest {

    @Test
    fun styleSchemaTravelsWithEveryField() = testCase {
        val schema = given {
            StyleSchema(
                size = SizeSchema(
                    width = SizeSchema.Behavior.Horizontal.Fill(
                        max = 6
                    ),
                    height = SizeSchema.Behavior.Vertical.Fill(
                        max = 7
                    )
                ),
                margin = MarginSchema(
                    top = 8,
                    end = 9,
                    bottom = 10,
                    start = 2
                ),
                padding = PaddingSchema(
                    top = 3,
                    end = 4,
                    bottom = 5,
                    start = 6
                ),
                background = BackgroundSchema.HorizontalGradient(
                    colorStops = persistentListOf(ColorStopSchema(
                        color = ColorSchema.Hex(
                            value = "value"
                        ),
                        stop = 0.125f
                    )),
                    startX = 8,
                    endX = 9,
                    tileMode = TileModeSchema.DECAL,
                    alpha = 0.5f
                ),
                border = BorderSchema(
                    color = ColorSchema.Hex(
                        value = "value"
                    ),
                    thickness = 2,
                    radius = RadiusSchema(
                        topStart = 3,
                        topEnd = 4,
                        bottomStart = 5,
                        bottomEnd = 6
                    )
                ),
                clip = ClipSchema(
                    shape = ShapeSchema.Circle
                ),
                windowInsets = WindowInsetsSchema.CaptionBar,
                align = AlignmentSchema.Horizontal.Center,
                matchParentSize = true,
                alpha = 0.375f,
                rotate = 0.5f,
                scale = ScaleSchema(
                    x = 0.625f,
                    y = 0.75f
                ),
                translate = TranslateSchema(
                    x = 2,
                    y = 3
                ),
                shadow = ShadowSchema(
                    elevation = ElevationSchema.Dp(
                        value = 4
                    ),
                    shape = ShapeSchema.Circle,
                    clip = true,
                    ambientColor = ColorSchema.Hex(
                        value = "value"
                    ),
                    spotColor = ColorSchema.Hex(
                        value = "value"
                    )
                ),
                aspectRatio = AspectRatioSchema(
                    ratio = 0.375f,
                    matchHeightConstraintsFirst = true
                ),
                zIndex = 0.5f,
                blur = BlurSchema(
                    radius = BlurRadiusSchema.HorizontalGradient(
                        stops = persistentListOf(BlurStopSchema(
                            fraction = 0.625f,
                            radius = 8
                        ))
                    ),
                    edgeTreatment = BlurEdgeTreatmentSchema.Rectangle
                )
            )
        }

        val wire = whenever { Contract.roundTrip(StyleSchema.serializer(), schema) }

        then {
            assertEquals(setOf("size", "margin", "padding", "background", "border", "clip", "windowInsets", "align", "matchParentSize", "alpha", "rotate", "scale", "translate", "shadow", "aspectRatio", "zIndex", "blur"), wire.keys)
            assertEquals(schema, wire.decoded)
        }
    }

    @Test
    fun styleSchemaFillsTheFieldsAPayloadLeavesOut() = testCase {
        val payload = given { """{"size":{"width":{"type":"fill","max":9},"height":{"type":"fill","max":10}}}""" }

        val decoded = whenever { Contract.decode(StyleSchema.serializer(), payload) }

        then {
            assertEquals(
                StyleSchema(
                    size = SizeSchema(
                        width = SizeSchema.Behavior.Horizontal.Fill(
                            max = 9
                        ),
                        height = SizeSchema.Behavior.Vertical.Fill(
                            max = 10
                        )
                    ),
                    margin = null,
                    padding = null,
                    background = null,
                    border = null,
                    clip = null,
                    windowInsets = null,
                    align = null,
                    matchParentSize = null,
                    alpha = null,
                    rotate = null,
                    scale = null,
                    translate = null,
                    shadow = null,
                    aspectRatio = null,
                    zIndex = null,
                    blur = null
                ),
                decoded
            )
        }
    }
}
