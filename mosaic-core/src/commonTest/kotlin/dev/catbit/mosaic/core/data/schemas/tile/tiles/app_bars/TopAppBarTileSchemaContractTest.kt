package dev.catbit.mosaic.core.data.schemas.tile.tiles.app_bars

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
import dev.catbit.mosaic.core.data.schemas.tile.style.TopAppBarColorsSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.TranslateSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.WindowInsetsSchema
import dev.catbit.mosaic.core.test.Contract
import dev.catbit.mosaic.test.testCase
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.serialization.Serializable
import kotlinx.collections.immutable.persistentListOf
import kotlinx.serialization.PolymorphicSerializer
import kotlinx.serialization.serializer

class TopAppBarTileSchemaContractTest {

    @Test
    fun topAppBarTileSchemaTravelsWithEveryField() = testCase {
        val schema = given {
            TopAppBarTileSchema(
                id = "id",
                events = persistentListOf(Contract.event),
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
                            stop = 0.75f
                        )),
                        startX = 9,
                        endX = 10,
                        tileMode = TileModeSchema.DECAL,
                        alpha = 0.25f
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
                    alpha = 0.125f,
                    rotate = 0.25f,
                    scale = ScaleSchema(
                        x = 0.375f,
                        y = 0.5f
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
                        ratio = 0.125f,
                        matchHeightConstraintsFirst = true
                    ),
                    zIndex = 0.25f,
                    blur = BlurSchema(
                        radius = BlurRadiusSchema.HorizontalGradient(
                            stops = persistentListOf(BlurStopSchema(
                                fraction = 0.375f,
                                radius = 9
                            ))
                        ),
                        edgeTreatment = BlurEdgeTreatmentSchema.Rectangle
                    )
                ),
                searchableTerms = persistentListOf("searchableTerms"),
                visibility = TileSchema.Visibility.GONE,
                title = Contract.tile,
                navigationIcon = Contract.tile,
                actions = persistentListOf(Contract.tile),
                barStyle = TopAppBarTileSchema.TopAppBarStyle.LARGE,
                colors = TopAppBarColorsSchema(
                    containerColor = ColorSchema.Hex(
                        value = "value"
                    ),
                    scrolledContainerColor = ColorSchema.Hex(
                        value = "value"
                    ),
                    navigationIconContentColor = ColorSchema.Hex(
                        value = "value"
                    ),
                    titleContentColor = ColorSchema.Hex(
                        value = "value"
                    ),
                    actionIconContentColor = ColorSchema.Hex(
                        value = "value"
                    ),
                    subtitleContentColor = ColorSchema.Hex(
                        value = "value"
                    )
                ),
                containerInsets = WindowInsetsSchema.CaptionBar,
                expandedHeight = 10,
                collapsedHeight = 2,
                contentPadding = PaddingSchema(
                    top = 3,
                    end = 4,
                    bottom = 5,
                    start = 6
                ),
                subtitle = Contract.tile,
                titleHorizontalAlignment = AlignmentSchema.Horizontal.Center,
                scrollBehavior = TopAppBarTileSchema.TopAppBarScrollBehaviorSchema.EXIT_UNTIL_COLLAPSED
            )
        }

        val wire = whenever { Contract.roundTrip(PolymorphicSerializer(TileSchema::class), schema) }

        then {
            assertEquals(setOf("type", "id", "events", "style", "searchableTerms", "visibility", "title", "navigationIcon", "actions", "barStyle", "colors", "containerInsets", "expandedHeight", "collapsedHeight", "contentPadding", "subtitle", "titleHorizontalAlignment", "scrollBehavior"), wire.keys)
            assertEquals(schema, wire.decoded)
        }
    }

    @Test
    fun topAppBarTileSchemaFillsTheFieldsAPayloadLeavesOut() = testCase {
        val payload = given { """{"type":"TopAppBar","id":"id","style":{"size":{"width":{"type":"fill","max":7},"height":{"type":"fill","max":8}},"margin":{"top":9,"end":10,"bottom":2,"start":3},"padding":{"top":4,"end":5,"bottom":6,"start":7},"background":{"type":"horizontal_gradient","colorStops":[{"color":{"type":"hex","value":"value"},"stop":0.875}],"startX":9,"endX":10,"tileMode":"DECAL","alpha":0.375},"border":{"color":{"type":"hex","value":"value"},"thickness":3,"radius":{"topStart":4,"topEnd":5,"bottomStart":6,"bottomEnd":7}},"clip":{"shape":{"type":"circle"}},"windowInsets":{"type":"caption_bar"},"align":{"type":"center_horizontally"},"matchParentSize":true,"alpha":0.25,"rotate":0.375,"scale":{"x":0.5,"y":0.625},"translate":{"x":3,"y":4},"shadow":{"elevation":{"type":"dp","value":5},"shape":{"type":"circle"},"clip":true,"ambientColor":{"type":"hex","value":"value"},"spotColor":{"type":"hex","value":"value"}},"aspectRatio":{"ratio":0.25,"matchHeightConstraintsFirst":true},"zIndex":0.375,"blur":{"radius":{"type":"horizontal_gradient","stops":[{"fraction":0.5,"radius":9}]},"edgeTreatment":{"type":"rectangle"}}},"visibility":"GONE","title":{"type":"HorizontalDivider","id":"child","style":{"size":{"width":{"type":"fill"},"height":{"type":"fill"}}},"visibility":"VISIBLE"}}""" }

        val decoded = whenever { Contract.decode(PolymorphicSerializer(TileSchema::class), payload) }

        then {
            assertEquals(
                TopAppBarTileSchema(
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
                                stop = 0.875f
                            )),
                            startX = 9,
                            endX = 10,
                            tileMode = TileModeSchema.DECAL,
                            alpha = 0.375f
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
                        alpha = 0.25f,
                        rotate = 0.375f,
                        scale = ScaleSchema(
                            x = 0.5f,
                            y = 0.625f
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
                            ratio = 0.25f,
                            matchHeightConstraintsFirst = true
                        ),
                        zIndex = 0.375f,
                        blur = BlurSchema(
                            radius = BlurRadiusSchema.HorizontalGradient(
                                stops = persistentListOf(BlurStopSchema(
                                    fraction = 0.5f,
                                    radius = 9
                                ))
                            ),
                            edgeTreatment = BlurEdgeTreatmentSchema.Rectangle
                        )
                    ),
                    searchableTerms = null,
                    visibility = TileSchema.Visibility.GONE,
                    title = Contract.tile,
                    navigationIcon = null,
                    actions = null,
                    barStyle = TopAppBarTileSchema.TopAppBarStyle.DEFAULT,
                    colors = null,
                    containerInsets = null,
                    expandedHeight = null,
                    collapsedHeight = null,
                    contentPadding = null,
                    subtitle = null,
                    titleHorizontalAlignment = null,
                    scrollBehavior = null
                ),
                decoded
            )
        }
    }

    @Test
    fun topAppBarStyleTravelsUnderItsWireNames() = testCase {
        val wire = whenever { Contract.enumWire(TopAppBarStyleWire.serializer(), ::TopAppBarStyleWire, TopAppBarStyleWire::value, TopAppBarTileSchema.TopAppBarStyle.entries) }

        then {
            assertEquals(
                mapOf(
                    TopAppBarTileSchema.TopAppBarStyle.DEFAULT to "DEFAULT",
                    TopAppBarTileSchema.TopAppBarStyle.CENTER_ALIGNED to "CENTER_ALIGNED",
                    TopAppBarTileSchema.TopAppBarStyle.MEDIUM to "MEDIUM",
                    TopAppBarTileSchema.TopAppBarStyle.LARGE to "LARGE"
                ),
                wire.names
            )
            assertEquals(TopAppBarTileSchema.TopAppBarStyle.entries, wire.decoded)
        }
    }

    @Test
    fun topAppBarScrollBehaviorSchemaTravelsUnderItsWireNames() = testCase {
        val wire = whenever { Contract.enumWire(serializer<TopAppBarTileSchema.TopAppBarScrollBehaviorSchema>(), TopAppBarTileSchema.TopAppBarScrollBehaviorSchema.entries) }

        then {
            assertEquals(
                mapOf(
                    TopAppBarTileSchema.TopAppBarScrollBehaviorSchema.PINNED to "pinned",
                    TopAppBarTileSchema.TopAppBarScrollBehaviorSchema.ENTER_ALWAYS to "enter_always",
                    TopAppBarTileSchema.TopAppBarScrollBehaviorSchema.EXIT_UNTIL_COLLAPSED to "exit_until_collapsed"
                ),
                wire.names
            )
            assertEquals(TopAppBarTileSchema.TopAppBarScrollBehaviorSchema.entries, wire.decoded)
        }
    }

    @Serializable
    private class TopAppBarStyleWire(val value: TopAppBarTileSchema.TopAppBarStyle)
}
