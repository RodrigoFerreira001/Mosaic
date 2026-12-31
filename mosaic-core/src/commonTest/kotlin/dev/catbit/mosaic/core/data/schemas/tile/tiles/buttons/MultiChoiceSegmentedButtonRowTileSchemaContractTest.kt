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

class MultiChoiceSegmentedButtonRowTileSchemaContractTest {

    @Test
    fun multiChoiceSegmentedButtonRowTileSchemaTravelsWithEveryField() = testCase {
        val schema = given {
            MultiChoiceSegmentedButtonRowTileSchema(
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
                            stop = 0.875f
                        )),
                        startX = 4,
                        endX = 5,
                        tileMode = TileModeSchema.DECAL,
                        alpha = 0.375f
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
                    alpha = 0.25f,
                    rotate = 0.375f,
                    scale = ScaleSchema(
                        x = 0.5f,
                        y = 0.625f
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
                        ratio = 0.25f,
                        matchHeightConstraintsFirst = true
                    ),
                    zIndex = 0.375f,
                    blur = BlurSchema(
                        radius = BlurRadiusSchema.HorizontalGradient(
                            stops = persistentListOf(BlurStopSchema(
                                fraction = 0.5f,
                                radius = 4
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
                        size = 5,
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
                        thickness = 6
                    ),
                    contentPadding = PaddingSchema(
                        top = 7,
                        end = 8,
                        bottom = 9,
                        start = 10
                    )
                )),
                checkedItemIds = persistentListOf("checkedItemIds"),
                space = 2
            )
        }

        val wire = whenever { Contract.roundTrip(PolymorphicSerializer(TileSchema::class), schema) }

        then {
            assertEquals(setOf("type", "id", "events", "style", "searchableTerms", "visibility", "items", "checkedItemIds", "space"), wire.keys)
            assertEquals(schema, wire.decoded)
        }
    }

    @Test
    fun multiChoiceSegmentedButtonRowTileSchemaFillsTheFieldsAPayloadLeavesOut() = testCase {
        val payload = given { """{"type":"MultiChoiceSegmentedButtonRow","id":"id","style":{"size":{"width":{"type":"fill","max":3},"height":{"type":"fill","max":4}},"margin":{"top":5,"end":6,"bottom":7,"start":8},"padding":{"top":9,"end":10,"bottom":2,"start":3},"background":{"type":"horizontal_gradient","colorStops":[{"color":{"type":"hex","value":"value"},"stop":0.25}],"startX":5,"endX":6,"tileMode":"DECAL","alpha":0.625},"border":{"color":{"type":"hex","value":"value"},"thickness":8,"radius":{"topStart":9,"topEnd":10,"bottomStart":2,"bottomEnd":3}},"clip":{"shape":{"type":"circle"}},"windowInsets":{"type":"caption_bar"},"align":{"type":"center_horizontally"},"matchParentSize":true,"alpha":0.5,"rotate":0.625,"scale":{"x":0.75,"y":0.875},"translate":{"x":8,"y":9},"shadow":{"elevation":{"type":"dp","value":10},"shape":{"type":"circle"},"clip":true,"ambientColor":{"type":"hex","value":"value"},"spotColor":{"type":"hex","value":"value"}},"aspectRatio":{"ratio":0.5,"matchHeightConstraintsFirst":true},"zIndex":0.625,"blur":{"radius":{"type":"horizontal_gradient","stops":[{"fraction":0.75,"radius":5}]},"edgeTreatment":{"type":"rectangle"}}},"visibility":"GONE","items":[{"id":"id","label":"label","icon":{"name":"name","color":{"type":"hex","value":"value"},"size":6,"style":"SHARP"},"enabled":true,"colors":{"activeContainerColor":{"type":"hex","value":"value"},"activeContentColor":{"type":"hex","value":"value"},"activeBorderColor":{"type":"hex","value":"value"},"inactiveContainerColor":{"type":"hex","value":"value"},"inactiveContentColor":{"type":"hex","value":"value"},"inactiveBorderColor":{"type":"hex","value":"value"},"disabledActiveContainerColor":{"type":"hex","value":"value"},"disabledActiveContentColor":{"type":"hex","value":"value"},"disabledActiveBorderColor":{"type":"hex","value":"value"},"disabledInactiveContainerColor":{"type":"hex","value":"value"},"disabledInactiveContentColor":{"type":"hex","value":"value"},"disabledInactiveBorderColor":{"type":"hex","value":"value"}},"border":{"color":{"type":"hex","value":"value"},"thickness":7},"contentPadding":{"top":8,"end":9,"bottom":10,"start":2}}]}""" }

        val decoded = whenever { Contract.decode(PolymorphicSerializer(TileSchema::class), payload) }

        then {
            assertEquals(
                MultiChoiceSegmentedButtonRowTileSchema(
                    id = "id",
                    events = null,
                    style = StyleSchema(
                        size = SizeSchema(
                            width = SizeSchema.Behavior.Horizontal.Fill(
                                max = 3
                            ),
                            height = SizeSchema.Behavior.Vertical.Fill(
                                max = 4
                            )
                        ),
                        margin = MarginSchema(
                            top = 5,
                            end = 6,
                            bottom = 7,
                            start = 8
                        ),
                        padding = PaddingSchema(
                            top = 9,
                            end = 10,
                            bottom = 2,
                            start = 3
                        ),
                        background = BackgroundSchema.HorizontalGradient(
                            colorStops = persistentListOf(ColorStopSchema(
                                color = ColorSchema.Hex(
                                    value = "value"
                                ),
                                stop = 0.25f
                            )),
                            startX = 5,
                            endX = 6,
                            tileMode = TileModeSchema.DECAL,
                            alpha = 0.625f
                        ),
                        border = BorderSchema(
                            color = ColorSchema.Hex(
                                value = "value"
                            ),
                            thickness = 8,
                            radius = RadiusSchema(
                                topStart = 9,
                                topEnd = 10,
                                bottomStart = 2,
                                bottomEnd = 3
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
                            x = 8,
                            y = 9
                        ),
                        shadow = ShadowSchema(
                            elevation = ElevationSchema.Dp(
                                value = 10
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
                                    radius = 5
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
                            size = 6,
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
                            thickness = 7
                        ),
                        contentPadding = PaddingSchema(
                            top = 8,
                            end = 9,
                            bottom = 10,
                            start = 2
                        )
                    )),
                    checkedItemIds = null,
                    space = null
                ),
                decoded
            )
        }
    }
}
