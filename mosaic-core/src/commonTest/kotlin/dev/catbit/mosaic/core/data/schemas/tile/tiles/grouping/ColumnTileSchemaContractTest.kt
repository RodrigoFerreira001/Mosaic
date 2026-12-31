package dev.catbit.mosaic.core.data.schemas.tile.tiles.grouping

import dev.catbit.mosaic.core.data.schemas.color.ColorSchema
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

class ColumnTileSchemaContractTest {

    @Test
    fun columnTileSchemaTravelsWithEveryField() = testCase {
        val schema = given {
            ColumnTileSchema(
                id = "id",
                tiles = persistentListOf(Contract.tile),
                events = persistentListOf(Contract.event),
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
                            stop = 0.125f
                        )),
                        startX = 10,
                        endX = 2,
                        tileMode = TileModeSchema.DECAL,
                        alpha = 0.5f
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
                    alpha = 0.375f,
                    rotate = 0.5f,
                    scale = ScaleSchema(
                        x = 0.625f,
                        y = 0.75f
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
                        ratio = 0.375f,
                        matchHeightConstraintsFirst = true
                    ),
                    zIndex = 0.5f,
                    blur = BlurSchema(
                        radius = BlurRadiusSchema.HorizontalGradient(
                            stops = persistentListOf(BlurStopSchema(
                                fraction = 0.625f,
                                radius = 10
                            ))
                        ),
                        edgeTreatment = BlurEdgeTreatmentSchema.Rectangle
                    )
                ),
                searchableTerms = persistentListOf("searchableTerms"),
                filterChildrenByTerm = "filterChildrenByTerm",
                visibility = TileSchema.Visibility.GONE,
                arrangement = ArrangementSchema.HorizontalOrVertical.Center,
                alignment = AlignmentSchema.Horizontal.Center,
                scrollable = true
            )
        }

        val wire = whenever { Contract.roundTrip(PolymorphicSerializer(TileSchema::class), schema) }

        then {
            assertEquals(setOf("type", "id", "tiles", "events", "style", "searchableTerms", "filterChildrenByTerm", "visibility", "arrangement", "alignment", "scrollable"), wire.keys)
            assertEquals(schema, wire.decoded)
        }
    }

    @Test
    fun columnTileSchemaFillsTheFieldsAPayloadLeavesOut() = testCase {
        val payload = given { """{"type":"Column","id":"id","tiles":[{"type":"HorizontalDivider","id":"child","style":{"size":{"width":{"type":"fill"},"height":{"type":"fill"}}},"visibility":"VISIBLE"}],"style":{"size":{"width":{"type":"fill","max":2},"height":{"type":"fill","max":3}},"margin":{"top":4,"end":5,"bottom":6,"start":7},"padding":{"top":8,"end":9,"bottom":10,"start":2},"background":{"type":"horizontal_gradient","colorStops":[{"color":{"type":"hex","value":"value"},"stop":0.375}],"startX":4,"endX":5,"tileMode":"DECAL","alpha":0.75},"border":{"color":{"type":"hex","value":"value"},"thickness":7,"radius":{"topStart":8,"topEnd":9,"bottomStart":10,"bottomEnd":2}},"clip":{"shape":{"type":"circle"}},"windowInsets":{"type":"caption_bar"},"align":{"type":"center_horizontally"},"matchParentSize":true,"alpha":0.625,"rotate":0.75,"scale":{"x":0.875,"y":0.125},"translate":{"x":7,"y":8},"shadow":{"elevation":{"type":"dp","value":9},"shape":{"type":"circle"},"clip":true,"ambientColor":{"type":"hex","value":"value"},"spotColor":{"type":"hex","value":"value"}},"aspectRatio":{"ratio":0.625,"matchHeightConstraintsFirst":true},"zIndex":0.75,"blur":{"radius":{"type":"horizontal_gradient","stops":[{"fraction":0.875,"radius":4}]},"edgeTreatment":{"type":"rectangle"}}},"visibility":"GONE","arrangement":{"type":"Center"},"alignment":{"type":"center_horizontally"}}""" }

        val decoded = whenever { Contract.decode(PolymorphicSerializer(TileSchema::class), payload) }

        then {
            assertEquals(
                ColumnTileSchema(
                    id = "id",
                    tiles = persistentListOf(Contract.tile),
                    events = null,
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
                                stop = 0.375f
                            )),
                            startX = 4,
                            endX = 5,
                            tileMode = TileModeSchema.DECAL,
                            alpha = 0.75f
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
                        alpha = 0.625f,
                        rotate = 0.75f,
                        scale = ScaleSchema(
                            x = 0.875f,
                            y = 0.125f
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
                            ratio = 0.625f,
                            matchHeightConstraintsFirst = true
                        ),
                        zIndex = 0.75f,
                        blur = BlurSchema(
                            radius = BlurRadiusSchema.HorizontalGradient(
                                stops = persistentListOf(BlurStopSchema(
                                    fraction = 0.875f,
                                    radius = 4
                                ))
                            ),
                            edgeTreatment = BlurEdgeTreatmentSchema.Rectangle
                        )
                    ),
                    searchableTerms = null,
                    filterChildrenByTerm = null,
                    visibility = TileSchema.Visibility.GONE,
                    arrangement = ArrangementSchema.HorizontalOrVertical.Center,
                    alignment = AlignmentSchema.Horizontal.Center,
                    scrollable = false
                ),
                decoded
            )
        }
    }
}
