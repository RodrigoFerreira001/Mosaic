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

class AdaptiveVisibilityTileSchemaContractTest {

    @Test
    fun adaptiveVisibilityTileSchemaTravelsWithEveryField() = testCase {
        val schema = given {
            AdaptiveVisibilityTileSchema(
                id = "id",
                tiles = persistentListOf(Contract.tile),
                events = persistentListOf(Contract.event),
                style = StyleSchema(
                    size = SizeSchema(
                        width = SizeSchema.Behavior.Horizontal.Fill(
                            max = 9
                        ),
                        height = SizeSchema.Behavior.Vertical.Fill(
                            max = 10
                        )
                    ),
                    margin = MarginSchema(
                        top = 2,
                        end = 3,
                        bottom = 4,
                        start = 5
                    ),
                    padding = PaddingSchema(
                        top = 6,
                        end = 7,
                        bottom = 8,
                        start = 9
                    ),
                    background = BackgroundSchema.HorizontalGradient(
                        colorStops = persistentListOf(ColorStopSchema(
                            color = ColorSchema.Hex(
                                value = "value"
                            ),
                            stop = 0.875f
                        )),
                        startX = 2,
                        endX = 3,
                        tileMode = TileModeSchema.DECAL,
                        alpha = 0.375f
                    ),
                    border = BorderSchema(
                        color = ColorSchema.Hex(
                            value = "value"
                        ),
                        thickness = 5,
                        radius = RadiusSchema(
                            topStart = 6,
                            topEnd = 7,
                            bottomStart = 8,
                            bottomEnd = 9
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
                        x = 5,
                        y = 6
                    ),
                    shadow = ShadowSchema(
                        elevation = ElevationSchema.Dp(
                            value = 7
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
                                radius = 2
                            ))
                        ),
                        edgeTreatment = BlurEdgeTreatmentSchema.Rectangle
                    )
                ),
                searchableTerms = persistentListOf("searchableTerms"),
                visibility = TileSchema.Visibility.GONE,
                widthVisibility = AdaptiveVisibilityTileSchema.WidthVisibility.VisibleFrom(
                    breakpoint = AdaptiveVisibilityTileSchema.WidthBreakpoint.Compact
                ),
                heightVisibility = AdaptiveVisibilityTileSchema.HeightVisibility.VisibleFrom(
                    breakpoint = AdaptiveVisibilityTileSchema.HeightBreakpoint.Compact
                )
            )
        }

        val wire = whenever { Contract.roundTrip(PolymorphicSerializer(TileSchema::class), schema) }

