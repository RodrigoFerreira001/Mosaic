package dev.catbit.mosaic.core.data.schemas.tile.tiles.grouping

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
import dev.catbit.mosaic.core.data.schemas.tile.style.BorderStrokeSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.CardColorsSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.CardElevationSchema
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
import kotlinx.serialization.Serializable
import kotlinx.collections.immutable.persistentListOf
import kotlinx.serialization.PolymorphicSerializer

class CardTileSchemaContractTest {

    @Test
    fun cardTileSchemaTravelsWithEveryField() = testCase {
        val schema = given {
            CardTileSchema(
                id = "id",
                tiles = persistentListOf(Contract.tile),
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
                            stop = 0.125f
                        )),
                        startX = 5,
                        endX = 6,
                        tileMode = TileModeSchema.DECAL,
                        alpha = 0.5f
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
                    alpha = 0.375f,
                    rotate = 0.5f,
                    scale = ScaleSchema(
                        x = 0.625f,
                        y = 0.75f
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
                        ratio = 0.375f,
                        matchHeightConstraintsFirst = true
                    ),
                    zIndex = 0.5f,
                    blur = BlurSchema(
                        radius = BlurRadiusSchema.HorizontalGradient(
                            stops = persistentListOf(BlurStopSchema(
                                fraction = 0.625f,
                                radius = 5
                            ))
                        ),
                        edgeTreatment = BlurEdgeTreatmentSchema.Rectangle
                    )
                ),
                searchableTerms = persistentListOf("searchableTerms"),
                visibility = TileSchema.Visibility.GONE,
                kind = CardTileSchema.Kind.OUTLINED,
                shape = ShapeSchema.Circle,
                colors = CardColorsSchema(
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
                    )
                ),
                elevation = CardElevationSchema(
                    defaultElevation = ElevationSchema.Dp(
                        value = 6
                    ),
                    pressedElevation = ElevationSchema.Dp(
                        value = 7
                    ),
                    focusedElevation = ElevationSchema.Dp(
                        value = 8
                    ),
                    hoveredElevation = ElevationSchema.Dp(
                        value = 9
                    ),
                    draggedElevation = ElevationSchema.Dp(
                        value = 10
                    ),
                    disabledElevation = ElevationSchema.Dp(
                        value = 2
                    )
                ),
                border = BorderStrokeSchema(
                    color = ColorSchema.Hex(
                        value = "value"
                    ),
                    thickness = 3
                ),
                enabled = true
            )
        }

        val wire = whenever { Contract.roundTrip(PolymorphicSerializer(TileSchema::class), schema) }

        then {
            assertEquals(setOf("type", "id", "tiles", "events", "style", "searchableTerms", "visibility", "kind", "shape", "colors", "elevation", "border", "enabled"), wire.keys)
            assertEquals(schema, wire.decoded)
        }
    }

    @Test
    fun cardTileSchemaFillsTheFieldsAPayloadLeavesOut() = testCase {
        val payload = given { """{"type":"Card","id":"id","tiles":[{"type":"HorizontalDivider","id":"child","style":{"size":{"width":{"type":"fill"},"height":{"type":"fill"}}},"visibility":"VISIBLE"}],"style":{"size":{"width":{"type":"fill","max":4},"height":{"type":"fill","max":5}},"margin":{"top":6,"end":7,"bottom":8,"start":9},"padding":{"top":10,"end":2,"bottom":3,"start":4},"background":{"type":"horizontal_gradient","colorStops":[{"color":{"type":"hex","value":"value"},"stop":0.375}],"startX":6,"endX":7,"tileMode":"DECAL","alpha":0.75},"border":{"color":{"type":"hex","value":"value"},"thickness":9,"radius":{"topStart":10,"topEnd":2,"bottomStart":3,"bottomEnd":4}},"clip":{"shape":{"type":"circle"}},"windowInsets":{"type":"caption_bar"},"align":{"type":"center_horizontally"},"matchParentSize":true,"alpha":0.625,"rotate":0.75,"scale":{"x":0.875,"y":0.125},"translate":{"x":9,"y":10},"shadow":{"elevation":{"type":"dp","value":2},"shape":{"type":"circle"},"clip":true,"ambientColor":{"type":"hex","value":"value"},"spotColor":{"type":"hex","value":"value"}},"aspectRatio":{"ratio":0.625,"matchHeightConstraintsFirst":true},"zIndex":0.75,"blur":{"radius":{"type":"horizontal_gradient","stops":[{"fraction":0.875,"radius":6}]},"edgeTreatment":{"type":"rectangle"}}},"visibility":"GONE","kind":"OUTLINED"}""" }

        val decoded = whenever { Contract.decode(PolymorphicSerializer(TileSchema::class), payload) }

        then {
            assertEquals(
                CardTileSchema(
                    id = "id",
                    tiles = persistentListOf(Contract.tile),
                    events = null,
                    style = StyleSchema(
                        size = SizeSchema(
                            width = SizeSchema.Behavior.Horizontal.Fill(
                                max = 4
                            ),
                            height = SizeSchema.Behavior.Vertical.Fill(
                                max = 5
                            )
                        ),
                        margin = MarginSchema(
                            top = 6,
                            end = 7,
                            bottom = 8,
                            start = 9
                        ),
                        padding = PaddingSchema(
                            top = 10,
                            end = 2,
                            bottom = 3,
                            start = 4
                        ),
                        background = BackgroundSchema.HorizontalGradient(
                            colorStops = persistentListOf(ColorStopSchema(
                                color = ColorSchema.Hex(
                                    value = "value"
                                ),
                                stop = 0.375f
                            )),
                            startX = 6,
                            endX = 7,
                            tileMode = TileModeSchema.DECAL,
                            alpha = 0.75f
                        ),
                        border = BorderSchema(
                            color = ColorSchema.Hex(
                                value = "value"
                            ),
                            thickness = 9,
                            radius = RadiusSchema(
                                topStart = 10,
                                topEnd = 2,
                                bottomStart = 3,
                                bottomEnd = 4
                            )
                        ),
                        clip = ClipSchema(
                            shape = ShapeSchema.Circle
                        ),
                        windowInsets = WindowInsetsSchema.CaptionBar,
                        align = AlignmentSchema.Horizontal.Center,
                        matchParentSize = true,
                        alpha = 0.625f,
                        rotate = 0.75f,
                        scale = ScaleSchema(
                            x = 0.875f,
                            y = 0.125f
                        ),
                        translate = TranslateSchema(
                            x = 9,
                            y = 10
                        ),
                        shadow = ShadowSchema(
                            elevation = ElevationSchema.Dp(
                                value = 2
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
                            ratio = 0.625f,
                            matchHeightConstraintsFirst = true
                        ),
                        zIndex = 0.75f,
                        blur = BlurSchema(
                            radius = BlurRadiusSchema.HorizontalGradient(
                                stops = persistentListOf(BlurStopSchema(
                                    fraction = 0.875f,
                                    radius = 6
                                ))
                            ),
                            edgeTreatment = BlurEdgeTreatmentSchema.Rectangle
                        )
                    ),
                    searchableTerms = null,
                    visibility = TileSchema.Visibility.GONE,
                    kind = CardTileSchema.Kind.OUTLINED,
                    shape = null,
                    colors = null,
                    elevation = null,
                    border = null,
                    enabled = null
                ),
                decoded
            )
        }
    }

    @Test
    fun kindTravelsUnderItsWireNames() = testCase {
        val wire = whenever { Contract.enumWire(KindWire.serializer(), ::KindWire, KindWire::value, CardTileSchema.Kind.entries) }

        then {
            assertEquals(
                mapOf(
                    CardTileSchema.Kind.DEFAULT to "DEFAULT",
                    CardTileSchema.Kind.ELEVATED to "ELEVATED",
                    CardTileSchema.Kind.OUTLINED to "OUTLINED"
                ),
                wire.names
            )
            assertEquals(CardTileSchema.Kind.entries, wire.decoded)
        }
    }

    @Serializable
    private class KindWire(val value: CardTileSchema.Kind)
}
