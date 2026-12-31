package dev.catbit.mosaic.core.data.schemas.tile.tiles.text

import dev.catbit.mosaic.core.data.schemas.color.ColorSchema
import dev.catbit.mosaic.core.data.schemas.icon.IconSchema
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
import kotlinx.serialization.Serializable
import kotlinx.collections.immutable.persistentListOf
import kotlinx.serialization.PolymorphicSerializer

class RichTextTileSchemaContractTest {

    @Test
    fun richTextTileSchemaTravelsWithEveryField() = testCase {
        val schema = given {
            RichTextTileSchema(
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
                            stop = 0.25f
                        )),
                        startX = 5,
                        endX = 6,
                        tileMode = TileModeSchema.DECAL,
                        alpha = 0.625f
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
                    alpha = 0.5f,
                    rotate = 0.625f,
                    scale = ScaleSchema(
                        x = 0.75f,
                        y = 0.875f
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
                        ratio = 0.5f,
                        matchHeightConstraintsFirst = true
                    ),
                    zIndex = 0.625f,
                    blur = BlurSchema(
                        radius = BlurRadiusSchema.HorizontalGradient(
                            stops = persistentListOf(BlurStopSchema(
                                fraction = 0.75f,
                                radius = 5
                            ))
                        ),
                        edgeTreatment = BlurEdgeTreatmentSchema.Rectangle
                    )
                ),
                searchableTerms = persistentListOf("searchableTerms"),
                visibility = TileSchema.Visibility.GONE,
                text = "text",
                spans = persistentListOf(RichTextTileSchema.TextSpan.Clickable(
                    start = 6,
                    end = 7,
                    tag = "tag",
                    styles = RichTextTileSchema.TextLinkStylesSchema(
                        style = RichTextTileSchema.SpanStyleSchema(
                            typography = TypographySchema.LABEL_SMALL,
                            color = ColorSchema.Hex(
                                value = "value"
                            ),
                            background = ColorSchema.Hex(
                                value = "value"
                            ),
                            fontSize = 0.375f,
                            fontStyle = FontStyleSchema.ITALIC,
                            fontWeight = FontWeightSchema.BLACK,
                            fontFamily = FontFamilySchema.CURSIVE,
                            letterSpacing = 0.5f,
                            textDecoration = TextDecorationSchema.LINE_THROUGH,
                            baselineShift = RichTextTileSchema.BaselineShiftSchema.Subscript
                        ),
                        focusedStyle = RichTextTileSchema.SpanStyleSchema(
                            typography = TypographySchema.LABEL_SMALL,
                            color = ColorSchema.Hex(
                                value = "value"
                            ),
                            background = ColorSchema.Hex(
                                value = "value"
                            ),
                            fontSize = 0.625f,
                            fontStyle = FontStyleSchema.ITALIC,
                            fontWeight = FontWeightSchema.BLACK,
                            fontFamily = FontFamilySchema.CURSIVE,
                            letterSpacing = 0.75f,
                            textDecoration = TextDecorationSchema.LINE_THROUGH,
                            baselineShift = RichTextTileSchema.BaselineShiftSchema.Subscript
                        ),
                        hoveredStyle = RichTextTileSchema.SpanStyleSchema(
                            typography = TypographySchema.LABEL_SMALL,
                            color = ColorSchema.Hex(
                                value = "value"
                            ),
                            background = ColorSchema.Hex(
                                value = "value"
                            ),
                            fontSize = 0.875f,
                            fontStyle = FontStyleSchema.ITALIC,
                            fontWeight = FontWeightSchema.BLACK,
                            fontFamily = FontFamilySchema.CURSIVE,
                            letterSpacing = 0.125f,
                            textDecoration = TextDecorationSchema.LINE_THROUGH,
                            baselineShift = RichTextTileSchema.BaselineShiftSchema.Subscript
                        ),
                        pressedStyle = RichTextTileSchema.SpanStyleSchema(
                            typography = TypographySchema.LABEL_SMALL,
                            color = ColorSchema.Hex(
                                value = "value"
                            ),
                            background = ColorSchema.Hex(
                                value = "value"
                            ),
                            fontSize = 0.25f,
                            fontStyle = FontStyleSchema.ITALIC,
                            fontWeight = FontWeightSchema.BLACK,
                            fontFamily = FontFamilySchema.CURSIVE,
                            letterSpacing = 0.375f,
                            textDecoration = TextDecorationSchema.LINE_THROUGH,
                            baselineShift = RichTextTileSchema.BaselineShiftSchema.Subscript
                        )
                    )
                )),
                color = ColorSchema.Hex(
                    value = "value"
                ),
                typography = TypographySchema.LABEL_SMALL,
                autoSize = AutoSizeSchema.StepBased(
                    minFontSize = 0.5f,
                    maxFontSize = 0.625f,
                    stepSize = 0.75f
                ),
                fontSize = 0.875f,
                fontStyle = FontStyleSchema.ITALIC,
                fontWeight = FontWeightSchema.BLACK,
                fontFamily = FontFamilySchema.CURSIVE,
                letterSpacing = 0.125f,
                textDecoration = TextDecorationSchema.LINE_THROUGH,
                textAlign = TextAlignSchema.END,
                lineHeight = 0.25f,
                overflow = TextOverflowSchema.VISIBLE,
                softWrap = true,
                maxLines = 4,
                minLines = 5
            )
        }

        val wire = whenever { Contract.roundTrip(PolymorphicSerializer(TileSchema::class), schema) }

        then {
            assertEquals(setOf("type", "id", "events", "style", "searchableTerms", "visibility", "text", "spans", "color", "typography", "autoSize", "fontSize", "fontStyle", "fontWeight", "fontFamily", "letterSpacing", "textDecoration", "textAlign", "lineHeight", "overflow", "softWrap", "maxLines", "minLines"), wire.keys)
            assertEquals(schema, wire.decoded)
        }
    }

    @Test
    fun richTextTileSchemaFillsTheFieldsAPayloadLeavesOut() = testCase {
        val payload = given { """{"type":"RichText","id":"id","style":{"size":{"width":{"type":"fill","max":6},"height":{"type":"fill","max":7}},"margin":{"top":8,"end":9,"bottom":10,"start":2},"padding":{"top":3,"end":4,"bottom":5,"start":6},"background":{"type":"horizontal_gradient","colorStops":[{"color":{"type":"hex","value":"value"},"stop":0.125}],"startX":8,"endX":9,"tileMode":"DECAL","alpha":0.5},"border":{"color":{"type":"hex","value":"value"},"thickness":2,"radius":{"topStart":3,"topEnd":4,"bottomStart":5,"bottomEnd":6}},"clip":{"shape":{"type":"circle"}},"windowInsets":{"type":"caption_bar"},"align":{"type":"center_horizontally"},"matchParentSize":true,"alpha":0.375,"rotate":0.5,"scale":{"x":0.625,"y":0.75},"translate":{"x":2,"y":3},"shadow":{"elevation":{"type":"dp","value":4},"shape":{"type":"circle"},"clip":true,"ambientColor":{"type":"hex","value":"value"},"spotColor":{"type":"hex","value":"value"}},"aspectRatio":{"ratio":0.375,"matchHeightConstraintsFirst":true},"zIndex":0.5,"blur":{"radius":{"type":"horizontal_gradient","stops":[{"fraction":0.625,"radius":8}]},"edgeTreatment":{"type":"rectangle"}}},"visibility":"GONE","text":"text"}""" }

        val decoded = whenever { Contract.decode(PolymorphicSerializer(TileSchema::class), payload) }

        then {
            assertEquals(
                RichTextTileSchema(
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
                    searchableTerms = null,
                    visibility = TileSchema.Visibility.GONE,
                    text = "text",
                    spans = null,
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

    @Test
    fun textSpanStyleTravelsWithEveryField() = testCase {
        val schema = given {
            RichTextTileSchema.TextSpan.Style(
                start = 9,
                end = 10,
                style = RichTextTileSchema.SpanStyleSchema(
                    typography = TypographySchema.LABEL_SMALL,
                    color = ColorSchema.Hex(
                        value = "value"
                    ),
                    background = ColorSchema.Hex(
                        value = "value"
                    ),
                    fontSize = 0.25f,
                    fontStyle = FontStyleSchema.ITALIC,
                    fontWeight = FontWeightSchema.BLACK,
                    fontFamily = FontFamilySchema.CURSIVE,
                    letterSpacing = 0.375f,
                    textDecoration = TextDecorationSchema.LINE_THROUGH,
                    baselineShift = RichTextTileSchema.BaselineShiftSchema.Custom(
                        multiplier = 0.5f
                    )
                )
            )
        }

        val wire = whenever { Contract.roundTrip(RichTextTileSchema.TextSpan.serializer(), schema) }

        then {
            assertEquals(setOf("type", "start", "end", "style"), wire.keys)
            assertEquals(schema, wire.decoded)
        }
    }

    @Test
    fun textSpanParagraphTravelsWithEveryField() = testCase {
        val schema = given {
            RichTextTileSchema.TextSpan.Paragraph(
                start = 5,
                end = 6,
                style = RichTextTileSchema.ParagraphStyleSchema(
                    textAlign = TextAlignSchema.END,
                    lineHeight = 0.875f,
                    textIndent = RichTextTileSchema.TextIndentSchema(
                        firstLine = 0.125f,
                        restLine = 0.25f
                    )
                )
            )
        }

        val wire = whenever { Contract.roundTrip(RichTextTileSchema.TextSpan.serializer(), schema) }

        then {
            assertEquals(setOf("type", "start", "end", "style"), wire.keys)
            assertEquals(schema, wire.decoded)
        }
    }

    @Test
    fun textSpanUrlTravelsWithEveryField() = testCase {
        val schema = given {
            RichTextTileSchema.TextSpan.Url(
                start = 10,
                end = 2,
                url = "url",
                styles = RichTextTileSchema.TextLinkStylesSchema(
                    style = RichTextTileSchema.SpanStyleSchema(
                        typography = TypographySchema.LABEL_SMALL,
                        color = ColorSchema.Hex(
                            value = "value"
                        ),
                        background = ColorSchema.Hex(
                            value = "value"
                        ),
                        fontSize = 0.625f,
                        fontStyle = FontStyleSchema.ITALIC,
                        fontWeight = FontWeightSchema.BLACK,
                        fontFamily = FontFamilySchema.CURSIVE,
                        letterSpacing = 0.75f,
                        textDecoration = TextDecorationSchema.LINE_THROUGH,
                        baselineShift = RichTextTileSchema.BaselineShiftSchema.Custom(
                            multiplier = 0.875f
                        )
                    ),
                    focusedStyle = RichTextTileSchema.SpanStyleSchema(
                        typography = TypographySchema.LABEL_SMALL,
                        color = ColorSchema.Hex(
                            value = "value"
                        ),
                        background = ColorSchema.Hex(
                            value = "value"
                        ),
                        fontSize = 0.125f,
                        fontStyle = FontStyleSchema.ITALIC,
                        fontWeight = FontWeightSchema.BLACK,
                        fontFamily = FontFamilySchema.CURSIVE,
                        letterSpacing = 0.25f,
                        textDecoration = TextDecorationSchema.LINE_THROUGH,
                        baselineShift = RichTextTileSchema.BaselineShiftSchema.Custom(
                            multiplier = 0.375f
                        )
                    ),
                    hoveredStyle = RichTextTileSchema.SpanStyleSchema(
                        typography = TypographySchema.LABEL_SMALL,
                        color = ColorSchema.Hex(
                            value = "value"
                        ),
                        background = ColorSchema.Hex(
                            value = "value"
                        ),
                        fontSize = 0.5f,
                        fontStyle = FontStyleSchema.ITALIC,
                        fontWeight = FontWeightSchema.BLACK,
                        fontFamily = FontFamilySchema.CURSIVE,
                        letterSpacing = 0.625f,
                        textDecoration = TextDecorationSchema.LINE_THROUGH,
                        baselineShift = RichTextTileSchema.BaselineShiftSchema.Custom(
                            multiplier = 0.75f
                        )
                    ),
                    pressedStyle = RichTextTileSchema.SpanStyleSchema(
                        typography = TypographySchema.LABEL_SMALL,
                        color = ColorSchema.Hex(
                            value = "value"
                        ),
                        background = ColorSchema.Hex(
                            value = "value"
                        ),
                        fontSize = 0.875f,
                        fontStyle = FontStyleSchema.ITALIC,
                        fontWeight = FontWeightSchema.BLACK,
                        fontFamily = FontFamilySchema.CURSIVE,
                        letterSpacing = 0.125f,
                        textDecoration = TextDecorationSchema.LINE_THROUGH,
                        baselineShift = RichTextTileSchema.BaselineShiftSchema.Custom(
                            multiplier = 0.25f
                        )
                    )
                )
            )
        }

        val wire = whenever { Contract.roundTrip(RichTextTileSchema.TextSpan.serializer(), schema) }

        then {
            assertEquals(setOf("type", "start", "end", "url", "styles"), wire.keys)
            assertEquals(schema, wire.decoded)
        }
    }

    @Test
    fun textSpanUrlFillsTheFieldsAPayloadLeavesOut() = testCase {
        val payload = given { """{"type":"url","start":6,"end":7,"url":"url"}""" }

        val decoded = whenever { Contract.decode(RichTextTileSchema.TextSpan.serializer(), payload) }

        then {
            assertEquals(
                RichTextTileSchema.TextSpan.Url(
                    start = 6,
                    end = 7,
                    url = "url",
                    styles = null
                ),
                decoded
            )
        }
    }

    @Test
    fun textSpanClickableTravelsWithEveryField() = testCase {
        val schema = given {
            RichTextTileSchema.TextSpan.Clickable(
                start = 8,
                end = 9,
                tag = "tag",
                styles = RichTextTileSchema.TextLinkStylesSchema(
                    style = RichTextTileSchema.SpanStyleSchema(
                        typography = TypographySchema.LABEL_SMALL,
                        color = ColorSchema.Hex(
                            value = "value"
                        ),
                        background = ColorSchema.Hex(
                            value = "value"
                        ),
                        fontSize = 0.875f,
                        fontStyle = FontStyleSchema.ITALIC,
                        fontWeight = FontWeightSchema.BLACK,
                        fontFamily = FontFamilySchema.CURSIVE,
                        letterSpacing = 0.125f,
                        textDecoration = TextDecorationSchema.LINE_THROUGH,
                        baselineShift = RichTextTileSchema.BaselineShiftSchema.Custom(
                            multiplier = 0.25f
                        )
                    ),
                    focusedStyle = RichTextTileSchema.SpanStyleSchema(
                        typography = TypographySchema.LABEL_SMALL,
                        color = ColorSchema.Hex(
                            value = "value"
                        ),
                        background = ColorSchema.Hex(
                            value = "value"
                        ),
                        fontSize = 0.375f,
                        fontStyle = FontStyleSchema.ITALIC,
                        fontWeight = FontWeightSchema.BLACK,
                        fontFamily = FontFamilySchema.CURSIVE,
                        letterSpacing = 0.5f,
                        textDecoration = TextDecorationSchema.LINE_THROUGH,
                        baselineShift = RichTextTileSchema.BaselineShiftSchema.Custom(
                            multiplier = 0.625f
                        )
                    ),
                    hoveredStyle = RichTextTileSchema.SpanStyleSchema(
                        typography = TypographySchema.LABEL_SMALL,
                        color = ColorSchema.Hex(
                            value = "value"
                        ),
                        background = ColorSchema.Hex(
                            value = "value"
                        ),
                        fontSize = 0.75f,
                        fontStyle = FontStyleSchema.ITALIC,
                        fontWeight = FontWeightSchema.BLACK,
                        fontFamily = FontFamilySchema.CURSIVE,
                        letterSpacing = 0.875f,
                        textDecoration = TextDecorationSchema.LINE_THROUGH,
                        baselineShift = RichTextTileSchema.BaselineShiftSchema.Custom(
                            multiplier = 0.125f
                        )
                    ),
                    pressedStyle = RichTextTileSchema.SpanStyleSchema(
                        typography = TypographySchema.LABEL_SMALL,
                        color = ColorSchema.Hex(
                            value = "value"
                        ),
                        background = ColorSchema.Hex(
                            value = "value"
                        ),
                        fontSize = 0.25f,
                        fontStyle = FontStyleSchema.ITALIC,
                        fontWeight = FontWeightSchema.BLACK,
                        fontFamily = FontFamilySchema.CURSIVE,
                        letterSpacing = 0.375f,
                        textDecoration = TextDecorationSchema.LINE_THROUGH,
                        baselineShift = RichTextTileSchema.BaselineShiftSchema.Custom(
                            multiplier = 0.5f
                        )
                    )
                )
            )
        }

        val wire = whenever { Contract.roundTrip(RichTextTileSchema.TextSpan.serializer(), schema) }

        then {
            assertEquals(setOf("type", "start", "end", "tag", "styles"), wire.keys)
            assertEquals(schema, wire.decoded)
        }
    }

    @Test
    fun textSpanClickableFillsTheFieldsAPayloadLeavesOut() = testCase {
        val payload = given { """{"type":"clickable","start":4,"end":5,"tag":"tag"}""" }

        val decoded = whenever { Contract.decode(RichTextTileSchema.TextSpan.serializer(), payload) }

        then {
            assertEquals(
                RichTextTileSchema.TextSpan.Clickable(
                    start = 4,
                    end = 5,
                    tag = "tag",
                    styles = null
                ),
                decoded
            )
        }
    }

    @Test
    fun textSpanInlineIconTravelsWithEveryField() = testCase {
        val schema = given {
            RichTextTileSchema.TextSpan.InlineIcon(
                start = 6,
                end = 7,
                icon = IconSchema(
                    name = "name",
                    color = ColorSchema.Hex(
                        value = "value"
                    ),
                    size = 8,
                    style = IconSchema.Style.SHARP
                ),
                verticalAlign = RichTextTileSchema.PlaceholderVerticalAlignSchema.TEXT_CENTER,
                tag = "tag"
            )
        }

        val wire = whenever { Contract.roundTrip(RichTextTileSchema.TextSpan.serializer(), schema) }

        then {
            assertEquals(setOf("type", "start", "end", "icon", "verticalAlign", "tag"), wire.keys)
            assertEquals(schema, wire.decoded)
        }
    }

    @Test
    fun textSpanInlineIconFillsTheFieldsAPayloadLeavesOut() = testCase {
        val payload = given { """{"type":"inlineIcon","start":9,"end":10,"icon":{"name":"name","color":{"type":"hex","value":"value"},"size":2,"style":"SHARP"}}""" }

        val decoded = whenever { Contract.decode(RichTextTileSchema.TextSpan.serializer(), payload) }

        then {
            assertEquals(
                RichTextTileSchema.TextSpan.InlineIcon(
                    start = 9,
                    end = 10,
                    icon = IconSchema(
                        name = "name",
                        color = ColorSchema.Hex(
                            value = "value"
                        ),
                        size = 2,
                        style = IconSchema.Style.SHARP
                    ),
                    verticalAlign = null,
                    tag = null
                ),
                decoded
            )
        }
    }

    @Test
    fun spanStyleSchemaTravelsWithEveryField() = testCase {
        val schema = given {
            RichTextTileSchema.SpanStyleSchema(
                typography = TypographySchema.LABEL_SMALL,
                color = ColorSchema.Hex(
                    value = "value"
                ),
                background = ColorSchema.Hex(
                    value = "value"
                ),
                fontSize = 0.75f,
                fontStyle = FontStyleSchema.ITALIC,
                fontWeight = FontWeightSchema.BLACK,
                fontFamily = FontFamilySchema.CURSIVE,
                letterSpacing = 0.875f,
                textDecoration = TextDecorationSchema.LINE_THROUGH,
                baselineShift = RichTextTileSchema.BaselineShiftSchema.Custom(
                    multiplier = 0.125f
                )
            )
        }

        val wire = whenever { Contract.roundTrip(RichTextTileSchema.SpanStyleSchema.serializer(), schema) }

        then {
            assertEquals(setOf("typography", "color", "background", "fontSize", "fontStyle", "fontWeight", "fontFamily", "letterSpacing", "textDecoration", "baselineShift"), wire.keys)
            assertEquals(schema, wire.decoded)
        }
    }

    @Test
    fun spanStyleSchemaFillsTheFieldsAPayloadLeavesOut() = testCase {
        val payload = given { """{}""" }

        val decoded = whenever { Contract.decode(RichTextTileSchema.SpanStyleSchema.serializer(), payload) }

        then {
            assertEquals(
                RichTextTileSchema.SpanStyleSchema(
                    typography = null,
                    color = null,
                    background = null,
                    fontSize = null,
                    fontStyle = null,
                    fontWeight = null,
                    fontFamily = null,
                    letterSpacing = null,
                    textDecoration = null,
                    baselineShift = null
                ),
                decoded
            )
        }
    }

    @Test
    fun baselineShiftSchemaCustomTravelsWithEveryField() = testCase {
        val schema = given {
            RichTextTileSchema.BaselineShiftSchema.Custom(
                multiplier = 0.25f
            )
        }

        val wire = whenever { Contract.roundTrip(RichTextTileSchema.BaselineShiftSchema.serializer(), schema) }

        then {
            assertEquals(setOf("type", "multiplier"), wire.keys)
            assertEquals(schema, wire.decoded)
        }
    }

    @Test
    fun paragraphStyleSchemaTravelsWithEveryField() = testCase {
        val schema = given {
            RichTextTileSchema.ParagraphStyleSchema(
                textAlign = TextAlignSchema.END,
                lineHeight = 0.375f,
                textIndent = RichTextTileSchema.TextIndentSchema(
                    firstLine = 0.5f,
                    restLine = 0.625f
                )
            )
        }

        val wire = whenever { Contract.roundTrip(RichTextTileSchema.ParagraphStyleSchema.serializer(), schema) }

        then {
            assertEquals(setOf("textAlign", "lineHeight", "textIndent"), wire.keys)
            assertEquals(schema, wire.decoded)
        }
    }

    @Test
    fun paragraphStyleSchemaFillsTheFieldsAPayloadLeavesOut() = testCase {
        val payload = given { """{}""" }

        val decoded = whenever { Contract.decode(RichTextTileSchema.ParagraphStyleSchema.serializer(), payload) }

        then {
            assertEquals(
                RichTextTileSchema.ParagraphStyleSchema(
                    textAlign = null,
                    lineHeight = null,
                    textIndent = null
                ),
                decoded
            )
        }
    }

    @Test
    fun textIndentSchemaTravelsWithEveryField() = testCase {
        val schema = given {
            RichTextTileSchema.TextIndentSchema(
                firstLine = 0.75f,
                restLine = 0.875f
            )
        }

        val wire = whenever { Contract.roundTrip(RichTextTileSchema.TextIndentSchema.serializer(), schema) }

        then {
            assertEquals(setOf("firstLine", "restLine"), wire.keys)
            assertEquals(schema, wire.decoded)
        }
    }

    @Test
    fun textIndentSchemaFillsTheFieldsAPayloadLeavesOut() = testCase {
        val payload = given { """{}""" }

        val decoded = whenever { Contract.decode(RichTextTileSchema.TextIndentSchema.serializer(), payload) }

        then {
            assertEquals(
                RichTextTileSchema.TextIndentSchema(
                    firstLine = 0.0f,
                    restLine = 0.0f
                ),
                decoded
            )
        }
    }

    @Test
    fun textLinkStylesSchemaTravelsWithEveryField() = testCase {
        val schema = given {
            RichTextTileSchema.TextLinkStylesSchema(
                style = RichTextTileSchema.SpanStyleSchema(
                    typography = TypographySchema.LABEL_SMALL,
                    color = ColorSchema.Hex(
                        value = "value"
                    ),
                    background = ColorSchema.Hex(
                        value = "value"
                    ),
                    fontSize = 0.125f,
                    fontStyle = FontStyleSchema.ITALIC,
                    fontWeight = FontWeightSchema.BLACK,
                    fontFamily = FontFamilySchema.CURSIVE,
                    letterSpacing = 0.25f,
                    textDecoration = TextDecorationSchema.LINE_THROUGH,
                    baselineShift = RichTextTileSchema.BaselineShiftSchema.Custom(
                        multiplier = 0.375f
                    )
                ),
                focusedStyle = RichTextTileSchema.SpanStyleSchema(
                    typography = TypographySchema.LABEL_SMALL,
                    color = ColorSchema.Hex(
                        value = "value"
                    ),
                    background = ColorSchema.Hex(
                        value = "value"
                    ),
                    fontSize = 0.5f,
                    fontStyle = FontStyleSchema.ITALIC,
                    fontWeight = FontWeightSchema.BLACK,
                    fontFamily = FontFamilySchema.CURSIVE,
                    letterSpacing = 0.625f,
                    textDecoration = TextDecorationSchema.LINE_THROUGH,
                    baselineShift = RichTextTileSchema.BaselineShiftSchema.Custom(
                        multiplier = 0.75f
                    )
                ),
                hoveredStyle = RichTextTileSchema.SpanStyleSchema(
                    typography = TypographySchema.LABEL_SMALL,
                    color = ColorSchema.Hex(
                        value = "value"
                    ),
                    background = ColorSchema.Hex(
                        value = "value"
                    ),
                    fontSize = 0.875f,
                    fontStyle = FontStyleSchema.ITALIC,
                    fontWeight = FontWeightSchema.BLACK,
                    fontFamily = FontFamilySchema.CURSIVE,
                    letterSpacing = 0.125f,
                    textDecoration = TextDecorationSchema.LINE_THROUGH,
                    baselineShift = RichTextTileSchema.BaselineShiftSchema.Custom(
                        multiplier = 0.25f
                    )
                ),
                pressedStyle = RichTextTileSchema.SpanStyleSchema(
                    typography = TypographySchema.LABEL_SMALL,
                    color = ColorSchema.Hex(
                        value = "value"
                    ),
                    background = ColorSchema.Hex(
                        value = "value"
                    ),
                    fontSize = 0.375f,
                    fontStyle = FontStyleSchema.ITALIC,
                    fontWeight = FontWeightSchema.BLACK,
                    fontFamily = FontFamilySchema.CURSIVE,
                    letterSpacing = 0.5f,
                    textDecoration = TextDecorationSchema.LINE_THROUGH,
                    baselineShift = RichTextTileSchema.BaselineShiftSchema.Custom(
                        multiplier = 0.625f
                    )
                )
            )
        }

        val wire = whenever { Contract.roundTrip(RichTextTileSchema.TextLinkStylesSchema.serializer(), schema) }

        then {
            assertEquals(setOf("style", "focusedStyle", "hoveredStyle", "pressedStyle"), wire.keys)
            assertEquals(schema, wire.decoded)
        }
    }

    @Test
    fun textLinkStylesSchemaFillsTheFieldsAPayloadLeavesOut() = testCase {
        val payload = given { """{}""" }

        val decoded = whenever { Contract.decode(RichTextTileSchema.TextLinkStylesSchema.serializer(), payload) }

        then {
            assertEquals(
                RichTextTileSchema.TextLinkStylesSchema(
                    style = null,
                    focusedStyle = null,
                    hoveredStyle = null,
                    pressedStyle = null
                ),
                decoded
            )
        }
    }

    @Test
    fun placeholderVerticalAlignSchemaTravelsUnderItsWireNames() = testCase {
        val wire = whenever { Contract.enumWire(PlaceholderVerticalAlignSchemaWire.serializer(), ::PlaceholderVerticalAlignSchemaWire, PlaceholderVerticalAlignSchemaWire::value, RichTextTileSchema.PlaceholderVerticalAlignSchema.entries) }

        then {
            assertEquals(
                mapOf(
                    RichTextTileSchema.PlaceholderVerticalAlignSchema.ABOVE_BASELINE to "ABOVE_BASELINE",
                    RichTextTileSchema.PlaceholderVerticalAlignSchema.TOP to "TOP",
                    RichTextTileSchema.PlaceholderVerticalAlignSchema.BOTTOM to "BOTTOM",
                    RichTextTileSchema.PlaceholderVerticalAlignSchema.CENTER to "CENTER",
                    RichTextTileSchema.PlaceholderVerticalAlignSchema.TEXT_TOP to "TEXT_TOP",
                    RichTextTileSchema.PlaceholderVerticalAlignSchema.TEXT_BOTTOM to "TEXT_BOTTOM",
                    RichTextTileSchema.PlaceholderVerticalAlignSchema.TEXT_CENTER to "TEXT_CENTER"
                ),
                wire.names
            )
            assertEquals(RichTextTileSchema.PlaceholderVerticalAlignSchema.entries, wire.decoded)
        }
    }

    @Serializable
    private class PlaceholderVerticalAlignSchemaWire(val value: RichTextTileSchema.PlaceholderVerticalAlignSchema)
}
