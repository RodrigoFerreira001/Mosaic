package dev.catbit.mosaic.core.data.schemas.tile.tiles.animation

import dev.catbit.mosaic.core.data.schemas.animation.AnimatedValuesSchema
import dev.catbit.mosaic.core.data.schemas.animation.AnimationDirection
import dev.catbit.mosaic.core.data.schemas.animation.AnimationIterations
import dev.catbit.mosaic.core.data.schemas.animation.AnimationKeyframeSchema
import dev.catbit.mosaic.core.data.schemas.animation.AnimationSpecSchema
import dev.catbit.mosaic.core.data.schemas.animation.EasingType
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

class AnimatedTransformTileSchemaContractTest {

    @Test
    fun animatedTransformTileSchemaTravelsWithEveryField() = testCase {
        val schema = given {
            AnimatedTransformTileSchema(
                id = "id",
                events = persistentListOf(Contract.event),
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
                            stop = 0.875f
                        )),
                        startX = 4,
                        endX = 5,
                        tileMode = TileModeSchema.DECAL,
                        alpha = 0.375f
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
                    alpha = 0.25f,
                    rotate = 0.375f,
                    scale = ScaleSchema(
                        x = 0.5f,
                        y = 0.625f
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
                        ratio = 0.25f,
                        matchHeightConstraintsFirst = true
                    ),
                    zIndex = 0.375f,
                    blur = BlurSchema(
                        radius = BlurRadiusSchema.HorizontalGradient(
                            stops = persistentListOf(BlurStopSchema(
                                fraction = 0.5f,
                                radius = 4
                            ))
                        ),
                        edgeTreatment = BlurEdgeTreatmentSchema.Rectangle
                    )
                ),
                searchableTerms = persistentListOf("searchableTerms"),
                visibility = TileSchema.Visibility.GONE,
                from = AnimatedValuesSchema(
                    alpha = 0.75f,
                    rotationX = 0.875f,
                    rotationY = 0.125f,
                    rotationZ = 0.25f,
                    scaleX = 0.375f,
                    scaleY = 0.5f,
                    translationX = 0.625f,
                    translationY = 0.75f
                ),
                to = AnimatedValuesSchema(
                    alpha = 0.875f,
                    rotationX = 0.125f,
                    rotationY = 0.25f,
                    rotationZ = 0.375f,
                    scaleX = 0.5f,
                    scaleY = 0.625f,
                    translationX = 0.75f,
                    translationY = 0.875f
                ),
                keyframes = persistentListOf(AnimationKeyframeSchema(
                    fraction = 0.125f,
                    values = AnimatedValuesSchema(
                        alpha = 0.25f,
                        rotationX = 0.375f,
                        rotationY = 0.5f,
                        rotationZ = 0.625f,
                        scaleX = 0.75f,
                        scaleY = 0.875f,
                        translationX = 0.125f,
                        translationY = 0.25f
                    )
                )),
                spec = AnimationSpecSchema.Spring(
                    dampingRatio = 0.375f,
                    stiffness = 0.5f
                ),
                iterations = AnimationIterations.Finite(
                    count = 5
                ),
                direction = AnimationDirection.Alternate,
                delayMillis = 6,
                autoPlay = true,
                transformOriginX = 0.875f,
                transformOriginY = 0.125f,
                tiles = persistentListOf(Contract.tile)
            )
        }

        val wire = whenever { Contract.roundTrip(PolymorphicSerializer(TileSchema::class), schema) }

        then {
            assertEquals(setOf("type", "id", "events", "style", "searchableTerms", "visibility", "from", "to", "keyframes", "spec", "iterations", "direction", "delayMillis", "autoPlay", "transformOriginX", "transformOriginY", "tiles"), wire.keys)
            assertEquals(schema, wire.decoded)
        }
    }

    @Test
    fun animatedTransformTileSchemaFillsTheFieldsAPayloadLeavesOut() = testCase {
        val payload = given { """{"type":"AnimatedTransform","id":"id","style":{"size":{"width":{"type":"fill","max":9},"height":{"type":"fill","max":10}},"margin":{"top":2,"end":3,"bottom":4,"start":5},"padding":{"top":6,"end":7,"bottom":8,"start":9},"background":{"type":"horizontal_gradient","colorStops":[{"color":{"type":"hex","value":"value"},"stop":0.625}],"startX":2,"endX":3,"tileMode":"DECAL","alpha":0.125},"border":{"color":{"type":"hex","value":"value"},"thickness":5,"radius":{"topStart":6,"topEnd":7,"bottomStart":8,"bottomEnd":9}},"clip":{"shape":{"type":"circle"}},"windowInsets":{"type":"caption_bar"},"align":{"type":"center_horizontally"},"matchParentSize":true,"alpha":0.875,"rotate":0.125,"scale":{"x":0.25,"y":0.375},"translate":{"x":5,"y":6},"shadow":{"elevation":{"type":"dp","value":7},"shape":{"type":"circle"},"clip":true,"ambientColor":{"type":"hex","value":"value"},"spotColor":{"type":"hex","value":"value"}},"aspectRatio":{"ratio":0.875,"matchHeightConstraintsFirst":true},"zIndex":0.125,"blur":{"radius":{"type":"horizontal_gradient","stops":[{"fraction":0.25,"radius":2}]},"edgeTreatment":{"type":"rectangle"}}},"visibility":"GONE","tiles":[{"type":"HorizontalDivider","id":"child","style":{"size":{"width":{"type":"fill"},"height":{"type":"fill"}}},"visibility":"VISIBLE"}]}""" }

        val decoded = whenever { Contract.decode(PolymorphicSerializer(TileSchema::class), payload) }

        then {
            assertEquals(
                AnimatedTransformTileSchema(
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
                    from = AnimatedValuesSchema(
                        alpha = null,
                        rotationX = null,
                        rotationY = null,
                        rotationZ = null,
                        scaleX = null,
                        scaleY = null,
                        translationX = null,
                        translationY = null
                    ),
                    to = AnimatedValuesSchema(
                        alpha = null,
                        rotationX = null,
                        rotationY = null,
                        rotationZ = null,
                        scaleX = null,
                        scaleY = null,
                        translationX = null,
                        translationY = null
                    ),
                    keyframes = null,
                    spec = AnimationSpecSchema.Tween(
                        durationMillis = 300,
                        delayMillis = 0,
                        easing = EasingType.FAST_OUT_SLOW_IN
                    ),
                    iterations = AnimationIterations.Finite(
                        count = 1
                    ),
                    direction = AnimationDirection.Normal,
                    delayMillis = 0,
                    autoPlay = false,
                    transformOriginX = 0.5f,
                    transformOriginY = 0.5f,
                    tiles = persistentListOf(Contract.tile)
                ),
                decoded
            )
        }
    }
}
