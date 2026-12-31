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
import kotlinx.serialization.serializer

class FlexBoxTileSchemaContractTest {

    @Test
    fun flexBoxTileSchemaTravelsWithEveryField() = testCase {
        val schema = given {
            FlexBoxTileSchema(
                id = "id",
                tiles = persistentListOf(Contract.tile),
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
                            stop = 0.625f
                        )),
                        startX = 7,
                        endX = 8,
                        tileMode = TileModeSchema.DECAL,
                        alpha = 0.125f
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
                    alpha = 0.875f,
                    rotate = 0.125f,
                    scale = ScaleSchema(
                        x = 0.25f,
                        y = 0.375f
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
                        ratio = 0.875f,
                        matchHeightConstraintsFirst = true
                    ),
                    zIndex = 0.125f,
                    blur = BlurSchema(
                        radius = BlurRadiusSchema.HorizontalGradient(
                            stops = persistentListOf(BlurStopSchema(
                                fraction = 0.25f,
                                radius = 7
                            ))
                        ),
                        edgeTreatment = BlurEdgeTreatmentSchema.Rectangle
                    )
                ),
                searchableTerms = persistentListOf("searchableTerms"),
                filterChildrenByTerm = "filterChildrenByTerm",
                visibility = TileSchema.Visibility.GONE,
                direction = FlexBoxTileSchema.FlexDirectionSchema.ColumnReverse,
                justifyContent = FlexBoxTileSchema.FlexJustifyContentSchema.SpaceEvenly,
                alignItems = FlexBoxTileSchema.FlexAlignItemsSchema.Baseline,
                alignContent = FlexBoxTileSchema.FlexAlignContentSchema.SpaceAround,
                wrap = FlexBoxTileSchema.FlexWrapSchema.WrapReverse,
                columnGap = 8,
                rowGap = 9
            )
        }

        val wire = whenever { Contract.roundTrip(PolymorphicSerializer(TileSchema::class), schema) }

        then {
            assertEquals(setOf("type", "id", "tiles", "events", "style", "searchableTerms", "filterChildrenByTerm", "visibility", "direction", "justifyContent", "alignItems", "alignContent", "wrap", "columnGap", "rowGap"), wire.keys)
            assertEquals(schema, wire.decoded)
        }
    }

    @Test
    fun flexBoxTileSchemaFillsTheFieldsAPayloadLeavesOut() = testCase {
        val payload = given { """{"type":"FlexBox","id":"id","tiles":[{"type":"HorizontalDivider","id":"child","style":{"size":{"width":{"type":"fill"},"height":{"type":"fill"}}},"visibility":"VISIBLE"}],"style":{"size":{"width":{"type":"fill","max":10},"height":{"type":"fill","max":2}},"margin":{"top":3,"end":4,"bottom":5,"start":6},"padding":{"top":7,"end":8,"bottom":9,"start":10},"background":{"type":"horizontal_gradient","colorStops":[{"color":{"type":"hex","value":"value"},"stop":0.25}],"startX":3,"endX":4,"tileMode":"DECAL","alpha":0.625},"border":{"color":{"type":"hex","value":"value"},"thickness":6,"radius":{"topStart":7,"topEnd":8,"bottomStart":9,"bottomEnd":10}},"clip":{"shape":{"type":"circle"}},"windowInsets":{"type":"caption_bar"},"align":{"type":"center_horizontally"},"matchParentSize":true,"alpha":0.5,"rotate":0.625,"scale":{"x":0.75,"y":0.875},"translate":{"x":6,"y":7},"shadow":{"elevation":{"type":"dp","value":8},"shape":{"type":"circle"},"clip":true,"ambientColor":{"type":"hex","value":"value"},"spotColor":{"type":"hex","value":"value"}},"aspectRatio":{"ratio":0.5,"matchHeightConstraintsFirst":true},"zIndex":0.625,"blur":{"radius":{"type":"horizontal_gradient","stops":[{"fraction":0.75,"radius":3}]},"edgeTreatment":{"type":"rectangle"}}},"visibility":"GONE"}""" }

        val decoded = whenever { Contract.decode(PolymorphicSerializer(TileSchema::class), payload) }

        then {
            assertEquals(
                FlexBoxTileSchema(
                    id = "id",
                    tiles = persistentListOf(Contract.tile),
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
                                stop = 0.25f
                            )),
                            startX = 3,
                            endX = 4,
                            tileMode = TileModeSchema.DECAL,
                            alpha = 0.625f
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
                        alpha = 0.5f,
                        rotate = 0.625f,
                        scale = ScaleSchema(
                            x = 0.75f,
                            y = 0.875f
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
                            ratio = 0.5f,
                            matchHeightConstraintsFirst = true
                        ),
                        zIndex = 0.625f,
                        blur = BlurSchema(
                            radius = BlurRadiusSchema.HorizontalGradient(
                                stops = persistentListOf(BlurStopSchema(
                                    fraction = 0.75f,
                                    radius = 3
                                ))
                            ),
                            edgeTreatment = BlurEdgeTreatmentSchema.Rectangle
                        )
                    ),
                    searchableTerms = null,
                    filterChildrenByTerm = null,
                    visibility = TileSchema.Visibility.GONE,
                    direction = FlexBoxTileSchema.FlexDirectionSchema.Row,
                    justifyContent = FlexBoxTileSchema.FlexJustifyContentSchema.Start,
                    alignItems = FlexBoxTileSchema.FlexAlignItemsSchema.Start,
                    alignContent = FlexBoxTileSchema.FlexAlignContentSchema.Start,
                    wrap = FlexBoxTileSchema.FlexWrapSchema.NoWrap,
                    columnGap = 0,
                    rowGap = 0
                ),
                decoded
            )
        }
    }

    @Test
    fun flexDirectionSchemaTravelsUnderItsWireNames() = testCase {
        val wire = whenever { Contract.enumWire(serializer<FlexBoxTileSchema.FlexDirectionSchema>(), FlexBoxTileSchema.FlexDirectionSchema.entries) }

        then {
            assertEquals(
                mapOf(
                    FlexBoxTileSchema.FlexDirectionSchema.Row to "row",
                    FlexBoxTileSchema.FlexDirectionSchema.RowReverse to "rowReverse",
                    FlexBoxTileSchema.FlexDirectionSchema.Column to "column",
                    FlexBoxTileSchema.FlexDirectionSchema.ColumnReverse to "columnReverse"
                ),
                wire.names
            )
            assertEquals(FlexBoxTileSchema.FlexDirectionSchema.entries, wire.decoded)
        }
    }

    @Test
    fun flexJustifyContentSchemaTravelsUnderItsWireNames() = testCase {
        val wire = whenever { Contract.enumWire(serializer<FlexBoxTileSchema.FlexJustifyContentSchema>(), FlexBoxTileSchema.FlexJustifyContentSchema.entries) }

        then {
            assertEquals(
                mapOf(
                    FlexBoxTileSchema.FlexJustifyContentSchema.Start to "start",
                    FlexBoxTileSchema.FlexJustifyContentSchema.Center to "center",
                    FlexBoxTileSchema.FlexJustifyContentSchema.End to "end",
                    FlexBoxTileSchema.FlexJustifyContentSchema.SpaceBetween to "spaceBetween",
                    FlexBoxTileSchema.FlexJustifyContentSchema.SpaceAround to "spaceAround",
                    FlexBoxTileSchema.FlexJustifyContentSchema.SpaceEvenly to "spaceEvenly"
                ),
                wire.names
            )
            assertEquals(FlexBoxTileSchema.FlexJustifyContentSchema.entries, wire.decoded)
        }
    }

    @Test
    fun flexAlignItemsSchemaTravelsUnderItsWireNames() = testCase {
        val wire = whenever { Contract.enumWire(serializer<FlexBoxTileSchema.FlexAlignItemsSchema>(), FlexBoxTileSchema.FlexAlignItemsSchema.entries) }

        then {
            assertEquals(
                mapOf(
                    FlexBoxTileSchema.FlexAlignItemsSchema.Start to "start",
                    FlexBoxTileSchema.FlexAlignItemsSchema.End to "end",
                    FlexBoxTileSchema.FlexAlignItemsSchema.Center to "center",
                    FlexBoxTileSchema.FlexAlignItemsSchema.Stretch to "stretch",
                    FlexBoxTileSchema.FlexAlignItemsSchema.Baseline to "baseline"
                ),
                wire.names
            )
            assertEquals(FlexBoxTileSchema.FlexAlignItemsSchema.entries, wire.decoded)
        }
    }

    @Test
    fun flexAlignContentSchemaTravelsUnderItsWireNames() = testCase {
        val wire = whenever { Contract.enumWire(serializer<FlexBoxTileSchema.FlexAlignContentSchema>(), FlexBoxTileSchema.FlexAlignContentSchema.entries) }

        then {
            assertEquals(
                mapOf(
                    FlexBoxTileSchema.FlexAlignContentSchema.Start to "start",
                    FlexBoxTileSchema.FlexAlignContentSchema.End to "end",
                    FlexBoxTileSchema.FlexAlignContentSchema.Center to "center",
                    FlexBoxTileSchema.FlexAlignContentSchema.Stretch to "stretch",
                    FlexBoxTileSchema.FlexAlignContentSchema.SpaceBetween to "spaceBetween",
                    FlexBoxTileSchema.FlexAlignContentSchema.SpaceAround to "spaceAround"
                ),
                wire.names
            )
            assertEquals(FlexBoxTileSchema.FlexAlignContentSchema.entries, wire.decoded)
        }
    }

    @Test
    fun flexWrapSchemaTravelsUnderItsWireNames() = testCase {
        val wire = whenever { Contract.enumWire(serializer<FlexBoxTileSchema.FlexWrapSchema>(), FlexBoxTileSchema.FlexWrapSchema.entries) }

        then {
            assertEquals(
                mapOf(
                    FlexBoxTileSchema.FlexWrapSchema.NoWrap to "noWrap",
                    FlexBoxTileSchema.FlexWrapSchema.Wrap to "wrap",
                    FlexBoxTileSchema.FlexWrapSchema.WrapReverse to "wrapReverse"
                ),
                wire.names
            )
            assertEquals(FlexBoxTileSchema.FlexWrapSchema.entries, wire.decoded)
        }
    }
}
