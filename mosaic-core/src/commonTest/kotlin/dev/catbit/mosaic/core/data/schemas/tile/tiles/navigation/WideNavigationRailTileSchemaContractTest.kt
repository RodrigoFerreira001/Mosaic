package dev.catbit.mosaic.core.data.schemas.tile.tiles.navigation

import dev.catbit.mosaic.core.data.schemas.color.ColorSchema
import dev.catbit.mosaic.core.data.schemas.icon.IconSchema
import dev.catbit.mosaic.core.data.schemas.tile.TileSchema
import dev.catbit.mosaic.core.data.schemas.tile.placement.AlignmentSchema
import dev.catbit.mosaic.core.data.schemas.tile.placement.ArrangementSchema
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
import dev.catbit.mosaic.core.data.schemas.tile.style.NavigationItemColorsSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.NavigationItemIconPositionSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.PaddingSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.RadiusSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ScaleSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ShadowSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ShapeSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.SizeSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.StyleSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.TileModeSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.TranslateSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.WideNavigationRailColorsSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.WindowInsetsSchema
import dev.catbit.mosaic.core.test.Contract
import dev.catbit.mosaic.test.testCase
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.collections.immutable.persistentListOf
import kotlinx.serialization.PolymorphicSerializer

class WideNavigationRailTileSchemaContractTest {

    @Test
    fun wideNavigationRailTileSchemaTravelsWithEveryField() = testCase {
        val schema = given {
            WideNavigationRailTileSchema(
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
                            stop = 0.375f
                        )),
                        startX = 8,
                        endX = 9,
                        tileMode = TileModeSchema.DECAL,
                        alpha = 0.75f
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
                    alpha = 0.625f,
                    rotate = 0.75f,
                    scale = ScaleSchema(
                        x = 0.875f,
                        y = 0.125f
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
                        ratio = 0.625f,
                        matchHeightConstraintsFirst = true
                    ),
                    zIndex = 0.75f,
                    blur = BlurSchema(
                        radius = BlurRadiusSchema.HorizontalGradient(
                            stops = persistentListOf(BlurStopSchema(
                                fraction = 0.875f,
                                radius = 8
                            ))
                        ),
                        edgeTreatment = BlurEdgeTreatmentSchema.Rectangle
                    )
                ),
                searchableTerms = persistentListOf("searchableTerms"),
                visibility = TileSchema.Visibility.GONE,
                items = persistentListOf(WideNavigationRailTileSchema.WideNavigationRailItem(
                    id = "id",
                    icon = IconSchema(
                        name = "name",
                        color = ColorSchema.Hex(
                            value = "value"
                        ),
                        size = 9,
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
                        size = 10,
                        style = IconSchema.Style.SHARP
                    ),
                    screenId = "screenId",
                    navigatorId = "navigatorId"
                )),
                selectedItemId = "selectedItemId",
                expanded = true,
                header = Contract.tile,
                shape = ShapeSchema.Circle,
                colors = WideNavigationRailColorsSchema(
                    containerColor = ColorSchema.Hex(
                        value = "value"
                    ),
                    contentColor = ColorSchema.Hex(
                        value = "value"
                    ),
                    modalContainerColor = ColorSchema.Hex(
                        value = "value"
                    ),
                    modalScrimColor = ColorSchema.Hex(
                        value = "value"
                    ),
                    modalContentColor = ColorSchema.Hex(
                        value = "value"
                    )
                ),
                itemColors = NavigationItemColorsSchema(
                    selectedIconColor = ColorSchema.Hex(
                        value = "value"
                    ),
                    selectedTextColor = ColorSchema.Hex(
                        value = "value"
                    ),
                    selectedIndicatorColor = ColorSchema.Hex(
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
                containerInsets = WindowInsetsSchema.CaptionBar,
                arrangement = ArrangementSchema.HorizontalOrVertical.Center,
                contentPadding = PaddingSchema(
                    top = 2,
                    end = 3,
                    bottom = 4,
                    start = 5
                ),
                iconPosition = NavigationItemIconPositionSchema.START
            )
        }

        val wire = whenever { Contract.roundTrip(PolymorphicSerializer(TileSchema::class), schema) }

