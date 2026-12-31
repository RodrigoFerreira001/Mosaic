package dev.catbit.mosaic.core.data.schemas.tile.tiles.navigation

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

class ModalNavigationDrawerTileSchemaContractTest {

    @Test
    fun modalNavigationDrawerTileSchemaTravelsWithEveryField() = testCase {
        val schema = given {
            ModalNavigationDrawerTileSchema(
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
                            stop = 0.75f
                        )),
                        startX = 5,
                        endX = 6,
                        tileMode = TileModeSchema.DECAL,
                        alpha = 0.25f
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
                    alpha = 0.125f,
                    rotate = 0.25f,
                    scale = ScaleSchema(
                        x = 0.375f,
                        y = 0.5f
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
                        ratio = 0.125f,
                        matchHeightConstraintsFirst = true
                    ),
                    zIndex = 0.25f,
                    blur = BlurSchema(
                        radius = BlurRadiusSchema.HorizontalGradient(
                            stops = persistentListOf(BlurStopSchema(
                                fraction = 0.375f,
                                radius = 5
                            ))
                        ),
                        edgeTreatment = BlurEdgeTreatmentSchema.Rectangle
                    )
                ),
                searchableTerms = persistentListOf("searchableTerms"),
                visibility = TileSchema.Visibility.GONE,
                drawerContent = persistentListOf(Contract.tile),
                content = persistentListOf(Contract.tile),
                opened = true,
                gesturesEnabled = true,
                scrimColor = ColorSchema.Hex(
                    value = "value"
                ),
                drawerShape = ShapeSchema.Circle,
                drawerContainerColor = ColorSchema.Hex(
                    value = "value"
                ),
                drawerContentColor = ColorSchema.Hex(
                    value = "value"
                ),
                drawerTonalElevation = ElevationSchema.Dp(
                    value = 6
                )
            )
        }

        val wire = whenever { Contract.roundTrip(PolymorphicSerializer(TileSchema::class), schema) }

        then {
            assertEquals(setOf("type", "id", "events", "style", "searchableTerms", "visibility", "drawerContent", "content", "opened", "gesturesEnabled", "scrimColor", "drawerShape", "drawerContainerColor", "drawerContentColor", "drawerTonalElevation"), wire.keys)
            assertEquals(schema, wire.decoded)
        }
    }

    @Test
    fun modalNavigationDrawerTileSchemaFillsTheFieldsAPayloadLeavesOut() = testCase {
        val payload = given { """{"type":"ModalNavigationDrawer","id":"id","style":{"size":{"width":{"type":"fill","max":7},"height":{"type":"fill","max":8}},"margin":{"top":9,"end":10,"bottom":2,"start":3},"padding":{"top":4,"end":5,"bottom":6,"start":7},"background":{"type":"horizontal_gradient","colorStops":[{"color":{"type":"hex","value":"value"},"stop":0.25}],"startX":9,"endX":10,"tileMode":"DECAL","alpha":0.625},"border":{"color":{"type":"hex","value":"value"},"thickness":3,"radius":{"topStart":4,"topEnd":5,"bottomStart":6,"bottomEnd":7}},"clip":{"shape":{"type":"circle"}},"windowInsets":{"type":"caption_bar"},"align":{"type":"center_horizontally"},"matchParentSize":true,"alpha":0.5,"rotate":0.625,"scale":{"x":0.75,"y":0.875},"translate":{"x":3,"y":4},"shadow":{"elevation":{"type":"dp","value":5},"shape":{"type":"circle"},"clip":true,"ambientColor":{"type":"hex","value":"value"},"spotColor":{"type":"hex","value":"value"}},"aspectRatio":{"ratio":0.5,"matchHeightConstraintsFirst":true},"zIndex":0.625,"blur":{"radius":{"type":"horizontal_gradient","stops":[{"fraction":0.75,"radius":9}]},"edgeTreatment":{"type":"rectangle"}}},"visibility":"GONE","drawerContent":[{"type":"HorizontalDivider","id":"child","style":{"size":{"width":{"type":"fill"},"height":{"type":"fill"}}},"visibility":"VISIBLE"}],"content":[{"type":"HorizontalDivider","id":"child","style":{"size":{"width":{"type":"fill"},"height":{"type":"fill"}}},"visibility":"VISIBLE"}]}""" }

        val decoded = whenever { Contract.decode(PolymorphicSerializer(TileSchema::class), payload) }

        then {
            assertEquals(
                ModalNavigationDrawerTileSchema(
                    id = "id",
                    events = null,
                    style = StyleSchema(
                        size = SizeSchema(
                            width = SizeSchema.Behavior.Horizontal.Fill(
                                max = 7
                            ),
                            height = SizeSchema.Behavior.Vertical.Fill(
                                max = 8
                            )
                        ),
                        margin = MarginSchema(
                            top = 9,
                            end = 10,
                            bottom = 2,
                            start = 3
                        ),
                        padding = PaddingSchema(
                            top = 4,
                            end = 5,
                            bottom = 6,
                            start = 7
                        ),
                        background = BackgroundSchema.HorizontalGradient(
                            colorStops = persistentListOf(ColorStopSchema(
                                color = ColorSchema.Hex(
                                    value = "value"
                                ),
                                stop = 0.25f
                            )),
                            startX = 9,
                            endX = 10,
                            tileMode = TileModeSchema.DECAL,
                            alpha = 0.625f
                        ),
                        border = BorderSchema(
                            color = ColorSchema.Hex(
                                value = "value"
                            ),
                            thickness = 3,
                            radius = RadiusSchema(
                                topStart = 4,
                                topEnd = 5,
                                bottomStart = 6,
                                bottomEnd = 7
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
                            x = 3,
                            y = 4
                        ),
                        shadow = ShadowSchema(
                            elevation = ElevationSchema.Dp(
                                value = 5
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
                                    radius = 9
                                ))
                            ),
                            edgeTreatment = BlurEdgeTreatmentSchema.Rectangle
                        )
                    ),
                    searchableTerms = null,
                    visibility = TileSchema.Visibility.GONE,
                    drawerContent = persistentListOf(Contract.tile),
                    content = persistentListOf(Contract.tile),
                    opened = null,
                    gesturesEnabled = null,
                    scrimColor = null,
                    drawerShape = null,
                    drawerContainerColor = null,
                    drawerContentColor = null,
                    drawerTonalElevation = null
                ),
                decoded
            )
        }
    }
}
