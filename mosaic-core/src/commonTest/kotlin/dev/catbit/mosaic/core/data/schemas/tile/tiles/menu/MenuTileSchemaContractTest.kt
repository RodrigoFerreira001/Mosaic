package dev.catbit.mosaic.core.data.schemas.tile.tiles.menu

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
import dev.catbit.mosaic.core.data.schemas.tile.style.BorderStrokeSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ClipSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ColorStopSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ElevationSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.MarginSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.MenuItemColorsSchema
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

class MenuTileSchemaContractTest {

    @Test
    fun menuTileSchemaTravelsWithEveryField() = testCase {
        val schema = given {
            MenuTileSchema(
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
                            stop = 0.375f
                        )),
                        startX = 4,
                        endX = 5,
                        tileMode = TileModeSchema.DECAL,
                        alpha = 0.75f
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
                    alpha = 0.625f,
                    rotate = 0.75f,
                    scale = ScaleSchema(
                        x = 0.875f,
                        y = 0.125f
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
                        ratio = 0.625f,
                        matchHeightConstraintsFirst = true
                    ),
                    zIndex = 0.75f,
                    blur = BlurSchema(
                        radius = BlurRadiusSchema.HorizontalGradient(
                            stops = persistentListOf(BlurStopSchema(
                                fraction = 0.875f,
                                radius = 4
                            ))
                        ),
                        edgeTreatment = BlurEdgeTreatmentSchema.Rectangle
                    )
                ),
                searchableTerms = persistentListOf("searchableTerms"),
                visibility = TileSchema.Visibility.GONE,
                tiles = persistentListOf(Contract.tile),
                items = persistentListOf(MenuTileSchema.MenuItem(
                    id = "id",
                    label = "label",
                    leadingIcon = IconSchema(
                        name = "name",
                        color = ColorSchema.Hex(
                            value = "value"
                        ),
                        size = 5,
                        style = IconSchema.Style.SHARP
                    ),
                    trailingIcon = IconSchema(
                        name = "name",
                        color = ColorSchema.Hex(
                            value = "value"
                        ),
                        size = 6,
                        style = IconSchema.Style.SHARP
                    ),
                    enabled = true
                )),
                expanded = true,
                offsetX = 7,
                offsetY = 8,
                focusable = true,
                dismissOnBackPress = true,
                dismissOnClickOutside = true,
                shape = ShapeSchema.Circle,
                containerColor = ColorSchema.Hex(
                    value = "value"
                ),
                tonalElevation = ElevationSchema.Dp(
                    value = 9
                ),
                shadowElevation = ElevationSchema.Dp(
                    value = 10
                ),
                border = BorderStrokeSchema(
                    color = ColorSchema.Hex(
                        value = "value"
                    ),
                    thickness = 2
                ),
                colors = MenuItemColorsSchema(
                    textColor = ColorSchema.Hex(
                        value = "value"
                    ),
                    leadingIconColor = ColorSchema.Hex(
                        value = "value"
                    ),
                    trailingIconColor = ColorSchema.Hex(
                        value = "value"
                    ),
                    disabledTextColor = ColorSchema.Hex(
                        value = "value"
                    ),
                    disabledLeadingIconColor = ColorSchema.Hex(
                        value = "value"
                    ),
                    disabledTrailingIconColor = ColorSchema.Hex(
                        value = "value"
                    )
                ),
                contentPadding = PaddingSchema(
                    top = 3,
                    end = 4,
                    bottom = 5,
                    start = 6
                )
            )
        }

        val wire = whenever { Contract.roundTrip(PolymorphicSerializer(TileSchema::class), schema) }

        then {
            assertEquals(setOf("type", "id", "events", "style", "searchableTerms", "visibility", "tiles", "items", "expanded", "offsetX", "offsetY", "focusable", "dismissOnBackPress", "dismissOnClickOutside", "shape", "containerColor", "tonalElevation", "shadowElevation", "border", "colors", "contentPadding"), wire.keys)
            assertEquals(schema, wire.decoded)
        }
    }

    @Test
    fun menuTileSchemaFillsTheFieldsAPayloadLeavesOut() = testCase {
        val payload = given { """{"type":"Menu","id":"id","style":{"size":{"width":{"type":"fill","max":7},"height":{"type":"fill","max":8}},"margin":{"top":9,"end":10,"bottom":2,"start":3},"padding":{"top":4,"end":5,"bottom":6,"start":7},"background":{"type":"horizontal_gradient","colorStops":[{"color":{"type":"hex","value":"value"},"stop":0.25}],"startX":9,"endX":10,"tileMode":"DECAL","alpha":0.625},"border":{"color":{"type":"hex","value":"value"},"thickness":3,"radius":{"topStart":4,"topEnd":5,"bottomStart":6,"bottomEnd":7}},"clip":{"shape":{"type":"circle"}},"windowInsets":{"type":"caption_bar"},"align":{"type":"center_horizontally"},"matchParentSize":true,"alpha":0.5,"rotate":0.625,"scale":{"x":0.75,"y":0.875},"translate":{"x":3,"y":4},"shadow":{"elevation":{"type":"dp","value":5},"shape":{"type":"circle"},"clip":true,"ambientColor":{"type":"hex","value":"value"},"spotColor":{"type":"hex","value":"value"}},"aspectRatio":{"ratio":0.5,"matchHeightConstraintsFirst":true},"zIndex":0.625,"blur":{"radius":{"type":"horizontal_gradient","stops":[{"fraction":0.75,"radius":9}]},"edgeTreatment":{"type":"rectangle"}}},"visibility":"GONE","tiles":[{"type":"HorizontalDivider","id":"child","style":{"size":{"width":{"type":"fill"},"height":{"type":"fill"}}},"visibility":"VISIBLE"}],"items":[{"id":"id","label":"label","leadingIcon":{"name":"name","color":{"type":"hex","value":"value"},"size":10,"style":"SHARP"},"trailingIcon":{"name":"name","color":{"type":"hex","value":"value"},"size":2,"style":"SHARP"},"enabled":true}],"expanded":true}""" }

        val decoded = whenever { Contract.decode(PolymorphicSerializer(TileSchema::class), payload) }

        then {
            assertEquals(
                MenuTileSchema(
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
                    tiles = persistentListOf(Contract.tile),
                    items = persistentListOf(MenuTileSchema.MenuItem(
                        id = "id",
                        label = "label",
                        leadingIcon = IconSchema(
                            name = "name",
                            color = ColorSchema.Hex(
                                value = "value"
                            ),
                            size = 10,
                            style = IconSchema.Style.SHARP
                        ),
                        trailingIcon = IconSchema(
                            name = "name",
                            color = ColorSchema.Hex(
                                value = "value"
                            ),
                            size = 2,
                            style = IconSchema.Style.SHARP
                        ),
                        enabled = true
                    )),
                    expanded = true,
                    offsetX = null,
                    offsetY = null,
                    focusable = null,
                    dismissOnBackPress = null,
                    dismissOnClickOutside = null,
                    shape = null,
                    containerColor = null,
                    tonalElevation = null,
                    shadowElevation = null,
                    border = null,
                    colors = null,
                    contentPadding = null
                ),
                decoded
            )
        }
    }

    @Test
    fun menuItemTravelsWithEveryField() = testCase {
        val schema = given {
            MenuTileSchema.MenuItem(
                id = "id",
                label = "label",
                leadingIcon = IconSchema(
                    name = "name",
                    color = ColorSchema.Hex(
                        value = "value"
                    ),
                    size = 3,
                    style = IconSchema.Style.SHARP
                ),
                trailingIcon = IconSchema(
                    name = "name",
                    color = ColorSchema.Hex(
                        value = "value"
                    ),
                    size = 4,
                    style = IconSchema.Style.SHARP
                ),
                enabled = true
            )
        }

        val wire = whenever { Contract.roundTrip(MenuTileSchema.MenuItem.serializer(), schema) }

        then {
            assertEquals(setOf("id", "label", "leadingIcon", "trailingIcon", "enabled"), wire.keys)
            assertEquals(schema, wire.decoded)
        }
    }

    @Test
    fun menuItemFillsTheFieldsAPayloadLeavesOut() = testCase {
        val payload = given { """{"id":"id","label":"label"}""" }

        val decoded = whenever { Contract.decode(MenuTileSchema.MenuItem.serializer(), payload) }

        then {
            assertEquals(
                MenuTileSchema.MenuItem(
                    id = "id",
                    label = "label",
                    leadingIcon = null,
                    trailingIcon = null,
                    enabled = null
                ),
                decoded
            )
        }
    }
}
