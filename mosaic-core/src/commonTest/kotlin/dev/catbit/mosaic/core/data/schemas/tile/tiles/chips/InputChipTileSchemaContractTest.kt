package dev.catbit.mosaic.core.data.schemas.tile.tiles.chips

import dev.catbit.mosaic.core.data.schemas.color.ColorSchema
import dev.catbit.mosaic.core.data.schemas.icon.IconSchema
import dev.catbit.mosaic.core.data.schemas.tile.TileSchema
import dev.catbit.mosaic.core.data.schemas.tile.placement.AlignmentSchema
import dev.catbit.mosaic.core.data.schemas.tile.placement.ArrangementSchema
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
import dev.catbit.mosaic.core.data.schemas.tile.style.InputChipColorsSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.MarginSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.PaddingSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.RadiusSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ScaleSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.SelectableChipElevationSchema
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

class InputChipTileSchemaContractTest {

    @Test
    fun inputChipTileSchemaTravelsWithEveryField() = testCase {
        val schema = given {
            InputChipTileSchema(
                id = "id",
                events = persistentListOf(Contract.event),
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
                            stop = 0.75f
                        )),
                        startX = 5,
                        endX = 6,
                        tileMode = TileModeSchema.DECAL,
                        alpha = 0.25f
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
                    alpha = 0.125f,
                    rotate = 0.25f,
                    scale = ScaleSchema(
                        x = 0.375f,
                        y = 0.5f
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
                        ratio = 0.125f,
                        matchHeightConstraintsFirst = true
                    ),
                    zIndex = 0.25f,
                    blur = BlurSchema(
                        radius = BlurRadiusSchema.HorizontalGradient(
                            stops = persistentListOf(BlurStopSchema(
                                fraction = 0.375f,
                                radius = 5
                            ))
                        ),
                        edgeTreatment = BlurEdgeTreatmentSchema.Rectangle
                    )
                ),
                searchableTerms = persistentListOf("searchableTerms"),
                visibility = TileSchema.Visibility.GONE,
                text = "text",
                selected = true,
                leadingIcon = IconSchema(
                    name = "name",
                    color = ColorSchema.Hex(
                        value = "value"
                    ),
                    size = 6,
                    style = IconSchema.Style.SHARP
                ),
                trailingIcon = IconSchema(
                    name = "name",
                    color = ColorSchema.Hex(
                        value = "value"
                    ),
                    size = 7,
                    style = IconSchema.Style.SHARP
                ),
                enabled = true,
                shape = ShapeSchema.Circle,
                colors = InputChipColorsSchema(
                    containerColor = ColorSchema.Hex(
                        value = "value"
                    ),
                    labelColor = ColorSchema.Hex(
                        value = "value"
                    ),
                    leadingIconColor = ColorSchema.Hex(
                        value = "value"
                    ),
                    trailingIconColor = ColorSchema.Hex(
                        value = "value"
                    ),
                    disabledContainerColor = ColorSchema.Hex(
                        value = "value"
                    ),
                    disabledLabelColor = ColorSchema.Hex(
                        value = "value"
                    ),
                    disabledLeadingIconColor = ColorSchema.Hex(
                        value = "value"
                    ),
                    disabledTrailingIconColor = ColorSchema.Hex(
                        value = "value"
                    ),
                    selectedContainerColor = ColorSchema.Hex(
                        value = "value"
                    ),
                    disabledSelectedContainerColor = ColorSchema.Hex(
                        value = "value"
                    ),
                    selectedLabelColor = ColorSchema.Hex(
                        value = "value"
                    ),
                    selectedLeadingIconColor = ColorSchema.Hex(
                        value = "value"
                    ),
                    selectedTrailingIconColor = ColorSchema.Hex(
                        value = "value"
                    )
                ),
                elevation = SelectableChipElevationSchema(
                    elevation = ElevationSchema.Dp(
                        value = 8
                    ),
                    pressedElevation = ElevationSchema.Dp(
                        value = 9
                    ),
                    focusedElevation = ElevationSchema.Dp(
                        value = 10
                    ),
                    hoveredElevation = ElevationSchema.Dp(
                        value = 2
                    ),
                    draggedElevation = ElevationSchema.Dp(
                        value = 3
                    ),
                    disabledElevation = ElevationSchema.Dp(
                        value = 4
                    )
                ),
                border = BorderStrokeSchema(
                    color = ColorSchema.Hex(
                        value = "value"
                    ),
                    thickness = 5
                ),
                horizontalArrangement = ArrangementSchema.Horizontal.End,
                contentPadding = PaddingSchema(
                    top = 6,
                    end = 7,
                    bottom = 8,
                    start = 9
                ),
                avatar = Contract.tile
            )
        }

        val wire = whenever { Contract.roundTrip(PolymorphicSerializer(TileSchema::class), schema) }

        then {
            assertEquals(setOf("type", "id", "events", "style", "searchableTerms", "visibility", "text", "selected", "leadingIcon", "trailingIcon", "enabled", "shape", "colors", "elevation", "border", "horizontalArrangement", "contentPadding", "avatar"), wire.keys)
            assertEquals(schema, wire.decoded)
        }
    }

    @Test
    fun inputChipTileSchemaFillsTheFieldsAPayloadLeavesOut() = testCase {
        val payload = given { """{"type":"InputChip","id":"id","style":{"size":{"width":{"type":"fill","max":10},"height":{"type":"fill","max":2}},"margin":{"top":3,"end":4,"bottom":5,"start":6},"padding":{"top":7,"end":8,"bottom":9,"start":10},"background":{"type":"horizontal_gradient","colorStops":[{"color":{"type":"hex","value":"value"},"stop":0.875}],"startX":3,"endX":4,"tileMode":"DECAL","alpha":0.375},"border":{"color":{"type":"hex","value":"value"},"thickness":6,"radius":{"topStart":7,"topEnd":8,"bottomStart":9,"bottomEnd":10}},"clip":{"shape":{"type":"circle"}},"windowInsets":{"type":"caption_bar"},"align":{"type":"center_horizontally"},"matchParentSize":true,"alpha":0.25,"rotate":0.375,"scale":{"x":0.5,"y":0.625},"translate":{"x":6,"y":7},"shadow":{"elevation":{"type":"dp","value":8},"shape":{"type":"circle"},"clip":true,"ambientColor":{"type":"hex","value":"value"},"spotColor":{"type":"hex","value":"value"}},"aspectRatio":{"ratio":0.25,"matchHeightConstraintsFirst":true},"zIndex":0.375,"blur":{"radius":{"type":"horizontal_gradient","stops":[{"fraction":0.5,"radius":3}]},"edgeTreatment":{"type":"rectangle"}}},"visibility":"GONE","text":"text","selected":true,"enabled":true}""" }

        val decoded = whenever { Contract.decode(PolymorphicSerializer(TileSchema::class), payload) }

        then {
            assertEquals(
                InputChipTileSchema(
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
                                stop = 0.875f
                            )),
                            startX = 3,
                            endX = 4,
                            tileMode = TileModeSchema.DECAL,
                            alpha = 0.375f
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
                        alpha = 0.25f,
                        rotate = 0.375f,
                        scale = ScaleSchema(
                            x = 0.5f,
                            y = 0.625f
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
                            ratio = 0.25f,
                            matchHeightConstraintsFirst = true
                        ),
                        zIndex = 0.375f,
                        blur = BlurSchema(
                            radius = BlurRadiusSchema.HorizontalGradient(
                                stops = persistentListOf(BlurStopSchema(
                                    fraction = 0.5f,
                                    radius = 3
                                ))
                            ),
                            edgeTreatment = BlurEdgeTreatmentSchema.Rectangle
                        )
                    ),
                    searchableTerms = null,
                    visibility = TileSchema.Visibility.GONE,
                    text = "text",
                    selected = true,
                    leadingIcon = null,
                    trailingIcon = null,
                    enabled = true,
                    shape = null,
                    colors = null,
                    elevation = null,
                    border = null,
                    horizontalArrangement = null,
                    contentPadding = null,
                    avatar = null
                ),
                decoded
            )
        }
    }
}
