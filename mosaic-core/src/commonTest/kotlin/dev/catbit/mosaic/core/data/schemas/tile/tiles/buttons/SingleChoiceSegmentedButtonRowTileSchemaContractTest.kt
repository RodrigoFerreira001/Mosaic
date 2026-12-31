package dev.catbit.mosaic.core.data.schemas.tile.tiles.buttons

import dev.catbit.mosaic.core.data.schemas.color.ColorSchema
import dev.catbit.mosaic.core.data.schemas.icon.IconSchema
import dev.catbit.mosaic.core.data.schemas.tile.TileSchema
import dev.catbit.mosaic.core.data.schemas.tile.placement.AlignmentSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.AspectRatioSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.BackgroundSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.BlurEdgeTreatmentSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.BlurRadiusSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.BlurSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.BlurStopSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.BorderSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.BorderStrokeSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ClipSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ColorStopSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ElevationSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.MarginSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.PaddingSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.RadiusSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ScaleSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.SegmentedButtonColorsSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ShadowSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ShapeSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.SizeSchema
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

class SingleChoiceSegmentedButtonRowTileSchemaContractTest {

    @Test
    fun singleChoiceSegmentedButtonRowTileSchemaTravelsWithEveryField() = testCase {
        val schema = given {
            SingleChoiceSegmentedButtonRowTileSchema(
                id = "id",
                events = persistentListOf(Contract.event),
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
                            stop = 0.25f
                        )),
                        startX = 2,
                        endX = 3,
                        tileMode = TileModeSchema.DECAL,
                        alpha = 0.625f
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
                    alpha = 0.5f,
                    rotate = 0.625f,
                    scale = ScaleSchema(
                        x = 0.75f,
                        y = 0.875f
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
                        ratio = 0.5f,
                        matchHeightConstraintsFirst = true
                    ),
                    zIndex = 0.625f,
                    blur = BlurSchema(
                        radius = BlurRadiusSchema.HorizontalGradient(
                            stops = persistentListOf(BlurStopSchema(
                                fraction = 0.75f,
                                radius = 2
                            ))
                        ),
                        edgeTreatment = BlurEdgeTreatmentSchema.Rectangle
                    )
                ),
                searchableTerms = persistentListOf("searchableTerms"),
                visibility = TileSchema.Visibility.GONE,
                items = persistentListOf(SegmentedButtonItemSchema(
                    id = "id",
                    label = "label",
                    icon = IconSchema(
                        name = "name",
                        color = ColorSchema.Hex(
                            value = "value"
                        ),
                        size = 3,
                        style = IconSchema.Style.SHARP
                    ),
                    enabled = true,
                    colors = SegmentedButtonColorsSchema(
                        activeContainerColor = ColorSchema.Hex(
                            value = "value"
                        ),
                        activeContentColor = ColorSchema.Hex(
                            value = "value"
                        ),
                        activeBorderColor = ColorSchema.Hex(
                            value = "value"
                        ),
                        inactiveContainerColor = ColorSchema.Hex(
                            value = "value"
                        ),
                        inactiveContentColor = ColorSchema.Hex(
                            value = "value"
                        ),
                        inactiveBorderColor = ColorSchema.Hex(
                            value = "value"
                        ),
                        disabledActiveContainerColor = ColorSchema.Hex(
                            value = "value"
                        ),
                        disabledActiveContentColor = ColorSchema.Hex(
                            value = "value"
                        ),
                        disabledActiveBorderColor = ColorSchema.Hex(
                            value = "value"
                        ),
                        disabledInactiveContainerColor = ColorSchema.Hex(
                            value = "value"
                        ),
                        disabledInactiveContentColor = ColorSchema.Hex(
                            value = "value"
                        ),
                        disabledInactiveBorderColor = ColorSchema.Hex(
                            value = "value"
                        )
                    ),
                    border = BorderStrokeSchema(
                        color = ColorSchema.Hex(
                            value = "value"
                        ),
                        thickness = 4
                    ),
                    contentPadding = PaddingSchema(
                        top = 5,
                        end = 6,
                        bottom = 7,
                        start = 8
                    )
                )),
                selectedItemId = "selectedItemId",
                space = 9
            )
        }

        val wire = whenever { Contract.roundTrip(PolymorphicSerializer(TileSchema::class), schema) }

        then {
            assertEquals(setOf("type", "id", "events", "style", "searchableTerms", "visibility", "items", "selectedItemId", "space"), wire.keys)
            assertEquals(schema, wire.decoded)
        }
    }

    @Test
    fun singleChoiceSegmentedButtonRowTileSchemaFillsTheFieldsAPayloadLeavesOut() = testCase {
        val payload = given { """{"type":"SingleChoiceSegmentedButtonRow","id":"id","style":{"size":{"width":{"type":"fill","max":10},"height":{"type":"fill","max":2}},"margin":{"top":3,"end":4,"bottom":5,"start":6},"padding":{"top":7,"end":8,"bottom":9,"start":10},"background":{"type":"horizontal_gradient","colorStops":[{"color":{"type":"hex","value":"value"},"stop":0.5}],"startX":3,"endX":4,"tileMode":"DECAL","alpha":0.875},"border":{"color":{"type":"hex","value":"value"},"thickness":6,"radius":{"topStart":7,"topEnd":8,"bottomStart":9,"bottomEnd":10}},"clip":{"shape":{"type":"circle"}},"windowInsets":{"type":"caption_bar"},"align":{"type":"center_horizontally"},"matchParentSize":true,"alpha":0.75,"rotate":0.875,"scale":{"x":0.125,"y":0.25},"translate":{"x":6,"y":7},"shadow":{"elevation":{"type":"dp","value":8},"shape":{"type":"circle"},"clip":true,"ambientColor":{"type":"hex","value":"value"},"spotColor":{"type":"hex","value":"value"}},"aspectRatio":{"ratio":0.75,"matchHeightConstraintsFirst":true},"zIndex":0.875,"blur":{"radius":{"type":"horizontal_gradient","stops":[{"fraction":0.125,"radius":3}]},"edgeTreatment":{"type":"rectangle"}}},"visibility":"GONE","items":[{"id":"id","label":"label","icon":{"name":"name","color":{"type":"hex","value":"value"},"size":4,"style":"SHARP"},"enabled":true,"colors":{"activeContainerColor":{"type":"hex","value":"value"},"activeContentColor":{"type":"hex","value":"value"},"activeBorderColor":{"type":"hex","value":"value"},"inactiveContainerColor":{"type":"hex","value":"value"},"inactiveContentColor":{"type":"hex","value":"value"},"inactiveBorderColor":{"type":"hex","value":"value"},"disabledActiveContainerColor":{"type":"hex","value":"value"},"disabledActiveContentColor":{"type":"hex","value":"value"},"disabledActiveBorderColor":{"type":"hex","value":"value"},"disabledInactiveContainerColor":{"type":"hex","value":"value"},"disabledInactiveContentColor":{"type":"hex","value":"value"},"disabledInactiveBorderColor":{"type":"hex","value":"value"}},"border":{"color":{"type":"hex","value":"value"},"thickness":5},"contentPadding":{"top":6,"end":7,"bottom":8,"start":9}}]}""" }

        val decoded = whenever { Contract.decode(PolymorphicSerializer(TileSchema::class), payload) }

        then {
            assertEquals(
                SingleChoiceSegmentedButtonRowTileSchema(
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
                                stop = 0.5f
                            )),
                            startX = 3,
                            endX = 4,
                            tileMode = TileModeSchema.DECAL,
                            alpha = 0.875f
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
                        alpha = 0.75f,
                        rotate = 0.875f,
                        scale = ScaleSchema(
                            x = 0.125f,
                            y = 0.25f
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
                            ratio = 0.75f,
                            matchHeightConstraintsFirst = true
                        ),
                        zIndex = 0.875f,
                        blur = BlurSchema(
                            radius = BlurRadiusSchema.HorizontalGradient(
                                stops = persistentListOf(BlurStopSchema(
                                    fraction = 0.125f,
                                    radius = 3
                                ))
                            ),
                            edgeTreatment = BlurEdgeTreatmentSchema.Rectangle
                        )
                    ),
                    searchableTerms = null,
                    visibility = TileSchema.Visibility.GONE,
                    items = persistentListOf(SegmentedButtonItemSchema(
                        id = "id",
                        label = "label",
                        icon = IconSchema(
                            name = "name",
                            color = ColorSchema.Hex(
                                value = "value"
                            ),
                            size = 4,
                            style = IconSchema.Style.SHARP
                        ),
                        enabled = true,
                        colors = SegmentedButtonColorsSchema(
                            activeContainerColor = ColorSchema.Hex(
                                value = "value"
                            ),
                            activeContentColor = ColorSchema.Hex(
                                value = "value"
                            ),
                            activeBorderColor = ColorSchema.Hex(
                                value = "value"
                            ),
                            inactiveContainerColor = ColorSchema.Hex(
                                value = "value"
                            ),
                            inactiveContentColor = ColorSchema.Hex(
                                value = "value"
                            ),
                            inactiveBorderColor = ColorSchema.Hex(
                                value = "value"
                            ),
                            disabledActiveContainerColor = ColorSchema.Hex(
                                value = "value"
                            ),
                            disabledActiveContentColor = ColorSchema.Hex(
                                value = "value"
                            ),
                            disabledActiveBorderColor = ColorSchema.Hex(
                                value = "value"
                            ),
                            disabledInactiveContainerColor = ColorSchema.Hex(
                                value = "value"
                            ),
                            disabledInactiveContentColor = ColorSchema.Hex(
                                value = "value"
                            ),
                            disabledInactiveBorderColor = ColorSchema.Hex(
                                value = "value"
                            )
                        ),
                        border = BorderStrokeSchema(
                            color = ColorSchema.Hex(
                                value = "value"
                            ),
                            thickness = 5
                        ),
                        contentPadding = PaddingSchema(
                            top = 6,
                            end = 7,
                            bottom = 8,
                            start = 9
                        )
                    )),
                    selectedItemId = null,
                    space = null
                ),
                decoded
            )
        }
    }
}
