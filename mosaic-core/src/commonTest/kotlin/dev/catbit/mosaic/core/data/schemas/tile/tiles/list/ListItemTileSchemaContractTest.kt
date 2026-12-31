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

class ListItemTileSchemaContractTest {

    @Test
    fun listItemTileSchemaTravelsWithEveryField() = testCase {
        val schema = given {
            ListItemTileSchema(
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
                searchableTerms = persistentListOf("searchableTerms"),
                visibility = TileSchema.Visibility.GONE,
                headline = Contract.tile,
                overline = Contract.tile,
                supporting = Contract.tile,
                leading = Contract.tile,
                trailing = Contract.tile,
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
                tonalElevation = ElevationSchema.Dp(
                    value = 6
                ),
                shadowElevation = ElevationSchema.Dp(
                    value = 7
                ),
                elevation = ListItemElevationSchema(
                    elevation = ElevationSchema.Dp(
                        value = 8
                    ),
                    draggedElevation = ElevationSchema.Dp(
                        value = 9
                    )
                ),
                shapes = ListItemShapesSchema(
                    shape = ShapeSchema.Circle,
                    selectedShape = ShapeSchema.Circle,
                    pressedShape = ShapeSchema.Circle,
                    focusedShape = ShapeSchema.Circle,
                    hoveredShape = ShapeSchema.Circle,
                    draggedShape = ShapeSchema.Circle
                ),
                enabled = true,
                selected = true,
                checked = true,
                verticalAlignment = AlignmentSchema.Vertical.Bottom,
                contentPadding = PaddingSchema(
                    top = 10,
                    end = 2,
                    bottom = 3,
                    start = 4
                ),
                onLongClickLabel = "onLongClickLabel"
            )
        }

        val wire = whenever { Contract.roundTrip(PolymorphicSerializer(TileSchema::class), schema) }

        then {
            assertEquals(setOf("type", "id", "events", "style", "searchableTerms", "visibility", "headline", "overline", "supporting", "leading", "trailing", "colors", "tonalElevation", "shadowElevation", "elevation", "shapes", "enabled", "selected", "checked", "verticalAlignment", "contentPadding", "onLongClickLabel"), wire.keys)
            assertEquals(schema, wire.decoded)
        }
    }

    @Test
    fun listItemTileSchemaFillsTheFieldsAPayloadLeavesOut() = testCase {
        val payload = given { """{"type":"ListItem","id":"id","style":{"size":{"width":{"type":"fill","max":5},"height":{"type":"fill","max":6}},"margin":{"top":7,"end":8,"bottom":9,"start":10},"padding":{"top":2,"end":3,"bottom":4,"start":5},"background":{"type":"horizontal_gradient","colorStops":[{"color":{"type":"hex","value":"value"},"stop":0.625}],"startX":7,"endX":8,"tileMode":"DECAL","alpha":0.125},"border":{"color":{"type":"hex","value":"value"},"thickness":10,"radius":{"topStart":2,"topEnd":3,"bottomStart":4,"bottomEnd":5}},"clip":{"shape":{"type":"circle"}},"windowInsets":{"type":"caption_bar"},"align":{"type":"center_horizontally"},"matchParentSize":true,"alpha":0.875,"rotate":0.125,"scale":{"x":0.25,"y":0.375},"translate":{"x":10,"y":2},"shadow":{"elevation":{"type":"dp","value":3},"shape":{"type":"circle"},"clip":true,"ambientColor":{"type":"hex","value":"value"},"spotColor":{"type":"hex","value":"value"}},"aspectRatio":{"ratio":0.875,"matchHeightConstraintsFirst":true},"zIndex":0.125,"blur":{"radius":{"type":"horizontal_gradient","stops":[{"fraction":0.25,"radius":7}]},"edgeTreatment":{"type":"rectangle"}}},"visibility":"GONE","headline":{"type":"HorizontalDivider","id":"child","style":{"size":{"width":{"type":"fill"},"height":{"type":"fill"}}},"visibility":"VISIBLE"}}""" }

        val decoded = whenever { Contract.decode(PolymorphicSerializer(TileSchema::class), payload) }

        then {
            assertEquals(
                ListItemTileSchema(
                    id = "id",
                    events = null,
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
                    searchableTerms = null,
                    visibility = TileSchema.Visibility.GONE,
                    headline = Contract.tile,
                    overline = null,
                    supporting = null,
                    leading = null,
                    trailing = null,
                    colors = null,
                    tonalElevation = null,
                    shadowElevation = null,
                    elevation = null,
                    shapes = null,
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
