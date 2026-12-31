package dev.catbit.mosaic.core.data.schemas.tile.tiles.inputs

import dev.catbit.mosaic.core.data.schemas.color.ColorSchema
import dev.catbit.mosaic.core.data.schemas.tile.TileSchema
import dev.catbit.mosaic.core.data.schemas.tile.placement.AlignmentSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.AspectRatioSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.BackgroundSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.BlurEdgeTreatmentSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.BlurRadiusSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.BlurSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.BlurStopSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.BorderSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ClipSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ColorStopSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ElevationSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.FloatRangeSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.MarginSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.PaddingSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.RadiusSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ScaleSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ShadowSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ShapeSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.SizeSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.SliderColorsSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.StyleSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.TileModeSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.TranslateSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.WindowInsetsSchema
import dev.catbit.mosaic.core.test.Contract
import dev.catbit.mosaic.test.testCase
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.collections.immutable.persistentListOf
import kotlinx.serialization.PolymorphicSerializer

class RangeSliderTileSchemaContractTest {

    @Test
    fun rangeSliderTileSchemaTravelsWithEveryField() = testCase {
        val schema = given {
            RangeSliderTileSchema(
                id = "id",
                events = persistentListOf(Contract.event),
                style = StyleSchema(
                    size = SizeSchema(
                        width = SizeSchema.Behavior.Horizontal.Fill(
                            max = 2
                        ),
                        height = SizeSchema.Behavior.Vertical.Fill(
                            max = 3
                        )
                    ),
                    margin = MarginSchema(
                        top = 4,
                        end = 5,
                        bottom = 6,
                        start = 7
                    ),
                    padding = PaddingSchema(
                        top = 8,
                        end = 9,
                        bottom = 10,
                        start = 2
                    ),
                    background = BackgroundSchema.HorizontalGradient(
                        colorStops = persistentListOf(ColorStopSchema(
                            color = ColorSchema.Hex(
                                value = "value"
                            ),
                            stop = 0.125f
                        )),
                        startX = 4,
                        endX = 5,
                        tileMode = TileModeSchema.DECAL,
                        alpha = 0.5f
                    ),
                    border = BorderSchema(
                        color = ColorSchema.Hex(
                            value = "value"
                        ),
                        thickness = 7,
                        radius = RadiusSchema(
                            topStart = 8,
                            topEnd = 9,
                            bottomStart = 10,
                            bottomEnd = 2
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
                        x = 7,
                        y = 8
                    ),
                    shadow = ShadowSchema(
                        elevation = ElevationSchema.Dp(
                            value = 9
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
                                radius = 4
                            ))
                        ),
                        edgeTreatment = BlurEdgeTreatmentSchema.Rectangle
                    )
                ),
                searchableTerms = persistentListOf("searchableTerms"),
                visibility = TileSchema.Visibility.GONE,
                value = FloatRangeSchema(
                    start = 0.875f,
                    end = 0.125f
                ),
                valueRange = FloatRangeSchema(
                    start = 0.25f,
                    end = 0.375f
                ),
                steps = 9,
                enabled = true,
                colors = SliderColorsSchema(
                    thumbColor = ColorSchema.Hex(
                        value = "value"
                    ),
                    activeTrackColor = ColorSchema.Hex(
                        value = "value"
                    ),
                    activeTickColor = ColorSchema.Hex(
                        value = "value"
                    ),
                    inactiveTrackColor = ColorSchema.Hex(
                        value = "value"
                    ),
                    inactiveTickColor = ColorSchema.Hex(
                        value = "value"
                    ),
                    disabledThumbColor = ColorSchema.Hex(
                        value = "value"
                    ),
                    disabledActiveTrackColor = ColorSchema.Hex(
                        value = "value"
                    ),
                    disabledActiveTickColor = ColorSchema.Hex(
                        value = "value"
                    ),
                    disabledInactiveTrackColor = ColorSchema.Hex(
                        value = "value"
                    ),
                    disabledInactiveTickColor = ColorSchema.Hex(
                        value = "value"
                    )
                )
            )
        }

