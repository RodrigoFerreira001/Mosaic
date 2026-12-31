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

class GridTileSchemaContractTest {

    @Test
    fun gridTileSchemaTravelsWithEveryField() = testCase {
        val schema = given {
            GridTileSchema(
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
                            stop = 0.375f
                        )),
                        startX = 5,
                        endX = 6,
                        tileMode = TileModeSchema.DECAL,
                        alpha = 0.75f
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
                    alpha = 0.625f,
                    rotate = 0.75f,
                    scale = ScaleSchema(
                        x = 0.875f,
                        y = 0.125f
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
                        ratio = 0.625f,
                        matchHeightConstraintsFirst = true
                    ),
                    zIndex = 0.75f,
                    blur = BlurSchema(
                        radius = BlurRadiusSchema.HorizontalGradient(
                            stops = persistentListOf(BlurStopSchema(
                                fraction = 0.875f,
                                radius = 5
                            ))
                        ),
                        edgeTreatment = BlurEdgeTreatmentSchema.Rectangle
                    )
                ),
                searchableTerms = persistentListOf("searchableTerms"),
                filterChildrenByTerm = "filterChildrenByTerm",
                visibility = TileSchema.Visibility.GONE,
                columns = persistentListOf(GridTileSchema.GridTrackSchema.Auto),
                rows = persistentListOf(GridTileSchema.GridTrackSchema.Auto),
                columnGap = 6,
                rowGap = 7,
                flow = GridTileSchema.GridFlowSchema.Column
            )
        }

        val wire = whenever { Contract.roundTrip(PolymorphicSerializer(TileSchema::class), schema) }

        then {
            assertEquals(setOf("type", "id", "tiles", "events", "style", "searchableTerms", "filterChildrenByTerm", "visibility", "columns", "rows", "columnGap", "rowGap", "flow"), wire.keys)
            assertEquals(schema, wire.decoded)
        }
    }

    @Test
    fun gridTileSchemaFillsTheFieldsAPayloadLeavesOut() = testCase {
        val payload = given { """{"type":"Grid","id":"id","tiles":[{"type":"HorizontalDivider","id":"child","style":{"size":{"width":{"type":"fill"},"height":{"type":"fill"}}},"visibility":"VISIBLE"}],"style":{"size":{"width":{"type":"fill","max":8},"height":{"type":"fill","max":9}},"margin":{"top":10,"end":2,"bottom":3,"start":4},"padding":{"top":5,"end":6,"bottom":7,"start":8},"background":{"type":"horizontal_gradient","colorStops":[{"color":{"type":"hex","value":"value"},"stop":0.875}],"startX":10,"endX":2,"tileMode":"DECAL","alpha":0.375},"border":{"color":{"type":"hex","value":"value"},"thickness":4,"radius":{"topStart":5,"topEnd":6,"bottomStart":7,"bottomEnd":8}},"clip":{"shape":{"type":"circle"}},"windowInsets":{"type":"caption_bar"},"align":{"type":"center_horizontally"},"matchParentSize":true,"alpha":0.25,"rotate":0.375,"scale":{"x":0.5,"y":0.625},"translate":{"x":4,"y":5},"shadow":{"elevation":{"type":"dp","value":6},"shape":{"type":"circle"},"clip":true,"ambientColor":{"type":"hex","value":"value"},"spotColor":{"type":"hex","value":"value"}},"aspectRatio":{"ratio":0.25,"matchHeightConstraintsFirst":true},"zIndex":0.375,"blur":{"radius":{"type":"horizontal_gradient","stops":[{"fraction":0.5,"radius":10}]},"edgeTreatment":{"type":"rectangle"}}},"visibility":"GONE","columns":[{"type":"auto"}]}""" }

        val decoded = whenever { Contract.decode(PolymorphicSerializer(TileSchema::class), payload) }

        then {
            assertEquals(
                GridTileSchema(
                    id = "id",
                    tiles = persistentListOf(Contract.tile),
                    events = null,
                    style = StyleSchema(
                        size = SizeSchema(
                            width = SizeSchema.Behavior.Horizontal.Fill(
                                max = 8
                            ),
                            height = SizeSchema.Behavior.Vertical.Fill(
                                max = 9
                            )
                        ),
                        margin = MarginSchema(
                            top = 10,
                            end = 2,
                            bottom = 3,
                            start = 4
                        ),
                        padding = PaddingSchema(
                            top = 5,
                            end = 6,
                            bottom = 7,
                            start = 8
                        ),
                        background = BackgroundSchema.HorizontalGradient(
                            colorStops = persistentListOf(ColorStopSchema(
                                color = ColorSchema.Hex(
                                    value = "value"
                                ),
                                stop = 0.875f
                            )),
                            startX = 10,
                            endX = 2,
                            tileMode = TileModeSchema.DECAL,
                            alpha = 0.375f
                        ),
                        border = BorderSchema(
                            color = ColorSchema.Hex(
                                value = "value"
                            ),
                            thickness = 4,
                            radius = RadiusSchema(
                                topStart = 5,
                                topEnd = 6,
                                bottomStart = 7,
                                bottomEnd = 8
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
                            x = 4,
                            y = 5
                        ),
                        shadow = ShadowSchema(
                            elevation = ElevationSchema.Dp(
                                value = 6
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
                                    radius = 10
                                ))
                            ),
                            edgeTreatment = BlurEdgeTreatmentSchema.Rectangle
                        )
                    ),
                    searchableTerms = null,
                    filterChildrenByTerm = null,
                    visibility = TileSchema.Visibility.GONE,
                    columns = persistentListOf(GridTileSchema.GridTrackSchema.Auto),
                    rows = persistentListOf(),
                    columnGap = 0,
                    rowGap = 0,
                    flow = GridTileSchema.GridFlowSchema.Row
                ),
                decoded
            )
        }
    }

    @Test
    fun gridTrackSchemaFixedTravelsWithEveryField() = testCase {
        val schema = given {
            GridTileSchema.GridTrackSchema.Fixed(
                value = 2
            )
        }

        val wire = whenever { Contract.roundTrip(GridTileSchema.GridTrackSchema.serializer(), schema) }

        then {
            assertEquals(setOf("type", "value"), wire.keys)
            assertEquals(schema, wire.decoded)
        }
    }

    @Test
    fun gridTrackSchemaFractionTravelsWithEveryField() = testCase {
        val schema = given {
            GridTileSchema.GridTrackSchema.Fraction(
                value = 0.875f
            )
        }

        val wire = whenever { Contract.roundTrip(GridTileSchema.GridTrackSchema.serializer(), schema) }

        then {
            assertEquals(setOf("type", "value"), wire.keys)
            assertEquals(schema, wire.decoded)
        }
    }

    @Test
    fun gridTrackSchemaFlexibleTravelsWithEveryField() = testCase {
        val schema = given {
            GridTileSchema.GridTrackSchema.Flexible(
                value = 0.125f
            )
        }

        val wire = whenever { Contract.roundTrip(GridTileSchema.GridTrackSchema.serializer(), schema) }

        then {
            assertEquals(setOf("type", "value"), wire.keys)
            assertEquals(schema, wire.decoded)
        }
    }

    @Test
    fun gridFlowSchemaTravelsUnderItsWireNames() = testCase {
        val wire = whenever { Contract.enumWire(serializer<GridTileSchema.GridFlowSchema>(), GridTileSchema.GridFlowSchema.entries) }

        then {
            assertEquals(
                mapOf(
                    GridTileSchema.GridFlowSchema.Row to "Row",
                    GridTileSchema.GridFlowSchema.Column to "Column"
                ),
                wire.names
            )
            assertEquals(GridTileSchema.GridFlowSchema.entries, wire.decoded)
        }
    }
}
