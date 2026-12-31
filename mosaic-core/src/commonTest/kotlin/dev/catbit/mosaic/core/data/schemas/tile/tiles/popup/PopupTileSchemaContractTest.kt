package dev.catbit.mosaic.core.data.schemas.tile.tiles.popup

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
import kotlinx.collections.immutable.persistentListOf
import kotlinx.serialization.PolymorphicSerializer

class PopupTileSchemaContractTest {

    @Test
    fun popupTileSchemaTravelsWithEveryField() = testCase {
        val schema = given {
            PopupTileSchema(
                id = "id",
                events = persistentListOf(Contract.event),
                style = StyleSchema(
                    size = SizeSchema(
                        width = SizeSchema.Behavior.Horizontal.Fill(
                            max = 5
                        ),
                        height = SizeSchema.Behavior.Vertical.Fill(
                            max = 6
                        )
                    ),
                    margin = MarginSchema(
                        top = 7,
                        end = 8,
                        bottom = 9,
                        start = 10
                    ),
                    padding = PaddingSchema(
                        top = 2,
                        end = 3,
                        bottom = 4,
                        start = 5
                    ),
                    background = BackgroundSchema.HorizontalGradient(
                        colorStops = persistentListOf(ColorStopSchema(
                            color = ColorSchema.Hex(
                                value = "value"
                            ),
                            stop = 0.5f
                        )),
                        startX = 7,
                        endX = 8,
                        tileMode = TileModeSchema.DECAL,
                        alpha = 0.875f
                    ),
                    border = BorderSchema(
                        color = ColorSchema.Hex(
                            value = "value"
                        ),
                        thickness = 10,
                        radius = RadiusSchema(
                            topStart = 2,
                            topEnd = 3,
                            bottomStart = 4,
                            bottomEnd = 5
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
                        x = 10,
                        y = 2
                    ),
                    shadow = ShadowSchema(
                        elevation = ElevationSchema.Dp(
                            value = 3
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
                                radius = 7
                            ))
                        ),
                        edgeTreatment = BlurEdgeTreatmentSchema.Rectangle
                    )
                ),
                searchableTerms = persistentListOf("searchableTerms"),
                visibility = TileSchema.Visibility.GONE,
                tiles = persistentListOf(Contract.tile),
                popupTiles = persistentListOf(Contract.tile),
                expanded = true,
                alignment = AlignmentSchema.TwoDimensional.BottomCenter,
                offsetX = 8,
                offsetY = 9,
                focusable = true,
                dismissOnBackPress = true,
                dismissOnClickOutside = true
            )
        }

        val wire = whenever { Contract.roundTrip(PolymorphicSerializer(TileSchema::class), schema) }

        then {
            assertEquals(setOf("type", "id", "events", "style", "searchableTerms", "visibility", "tiles", "popupTiles", "expanded", "alignment", "offsetX", "offsetY", "focusable", "dismissOnBackPress", "dismissOnClickOutside"), wire.keys)
            assertEquals(schema, wire.decoded)
        }
    }

    @Test
    fun popupTileSchemaFillsTheFieldsAPayloadLeavesOut() = testCase {
        val payload = given { """{"type":"Popup","id":"id","style":{"size":{"width":{"type":"fill","max":10},"height":{"type":"fill","max":2}},"margin":{"top":3,"end":4,"bottom":5,"start":6},"padding":{"top":7,"end":8,"bottom":9,"start":10},"background":{"type":"horizontal_gradient","colorStops":[{"color":{"type":"hex","value":"value"},"stop":0.125}],"startX":3,"endX":4,"tileMode":"DECAL","alpha":0.5},"border":{"color":{"type":"hex","value":"value"},"thickness":6,"radius":{"topStart":7,"topEnd":8,"bottomStart":9,"bottomEnd":10}},"clip":{"shape":{"type":"circle"}},"windowInsets":{"type":"caption_bar"},"align":{"type":"center_horizontally"},"matchParentSize":true,"alpha":0.375,"rotate":0.5,"scale":{"x":0.625,"y":0.75},"translate":{"x":6,"y":7},"shadow":{"elevation":{"type":"dp","value":8},"shape":{"type":"circle"},"clip":true,"ambientColor":{"type":"hex","value":"value"},"spotColor":{"type":"hex","value":"value"}},"aspectRatio":{"ratio":0.375,"matchHeightConstraintsFirst":true},"zIndex":0.5,"blur":{"radius":{"type":"horizontal_gradient","stops":[{"fraction":0.625,"radius":3}]},"edgeTreatment":{"type":"rectangle"}}},"visibility":"GONE","tiles":[{"type":"HorizontalDivider","id":"child","style":{"size":{"width":{"type":"fill"},"height":{"type":"fill"}}},"visibility":"VISIBLE"}],"popupTiles":[{"type":"HorizontalDivider","id":"child","style":{"size":{"width":{"type":"fill"},"height":{"type":"fill"}}},"visibility":"VISIBLE"}],"expanded":true,"alignment":{"type":"bottom_center"},"offsetX":4,"offsetY":5,"focusable":true,"dismissOnBackPress":true,"dismissOnClickOutside":true}""" }

        val decoded = whenever { Contract.decode(PolymorphicSerializer(TileSchema::class), payload) }

        then {
            assertEquals(
                PopupTileSchema(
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
                    tiles = persistentListOf(Contract.tile),
                    popupTiles = persistentListOf(Contract.tile),
                    expanded = true,
                    alignment = AlignmentSchema.TwoDimensional.BottomCenter,
                    offsetX = 4,
                    offsetY = 5,
                    focusable = true,
                    dismissOnBackPress = true,
                    dismissOnClickOutside = true
                ),
                decoded
            )
        }
    }
}
