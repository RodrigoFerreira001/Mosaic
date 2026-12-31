package dev.catbit.mosaic.core.data.schemas.tile.tiles.search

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

class DockedSearchBarTileSchemaContractTest {

    @Test
    fun dockedSearchBarTileSchemaTravelsWithEveryField() = testCase {
        val schema = given {
            DockedSearchBarTileSchema(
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
                query = "query",
                placeholder = "placeholder",
                leadingIcon = Contract.tile,
                trailingIcon = Contract.tile,
                clearIconStyle = SearchBarTileSchema.Style.SHARP,
                containerColor = ColorSchema.Hex(
                    value = "value"
                ),
                dividerColor = ColorSchema.Hex(
                    value = "value"
                ),
                tonalElevation = ElevationSchema.Dp(
                    value = 2
                ),
                shadowElevation = ElevationSchema.Dp(
                    value = 3
                ),
                suggestions = persistentListOf(Contract.tile),
                expanded = true,
                enabled = true,
                shape = ShapeSchema.Circle
            )
        }

        val wire = whenever { Contract.roundTrip(PolymorphicSerializer(TileSchema::class), schema) }

        then {
            assertEquals(setOf("type", "id", "events", "style", "searchableTerms", "visibility", "query", "placeholder", "leadingIcon", "trailingIcon", "clearIconStyle", "containerColor", "dividerColor", "tonalElevation", "shadowElevation", "suggestions", "expanded", "enabled", "shape"), wire.keys)
            assertEquals(schema, wire.decoded)
        }
    }

    @Test
    fun dockedSearchBarTileSchemaFillsTheFieldsAPayloadLeavesOut() = testCase {
        val payload = given { """{"type":"DockedSearchBar","id":"id","style":{"size":{"width":{"type":"fill","max":4},"height":{"type":"fill","max":5}},"margin":{"top":6,"end":7,"bottom":8,"start":9},"padding":{"top":10,"end":2,"bottom":3,"start":4},"background":{"type":"horizontal_gradient","colorStops":[{"color":{"type":"hex","value":"value"},"stop":0.5}],"startX":6,"endX":7,"tileMode":"DECAL","alpha":0.875},"border":{"color":{"type":"hex","value":"value"},"thickness":9,"radius":{"topStart":10,"topEnd":2,"bottomStart":3,"bottomEnd":4}},"clip":{"shape":{"type":"circle"}},"windowInsets":{"type":"caption_bar"},"align":{"type":"center_horizontally"},"matchParentSize":true,"alpha":0.75,"rotate":0.875,"scale":{"x":0.125,"y":0.25},"translate":{"x":9,"y":10},"shadow":{"elevation":{"type":"dp","value":2},"shape":{"type":"circle"},"clip":true,"ambientColor":{"type":"hex","value":"value"},"spotColor":{"type":"hex","value":"value"}},"aspectRatio":{"ratio":0.75,"matchHeightConstraintsFirst":true},"zIndex":0.875,"blur":{"radius":{"type":"horizontal_gradient","stops":[{"fraction":0.125,"radius":6}]},"edgeTreatment":{"type":"rectangle"}}},"visibility":"GONE"}""" }

        val decoded = whenever { Contract.decode(PolymorphicSerializer(TileSchema::class), payload) }

        then {
            assertEquals(
                DockedSearchBarTileSchema(
                    id = "id",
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
                                stop = 0.5f
                            )),
                            startX = 6,
                            endX = 7,
                            tileMode = TileModeSchema.DECAL,
                            alpha = 0.875f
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
                        alpha = 0.75f,
                        rotate = 0.875f,
                        scale = ScaleSchema(
                            x = 0.125f,
                            y = 0.25f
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
                            ratio = 0.75f,
                            matchHeightConstraintsFirst = true
                        ),
                        zIndex = 0.875f,
                        blur = BlurSchema(
                            radius = BlurRadiusSchema.HorizontalGradient(
                                stops = persistentListOf(BlurStopSchema(
                                    fraction = 0.125f,
                                    radius = 6
                                ))
                            ),
                            edgeTreatment = BlurEdgeTreatmentSchema.Rectangle
                        )
                    ),
                    searchableTerms = null,
                    visibility = TileSchema.Visibility.GONE,
                    query = "",
                    placeholder = null,
                    leadingIcon = null,
                    trailingIcon = null,
                    clearIconStyle = SearchBarTileSchema.Style.OUTLINED,
                    containerColor = null,
                    dividerColor = null,
                    tonalElevation = null,
                    shadowElevation = null,
                    suggestions = null,
                    expanded = null,
                    enabled = null,
                    shape = null
                ),
                decoded
            )
        }
    }
}
