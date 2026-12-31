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
import dev.catbit.mosaic.core.data.schemas.tile.style.WindowInsetsSchema
import dev.catbit.mosaic.core.test.Contract
import dev.catbit.mosaic.test.testCase
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.serialization.Serializable
import kotlinx.collections.immutable.persistentListOf
import kotlinx.serialization.PolymorphicSerializer

class ShortNavigationBarTileSchemaContractTest {

    @Test
    fun shortNavigationBarTileSchemaTravelsWithEveryField() = testCase {
        val schema = given {
            ShortNavigationBarTileSchema(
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
                            stop = 0.125f
                        )),
                        startX = 8,
                        endX = 9,
                        tileMode = TileModeSchema.DECAL,
                        alpha = 0.5f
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
                    alpha = 0.375f,
                    rotate = 0.5f,
                    scale = ScaleSchema(
                        x = 0.625f,
                        y = 0.75f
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
                        ratio = 0.375f,
                        matchHeightConstraintsFirst = true
                    ),
                    zIndex = 0.5f,
                    blur = BlurSchema(
                        radius = BlurRadiusSchema.HorizontalGradient(
                            stops = persistentListOf(BlurStopSchema(
                                fraction = 0.625f,
                                radius = 8
                            ))
                        ),
                        edgeTreatment = BlurEdgeTreatmentSchema.Rectangle
                    )
                ),
                searchableTerms = persistentListOf("searchableTerms"),
                visibility = TileSchema.Visibility.GONE,
                items = persistentListOf(ShortNavigationBarTileSchema.ShortNavigationBarItem(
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
                containerColor = ColorSchema.Hex(
                    value = "value"
                ),
                contentColor = ColorSchema.Hex(
                    value = "value"
                ),
                containerInsets = WindowInsetsSchema.CaptionBar,
                arrangement = ShortNavigationBarTileSchema.Arrangement.CENTERED,
                iconPosition = NavigationItemIconPositionSchema.START,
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
                )
            )
        }

        val wire = whenever { Contract.roundTrip(PolymorphicSerializer(TileSchema::class), schema) }

        then {
            assertEquals(setOf("type", "id", "events", "style", "searchableTerms", "visibility", "items", "selectedItemId", "containerColor", "contentColor", "containerInsets", "arrangement", "iconPosition", "itemColors"), wire.keys)
            assertEquals(schema, wire.decoded)
        }
    }

    @Test
    fun shortNavigationBarTileSchemaFillsTheFieldsAPayloadLeavesOut() = testCase {
        val payload = given { """{"type":"ShortNavigationBar","id":"id","style":{"size":{"width":{"type":"fill","max":2},"height":{"type":"fill","max":3}},"margin":{"top":4,"end":5,"bottom":6,"start":7},"padding":{"top":8,"end":9,"bottom":10,"start":2},"background":{"type":"horizontal_gradient","colorStops":[{"color":{"type":"hex","value":"value"},"stop":0.625}],"startX":4,"endX":5,"tileMode":"DECAL","alpha":0.125},"border":{"color":{"type":"hex","value":"value"},"thickness":7,"radius":{"topStart":8,"topEnd":9,"bottomStart":10,"bottomEnd":2}},"clip":{"shape":{"type":"circle"}},"windowInsets":{"type":"caption_bar"},"align":{"type":"center_horizontally"},"matchParentSize":true,"alpha":0.875,"rotate":0.125,"scale":{"x":0.25,"y":0.375},"translate":{"x":7,"y":8},"shadow":{"elevation":{"type":"dp","value":9},"shape":{"type":"circle"},"clip":true,"ambientColor":{"type":"hex","value":"value"},"spotColor":{"type":"hex","value":"value"}},"aspectRatio":{"ratio":0.875,"matchHeightConstraintsFirst":true},"zIndex":0.125,"blur":{"radius":{"type":"horizontal_gradient","stops":[{"fraction":0.25,"radius":4}]},"edgeTreatment":{"type":"rectangle"}}},"visibility":"GONE","items":[{"id":"id","icon":{"name":"name","color":{"type":"hex","value":"value"},"size":5,"style":"SHARP"},"label":"label","enabled":true,"badgeText":"badgeText","selectedIcon":{"name":"name","color":{"type":"hex","value":"value"},"size":6,"style":"SHARP"},"screenId":"screenId","navigatorId":"navigatorId"}],"selectedItemId":"selectedItemId"}""" }

        val decoded = whenever { Contract.decode(PolymorphicSerializer(TileSchema::class), payload) }

        then {
            assertEquals(
                ShortNavigationBarTileSchema(
                    id = "id",
                    events = null,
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
                                stop = 0.625f
                            )),
                            startX = 4,
                            endX = 5,
                            tileMode = TileModeSchema.DECAL,
                            alpha = 0.125f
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
                        alpha = 0.875f,
                        rotate = 0.125f,
                        scale = ScaleSchema(
                            x = 0.25f,
                            y = 0.375f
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
                            ratio = 0.875f,
                            matchHeightConstraintsFirst = true
                        ),
                        zIndex = 0.125f,
                        blur = BlurSchema(
                            radius = BlurRadiusSchema.HorizontalGradient(
                                stops = persistentListOf(BlurStopSchema(
                                    fraction = 0.25f,
                                    radius = 4
                                ))
                            ),
                            edgeTreatment = BlurEdgeTreatmentSchema.Rectangle
                        )
                    ),
                    searchableTerms = null,
                    visibility = TileSchema.Visibility.GONE,
                    items = persistentListOf(ShortNavigationBarTileSchema.ShortNavigationBarItem(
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
                    )),
                    selectedItemId = "selectedItemId",
                    containerColor = null,
                    contentColor = null,
                    containerInsets = null,
                    arrangement = null,
                    iconPosition = null,
                    itemColors = null
                ),
                decoded
            )
        }
    }

    @Test
    fun shortNavigationBarItemTravelsWithEveryField() = testCase {
        val schema = given {
            ShortNavigationBarTileSchema.ShortNavigationBarItem(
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
            )
        }

        val wire = whenever { Contract.roundTrip(ShortNavigationBarTileSchema.ShortNavigationBarItem.serializer(), schema) }

        then {
            assertEquals(setOf("id", "icon", "label", "enabled", "badgeText", "selectedIcon", "screenId", "navigatorId"), wire.keys)
            assertEquals(schema, wire.decoded)
        }
    }

    @Test
    fun shortNavigationBarItemFillsTheFieldsAPayloadLeavesOut() = testCase {
        val payload = given { """{"id":"id","icon":{"name":"name","color":{"type":"hex","value":"value"},"size":9,"style":"SHARP"}}""" }

        val decoded = whenever { Contract.decode(ShortNavigationBarTileSchema.ShortNavigationBarItem.serializer(), payload) }

        then {
            assertEquals(
                ShortNavigationBarTileSchema.ShortNavigationBarItem(
                    id = "id",
                    icon = IconSchema(
                        name = "name",
                        color = ColorSchema.Hex(
                            value = "value"
                        ),
                        size = 9,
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

    @Test
    fun arrangementTravelsUnderItsWireNames() = testCase {
        val wire = whenever { Contract.enumWire(ArrangementWire.serializer(), ::ArrangementWire, ArrangementWire::value, ShortNavigationBarTileSchema.Arrangement.entries) }

        then {
            assertEquals(
                mapOf(
                    ShortNavigationBarTileSchema.Arrangement.EQUAL_WEIGHT to "equalWeight",
                    ShortNavigationBarTileSchema.Arrangement.CENTERED to "centered"
                ),
                wire.names
            )
            assertEquals(ShortNavigationBarTileSchema.Arrangement.entries, wire.decoded)
        }
    }

    @Serializable
    private class ArrangementWire(val value: ShortNavigationBarTileSchema.Arrangement)
}