        val wire = whenever { Contract.roundTrip(PolymorphicSerializer(TileSchema::class), schema) }

        then {
            assertEquals(setOf("type", "id", "events", "style", "searchableTerms", "visibility", "value", "valueRange", "steps", "enabled", "colors"), wire.keys)
            assertEquals(schema, wire.decoded)
        }
    }

    @Test
    fun rangeSliderTileSchemaFillsTheFieldsAPayloadLeavesOut() = testCase {
        val payload = given { """{"type":"RangeSlider","id":"id","style":{"size":{"width":{"type":"fill","max":10},"height":{"type":"fill","max":2}},"margin":{"top":3,"end":4,"bottom":5,"start":6},"padding":{"top":7,"end":8,"bottom":9,"start":10},"background":{"type":"horizontal_gradient","colorStops":[{"color":{"type":"hex","value":"value"},"stop":0.125}],"startX":3,"endX":4,"tileMode":"DECAL","alpha":0.5},"border":{"color":{"type":"hex","value":"value"},"thickness":6,"radius":{"topStart":7,"topEnd":8,"bottomStart":9,"bottomEnd":10}},"clip":{"shape":{"type":"circle"}},"windowInsets":{"type":"caption_bar"},"align":{"type":"center_horizontally"},"matchParentSize":true,"alpha":0.375,"rotate":0.5,"scale":{"x":0.625,"y":0.75},"translate":{"x":6,"y":7},"shadow":{"elevation":{"type":"dp","value":8},"shape":{"type":"circle"},"clip":true,"ambientColor":{"type":"hex","value":"value"},"spotColor":{"type":"hex","value":"value"}},"aspectRatio":{"ratio":0.375,"matchHeightConstraintsFirst":true},"zIndex":0.5,"blur":{"radius":{"type":"horizontal_gradient","stops":[{"fraction":0.625,"radius":3}]},"edgeTreatment":{"type":"rectangle"}}},"visibility":"GONE","value":{"start":0.875,"end":0.125}}""" }

        val decoded = whenever { Contract.decode(PolymorphicSerializer(TileSchema::class), payload) }

        then {
            assertEquals(
                RangeSliderTileSchema(
                    id = "id",
                    events = null,
                    style = StyleSchema(
                        size = SizeSchema(
                            width = SizeSchema.Behavior.Horizontal.Fill(
                                max = 10
                            ),
                            height = SizeSchema.Behavior.Vertical.Fill(
                                max = 2
                            )
                        ),
                        margin = MarginSchema(
                            top = 3,
                            end = 4,
                            bottom = 5,
                            start = 6
                        ),
                        padding = PaddingSchema(
                            top = 7,
                            end = 8,
                            bottom = 9,
                            start = 10
                        ),
                        background = BackgroundSchema.HorizontalGradient(
                            colorStops = persistentListOf(ColorStopSchema(
                                color = ColorSchema.Hex(
                                    value = "value"
                                ),
                                stop = 0.125f
                            )),
                            startX = 3,
                            endX = 4,
                            tileMode = TileModeSchema.DECAL,
                            alpha = 0.5f
                        ),
                        border = BorderSchema(
                            color = ColorSchema.Hex(
                                value = "value"
                            ),
                            thickness = 6,
                            radius = RadiusSchema(
                                topStart = 7,
                                topEnd = 8,
                                bottomStart = 9,
                                bottomEnd = 10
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
                            x = 6,
                            y = 7
                        ),
                        shadow = ShadowSchema(
                            elevation = ElevationSchema.Dp(
                                value = 8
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
                                    radius = 3
                                ))
                            ),
                            edgeTreatment = BlurEdgeTreatmentSchema.Rectangle
                        )
                    ),
                    searchableTerms = null,
                    visibility = TileSchema.Visibility.GONE,
                    value = FloatRangeSchema(
                        start = 0.875f,
                        end = 0.125f
                    ),
                    valueRange = null,
                    steps = null,
                    enabled = null,
                    colors = null
                ),
                decoded
            )
        }
    }
}
