package dev.catbit.mosaic.core.data.schemas.tile.tiles.navigation

import dev.catbit.mosaic.core.data.schemas.color.ColorSchema
import dev.catbit.mosaic.core.data.schemas.icon.IconSchema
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
import dev.catbit.mosaic.core.data.schemas.tile.style.NavigationDrawerItemColorsSchema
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

class NavigationDrawerItemTileSchemaContractTest {

    @Test
    fun navigationDrawerItemTileSchemaTravelsWithEveryField() = testCase {
        val schema = given {
            NavigationDrawerItemTileSchema(
                id = "id",
                events = persistentListOf(Contract.event),
                style = StyleSchema(
                    size = SizeSchema(
                        width = SizeSchema.Behavior.Horizontal.Fill(
                            max = 6
                        ),
                        height = SizeSchema.Behavior.Vertical.Fill(
                            max = 7
                        )
                    ),
                    margin = MarginSchema(
                        top = 8,
                        end = 9,
                        bottom = 10,
                        start = 2
                    ),
                    padding = PaddingSchema(
                        top = 3,
                        end = 4,
                        bottom = 5,
                        start = 6
                    ),
                    background = BackgroundSchema.HorizontalGradient(
                        colorStops = persistentListOf(ColorStopSchema(
                            color = ColorSchema.Hex(
                                value = "value"
                            ),
                            stop = 0.25f
                        )),
                        startX = 8,
                        endX = 9,
                        tileMode = TileModeSchema.DECAL,
                        alpha = 0.625f
                    ),
                    border = BorderSchema(
                        color = ColorSchema.Hex(
                            value = "value"
                        ),
                        thickness = 2,
                        radius = RadiusSchema(
                            topStart = 3,
                            topEnd = 4,
                            bottomStart = 5,
                            bottomEnd = 6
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
                        x = 2,
                        y = 3
                    ),
                    shadow = ShadowSchema(
                        elevation = ElevationSchema.Dp(
                            value = 4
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
                                radius = 8
                            ))
                        ),
                        edgeTreatment = BlurEdgeTreatmentSchema.Rectangle
                    )
                ),
                searchableTerms = persistentListOf("searchableTerms"),
                visibility = TileSchema.Visibility.GONE,
                label = "label",
                selected = true,
                icon = IconSchema(
                    name = "name",
                    color = ColorSchema.Hex(
                        value = "value"
                    ),
                    size = 9,
                    style = IconSchema.Style.SHARP
                ),
                badge = Contract.tile,
                shape = ShapeSchema.Circle,
                colors = NavigationDrawerItemColorsSchema(
                    selectedContainerColor = ColorSchema.Hex(
                        value = "value"
                    ),
                    unselectedContainerColor = ColorSchema.Hex(
                        value = "value"
                    ),
                    selectedIconColor = ColorSchema.Hex(
                        value = "value"
                    ),
                    unselectedIconColor = ColorSchema.Hex(
                        value = "value"
                    ),
                    selectedTextColor = ColorSchema.Hex(
                        value = "value"
                    ),
                    unselectedTextColor = ColorSchema.Hex(
                        value = "value"
                    ),
                    selectedBadgeColor = ColorSchema.Hex(
                        value = "value"
                    ),
                    unselectedBadgeColor = ColorSchema.Hex(
                        value = "value"
                    )
                ),
                screenId = "screenId",
                navigatorId = "navigatorId"
            )
        }

        val wire = whenever { Contract.roundTrip(PolymorphicSerializer(TileSchema::class), schema) }

        then {
            assertEquals(setOf("type", "id", "events", "style", "searchableTerms", "visibility", "label", "selected", "icon", "badge", "shape", "colors", "screenId", "navigatorId"), wire.keys)
            assertEquals(schema, wire.decoded)
        }
    }

    @Test
    fun navigationDrawerItemTileSchemaFillsTheFieldsAPayloadLeavesOut() = testCase {
        val payload = given { """{"type":"NavigationDrawerItem","id":"id","style":{"size":{"width":{"type":"fill","max":10},"height":{"type":"fill","max":2}},"margin":{"top":3,"end":4,"bottom":5,"start":6},"padding":{"top":7,"end":8,"bottom":9,"start":10},"background":{"type":"horizontal_gradient","colorStops":[{"color":{"type":"hex","value":"value"},"stop":0.625}],"startX":3,"endX":4,"tileMode":"DECAL","alpha":0.125},"border":{"color":{"type":"hex","value":"value"},"thickness":6,"radius":{"topStart":7,"topEnd":8,"bottomStart":9,"bottomEnd":10}},"clip":{"shape":{"type":"circle"}},"windowInsets":{"type":"caption_bar"},"align":{"type":"center_horizontally"},"matchParentSize":true,"alpha":0.875,"rotate":0.125,"scale":{"x":0.25,"y":0.375},"translate":{"x":6,"y":7},"shadow":{"elevation":{"type":"dp","value":8},"shape":{"type":"circle"},"clip":true,"ambientColor":{"type":"hex","value":"value"},"spotColor":{"type":"hex","value":"value"}},"aspectRatio":{"ratio":0.875,"matchHeightConstraintsFirst":true},"zIndex":0.125,"blur":{"radius":{"type":"horizontal_gradient","stops":[{"fraction":0.25,"radius":3}]},"edgeTreatment":{"type":"rectangle"}}},"visibility":"GONE","label":"label","selected":true}""" }

        val decoded = whenever { Contract.decode(PolymorphicSerializer(TileSchema::class), payload) }

        then {
            assertEquals(
                NavigationDrawerItemTileSchema(
                    id = "id",
                    events = null,
                    style = StyleSchema(
                        size = SizeSchema(
                            width = SizeSchema.Behavior.Horizontal.Fill(
                                max = 10
                            ),
                            height = SizeSchema.Behavior.Vertical.Fill(
                                max = 2
                            )
                        ),
                        margin = MarginSchema(
                            top = 3,
                            end = 4,
                            bottom = 5,
                            start = 6
                        ),
                        padding = PaddingSchema(
                            top = 7,
                            end = 8,
                            bottom = 9,
                            start = 10
                        ),
                        background = BackgroundSchema.HorizontalGradient(
                            colorStops = persistentListOf(ColorStopSchema(
                                color = ColorSchema.Hex(
                                    value = "value"
                                ),
                                stop = 0.625f
                            )),
                            startX = 3,
                            endX = 4,
                            tileMode = TileModeSchema.DECAL,
                            alpha = 0.125f
                        ),
                        border = BorderSchema(
                            color = ColorSchema.Hex(
                                value = "value"
                            ),
                            thickness = 6,
                            radius = RadiusSchema(
                                topStart = 7,
                                topEnd = 8,
                                bottomStart = 9,
                                bottomEnd = 10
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
                            x = 6,
                            y = 7
                        ),
                        shadow = ShadowSchema(
                            elevation = ElevationSchema.Dp(
                                value = 8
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
                                    radius = 3
                                ))
                            ),
                            edgeTreatment = BlurEdgeTreatmentSchema.Rectangle
                        )
                    ),
                    searchableTerms = null,
                    visibility = TileSchema.Visibility.GONE,
                    label = "label",
                    selected = true,
                    icon = null,
                    badge = null,
                    shape = null,
                    colors = null,
                    screenId = null,
                    navigatorId = null
                ),
                decoded
            )
        }
    }
}
