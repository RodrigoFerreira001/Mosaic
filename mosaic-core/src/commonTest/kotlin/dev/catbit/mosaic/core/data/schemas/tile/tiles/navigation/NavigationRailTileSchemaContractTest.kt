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
import dev.catbit.mosaic.core.data.schemas.tile.style.NavigationRailItemColorsSchema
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

class NavigationRailTileSchemaContractTest {

    @Test
    fun navigationRailTileSchemaTravelsWithEveryField() = testCase {
        val schema = given {
            NavigationRailTileSchema(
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
                            stop = 0.875f
                        )),
                        startX = 6,
                        endX = 7,
                        tileMode = TileModeSchema.DECAL,
                        alpha = 0.375f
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
                    alpha = 0.25f,
                    rotate = 0.375f,
                    scale = ScaleSchema(
                        x = 0.5f,
                        y = 0.625f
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
                        ratio = 0.25f,
                        matchHeightConstraintsFirst = true
                    ),
                    zIndex = 0.375f,
                    blur = BlurSchema(
                        radius = BlurRadiusSchema.HorizontalGradient(
                            stops = persistentListOf(BlurStopSchema(
                                fraction = 0.5f,
                                radius = 6
                            ))
                        ),
                        edgeTreatment = BlurEdgeTreatmentSchema.Rectangle
                    )
                ),
                searchableTerms = persistentListOf("searchableTerms"),
                visibility = TileSchema.Visibility.GONE,
                items = persistentListOf(NavigationRailTileSchema.NavigationRailItem(
                    id = "id",
                    icon = IconSchema(
                        name = "name",
                        color = ColorSchema.Hex(
                            value = "value"
                        ),
                        size = 7,
                        style = IconSchema.Style.SHARP
                    ),
                    label = "label",
                    enabled = true,
                    badgeText = "badgeText",
                    selectedIcon = IconSchema(
                        name = "name",
                        color = ColorSchema.Hex(
                            value = "value"
                        ),
                        size = 8,
                        style = IconSchema.Style.SHARP
                    ),
                    screenId = "screenId",
                    navigatorId = "navigatorId"
                )),
                selectedItemId = "selectedItemId",
                header = Contract.tile,
                footer = Contract.tile,
                containerColor = ColorSchema.Hex(
                    value = "value"
                ),
                contentColor = ColorSchema.Hex(
                    value = "value"
                ),
                containerInsets = WindowInsetsSchema.CaptionBar,
                colors = NavigationRailItemColorsSchema(
                    selectedIconColor = ColorSchema.Hex(
                        value = "value"
                    ),
                    selectedTextColor = ColorSchema.Hex(
                        value = "value"
                    ),
                    indicatorColor = ColorSchema.Hex(
                        value = "value"
                    ),
                    unselectedIconColor = ColorSchema.Hex(
                        value = "value"
                    ),
                    unselectedTextColor = ColorSchema.Hex(
                        value = "value"
                    ),
                    disabledIconColor = ColorSchema.Hex(
                        value = "value"
                    ),
                    disabledTextColor = ColorSchema.Hex(
                        value = "value"
                    )
                ),
                alwaysShowLabel = true
            )
        }

        val wire = whenever { Contract.roundTrip(PolymorphicSerializer(TileSchema::class), schema) }

        then {
            assertEquals(setOf("type", "id", "events", "style", "searchableTerms", "visibility", "items", "selectedItemId", "header", "footer", "containerColor", "contentColor", "containerInsets", "colors", "alwaysShowLabel"), wire.keys)
            assertEquals(schema, wire.decoded)
        }
    }

    @Test
    fun navigationRailTileSchemaFillsTheFieldsAPayloadLeavesOut() = testCase {
        val payload = given { """{"type":"NavigationRail","id":"id","style":{"size":{"width":{"type":"fill","max":9},"height":{"type":"fill","max":10}},"margin":{"top":2,"end":3,"bottom":4,"start":5},"padding":{"top":6,"end":7,"bottom":8,"start":9},"background":{"type":"horizontal_gradient","colorStops":[{"color":{"type":"hex","value":"value"},"stop":0.5}],"startX":2,"endX":3,"tileMode":"DECAL","alpha":0.875},"border":{"color":{"type":"hex","value":"value"},"thickness":5,"radius":{"topStart":6,"topEnd":7,"bottomStart":8,"bottomEnd":9}},"clip":{"shape":{"type":"circle"}},"windowInsets":{"type":"caption_bar"},"align":{"type":"center_horizontally"},"matchParentSize":true,"alpha":0.75,"rotate":0.875,"scale":{"x":0.125,"y":0.25},"translate":{"x":5,"y":6},"shadow":{"elevation":{"type":"dp","value":7},"shape":{"type":"circle"},"clip":true,"ambientColor":{"type":"hex","value":"value"},"spotColor":{"type":"hex","value":"value"}},"aspectRatio":{"ratio":0.75,"matchHeightConstraintsFirst":true},"zIndex":0.875,"blur":{"radius":{"type":"horizontal_gradient","stops":[{"fraction":0.125,"radius":2}]},"edgeTreatment":{"type":"rectangle"}}},"visibility":"GONE","items":[{"id":"id","icon":{"name":"name","color":{"type":"hex","value":"value"},"size":3,"style":"SHARP"},"label":"label","enabled":true,"badgeText":"badgeText","selectedIcon":{"name":"name","color":{"type":"hex","value":"value"},"size":4,"style":"SHARP"},"screenId":"screenId","navigatorId":"navigatorId"}],"selectedItemId":"selectedItemId"}""" }

        val decoded = whenever { Contract.decode(PolymorphicSerializer(TileSchema::class), payload) }

        then {
            assertEquals(
                NavigationRailTileSchema(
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
                                stop = 0.5f
                            )),
                            startX = 2,
                            endX = 3,
                            tileMode = TileModeSchema.DECAL,
                            alpha = 0.875f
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
                        alpha = 0.75f,
                        rotate = 0.875f,
                        scale = ScaleSchema(
                            x = 0.125f,
                            y = 0.25f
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
                            ratio = 0.75f,
                            matchHeightConstraintsFirst = true
                        ),
                        zIndex = 0.875f,
                        blur = BlurSchema(
                            radius = BlurRadiusSchema.HorizontalGradient(
                                stops = persistentListOf(BlurStopSchema(
                                    fraction = 0.125f,
                                    radius = 2
                                ))
                            ),
                            edgeTreatment = BlurEdgeTreatmentSchema.Rectangle
                        )
                    ),
                    searchableTerms = null,
                    visibility = TileSchema.Visibility.GONE,
                    items = persistentListOf(NavigationRailTileSchema.NavigationRailItem(
                        id = "id",
                        icon = IconSchema(
                            name = "name",
                            color = ColorSchema.Hex(
                                value = "value"
                            ),
                            size = 3,
                            style = IconSchema.Style.SHARP
                        ),
                        label = "label",
                        enabled = true,
                        badgeText = "badgeText",
                        selectedIcon = IconSchema(
                            name = "name",
                            color = ColorSchema.Hex(
                                value = "value"
                            ),
                            size = 4,
                            style = IconSchema.Style.SHARP
                        ),
                        screenId = "screenId",
                        navigatorId = "navigatorId"
                    )),
                    selectedItemId = "selectedItemId",
                    header = null,
                    footer = null,
                    containerColor = null,
                    contentColor = null,
                    containerInsets = null,
                    colors = null,
                    alwaysShowLabel = null
                ),
                decoded
            )
        }
    }

    @Test
    fun navigationRailItemTravelsWithEveryField() = testCase {
        val schema = given {
            NavigationRailTileSchema.NavigationRailItem(
                id = "id",
                icon = IconSchema(
                    name = "name",
                    color = ColorSchema.Hex(
                        value = "value"
                    ),
                    size = 5,
                    style = IconSchema.Style.SHARP
                ),
                label = "label",
                enabled = true,
                badgeText = "badgeText",
                selectedIcon = IconSchema(
                    name = "name",
                    color = ColorSchema.Hex(
                        value = "value"
                    ),
                    size = 6,
                    style = IconSchema.Style.SHARP
                ),
                screenId = "screenId",
                navigatorId = "navigatorId"
            )
        }

        val wire = whenever { Contract.roundTrip(NavigationRailTileSchema.NavigationRailItem.serializer(), schema) }

        then {
            assertEquals(setOf("id", "icon", "label", "enabled", "badgeText", "selectedIcon", "screenId", "navigatorId"), wire.keys)
            assertEquals(schema, wire.decoded)
        }
    }

    @Test
    fun navigationRailItemFillsTheFieldsAPayloadLeavesOut() = testCase {
        val payload = given { """{"id":"id","icon":{"name":"name","color":{"type":"hex","value":"value"},"size":7,"style":"SHARP"}}""" }

        val decoded = whenever { Contract.decode(NavigationRailTileSchema.NavigationRailItem.serializer(), payload) }

        then {
            assertEquals(
                NavigationRailTileSchema.NavigationRailItem(
                    id = "id",
                    icon = IconSchema(
                        name = "name",
                        color = ColorSchema.Hex(
                            value = "value"
                        ),
                        size = 7,
                        style = IconSchema.Style.SHARP
                    ),
                    label = null,
                    enabled = null,
                    badgeText = null,
                    selectedIcon = null,
                    screenId = null,
                    navigatorId = null
                ),
                decoded
            )
        }
    }
}
