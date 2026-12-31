package dev.catbit.mosaic.core.data.schemas.tile.tiles.list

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
import dev.catbit.mosaic.core.data.schemas.tile.style.ListItemColorsSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ListItemElevationSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ListItemShapesSchema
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

class SegmentedListItemTileSchemaContractTest {

    @Test
    fun segmentedListItemTileSchemaTravelsWithEveryField() = testCase {
        val schema = given {
            SegmentedListItemTileSchema(
                id = "id",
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
                searchableTerms = persistentListOf("searchableTerms"),
                visibility = TileSchema.Visibility.GONE,
                headline = Contract.tile,
                overline = Contract.tile,
                supporting = Contract.tile,
                leading = Contract.tile,
                trailing = Contract.tile,
                shapes = ListItemShapesSchema(
                    shape = ShapeSchema.Circle,
                    selectedShape = ShapeSchema.Circle,
                    pressedShape = ShapeSchema.Circle,
                    focusedShape = ShapeSchema.Circle,
                    hoveredShape = ShapeSchema.Circle,
                    draggedShape = ShapeSchema.Circle
                ),
                colors = ListItemColorsSchema(
                    containerColor = ColorSchema.Hex(
                        value = "value"
                    ),
                    contentColor = ColorSchema.Hex(
                        value = "value"
                    ),
                    leadingContentColor = ColorSchema.Hex(
                        value = "value"
                    ),
                    trailingContentColor = ColorSchema.Hex(
                        value = "value"
                    ),
                    overlineContentColor = ColorSchema.Hex(
                        value = "value"
                    ),
                    supportingContentColor = ColorSchema.Hex(
                        value = "value"
                    ),
                    disabledContainerColor = ColorSchema.Hex(
                        value = "value"
                    ),
                    disabledContentColor = ColorSchema.Hex(
                        value = "value"
                    ),
                    disabledLeadingContentColor = ColorSchema.Hex(
                        value = "value"
                    ),
                    disabledTrailingContentColor = ColorSchema.Hex(
                        value = "value"
                    ),
                    disabledOverlineContentColor = ColorSchema.Hex(
                        value = "value"
                    ),
                    disabledSupportingContentColor = ColorSchema.Hex(
                        value = "value"
                    ),
                    selectedContainerColor = ColorSchema.Hex(
                        value = "value"
                    ),
                    selectedContentColor = ColorSchema.Hex(
                        value = "value"
                    ),
                    selectedLeadingContentColor = ColorSchema.Hex(
                        value = "value"
                    ),
                    selectedTrailingContentColor = ColorSchema.Hex(
                        value = "value"
                    ),
                    selectedOverlineContentColor = ColorSchema.Hex(
                        value = "value"
                    ),
                    selectedSupportingContentColor = ColorSchema.Hex(
                        value = "value"
                    ),
                    draggedContainerColor = ColorSchema.Hex(
                        value = "value"
                    ),
                    draggedContentColor = ColorSchema.Hex(
                        value = "value"
                    ),
                    draggedLeadingContentColor = ColorSchema.Hex(
                        value = "value"
                    ),
                    draggedTrailingContentColor = ColorSchema.Hex(
                        value = "value"
                    ),
                    draggedOverlineContentColor = ColorSchema.Hex(
                        value = "value"
                    ),
                    draggedSupportingContentColor = ColorSchema.Hex(
                        value = "value"
                    )
                ),
                elevation = ListItemElevationSchema(
                    elevation = ElevationSchema.Dp(
                        value = 2
                    ),
                    draggedElevation = ElevationSchema.Dp(
                        value = 3
                    )
                ),
                enabled = true,
                selected = true,
                checked = true,
                verticalAlignment = AlignmentSchema.Vertical.Bottom,
                contentPadding = PaddingSchema(
                    top = 4,
                    end = 5,
                    bottom = 6,
                    start = 7
                ),
                onLongClickLabel = "onLongClickLabel"
            )
        }

        val wire = whenever { Contract.roundTrip(PolymorphicSerializer(TileSchema::class), schema) }

        then {
            assertEquals(setOf("type", "id", "events", "style", "searchableTerms", "visibility", "headline", "overline", "supporting", "leading", "trailing", "shapes", "colors", "elevation", "enabled", "selected", "checked", "verticalAlignment", "contentPadding", "onLongClickLabel"), wire.keys)
            assertEquals(schema, wire.decoded)
        }
    }

    @Test
    fun segmentedListItemTileSchemaFillsTheFieldsAPayloadLeavesOut() = testCase {
        val payload = given { """{"type":"SegmentedListItem","id":"id","style":{"size":{"width":{"type":"fill","max":8},"height":{"type":"fill","max":9}},"margin":{"top":10,"end":2,"bottom":3,"start":4},"padding":{"top":5,"end":6,"bottom":7,"start":8},"background":{"type":"horizontal_gradient","colorStops":[{"color":{"type":"hex","value":"value"},"stop":0.125}],"startX":10,"endX":2,"tileMode":"DECAL","alpha":0.5},"border":{"color":{"type":"hex","value":"value"},"thickness":4,"radius":{"topStart":5,"topEnd":6,"bottomStart":7,"bottomEnd":8}},"clip":{"shape":{"type":"circle"}},"windowInsets":{"type":"caption_bar"},"align":{"type":"center_horizontally"},"matchParentSize":true,"alpha":0.375,"rotate":0.5,"scale":{"x":0.625,"y":0.75},"translate":{"x":4,"y":5},"shadow":{"elevation":{"type":"dp","value":6},"shape":{"type":"circle"},"clip":true,"ambientColor":{"type":"hex","value":"value"},"spotColor":{"type":"hex","value":"value"}},"aspectRatio":{"ratio":0.375,"matchHeightConstraintsFirst":true},"zIndex":0.5,"blur":{"radius":{"type":"horizontal_gradient","stops":[{"fraction":0.625,"radius":10}]},"edgeTreatment":{"type":"rectangle"}}},"visibility":"GONE","headline":{"type":"HorizontalDivider","id":"child","style":{"size":{"width":{"type":"fill"},"height":{"type":"fill"}}},"visibility":"VISIBLE"},"shapes":{"shape":{"type":"circle"},"selectedShape":{"type":"circle"},"pressedShape":{"type":"circle"},"focusedShape":{"type":"circle"},"hoveredShape":{"type":"circle"},"draggedShape":{"type":"circle"}}}""" }

        val decoded = whenever { Contract.decode(PolymorphicSerializer(TileSchema::class), payload) }

        then {
            assertEquals(
                SegmentedListItemTileSchema(
                    id = "id",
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
                    searchableTerms = null,
                    visibility = TileSchema.Visibility.GONE,
                    headline = Contract.tile,
                    overline = null,
                    supporting = null,
                    leading = null,
                    trailing = null,
                    shapes = ListItemShapesSchema(
                        shape = ShapeSchema.Circle,
                        selectedShape = ShapeSchema.Circle,
                        pressedShape = ShapeSchema.Circle,
                        focusedShape = ShapeSchema.Circle,
                        hoveredShape = ShapeSchema.Circle,
                        draggedShape = ShapeSchema.Circle
                    ),
                    colors = null,
                    elevation = null,
                    enabled = null,
                    selected = null,
                    checked = null,
                    verticalAlignment = null,
                    contentPadding = null,
                    onLongClickLabel = null
                ),
                decoded
            )
        }
    }
}
