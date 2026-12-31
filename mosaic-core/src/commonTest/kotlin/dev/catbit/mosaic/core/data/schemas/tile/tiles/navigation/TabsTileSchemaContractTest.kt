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
import dev.catbit.mosaic.core.data.schemas.tile.style.PaddingSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.RadiusSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ScaleSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ShadowSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ShapeSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.SizeSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.StyleSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.TabDividerSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.TabIndicatorSchema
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
import kotlinx.serialization.serializer

class TabsTileSchemaContractTest {

    @Test
    fun tabsTileSchemaTravelsWithEveryField() = testCase {
        val schema = given {
            TabsTileSchema(
                id = "id",
                events = persistentListOf(Contract.event),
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
                searchableTerms = persistentListOf("searchableTerms"),
                visibility = TileSchema.Visibility.GONE,
                selectedTabId = "selectedTabId",
                tabItems = persistentListOf(TabsTileSchema.TabItem(
                    id = "id",
                    label = "label",
                    icon = IconSchema(
                        name = "name",
                        color = ColorSchema.Hex(
                            value = "value"
                        ),
                        size = 4,
                        style = IconSchema.Style.SHARP
                    ),
                    badgeText = "badgeText",
                    enabled = true,
                    screenId = "screenId",
                    navigatorId = "navigatorId"
                )),
                tabType = TabsTileSchema.Type.SECONDARY,
                scrollable = true,
                containerColor = ColorSchema.Hex(
                    value = "value"
                ),
                contentColor = ColorSchema.Hex(
                    value = "value"
                ),
                selectedContentColor = ColorSchema.Hex(
                    value = "value"
                ),
                unselectedContentColor = ColorSchema.Hex(
                    value = "value"
                ),
                indicator = TabIndicatorSchema(
                    color = ColorSchema.Hex(
                        value = "value"
                    ),
                    width = 5,
                    height = 6,
                    shape = ShapeSchema.Circle
                ),
                divider = TabDividerSchema(
                    visible = true,
                    color = ColorSchema.Hex(
                        value = "value"
                    ),
                    thickness = 7
                ),
                iconPosition = TabsTileSchema.IconPosition.START,
                edgePadding = 8,
                minTabWidth = 9
            )
        }

        val wire = whenever { Contract.roundTrip(PolymorphicSerializer(TileSchema::class), schema) }

        then {
            assertEquals(setOf("type", "id", "events", "style", "searchableTerms", "visibility", "selectedTabId", "tabItems", "tabType", "scrollable", "containerColor", "contentColor", "selectedContentColor", "unselectedContentColor", "indicator", "divider", "iconPosition", "edgePadding", "minTabWidth"), wire.keys)
            assertEquals(schema, wire.decoded)
        }
    }

