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
import dev.catbit.mosaic.core.data.schemas.tile.style.CheckboxColorsSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ClipSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ColorStopSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ElevationSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.MarginSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.PaddingSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.RadiusSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ScaleSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ShadowSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ShapeSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.SizeSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.StyleSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.TileModeSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ToggleableStateSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.TranslateSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.WindowInsetsSchema
import dev.catbit.mosaic.core.test.Contract
import dev.catbit.mosaic.test.testCase
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.collections.immutable.persistentListOf
import kotlinx.serialization.PolymorphicSerializer

class TriStateCheckboxTileSchemaContractTest {

    @Test
    fun triStateCheckboxTileSchemaTravelsWithEveryField() = testCase {
        val schema = given {
            TriStateCheckboxTileSchema(
                id = "id",
                events = persistentListOf(Contract.event),
                style = StyleSchema(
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
                            stop = 0.625f
                        )),
                        startX = 8,
                        endX = 9,
                        tileMode = TileModeSchema.DECAL,
                        alpha = 0.125f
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
                    alpha = 0.875f,
                    rotate = 0.125f,
                    scale = ScaleSchema(
                        x = 0.25f,
                        y = 0.375f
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
                        ratio = 0.875f,
                        matchHeightConstraintsFirst = true
                    ),
                    zIndex = 0.125f,
                    blur = BlurSchema(
                        radius = BlurRadiusSchema.HorizontalGradient(
                            stops = persistentListOf(BlurStopSchema(
                                fraction = 0.25f,
                                radius = 8
                            ))
                        ),
                        edgeTreatment = BlurEdgeTreatmentSchema.Rectangle
                    )
                ),
                searchableTerms = persistentListOf("searchableTerms"),
                visibility = TileSchema.Visibility.GONE,
                state = ToggleableStateSchema.INDETERMINATE,
                enabled = true,
                colors = CheckboxColorsSchema(
                    checkedCheckmarkColor = ColorSchema.Hex(
                        value = "value"
                    ),
                    uncheckedCheckmarkColor = ColorSchema.Hex(
                        value = "value"
                    ),
                    disabledCheckmarkColor = ColorSchema.Hex(
                        value = "value"
                    ),
                    checkedBoxColor = ColorSchema.Hex(
                        value = "value"
                    ),
                    uncheckedBoxColor = ColorSchema.Hex(
                        value = "value"
                    ),
                    disabledCheckedBoxColor = ColorSchema.Hex(
                        value = "value"
                    ),
                    disabledUncheckedBoxColor = ColorSchema.Hex(
                        value = "value"
                    ),
                    disabledIndeterminateBoxColor = ColorSchema.Hex(
                        value = "value"
                    ),
                    checkedBorderColor = ColorSchema.Hex(
                        value = "value"
                    ),
                    uncheckedBorderColor = ColorSchema.Hex(
                        value = "value"
                    ),
                    disabledBorderColor = ColorSchema.Hex(
                        value = "value"
                    ),
                    disabledUncheckedBorderColor = ColorSchema.Hex(
                        value = "value"
                    ),
                    disabledIndeterminateBorderColor = ColorSchema.Hex(
                        value = "value"
                    )
                )
            )
        }

        val wire = whenever { Contract.roundTrip(PolymorphicSerializer(TileSchema::class), schema) }

        then {
            assertEquals(setOf("type", "id", "events", "style", "searchableTerms", "visibility", "state", "enabled", "colors"), wire.keys)
            assertEquals(schema, wire.decoded)
        }
    }

    @Test
    fun triStateCheckboxTileSchemaFillsTheFieldsAPayloadLeavesOut() = testCase {
        val payload = given { """{"type":"TriStateCheckbox","id":"id","style":{"size":{"width":{"type":"fill","max":9},"height":{"type":"fill","max":10}},"margin":{"top":2,"end":3,"bottom":4,"start":5},"padding":{"top":6,"end":7,"bottom":8,"start":9},"background":{"type":"horizontal_gradient","colorStops":[{"color":{"type":"hex","value":"value"},"stop":0.875}],"startX":2,"endX":3,"tileMode":"DECAL","alpha":0.375},"border":{"color":{"type":"hex","value":"value"},"thickness":5,"radius":{"topStart":6,"topEnd":7,"bottomStart":8,"bottomEnd":9}},"clip":{"shape":{"type":"circle"}},"windowInsets":{"type":"caption_bar"},"align":{"type":"center_horizontally"},"matchParentSize":true,"alpha":0.25,"rotate":0.375,"scale":{"x":0.5,"y":0.625},"translate":{"x":5,"y":6},"shadow":{"elevation":{"type":"dp","value":7},"shape":{"type":"circle"},"clip":true,"ambientColor":{"type":"hex","value":"value"},"spotColor":{"type":"hex","value":"value"}},"aspectRatio":{"ratio":0.25,"matchHeightConstraintsFirst":true},"zIndex":0.375,"blur":{"radius":{"type":"horizontal_gradient","stops":[{"fraction":0.5,"radius":2}]},"edgeTreatment":{"type":"rectangle"}}},"visibility":"GONE","state":"indeterminate"}""" }

        val decoded = whenever { Contract.decode(PolymorphicSerializer(TileSchema::class), payload) }

        then {
            assertEquals(
                TriStateCheckboxTileSchema(
                    id = "id",
                    events = null,
                    style = StyleSchema(
                        size = SizeSchema(
                            width = SizeSchema.Behavior.Horizontal.Fill(
                                max = 9
                            ),
                            height = SizeSchema.Behavior.Vertical.Fill(
                                max = 10
                            )
                        ),
                        margin = MarginSchema(
                            top = 2,
                            end = 3,
                            bottom = 4,
                            start = 5
                        ),
                        padding = PaddingSchema(
                            top = 6,
                            end = 7,
                            bottom = 8,
                            start = 9
                        ),
                        background = BackgroundSchema.HorizontalGradient(
                            colorStops = persistentListOf(ColorStopSchema(
                                color = ColorSchema.Hex(
                                    value = "value"
                                ),
                                stop = 0.875f
                            )),
                            startX = 2,
                            endX = 3,
                            tileMode = TileModeSchema.DECAL,
                            alpha = 0.375f
                        ),
                        border = BorderSchema(
                            color = ColorSchema.Hex(
                                value = "value"
                            ),
                            thickness = 5,
                            radius = RadiusSchema(
                                topStart = 6,
                                topEnd = 7,
                                bottomStart = 8,
                                bottomEnd = 9
                            )
                        ),
                        clip = ClipSchema(
                            shape = ShapeSchema.Circle
                        ),
                        windowInsets = WindowInsetsSchema.CaptionBar,
                        align = AlignmentSchema.Horizontal.Center,
                        matchParentSize = true,
                        alpha = 0.25f,
                        rotate = 0.375f,
                        scale = ScaleSchema(
                            x = 0.5f,
                            y = 0.625f
                        ),
                        translate = TranslateSchema(
                            x = 5,
                            y = 6
                        ),
                        shadow = ShadowSchema(
                            elevation = ElevationSchema.Dp(
                                value = 7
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
                            ratio = 0.25f,
                            matchHeightConstraintsFirst = true
                        ),
                        zIndex = 0.375f,
                        blur = BlurSchema(
                            radius = BlurRadiusSchema.HorizontalGradient(
                                stops = persistentListOf(BlurStopSchema(
                                    fraction = 0.5f,
                                    radius = 2
                                ))
                            ),
                            edgeTreatment = BlurEdgeTreatmentSchema.Rectangle
                        )
                    ),
                    searchableTerms = null,
                    visibility = TileSchema.Visibility.GONE,
                    state = ToggleableStateSchema.INDETERMINATE,
                    enabled = null,
                    colors = null
                ),
                decoded
            )
        }
    }
}
