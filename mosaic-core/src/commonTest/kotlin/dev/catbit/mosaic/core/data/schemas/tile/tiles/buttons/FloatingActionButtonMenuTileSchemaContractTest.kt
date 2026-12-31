package dev.catbit.mosaic.core.data.schemas.tile.tiles.buttons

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

class FloatingActionButtonMenuTileSchemaContractTest {

    @Test
    fun floatingActionButtonMenuTileSchemaTravelsWithEveryField() = testCase {
        val schema = given {
            FloatingActionButtonMenuTileSchema(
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
                icon = IconSchema(
                    name = "name",
                    color = ColorSchema.Hex(
                        value = "value"
                    ),
                    size = 6,
                    style = IconSchema.Style.SHARP
                ),
                items = persistentListOf(FloatingActionButtonMenuTileSchema.FabMenuItem(
                    id = "id",
                    label = "label",
                    icon = IconSchema(
                        name = "name",
                        color = ColorSchema.Hex(
                            value = "value"
                        ),
                        size = 7,
                        style = IconSchema.Style.SHARP
                    ),
                    containerColor = ColorSchema.Hex(
                        value = "value"
                    ),
                    contentColor = ColorSchema.Hex(
                        value = "value"
                    )
                )),
                checkedIcon = IconSchema(
                    name = "name",
                    color = ColorSchema.Hex(
                        value = "value"
                    ),
                    size = 8,
                    style = IconSchema.Style.SHARP
                ),
                expanded = true,
                itemsAlignment = AlignmentSchema.Horizontal.Center,
                buttonContainerColor = ColorSchema.Hex(
                    value = "value"
                ),
                buttonCheckedContainerColor = ColorSchema.Hex(
                    value = "value"
                ),
                size = FloatingActionButtonMenuTileSchema.Size.LARGE
            )
        }

        val wire = whenever { Contract.roundTrip(PolymorphicSerializer(TileSchema::class), schema) }

        then {
            assertEquals(setOf("type", "id", "events", "style", "searchableTerms", "visibility", "icon", "items", "checkedIcon", "expanded", "itemsAlignment", "buttonContainerColor", "buttonCheckedContainerColor", "size"), wire.keys)
            assertEquals(schema, wire.decoded)
        }
    }

    @Test
    fun floatingActionButtonMenuTileSchemaFillsTheFieldsAPayloadLeavesOut() = testCase {
        val payload = given { """{"type":"FloatingActionButtonMenu","id":"id","style":{"size":{"width":{"type":"fill","max":9},"height":{"type":"fill","max":10}},"margin":{"top":2,"end":3,"bottom":4,"start":5},"padding":{"top":6,"end":7,"bottom":8,"start":9},"background":{"type":"horizontal_gradient","colorStops":[{"color":{"type":"hex","value":"value"},"stop":0.5}],"startX":2,"endX":3,"tileMode":"DECAL","alpha":0.875},"border":{"color":{"type":"hex","value":"value"},"thickness":5,"radius":{"topStart":6,"topEnd":7,"bottomStart":8,"bottomEnd":9}},"clip":{"shape":{"type":"circle"}},"windowInsets":{"type":"caption_bar"},"align":{"type":"center_horizontally"},"matchParentSize":true,"alpha":0.75,"rotate":0.875,"scale":{"x":0.125,"y":0.25},"translate":{"x":5,"y":6},"shadow":{"elevation":{"type":"dp","value":7},"shape":{"type":"circle"},"clip":true,"ambientColor":{"type":"hex","value":"value"},"spotColor":{"type":"hex","value":"value"}},"aspectRatio":{"ratio":0.75,"matchHeightConstraintsFirst":true},"zIndex":0.875,"blur":{"radius":{"type":"horizontal_gradient","stops":[{"fraction":0.125,"radius":2}]},"edgeTreatment":{"type":"rectangle"}}},"visibility":"GONE","icon":{"name":"name","color":{"type":"hex","value":"value"},"size":3,"style":"SHARP"},"items":[{"id":"id","label":"label","icon":{"name":"name","color":{"type":"hex","value":"value"},"size":4,"style":"SHARP"},"containerColor":{"type":"hex","value":"value"},"contentColor":{"type":"hex","value":"value"}}]}""" }

        val decoded = whenever { Contract.decode(PolymorphicSerializer(TileSchema::class), payload) }

        then {
            assertEquals(
                FloatingActionButtonMenuTileSchema(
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
                    icon = IconSchema(
                        name = "name",
                        color = ColorSchema.Hex(
                            value = "value"
                        ),
                        size = 3,
                        style = IconSchema.Style.SHARP
                    ),
                    items = persistentListOf(FloatingActionButtonMenuTileSchema.FabMenuItem(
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
                        containerColor = ColorSchema.Hex(
                            value = "value"
                        ),
                        contentColor = ColorSchema.Hex(
                            value = "value"
                        )
                    )),
                    checkedIcon = null,
                    expanded = null,
                    itemsAlignment = null,
                    buttonContainerColor = null,
                    buttonCheckedContainerColor = null,
                    size = null
                ),
                decoded
            )
        }
    }

    @Test
    fun fabMenuItemTravelsWithEveryField() = testCase {
        val schema = given {
            FloatingActionButtonMenuTileSchema.FabMenuItem(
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
                containerColor = ColorSchema.Hex(
                    value = "value"
                ),
                contentColor = ColorSchema.Hex(
                    value = "value"
                )
            )
        }

        val wire = whenever { Contract.roundTrip(FloatingActionButtonMenuTileSchema.FabMenuItem.serializer(), schema) }

        then {
            assertEquals(setOf("id", "label", "icon", "containerColor", "contentColor"), wire.keys)
            assertEquals(schema, wire.decoded)
        }
    }

    @Test
    fun fabMenuItemFillsTheFieldsAPayloadLeavesOut() = testCase {
        val payload = given { """{"id":"id","label":"label","icon":{"name":"name","color":{"type":"hex","value":"value"},"size":6,"style":"SHARP"}}""" }

        val decoded = whenever { Contract.decode(FloatingActionButtonMenuTileSchema.FabMenuItem.serializer(), payload) }

        then {
            assertEquals(
                FloatingActionButtonMenuTileSchema.FabMenuItem(
                    id = "id",
                    label = "label",
                    icon = IconSchema(
                        name = "name",
                        color = ColorSchema.Hex(
                            value = "value"
                        ),
                        size = 6,
                        style = IconSchema.Style.SHARP
                    ),
                    containerColor = null,
                    contentColor = null
                ),
                decoded
            )
        }
    }

    @Test
    fun sizeTravelsUnderItsWireNames() = testCase {
        val wire = whenever { Contract.enumWire(SizeWire.serializer(), ::SizeWire, SizeWire::value, FloatingActionButtonMenuTileSchema.Size.entries) }

        then {
            assertEquals(
                mapOf(
                    FloatingActionButtonMenuTileSchema.Size.DEFAULT to "default",
                    FloatingActionButtonMenuTileSchema.Size.MEDIUM to "medium",
                    FloatingActionButtonMenuTileSchema.Size.LARGE to "large"
                ),
                wire.names
            )
            assertEquals(FloatingActionButtonMenuTileSchema.Size.entries, wire.decoded)
        }
    }

    @Serializable
    private class SizeWire(val value: FloatingActionButtonMenuTileSchema.Size)
}
