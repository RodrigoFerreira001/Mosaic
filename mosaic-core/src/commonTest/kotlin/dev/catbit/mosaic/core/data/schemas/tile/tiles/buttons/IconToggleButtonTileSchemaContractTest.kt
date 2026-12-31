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
import dev.catbit.mosaic.core.data.schemas.tile.style.IconToggleButtonColorsSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.MarginSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.PaddingSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.RadiusSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ScaleSchema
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
import kotlinx.serialization.Serializable
import kotlinx.collections.immutable.persistentListOf
import kotlinx.serialization.PolymorphicSerializer

class IconToggleButtonTileSchemaContractTest {

    @Test
    fun iconToggleButtonTileSchemaTravelsWithEveryField() = testCase {
        val schema = given {
            IconToggleButtonTileSchema(
                id = "id",
                events = persistentListOf(Contract.event),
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
                            stop = 0.75f
                        )),
                        startX = 3,
                        endX = 4,
                        tileMode = TileModeSchema.DECAL,
                        alpha = 0.25f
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
                    alpha = 0.125f,
                    rotate = 0.25f,
                    scale = ScaleSchema(
                        x = 0.375f,
                        y = 0.5f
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
                        ratio = 0.125f,
                        matchHeightConstraintsFirst = true
                    ),
                    zIndex = 0.25f,
                    blur = BlurSchema(
                        radius = BlurRadiusSchema.HorizontalGradient(
                            stops = persistentListOf(BlurStopSchema(
                                fraction = 0.375f,
                                radius = 3
                            ))
                        ),
                        edgeTreatment = BlurEdgeTreatmentSchema.Rectangle
                    )
                ),
                searchableTerms = persistentListOf("searchableTerms"),
                visibility = TileSchema.Visibility.GONE,
                icon = IconSchema(
                    name = "name",
                    color = ColorSchema.Hex(
                        value = "value"
                    ),
                    size = 4,
                    style = IconSchema.Style.SHARP
                ),
                checked = true,
                checkedIcon = IconSchema(
                    name = "name",
                    color = ColorSchema.Hex(
                        value = "value"
                    ),
                    size = 5,
                    style = IconSchema.Style.SHARP
                ),
                enabled = true,
                buttonType = IconToggleButtonTileSchema.Type.OUTLINED,
                colors = IconToggleButtonColorsSchema(
                    containerColor = ColorSchema.Hex(
                        value = "value"
                    ),
                    contentColor = ColorSchema.Hex(
                        value = "value"
                    ),
                    disabledContainerColor = ColorSchema.Hex(
                        value = "value"
                    ),
                    disabledContentColor = ColorSchema.Hex(
                        value = "value"
                    ),
                    checkedContainerColor = ColorSchema.Hex(
                        value = "value"
                    ),
                    checkedContentColor = ColorSchema.Hex(
                        value = "value"
                    )
                ),
                shape = ShapeSchema.Circle,
                border = BorderStrokeSchema(
                    color = ColorSchema.Hex(
                        value = "value"
                    ),
                    thickness = 6
                )
            )
        }

        val wire = whenever { Contract.roundTrip(PolymorphicSerializer(TileSchema::class), schema) }

        then {
            assertEquals(setOf("type", "id", "events", "style", "searchableTerms", "visibility", "icon", "checked", "checkedIcon", "enabled", "buttonType", "colors", "shape", "border"), wire.keys)
            assertEquals(schema, wire.decoded)
        }
    }

    @Test
    fun iconToggleButtonTileSchemaFillsTheFieldsAPayloadLeavesOut() = testCase {
        val payload = given { """{"type":"IconToggleButton","id":"id","style":{"size":{"width":{"type":"fill","max":7},"height":{"type":"fill","max":8}},"margin":{"top":9,"end":10,"bottom":2,"start":3},"padding":{"top":4,"end":5,"bottom":6,"start":7},"background":{"type":"horizontal_gradient","colorStops":[{"color":{"type":"hex","value":"value"},"stop":0.5}],"startX":9,"endX":10,"tileMode":"DECAL","alpha":0.875},"border":{"color":{"type":"hex","value":"value"},"thickness":3,"radius":{"topStart":4,"topEnd":5,"bottomStart":6,"bottomEnd":7}},"clip":{"shape":{"type":"circle"}},"windowInsets":{"type":"caption_bar"},"align":{"type":"center_horizontally"},"matchParentSize":true,"alpha":0.75,"rotate":0.875,"scale":{"x":0.125,"y":0.25},"translate":{"x":3,"y":4},"shadow":{"elevation":{"type":"dp","value":5},"shape":{"type":"circle"},"clip":true,"ambientColor":{"type":"hex","value":"value"},"spotColor":{"type":"hex","value":"value"}},"aspectRatio":{"ratio":0.75,"matchHeightConstraintsFirst":true},"zIndex":0.875,"blur":{"radius":{"type":"horizontal_gradient","stops":[{"fraction":0.125,"radius":9}]},"edgeTreatment":{"type":"rectangle"}}},"visibility":"GONE","icon":{"name":"name","color":{"type":"hex","value":"value"},"size":10,"style":"SHARP"},"checked":true}""" }

        val decoded = whenever { Contract.decode(PolymorphicSerializer(TileSchema::class), payload) }

        then {
            assertEquals(
                IconToggleButtonTileSchema(
                    id = "id",
                    events = null,
                    style = StyleSchema(
                        size = SizeSchema(
                            width = SizeSchema.Behavior.Horizontal.Fill(
                                max = 7
                            ),
                            height = SizeSchema.Behavior.Vertical.Fill(
                                max = 8
                            )
                        ),
                        margin = MarginSchema(
                            top = 9,
                            end = 10,
                            bottom = 2,
                            start = 3
                        ),
                        padding = PaddingSchema(
                            top = 4,
                            end = 5,
                            bottom = 6,
                            start = 7
                        ),
                        background = BackgroundSchema.HorizontalGradient(
                            colorStops = persistentListOf(ColorStopSchema(
                                color = ColorSchema.Hex(
                                    value = "value"
                                ),
                                stop = 0.5f
                            )),
                            startX = 9,
                            endX = 10,
                            tileMode = TileModeSchema.DECAL,
                            alpha = 0.875f
                        ),
                        border = BorderSchema(
                            color = ColorSchema.Hex(
                                value = "value"
                            ),
                            thickness = 3,
                            radius = RadiusSchema(
                                topStart = 4,
                                topEnd = 5,
                                bottomStart = 6,
                                bottomEnd = 7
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
                            x = 3,
                            y = 4
                        ),
                        shadow = ShadowSchema(
                            elevation = ElevationSchema.Dp(
                                value = 5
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
                                    radius = 9
                                ))
                            ),
                            edgeTreatment = BlurEdgeTreatmentSchema.Rectangle
                        )
                    ),
                    searchableTerms = null,
                    visibility = TileSchema.Visibility.GONE,
                    icon = IconSchema(
                        name = "name",
                        color = ColorSchema.Hex(
                            value = "value"
                        ),
                        size = 10,
                        style = IconSchema.Style.SHARP
                    ),
                    checked = true,
                    checkedIcon = null,
                    enabled = null,
                    buttonType = IconToggleButtonTileSchema.Type.DEFAULT,
                    colors = null,
                    shape = null,
                    border = null
                ),
                decoded
            )
        }
    }

    @Test
    fun typeTravelsUnderItsWireNames() = testCase {
        val wire = whenever { Contract.enumWire(TypeWire.serializer(), ::TypeWire, TypeWire::value, IconToggleButtonTileSchema.Type.entries) }

        then {
            assertEquals(
                mapOf(
                    IconToggleButtonTileSchema.Type.DEFAULT to "default",
                    IconToggleButtonTileSchema.Type.FILLED to "filled",
                    IconToggleButtonTileSchema.Type.FILLED_TONAL to "filledTonal",
                    IconToggleButtonTileSchema.Type.OUTLINED to "outlined"
                ),
                wire.names
            )
            assertEquals(IconToggleButtonTileSchema.Type.entries, wire.decoded)
        }
    }

    @Serializable
    private class TypeWire(val value: IconToggleButtonTileSchema.Type)
}
