package dev.catbit.mosaic.core.data.schemas.tile.tiles.text

import dev.catbit.mosaic.core.data.schemas.color.ColorSchema
import dev.catbit.mosaic.core.data.schemas.text.AutoSizeSchema
import dev.catbit.mosaic.core.data.schemas.text.FontFamilySchema
import dev.catbit.mosaic.core.data.schemas.text.FontStyleSchema
import dev.catbit.mosaic.core.data.schemas.text.FontWeightSchema
import dev.catbit.mosaic.core.data.schemas.text.TextAlignSchema
import dev.catbit.mosaic.core.data.schemas.text.TextDecorationSchema
import dev.catbit.mosaic.core.data.schemas.text.TextOverflowSchema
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
import dev.catbit.mosaic.core.data.schemas.typography.TypographySchema
import dev.catbit.mosaic.core.test.Contract
import dev.catbit.mosaic.test.testCase
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.collections.immutable.persistentListOf
import kotlinx.serialization.PolymorphicSerializer

class SimpleTextTileSchemaContractTest {

    @Test
    fun simpleTextTileSchemaTravelsWithEveryField() = testCase {
        val schema = given {
            SimpleTextTileSchema(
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
                text = "text",
                color = ColorSchema.Hex(
                    value = "value"
                ),
                typography = TypographySchema.LABEL_SMALL,
                autoSize = AutoSizeSchema.StepBased(
                    minFontSize = 0.125f,
                    maxFontSize = 0.25f,
                    stepSize = 0.375f
                ),
                fontSize = 0.5f,
                fontStyle = FontStyleSchema.ITALIC,
                fontWeight = FontWeightSchema.BLACK,
                fontFamily = FontFamilySchema.CURSIVE,
                letterSpacing = 0.625f,
                textDecoration = TextDecorationSchema.LINE_THROUGH,
                textAlign = TextAlignSchema.END,
                lineHeight = 0.75f,
                overflow = TextOverflowSchema.VISIBLE,
                softWrap = true,
                maxLines = 6,
                minLines = 7
            )
        }

        val wire = whenever { Contract.roundTrip(PolymorphicSerializer(TileSchema::class), schema) }

        then {
            assertEquals(setOf("type", "id", "events", "style", "searchableTerms", "visibility", "text", "color", "typography", "autoSize", "fontSize", "fontStyle", "fontWeight", "fontFamily", "letterSpacing", "textDecoration", "textAlign", "lineHeight", "overflow", "softWrap", "maxLines", "minLines"), wire.keys)
            assertEquals(schema, wire.decoded)
        }
    }

    @Test
    fun simpleTextTileSchemaFillsTheFieldsAPayloadLeavesOut() = testCase {
        val payload = given { """{"type":"SimpleText","id":"id","style":{"size":{"width":{"type":"fill","max":8},"height":{"type":"fill","max":9}},"margin":{"top":10,"end":2,"bottom":3,"start":4},"padding":{"top":5,"end":6,"bottom":7,"start":8},"background":{"type":"horizontal_gradient","colorStops":[{"color":{"type":"hex","value":"value"},"stop":0.625}],"startX":10,"endX":2,"tileMode":"DECAL","alpha":0.125},"border":{"color":{"type":"hex","value":"value"},"thickness":4,"radius":{"topStart":5,"topEnd":6,"bottomStart":7,"bottomEnd":8}},"clip":{"shape":{"type":"circle"}},"windowInsets":{"type":"caption_bar"},"align":{"type":"center_horizontally"},"matchParentSize":true,"alpha":0.875,"rotate":0.125,"scale":{"x":0.25,"y":0.375},"translate":{"x":4,"y":5},"shadow":{"elevation":{"type":"dp","value":6},"shape":{"type":"circle"},"clip":true,"ambientColor":{"type":"hex","value":"value"},"spotColor":{"type":"hex","value":"value"}},"aspectRatio":{"ratio":0.875,"matchHeightConstraintsFirst":true},"zIndex":0.125,"blur":{"radius":{"type":"horizontal_gradient","stops":[{"fraction":0.25,"radius":10}]},"edgeTreatment":{"type":"rectangle"}}},"visibility":"GONE","text":"text"}""" }

        val decoded = whenever { Contract.decode(PolymorphicSerializer(TileSchema::class), payload) }

        then {
            assertEquals(
                SimpleTextTileSchema(
                    id = "id",
                    events = null,
                    style = StyleSchema(
                        size = SizeSchema(
                            width = SizeSchema.Behavior.Horizontal.Fill(
                                max = 8
                            ),
                            height = SizeSchema.Behavior.Vertical.Fill(
                                max = 9
                            )
                        ),
                        margin = MarginSchema(
                            top = 10,
                            end = 2,
                            bottom = 3,
                            start = 4
                        ),
                        padding = PaddingSchema(
                            top = 5,
                            end = 6,
                            bottom = 7,
                            start = 8
                        ),
                        background = BackgroundSchema.HorizontalGradient(
                            colorStops = persistentListOf(ColorStopSchema(
                                color = ColorSchema.Hex(
                                    value = "value"
                                ),
                                stop = 0.625f
                            )),
                            startX = 10,
                            endX = 2,
                            tileMode = TileModeSchema.DECAL,
                            alpha = 0.125f
                        ),
                        border = BorderSchema(
                            color = ColorSchema.Hex(
                                value = "value"
                            ),
                            thickness = 4,
                            radius = RadiusSchema(
                                topStart = 5,
                                topEnd = 6,
                                bottomStart = 7,
                                bottomEnd = 8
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
                            x = 4,
                            y = 5
                        ),
                        shadow = ShadowSchema(
                            elevation = ElevationSchema.Dp(
                                value = 6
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
                                    radius = 10
                                ))
                            ),
                            edgeTreatment = BlurEdgeTreatmentSchema.Rectangle
                        )
                    ),
                    searchableTerms = null,
                    visibility = TileSchema.Visibility.GONE,
                    text = "text",
                    color = null,
                    typography = null,
                    autoSize = null,
                    fontSize = null,
                    fontStyle = null,
                    fontWeight = null,
                    fontFamily = null,
                    letterSpacing = null,
                    textDecoration = null,
                    textAlign = null,
                    lineHeight = null,
                    overflow = null,
                    softWrap = null,
                    maxLines = null,
                    minLines = null
                ),
                decoded
            )
        }
    }
}
