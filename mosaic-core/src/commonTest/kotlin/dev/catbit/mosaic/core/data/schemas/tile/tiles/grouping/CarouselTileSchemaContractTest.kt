package dev.catbit.mosaic.core.data.schemas.tile.tiles.grouping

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

class CarouselTileSchemaContractTest {

    @Test
    fun carouselTileSchemaTravelsWithEveryField() = testCase {
        val schema = given {
            CarouselTileSchema(
                id = "id",
                tiles = persistentListOf(Contract.tile),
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
                            stop = 0.625f
                        )),
                        startX = 9,
                        endX = 10,
                        tileMode = TileModeSchema.DECAL,
                        alpha = 0.125f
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
                    alpha = 0.875f,
                    rotate = 0.125f,
                    scale = ScaleSchema(
                        x = 0.25f,
                        y = 0.375f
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
                        ratio = 0.875f,
                        matchHeightConstraintsFirst = true
                    ),
                    zIndex = 0.125f,
                    blur = BlurSchema(
                        radius = BlurRadiusSchema.HorizontalGradient(
                            stops = persistentListOf(BlurStopSchema(
                                fraction = 0.25f,
                                radius = 9
                            ))
                        ),
                        edgeTreatment = BlurEdgeTreatmentSchema.Rectangle
                    )
                ),
                searchableTerms = persistentListOf("searchableTerms"),
                visibility = TileSchema.Visibility.GONE,
                type = CarouselTileSchema.CarouselTypeSchema.MultiBrowse(
                    preferredItemWidth = 10,
                    minSmallItemWidth = 2,
                    maxSmallItemWidth = 3
                ),
                itemSpacing = 4,
                contentPadding = 5,
                userScrollEnabled = false
            )
        }

        val wire = whenever { Contract.roundTrip(PolymorphicSerializer(TileSchema::class), schema) }

        then {
            assertEquals(setOf("type", "id", "tiles", "events", "style", "searchableTerms", "visibility", "carouselType", "itemSpacing", "contentPadding", "userScrollEnabled"), wire.keys)
            assertEquals(schema, wire.decoded)
        }
    }

    @Test
    fun carouselTileSchemaFillsTheFieldsAPayloadLeavesOut() = testCase {
        val payload = given { """{"type":"Carousel","id":"id","tiles":[{"type":"HorizontalDivider","id":"child","style":{"size":{"width":{"type":"fill"},"height":{"type":"fill"}}},"visibility":"VISIBLE"}],"style":{"size":{"width":{"type":"fill","max":6},"height":{"type":"fill","max":7}},"margin":{"top":8,"end":9,"bottom":10,"start":2},"padding":{"top":3,"end":4,"bottom":5,"start":6},"background":{"type":"horizontal_gradient","colorStops":[{"color":{"type":"hex","value":"value"},"stop":0.625}],"startX":8,"endX":9,"tileMode":"DECAL","alpha":0.125},"border":{"color":{"type":"hex","value":"value"},"thickness":2,"radius":{"topStart":3,"topEnd":4,"bottomStart":5,"bottomEnd":6}},"clip":{"shape":{"type":"circle"}},"windowInsets":{"type":"caption_bar"},"align":{"type":"center_horizontally"},"matchParentSize":true,"alpha":0.875,"rotate":0.125,"scale":{"x":0.25,"y":0.375},"translate":{"x":2,"y":3},"shadow":{"elevation":{"type":"dp","value":4},"shape":{"type":"circle"},"clip":true,"ambientColor":{"type":"hex","value":"value"},"spotColor":{"type":"hex","value":"value"}},"aspectRatio":{"ratio":0.875,"matchHeightConstraintsFirst":true},"zIndex":0.125,"blur":{"radius":{"type":"horizontal_gradient","stops":[{"fraction":0.25,"radius":8}]},"edgeTreatment":{"type":"rectangle"}}},"visibility":"GONE","carouselType":{"type":"multiBrowse","preferredItemWidth":9,"minSmallItemWidth":10,"maxSmallItemWidth":2}}""" }

        val decoded = whenever { Contract.decode(PolymorphicSerializer(TileSchema::class), payload) }

        then {
            assertEquals(
                CarouselTileSchema(
                    id = "id",
                    tiles = persistentListOf(Contract.tile),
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
                    searchableTerms = null,
                    visibility = TileSchema.Visibility.GONE,
                    type = CarouselTileSchema.CarouselTypeSchema.MultiBrowse(
                        preferredItemWidth = 9,
                        minSmallItemWidth = 10,
                        maxSmallItemWidth = 2
                    ),
                    itemSpacing = 0,
                    contentPadding = 0,
                    userScrollEnabled = true
                ),
                decoded
            )
        }
    }

    @Test
    fun carouselTypeSchemaMultiBrowseTravelsWithEveryField() = testCase {
        val schema = given {
            CarouselTileSchema.CarouselTypeSchema.MultiBrowse(
                preferredItemWidth = 3,
                minSmallItemWidth = 4,
                maxSmallItemWidth = 5
            )
        }

        val wire = whenever { Contract.roundTrip(CarouselTileSchema.CarouselTypeSchema.serializer(), schema) }

        then {
            assertEquals(setOf("type", "preferredItemWidth", "minSmallItemWidth", "maxSmallItemWidth"), wire.keys)
            assertEquals(schema, wire.decoded)
        }
    }

    @Test
    fun carouselTypeSchemaMultiBrowseFillsTheFieldsAPayloadLeavesOut() = testCase {
        val payload = given { """{"type":"multiBrowse","preferredItemWidth":6}""" }

        val decoded = whenever { Contract.decode(CarouselTileSchema.CarouselTypeSchema.serializer(), payload) }

        then {
            assertEquals(
                CarouselTileSchema.CarouselTypeSchema.MultiBrowse(
                    preferredItemWidth = 6,
                    minSmallItemWidth = null,
                    maxSmallItemWidth = null
                ),
                decoded
            )
        }
    }

    @Test
    fun carouselTypeSchemaUncontainedTravelsWithEveryField() = testCase {
        val schema = given {
            CarouselTileSchema.CarouselTypeSchema.Uncontained(
                itemWidth = 7
            )
        }

        val wire = whenever { Contract.roundTrip(CarouselTileSchema.CarouselTypeSchema.serializer(), schema) }

        then {
            assertEquals(setOf("type", "itemWidth"), wire.keys)
            assertEquals(schema, wire.decoded)
        }
    }
}