    @Test
    fun tabsTileSchemaFillsTheFieldsAPayloadLeavesOut() = testCase {
        val payload = given { """{"type":"Tabs","id":"id","style":{"size":{"width":{"type":"fill","max":10},"height":{"type":"fill","max":2}},"margin":{"top":3,"end":4,"bottom":5,"start":6},"padding":{"top":7,"end":8,"bottom":9,"start":10},"background":{"type":"horizontal_gradient","colorStops":[{"color":{"type":"hex","value":"value"},"stop":0.75}],"startX":3,"endX":4,"tileMode":"DECAL","alpha":0.25},"border":{"color":{"type":"hex","value":"value"},"thickness":6,"radius":{"topStart":7,"topEnd":8,"bottomStart":9,"bottomEnd":10}},"clip":{"shape":{"type":"circle"}},"windowInsets":{"type":"caption_bar"},"align":{"type":"center_horizontally"},"matchParentSize":true,"alpha":0.125,"rotate":0.25,"scale":{"x":0.375,"y":0.5},"translate":{"x":6,"y":7},"shadow":{"elevation":{"type":"dp","value":8},"shape":{"type":"circle"},"clip":true,"ambientColor":{"type":"hex","value":"value"},"spotColor":{"type":"hex","value":"value"}},"aspectRatio":{"ratio":0.125,"matchHeightConstraintsFirst":true},"zIndex":0.25,"blur":{"radius":{"type":"horizontal_gradient","stops":[{"fraction":0.375,"radius":3}]},"edgeTreatment":{"type":"rectangle"}}},"visibility":"GONE","selectedTabId":"selectedTabId","tabItems":[{"id":"id","label":"label","icon":{"name":"name","color":{"type":"hex","value":"value"},"size":4,"style":"SHARP"},"badgeText":"badgeText","enabled":true,"screenId":"screenId","navigatorId":"navigatorId"}],"tabType":"SECONDARY","scrollable":true}""" }

        val decoded = whenever { Contract.decode(PolymorphicSerializer(TileSchema::class), payload) }

        then {
            assertEquals(
                TabsTileSchema(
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
                                stop = 0.75f
                            )),
                            startX = 3,
                            endX = 4,
                            tileMode = TileModeSchema.DECAL,
                            alpha = 0.25f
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
                        alpha = 0.125f,
                        rotate = 0.25f,
                        scale = ScaleSchema(
                            x = 0.375f,
                            y = 0.5f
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
                            ratio = 0.125f,
                            matchHeightConstraintsFirst = true
                        ),
                        zIndex = 0.25f,
                        blur = BlurSchema(
                            radius = BlurRadiusSchema.HorizontalGradient(
                                stops = persistentListOf(BlurStopSchema(
                                    fraction = 0.375f,
                                    radius = 3
                                ))
                            ),
                            edgeTreatment = BlurEdgeTreatmentSchema.Rectangle
                        )
                    ),
                    searchableTerms = null,
                    visibility = TileSchema.Visibility.GONE,
                    selectedTabId = "selectedTabId",
                    tabItems = persistentListOf(TabsTileSchema.TabItem(
                        id = "id",
                        label = "label",
                        icon = IconSchema(
                            name = "name",
                            color = ColorSchema.Hex(
                                value = "value"
                            ),
                            size = 4,
                            style = IconSchema.Style.SHARP
                        ),
                        badgeText = "badgeText",
                        enabled = true,
                        screenId = "screenId",
                        navigatorId = "navigatorId"
                    )),
                    tabType = TabsTileSchema.Type.SECONDARY,
                    scrollable = true,
                    containerColor = null,
                    contentColor = null,
                    selectedContentColor = null,
                    unselectedContentColor = null,
                    indicator = null,
                    divider = null,
                    iconPosition = null,
                    edgePadding = null,
                    minTabWidth = null
                ),
                decoded
            )
        }
    }

    @Test
    fun typeTravelsUnderItsWireNames() = testCase {
        val wire = whenever { Contract.enumWire(TypeWire.serializer(), ::TypeWire, TypeWire::value, TabsTileSchema.Type.entries) }

        then {
            assertEquals(
                mapOf(
                    TabsTileSchema.Type.PRIMARY to "PRIMARY",
                    TabsTileSchema.Type.SECONDARY to "SECONDARY"
                ),
                wire.names
            )
            assertEquals(TabsTileSchema.Type.entries, wire.decoded)
        }
    }

    @Test
    fun iconPositionTravelsUnderItsWireNames() = testCase {
        val wire = whenever { Contract.enumWire(serializer<TabsTileSchema.IconPosition>(), TabsTileSchema.IconPosition.entries) }

        then {
            assertEquals(
                mapOf(
                    TabsTileSchema.IconPosition.TOP to "top",
                    TabsTileSchema.IconPosition.START to "start"
                ),
                wire.names
            )
            assertEquals(TabsTileSchema.IconPosition.entries, wire.decoded)
        }
    }

    @Test
    fun tabItemTravelsWithEveryField() = testCase {
        val schema = given {
            TabsTileSchema.TabItem(
                id = "id",
                label = "label",
                icon = IconSchema(
                    name = "name",
                    color = ColorSchema.Hex(
                        value = "value"
                    ),
                    size = 5,
                    style = IconSchema.Style.SHARP
                ),
                badgeText = "badgeText",
                enabled = true,
                screenId = "screenId",
                navigatorId = "navigatorId"
            )
        }

        val wire = whenever { Contract.roundTrip(TabsTileSchema.TabItem.serializer(), schema) }

        then {
            assertEquals(setOf("id", "label", "icon", "badgeText", "enabled", "screenId", "navigatorId"), wire.keys)
            assertEquals(schema, wire.decoded)
        }
    }

    @Test
    fun tabItemFillsTheFieldsAPayloadLeavesOut() = testCase {
        val payload = given { """{"id":"id"}""" }

        val decoded = whenever { Contract.decode(TabsTileSchema.TabItem.serializer(), payload) }

        then {
            assertEquals(
                TabsTileSchema.TabItem(
                    id = "id",
                    label = null,
                    icon = null,
                    badgeText = null,
                    enabled = null,
                    screenId = null,
                    navigatorId = null
                ),
                decoded
            )
        }
    }

    @Serializable
    private class TypeWire(val value: TabsTileSchema.Type)
}
