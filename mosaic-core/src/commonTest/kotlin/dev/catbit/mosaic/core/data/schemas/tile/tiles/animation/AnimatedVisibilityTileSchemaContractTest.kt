package dev.catbit.mosaic.core.data.schemas.tile.tiles.animation

import dev.catbit.mosaic.core.data.schemas.animation.AnimationSpecSchema
import dev.catbit.mosaic.core.data.schemas.animation.EnterTransitionSchema
import dev.catbit.mosaic.core.data.schemas.animation.ExitTransitionSchema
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

class AnimatedVisibilityTileSchemaContractTest {

    @Test
    fun animatedVisibilityTileSchemaTravelsWithEveryField() = testCase {
        val schema = given {
            AnimatedVisibilityTileSchema(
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
                            stop = 0.875f
                        )),
                        startX = 5,
                        endX = 6,
                        tileMode = TileModeSchema.DECAL,
                        alpha = 0.375f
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
                    alpha = 0.25f,
                    rotate = 0.375f,
                    scale = ScaleSchema(
                        x = 0.5f,
                        y = 0.625f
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
                        ratio = 0.25f,
                        matchHeightConstraintsFirst = true
                    ),
                    zIndex = 0.375f,
                    blur = BlurSchema(
                        radius = BlurRadiusSchema.HorizontalGradient(
                            stops = persistentListOf(BlurStopSchema(
                                fraction = 0.5f,
                                radius = 5
                            ))
                        ),
                        edgeTreatment = BlurEdgeTreatmentSchema.Rectangle
                    )
                ),
                searchableTerms = persistentListOf("searchableTerms"),
                visibility = TileSchema.Visibility.GONE,
                visible = false,
                enter = persistentListOf(EnterTransitionSchema.ExpandIn(
                    animationSpec = AnimationSpecSchema.Spring(
                        dampingRatio = 0.75f,
                        stiffness = 0.875f
                    )
                )),
                exit = persistentListOf(ExitTransitionSchema.FadeOut(
                    animationSpec = AnimationSpecSchema.Spring(
                        dampingRatio = 0.125f,
                        stiffness = 0.25f
                    ),
                    targetAlpha = 0.375f
                )),
                animateSize = AnimationSpecSchema.Spring(
                    dampingRatio = 0.5f,
                    stiffness = 0.625f
                ),
                tiles = persistentListOf(Contract.tile)
            )
        }

        val wire = whenever { Contract.roundTrip(PolymorphicSerializer(TileSchema::class), schema) }

        then {
            assertEquals(setOf("type", "id", "events", "style", "searchableTerms", "visibility", "visible", "enter", "exit", "animateSize", "tiles"), wire.keys)
            assertEquals(schema, wire.decoded)
        }
    }

    @Test
    fun animatedVisibilityTileSchemaFillsTheFieldsAPayloadLeavesOut() = testCase {
        val payload = given { """{"type":"AnimatedVisibility","id":"id","style":{"size":{"width":{"type":"fill","max":4},"height":{"type":"fill","max":5}},"margin":{"top":6,"end":7,"bottom":8,"start":9},"padding":{"top":10,"end":2,"bottom":3,"start":4},"background":{"type":"horizontal_gradient","colorStops":[{"color":{"type":"hex","value":"value"},"stop":0.25}],"startX":6,"endX":7,"tileMode":"DECAL","alpha":0.625},"border":{"color":{"type":"hex","value":"value"},"thickness":9,"radius":{"topStart":10,"topEnd":2,"bottomStart":3,"bottomEnd":4}},"clip":{"shape":{"type":"circle"}},"windowInsets":{"type":"caption_bar"},"align":{"type":"center_horizontally"},"matchParentSize":true,"alpha":0.5,"rotate":0.625,"scale":{"x":0.75,"y":0.875},"translate":{"x":9,"y":10},"shadow":{"elevation":{"type":"dp","value":2},"shape":{"type":"circle"},"clip":true,"ambientColor":{"type":"hex","value":"value"},"spotColor":{"type":"hex","value":"value"}},"aspectRatio":{"ratio":0.5,"matchHeightConstraintsFirst":true},"zIndex":0.625,"blur":{"radius":{"type":"horizontal_gradient","stops":[{"fraction":0.75,"radius":6}]},"edgeTreatment":{"type":"rectangle"}}},"visibility":"GONE","enter":[{"type":"expandIn","animationSpec":{"type":"spring","dampingRatio":0.125,"stiffness":0.25}}],"exit":[{"type":"fadeOut","animationSpec":{"type":"spring","dampingRatio":0.375,"stiffness":0.5},"targetAlpha":0.625}],"tiles":[{"type":"HorizontalDivider","id":"child","style":{"size":{"width":{"type":"fill"},"height":{"type":"fill"}}},"visibility":"VISIBLE"}]}""" }

        val decoded = whenever { Contract.decode(PolymorphicSerializer(TileSchema::class), payload) }

        then {
            assertEquals(
                AnimatedVisibilityTileSchema(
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
                                stop = 0.25f
                            )),
                            startX = 6,
                            endX = 7,
                            tileMode = TileModeSchema.DECAL,
                            alpha = 0.625f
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
                        alpha = 0.5f,
                        rotate = 0.625f,
                        scale = ScaleSchema(
                            x = 0.75f,
                            y = 0.875f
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
                            ratio = 0.5f,
                            matchHeightConstraintsFirst = true
                        ),
                        zIndex = 0.625f,
                        blur = BlurSchema(
                            radius = BlurRadiusSchema.HorizontalGradient(
                                stops = persistentListOf(BlurStopSchema(
                                    fraction = 0.75f,
                                    radius = 6
                                ))
                            ),
                            edgeTreatment = BlurEdgeTreatmentSchema.Rectangle
                        )
                    ),
                    searchableTerms = null,
                    visibility = TileSchema.Visibility.GONE,
                    visible = true,
                    enter = persistentListOf(EnterTransitionSchema.ExpandIn(
                        animationSpec = AnimationSpecSchema.Spring(
                            dampingRatio = 0.125f,
                            stiffness = 0.25f
                        )
                    )),
                    exit = persistentListOf(ExitTransitionSchema.FadeOut(
                        animationSpec = AnimationSpecSchema.Spring(
                            dampingRatio = 0.375f,
                            stiffness = 0.5f
                        ),
                        targetAlpha = 0.625f
                    )),
                    animateSize = null,
                    tiles = persistentListOf(Contract.tile)
                ),
                decoded
            )
        }
    }
}
