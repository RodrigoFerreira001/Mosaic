package dev.catbit.mosaic.core.data.schemas.tile.tiles.search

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
import dev.catbit.mosaic.core.data.schemas.tile.style.BorderStrokeSchema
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

class SearchBarTileSchemaContractTest {

    @Test
    fun searchBarTileSchemaTravelsWithEveryField() = testCase {
        val schema = given {
            SearchBarTileSchema(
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
                            stop = 0.625f
                        )),
                        startX = 8,
                        endX = 9,
                        tileMode = TileModeSchema.DECAL,
                        alpha = 0.125f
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
                    alpha = 0.875f,
                    rotate = 0.125f,
                    scale = ScaleSchema(
                        x = 0.25f,
                        y = 0.375f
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
                        ratio = 0.875f,
                        matchHeightConstraintsFirst = true
                    ),
                    zIndex = 0.125f,
                    blur = BlurSchema(
                        radius = BlurRadiusSchema.HorizontalGradient(
                            stops = persistentListOf(BlurStopSchema(
                                fraction = 0.25f,
                                radius = 8
                            ))
                        ),
                        edgeTreatment = BlurEdgeTreatmentSchema.Rectangle
                    )
                ),
                searchableTerms = persistentListOf("searchableTerms"),
                visibility = TileSchema.Visibility.GONE,
                query = "query",
                placeholder = "placeholder",
                leadingIcon = Contract.tile,
                trailingIcon = Contract.tile,
                clearIconStyle = SearchBarTileSchema.Style.SHARP,
                shape = ShapeSchema.Circle,
                containerColor = ColorSchema.Hex(
                    value = "value"
                ),
                contentColor = ColorSchema.Hex(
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
                suggestions = persistentListOf(Contract.tile),
                expanded = true
            )
        }

        val wire = whenever { Contract.roundTrip(PolymorphicSerializer(TileSchema::class), schema) }

        then {
            assertEquals(setOf("type", "id", "events", "style", "searchableTerms", "visibility", "query", "placeholder", "leadingIcon", "trailingIcon", "clearIconStyle", "shape", "containerColor", "contentColor", "tonalElevation", "shadowElevation", "border", "suggestions", "expanded"), wire.keys)
            assertEquals(schema, wire.decoded)
        }
    }

    @Test
    fun searchBarTileSchemaFillsTheFieldsAPayloadLeavesOut() = testCase {
        val payload = given { """{"type":"SearchBar","id":"id","style":{"size":{"width":{"type":"fill","max":3},"height":{"type":"fill","max":4}},"margin":{"top":5,"end":6,"bottom":7,"start":8},"padding":{"top":9,"end":10,"bottom":2,"start":3},"background":{"type":"horizontal_gradient","colorStops":[{"color":{"type":"hex","value":"value"},"stop":0.375}],"startX":5,"endX":6,"tileMode":"DECAL","alpha":0.75},"border":{"color":{"type":"hex","value":"value"},"thickness":8,"radius":{"topStart":9,"topEnd":10,"bottomStart":2,"bottomEnd":3}},"clip":{"shape":{"type":"circle"}},"windowInsets":{"type":"caption_bar"},"align":{"type":"center_horizontally"},"matchParentSize":true,"alpha":0.625,"rotate":0.75,"scale":{"x":0.875,"y":0.125},"translate":{"x":8,"y":9},"shadow":{"elevation":{"type":"dp","value":10},"shape":{"type":"circle"},"clip":true,"ambientColor":{"type":"hex","value":"value"},"spotColor":{"type":"hex","value":"value"}},"aspectRatio":{"ratio":0.625,"matchHeightConstraintsFirst":true},"zIndex":0.75,"blur":{"radius":{"type":"horizontal_gradient","stops":[{"fraction":0.875,"radius":5}]},"edgeTreatment":{"type":"rectangle"}}},"visibility":"GONE"}""" }

        val decoded = whenever { Contract.decode(PolymorphicSerializer(TileSchema::class), payload) }

        then {
            assertEquals(
                SearchBarTileSchema(
                    id = "id",
                    events = null,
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
                                stop = 0.375f
                            )),
                            startX = 5,
                            endX = 6,
                            tileMode = TileModeSchema.DECAL,
                            alpha = 0.75f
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
                        alpha = 0.625f,
                        rotate = 0.75f,
                        scale = ScaleSchema(
                            x = 0.875f,
                            y = 0.125f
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
                            ratio = 0.625f,
                            matchHeightConstraintsFirst = true
                        ),
                        zIndex = 0.75f,
                        blur = BlurSchema(
                            radius = BlurRadiusSchema.HorizontalGradient(
                                stops = persistentListOf(BlurStopSchema(
                                    fraction = 0.875f,
                                    radius = 5
                                ))
                            ),
                            edgeTreatment = BlurEdgeTreatmentSchema.Rectangle
                        )
                    ),
                    searchableTerms = null,
                    visibility = TileSchema.Visibility.GONE,
                    query = "",
                    placeholder = null,
                    leadingIcon = null,
                    trailingIcon = null,
                    clearIconStyle = SearchBarTileSchema.Style.OUTLINED,
                    shape = null,
                    containerColor = null,
                    contentColor = null,
                    tonalElevation = null,
                    shadowElevation = null,
                    border = null,
                    suggestions = null,
                    expanded = null
                ),
                decoded
            )
        }
    }

    @Test
    fun styleTravelsUnderItsWireNames() = testCase {
        val wire = whenever { Contract.enumWire(StyleWire.serializer(), ::StyleWire, StyleWire::value, SearchBarTileSchema.Style.entries) }

        then {
            assertEquals(
                mapOf(
                    SearchBarTileSchema.Style.OUTLINED to "OUTLINED",
                    SearchBarTileSchema.Style.ROUNDED to "ROUNDED",
                    SearchBarTileSchema.Style.SHARP to "SHARP"
                ),
                wire.names
            )
            assertEquals(SearchBarTileSchema.Style.entries, wire.decoded)
        }
    }

    @Serializable
    private class StyleWire(val value: SearchBarTileSchema.Style)
}
