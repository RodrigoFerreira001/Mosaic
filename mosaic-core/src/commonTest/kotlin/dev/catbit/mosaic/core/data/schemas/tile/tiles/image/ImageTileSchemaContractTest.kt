package dev.catbit.mosaic.core.data.schemas.tile.tiles.image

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
import dev.catbit.mosaic.core.data.schemas.tile.style.ColorFilterSchema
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

class ImageTileSchemaContractTest {

    @Test
    fun imageTileSchemaTravelsWithEveryField() = testCase {
        val schema = given {
            ImageTileSchema(
                id = "id",
                events = persistentListOf(Contract.event),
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
                            stop = 0.125f
                        )),
                        startX = 6,
                        endX = 7,
                        tileMode = TileModeSchema.DECAL,
                        alpha = 0.5f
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
                    alpha = 0.375f,
                    rotate = 0.5f,
                    scale = ScaleSchema(
                        x = 0.625f,
                        y = 0.75f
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
                        ratio = 0.375f,
                        matchHeightConstraintsFirst = true
                    ),
                    zIndex = 0.5f,
                    blur = BlurSchema(
                        radius = BlurRadiusSchema.HorizontalGradient(
                            stops = persistentListOf(BlurStopSchema(
                                fraction = 0.625f,
                                radius = 6
                            ))
                        ),
                        edgeTreatment = BlurEdgeTreatmentSchema.Rectangle
                    )
                ),
                searchableTerms = persistentListOf("searchableTerms"),
                visibility = TileSchema.Visibility.GONE,
                resourceName = "resourceName",
                contentDescription = "contentDescription",
                contentScale = ImageTileSchema.ContentScale.FILL_BOUNDS,
                alpha = 0.875f,
                alignment = AlignmentSchema.TwoDimensional.BottomCenter,
                colorFilter = ColorFilterSchema.Lighting(
                    multiply = ColorSchema.Hex(
                        value = "value"
                    ),
                    add = ColorSchema.Hex(
                        value = "value"
                    )
                )
            )
        }

        val wire = whenever { Contract.roundTrip(PolymorphicSerializer(TileSchema::class), schema) }

        then {
            assertEquals(setOf("type", "id", "events", "style", "searchableTerms", "visibility", "resourceName", "contentDescription", "contentScale", "alpha", "alignment", "colorFilter"), wire.keys)
            assertEquals(schema, wire.decoded)
        }
    }

    @Test
    fun imageTileSchemaFillsTheFieldsAPayloadLeavesOut() = testCase {
        val payload = given { """{"type":"Image","id":"id","style":{"size":{"width":{"type":"fill","max":9},"height":{"type":"fill","max":10}},"margin":{"top":2,"end":3,"bottom":4,"start":5},"padding":{"top":6,"end":7,"bottom":8,"start":9},"background":{"type":"horizontal_gradient","colorStops":[{"color":{"type":"hex","value":"value"},"stop":0.625}],"startX":2,"endX":3,"tileMode":"DECAL","alpha":0.125},"border":{"color":{"type":"hex","value":"value"},"thickness":5,"radius":{"topStart":6,"topEnd":7,"bottomStart":8,"bottomEnd":9}},"clip":{"shape":{"type":"circle"}},"windowInsets":{"type":"caption_bar"},"align":{"type":"center_horizontally"},"matchParentSize":true,"alpha":0.875,"rotate":0.125,"scale":{"x":0.25,"y":0.375},"translate":{"x":5,"y":6},"shadow":{"elevation":{"type":"dp","value":7},"shape":{"type":"circle"},"clip":true,"ambientColor":{"type":"hex","value":"value"},"spotColor":{"type":"hex","value":"value"}},"aspectRatio":{"ratio":0.875,"matchHeightConstraintsFirst":true},"zIndex":0.125,"blur":{"radius":{"type":"horizontal_gradient","stops":[{"fraction":0.25,"radius":2}]},"edgeTreatment":{"type":"rectangle"}}},"visibility":"GONE","resourceName":"resourceName","contentScale":"FILL_BOUNDS","alpha":0.5,"alignment":{"type":"bottom_center"}}""" }

        val decoded = whenever { Contract.decode(PolymorphicSerializer(TileSchema::class), payload) }

        then {
            assertEquals(
                ImageTileSchema(
                    id = "id",
                    events = null,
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
                                stop = 0.625f
                            )),
                            startX = 2,
                            endX = 3,
                            tileMode = TileModeSchema.DECAL,
                            alpha = 0.125f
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
                        alpha = 0.875f,
                        rotate = 0.125f,
                        scale = ScaleSchema(
                            x = 0.25f,
                            y = 0.375f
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
                            ratio = 0.875f,
                            matchHeightConstraintsFirst = true
                        ),
                        zIndex = 0.125f,
                        blur = BlurSchema(
                            radius = BlurRadiusSchema.HorizontalGradient(
                                stops = persistentListOf(BlurStopSchema(
                                    fraction = 0.25f,
                                    radius = 2
                                ))
                            ),
                            edgeTreatment = BlurEdgeTreatmentSchema.Rectangle
                        )
                    ),
                    searchableTerms = null,
                    visibility = TileSchema.Visibility.GONE,
                    resourceName = "resourceName",
                    contentDescription = null,
                    contentScale = ImageTileSchema.ContentScale.FILL_BOUNDS,
                    alpha = 0.5f,
                    alignment = AlignmentSchema.TwoDimensional.BottomCenter,
                    colorFilter = null
                ),
                decoded
            )
        }
    }

    @Test
    fun contentScaleTravelsUnderItsWireNames() = testCase {
        val wire = whenever { Contract.enumWire(ContentScaleWire.serializer(), ::ContentScaleWire, ContentScaleWire::value, ImageTileSchema.ContentScale.entries) }

        then {
            assertEquals(
                mapOf(
                    ImageTileSchema.ContentScale.CROP to "CROP",
                    ImageTileSchema.ContentScale.FIT to "FIT",
                    ImageTileSchema.ContentScale.FILL_HEIGHT to "FILL_HEIGHT",
                    ImageTileSchema.ContentScale.FILL_WIDTH to "FILL_WIDTH",
                    ImageTileSchema.ContentScale.INSIDE to "INSIDE",
                    ImageTileSchema.ContentScale.FILL_BOUNDS to "FILL_BOUNDS"
                ),
                wire.names
            )
            assertEquals(ImageTileSchema.ContentScale.entries, wire.decoded)
        }
    }

    @Serializable
    private class ContentScaleWire(val value: ImageTileSchema.ContentScale)
}