        then {
            assertEquals(setOf("type", "id", "events", "style", "searchableTerms", "visibility", "items", "selectedItemId", "expanded", "header", "shape", "colors", "itemColors", "containerInsets", "arrangement", "contentPadding", "iconPosition"), wire.keys)
            assertEquals(schema, wire.decoded)
        }
    }

    @Test
    fun wideNavigationRailTileSchemaFillsTheFieldsAPayloadLeavesOut() = testCase {
        val payload = given { """{"type":"WideNavigationRail","id":"id","style":{"size":{"width":{"type":"fill","max":6},"height":{"type":"fill","max":7}},"margin":{"top":8,"end":9,"bottom":10,"start":2},"padding":{"top":3,"end":4,"bottom":5,"start":6},"background":{"type":"horizontal_gradient","colorStops":[{"color":{"type":"hex","value":"value"},"stop":0.5}],"startX":8,"endX":9,"tileMode":"DECAL","alpha":0.875},"border":{"color":{"type":"hex","value":"value"},"thickness":2,"radius":{"topStart":3,"topEnd":4,"bottomStart":5,"bottomEnd":6}},"clip":{"shape":{"type":"circle"}},"windowInsets":{"type":"caption_bar"},"align":{"type":"center_horizontally"},"matchParentSize":true,"alpha":0.75,"rotate":0.875,"scale":{"x":0.125,"y":0.25},"translate":{"x":2,"y":3},"shadow":{"elevation":{"type":"dp","value":4},"shape":{"type":"circle"},"clip":true,"ambientColor":{"type":"hex","value":"value"},"spotColor":{"type":"hex","value":"value"}},"aspectRatio":{"ratio":0.75,"matchHeightConstraintsFirst":true},"zIndex":0.875,"blur":{"radius":{"type":"horizontal_gradient","stops":[{"fraction":0.125,"radius":8}]},"edgeTreatment":{"type":"rectangle"}}},"visibility":"GONE","items":[{"id":"id","icon":{"name":"name","color":{"type":"hex","value":"value"},"size":9,"style":"SHARP"},"label":"label","enabled":true,"badgeText":"badgeText","selectedIcon":{"name":"name","color":{"type":"hex","value":"value"},"size":10,"style":"SHARP"},"screenId":"screenId","navigatorId":"navigatorId"}],"selectedItemId":"selectedItemId"}""" }

        val decoded = whenever { Contract.decode(PolymorphicSerializer(TileSchema::class), payload) }

        then {
            assertEquals(
                WideNavigationRailTileSchema(
                    id = "id",
                    events = null,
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
                                stop = 0.5f
                            )),
                            startX = 8,
                            endX = 9,
                            tileMode = TileModeSchema.DECAL,
                            alpha = 0.875f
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
                        alpha = 0.75f,
                        rotate = 0.875f,
                        scale = ScaleSchema(
                            x = 0.125f,
                            y = 0.25f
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
                            ratio = 0.75f,
                            matchHeightConstraintsFirst = true
                        ),
                        zIndex = 0.875f,
                        blur = BlurSchema(
                            radius = BlurRadiusSchema.HorizontalGradient(
                                stops = persistentListOf(BlurStopSchema(
                                    fraction = 0.125f,
                                    radius = 8
                                ))
                            ),
                            edgeTreatment = BlurEdgeTreatmentSchema.Rectangle
                        )
                    ),
                    searchableTerms = null,
                    visibility = TileSchema.Visibility.GONE,
                    items = persistentListOf(WideNavigationRailTileSchema.WideNavigationRailItem(
                        id = "id",
                        icon = IconSchema(
                            name = "name",
                            color = ColorSchema.Hex(
                                value = "value"
                            ),
                            size = 9,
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
                            size = 10,
                            style = IconSchema.Style.SHARP
                        ),
                        screenId = "screenId",
                        navigatorId = "navigatorId"
                    )),
                    selectedItemId = "selectedItemId",
                    expanded = null,
                    header = null,
                    shape = null,
                    colors = null,
                    itemColors = null,
                    containerInsets = null,
                    arrangement = null,
                    contentPadding = null,
                    iconPosition = null
                ),
                decoded
            )
        }
    }

    @Test
    fun wideNavigationRailItemTravelsWithEveryField() = testCase {
        val schema = given {
            WideNavigationRailTileSchema.WideNavigationRailItem(
                id = "id",
                icon = IconSchema(
                    name = "name",
                    color = ColorSchema.Hex(
                        value = "value"
                    ),
                    size = 2,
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
                    size = 3,
                    style = IconSchema.Style.SHARP
                ),
                screenId = "screenId",
                navigatorId = "navigatorId"
            )
        }

        val wire = whenever { Contract.roundTrip(WideNavigationRailTileSchema.WideNavigationRailItem.serializer(), schema) }

        then {
            assertEquals(setOf("id", "icon", "label", "enabled", "badgeText", "selectedIcon", "screenId", "navigatorId"), wire.keys)
            assertEquals(schema, wire.decoded)
        }
    }

    @Test
    fun wideNavigationRailItemFillsTheFieldsAPayloadLeavesOut() = testCase {
        val payload = given { """{"id":"id","icon":{"name":"name","color":{"type":"hex","value":"value"},"size":4,"style":"SHARP"}}""" }

        val decoded = whenever { Contract.decode(WideNavigationRailTileSchema.WideNavigationRailItem.serializer(), payload) }

        then {
            assertEquals(
                WideNavigationRailTileSchema.WideNavigationRailItem(
                    id = "id",
                    icon = IconSchema(
                        name = "name",
                        color = ColorSchema.Hex(
                            value = "value"
                        ),
                        size = 4,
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