        then {
            assertEquals(setOf("type", "id", "tiles", "events", "style", "searchableTerms", "visibility", "width_visibility", "height_visibility"), wire.keys)
            assertEquals(schema, wire.decoded)
        }
    }

    @Test
    fun adaptiveVisibilityTileSchemaFillsTheFieldsAPayloadLeavesOut() = testCase {
        val payload = given { """{"type":"AdaptiveVisibility","id":"id","tiles":[{"type":"HorizontalDivider","id":"child","style":{"size":{"width":{"type":"fill"},"height":{"type":"fill"}}},"visibility":"VISIBLE"}],"style":{"size":{"width":{"type":"fill","max":3},"height":{"type":"fill","max":4}},"margin":{"top":5,"end":6,"bottom":7,"start":8},"padding":{"top":9,"end":10,"bottom":2,"start":3},"background":{"type":"horizontal_gradient","colorStops":[{"color":{"type":"hex","value":"value"},"stop":0.25}],"startX":5,"endX":6,"tileMode":"DECAL","alpha":0.625},"border":{"color":{"type":"hex","value":"value"},"thickness":8,"radius":{"topStart":9,"topEnd":10,"bottomStart":2,"bottomEnd":3}},"clip":{"shape":{"type":"circle"}},"windowInsets":{"type":"caption_bar"},"align":{"type":"center_horizontally"},"matchParentSize":true,"alpha":0.5,"rotate":0.625,"scale":{"x":0.75,"y":0.875},"translate":{"x":8,"y":9},"shadow":{"elevation":{"type":"dp","value":10},"shape":{"type":"circle"},"clip":true,"ambientColor":{"type":"hex","value":"value"},"spotColor":{"type":"hex","value":"value"}},"aspectRatio":{"ratio":0.5,"matchHeightConstraintsFirst":true},"zIndex":0.625,"blur":{"radius":{"type":"horizontal_gradient","stops":[{"fraction":0.75,"radius":5}]},"edgeTreatment":{"type":"rectangle"}}},"visibility":"GONE","width_visibility":{"type":"visible_from","breakpoint":{"type":"compact"}},"height_visibility":{"type":"visible_from","breakpoint":{"type":"compact"}}}""" }

        val decoded = whenever { Contract.decode(PolymorphicSerializer(TileSchema::class), payload) }

        then {
            assertEquals(
                AdaptiveVisibilityTileSchema(
                    id = "id",
                    tiles = persistentListOf(Contract.tile),
                    events = null,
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
                    searchableTerms = null,
                    visibility = TileSchema.Visibility.GONE,
                    widthVisibility = AdaptiveVisibilityTileSchema.WidthVisibility.VisibleFrom(
                        breakpoint = AdaptiveVisibilityTileSchema.WidthBreakpoint.Compact
                    ),
                    heightVisibility = AdaptiveVisibilityTileSchema.HeightVisibility.VisibleFrom(
                        breakpoint = AdaptiveVisibilityTileSchema.HeightBreakpoint.Compact
                    )
                ),
                decoded
            )
        }
    }

    @Test
    fun widthVisibilityVisibleFromTravelsWithEveryField() = testCase {
        val schema = given {
            AdaptiveVisibilityTileSchema.WidthVisibility.VisibleFrom(
                breakpoint = AdaptiveVisibilityTileSchema.WidthBreakpoint.Compact
            )
        }

        val wire = whenever { Contract.roundTrip(AdaptiveVisibilityTileSchema.WidthVisibility.serializer(), schema) }

        then {
            assertEquals(setOf("type", "breakpoint"), wire.keys)
            assertEquals(schema, wire.decoded)
        }
    }

    @Test
    fun widthVisibilityVisibleUntilTravelsWithEveryField() = testCase {
        val schema = given {
            AdaptiveVisibilityTileSchema.WidthVisibility.VisibleUntil(
                breakpoint = AdaptiveVisibilityTileSchema.WidthBreakpoint.Compact
            )
        }

        val wire = whenever { Contract.roundTrip(AdaptiveVisibilityTileSchema.WidthVisibility.serializer(), schema) }

        then {
            assertEquals(setOf("type", "breakpoint"), wire.keys)
            assertEquals(schema, wire.decoded)
        }
    }

    @Test
    fun heightVisibilityVisibleFromTravelsWithEveryField() = testCase {
        val schema = given {
            AdaptiveVisibilityTileSchema.HeightVisibility.VisibleFrom(
                breakpoint = AdaptiveVisibilityTileSchema.HeightBreakpoint.Compact
            )
        }

        val wire = whenever { Contract.roundTrip(AdaptiveVisibilityTileSchema.HeightVisibility.serializer(), schema) }

        then {
            assertEquals(setOf("type", "breakpoint"), wire.keys)
            assertEquals(schema, wire.decoded)
        }
    }

    @Test
    fun heightVisibilityVisibleUntilTravelsWithEveryField() = testCase {
        val schema = given {
            AdaptiveVisibilityTileSchema.HeightVisibility.VisibleUntil(
                breakpoint = AdaptiveVisibilityTileSchema.HeightBreakpoint.Compact
            )
        }

        val wire = whenever { Contract.roundTrip(AdaptiveVisibilityTileSchema.HeightVisibility.serializer(), schema) }

        then {
            assertEquals(setOf("type", "breakpoint"), wire.keys)
            assertEquals(schema, wire.decoded)
        }
    }
}
