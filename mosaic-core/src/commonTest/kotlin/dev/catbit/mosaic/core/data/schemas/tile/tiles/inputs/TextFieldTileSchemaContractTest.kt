package dev.catbit.mosaic.core.data.schemas.tile.tiles.inputs

import dev.catbit.mosaic.core.data.schemas.color.ColorSchema
import dev.catbit.mosaic.core.data.schemas.icon.IconSchema
import dev.catbit.mosaic.core.data.schemas.text.FontFamilySchema
import dev.catbit.mosaic.core.data.schemas.text.FontStyleSchema
import dev.catbit.mosaic.core.data.schemas.text.FontWeightSchema
import dev.catbit.mosaic.core.data.schemas.text.TextAlignSchema
import dev.catbit.mosaic.core.data.schemas.text.TextDecorationSchema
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
import dev.catbit.mosaic.core.data.schemas.tile.style.TextFieldColorsSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.TextSelectionColorsSchema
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

class TextFieldTileSchemaContractTest {

    @Test
    fun textFieldTileSchemaTravelsWithEveryField() = testCase {
        val schema = given {
            TextFieldTileSchema(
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
                value = "value",
                enabled = true,
                leadingIcon = IconSchema(
                    name = "name",
                    color = ColorSchema.Hex(
                        value = "value"
                    ),
                    size = 9,
                    style = IconSchema.Style.SHARP
                ),
                clickableLeadingIcon = true,
                trailingIcon = IconSchema(
                    name = "name",
                    color = ColorSchema.Hex(
                        value = "value"
                    ),
                    size = 10,
                    style = IconSchema.Style.SHARP
                ),
                clickableTrailingIcon = true,
                prefixText = "prefixText",
                suffixText = "suffixText",
                placeholder = "placeholder",
                label = "label",
                supportingText = "supportingText",
                minLines = 2,
                maxLines = 3,
                kind = TextFieldTileSchema.Kind.OUTLINED,
                state = TextFieldTileSchema.State.ERROR,
                keyboardOptions = TextFieldTileSchema.KeyboardOptions(
                    autoCorrectEnabled = true,
                    showKeyboardOnFocus = true,
                    capitalization = TextFieldTileSchema.KeyboardOptions.KeyboardCapitalization.Characters,
                    keyboardType = TextFieldTileSchema.KeyboardOptions.KeyboardType.Ascii,
                    imeAction = TextFieldTileSchema.KeyboardOptions.ImeAction.Default
                ),
                visualTransformation = TextFieldTileSchema.VisualTransformation.Custom(
                    mask = "mask"
                ),
                shape = ShapeSchema.Circle,
                colors = TextFieldColorsSchema(
                    focusedTextColor = ColorSchema.Hex(
                        value = "value"
                    ),
                    unfocusedTextColor = ColorSchema.Hex(
                        value = "value"
                    ),
                    disabledTextColor = ColorSchema.Hex(
                        value = "value"
                    ),
                    errorTextColor = ColorSchema.Hex(
                        value = "value"
                    ),
                    focusedContainerColor = ColorSchema.Hex(
                        value = "value"
                    ),
                    unfocusedContainerColor = ColorSchema.Hex(
                        value = "value"
                    ),
                    disabledContainerColor = ColorSchema.Hex(
                        value = "value"
                    ),
                    errorContainerColor = ColorSchema.Hex(
                        value = "value"
                    ),
                    cursorColor = ColorSchema.Hex(
                        value = "value"
                    ),
                    errorCursorColor = ColorSchema.Hex(
                        value = "value"
                    ),
                    selectionColors = TextSelectionColorsSchema(
                        handleColor = ColorSchema.Hex(
                            value = "value"
                        ),
                        backgroundColor = ColorSchema.Hex(
                            value = "value"
                        )
                    ),
                    focusedIndicatorColor = ColorSchema.Hex(
                        value = "value"
                    ),
                    unfocusedIndicatorColor = ColorSchema.Hex(
                        value = "value"
                    ),
                    disabledIndicatorColor = ColorSchema.Hex(
                        value = "value"
                    ),
                    errorIndicatorColor = ColorSchema.Hex(
                        value = "value"
                    ),
                    focusedLeadingIconColor = ColorSchema.Hex(
                        value = "value"
                    ),
                    unfocusedLeadingIconColor = ColorSchema.Hex(
                        value = "value"
                    ),
                    disabledLeadingIconColor = ColorSchema.Hex(
                        value = "value"
                    ),
                    errorLeadingIconColor = ColorSchema.Hex(
                        value = "value"
                    ),
                    focusedTrailingIconColor = ColorSchema.Hex(
                        value = "value"
                    ),
                    unfocusedTrailingIconColor = ColorSchema.Hex(
                        value = "value"
                    ),
                    disabledTrailingIconColor = ColorSchema.Hex(
                        value = "value"
                    ),
                    errorTrailingIconColor = ColorSchema.Hex(
                        value = "value"
                    ),
                    focusedLabelColor = ColorSchema.Hex(
                        value = "value"
                    ),
                    unfocusedLabelColor = ColorSchema.Hex(
                        value = "value"
                    ),
                    disabledLabelColor = ColorSchema.Hex(
                        value = "value"
                    ),
                    errorLabelColor = ColorSchema.Hex(
                        value = "value"
                    ),
                    focusedPlaceholderColor = ColorSchema.Hex(
                        value = "value"
                    ),
                    unfocusedPlaceholderColor = ColorSchema.Hex(
                        value = "value"
                    ),
                    disabledPlaceholderColor = ColorSchema.Hex(
                        value = "value"
                    ),
                    errorPlaceholderColor = ColorSchema.Hex(
                        value = "value"
                    ),
                    focusedSupportingTextColor = ColorSchema.Hex(
                        value = "value"
                    ),
                    unfocusedSupportingTextColor = ColorSchema.Hex(
                        value = "value"
                    ),
                    disabledSupportingTextColor = ColorSchema.Hex(
                        value = "value"
                    ),
                    errorSupportingTextColor = ColorSchema.Hex(
                        value = "value"
                    ),
                    focusedPrefixColor = ColorSchema.Hex(
                        value = "value"
                    ),
                    unfocusedPrefixColor = ColorSchema.Hex(
                        value = "value"
                    ),
                    disabledPrefixColor = ColorSchema.Hex(
                        value = "value"
                    ),
                    errorPrefixColor = ColorSchema.Hex(
                        value = "value"
                    ),
                    focusedSuffixColor = ColorSchema.Hex(
                        value = "value"
                    ),
                    unfocusedSuffixColor = ColorSchema.Hex(
                        value = "value"
                    ),
                    disabledSuffixColor = ColorSchema.Hex(
                        value = "value"
                    ),
                    errorSuffixColor = ColorSchema.Hex(
                        value = "value"
                    )
                ),
                readOnly = true,
                color = ColorSchema.Hex(
                    value = "value"
                ),
                typography = TypographySchema.LABEL_SMALL,
                fontSize = 0.125f,
                fontStyle = FontStyleSchema.ITALIC,
                fontWeight = FontWeightSchema.BLACK,
                fontFamily = FontFamilySchema.CURSIVE,
                letterSpacing = 0.25f,
                textDecoration = TextDecorationSchema.LINE_THROUGH,
                textAlign = TextAlignSchema.END,
                lineHeight = 0.375f
            )
        }

        val wire = whenever { Contract.roundTrip(PolymorphicSerializer(TileSchema::class), schema) }

        then {
            assertEquals(setOf("type", "id", "events", "style", "searchableTerms", "visibility", "value", "enabled", "leadingIcon", "clickableLeadingIcon", "trailingIcon", "clickableTrailingIcon", "prefixText", "suffixText", "placeholder", "label", "supportingText", "minLines", "maxLines", "kind", "state", "keyboardOptions", "visualTransformation", "shape", "colors", "readOnly", "color", "typography", "fontSize", "fontStyle", "fontWeight", "fontFamily", "letterSpacing", "textDecoration", "textAlign", "lineHeight"), wire.keys)
            assertEquals(schema, wire.decoded)
        }
    }

    @Test
    fun textFieldTileSchemaFillsTheFieldsAPayloadLeavesOut() = testCase {
        val payload = given { """{"type":"TextField","id":"id","style":{"size":{"width":{"type":"fill","max":7},"height":{"type":"fill","max":8}},"margin":{"top":9,"end":10,"bottom":2,"start":3},"padding":{"top":4,"end":5,"bottom":6,"start":7},"background":{"type":"horizontal_gradient","colorStops":[{"color":{"type":"hex","value":"value"},"stop":0.875}],"startX":9,"endX":10,"tileMode":"DECAL","alpha":0.375},"border":{"color":{"type":"hex","value":"value"},"thickness":3,"radius":{"topStart":4,"topEnd":5,"bottomStart":6,"bottomEnd":7}},"clip":{"shape":{"type":"circle"}},"windowInsets":{"type":"caption_bar"},"align":{"type":"center_horizontally"},"matchParentSize":true,"alpha":0.25,"rotate":0.375,"scale":{"x":0.5,"y":0.625},"translate":{"x":3,"y":4},"shadow":{"elevation":{"type":"dp","value":5},"shape":{"type":"circle"},"clip":true,"ambientColor":{"type":"hex","value":"value"},"spotColor":{"type":"hex","value":"value"}},"aspectRatio":{"ratio":0.25,"matchHeightConstraintsFirst":true},"zIndex":0.375,"blur":{"radius":{"type":"horizontal_gradient","stops":[{"fraction":0.5,"radius":9}]},"edgeTreatment":{"type":"rectangle"}}},"visibility":"GONE","value":"value","enabled":true,"clickableLeadingIcon":true,"clickableTrailingIcon":true,"minLines":10,"maxLines":2,"kind":"OUTLINED","state":"ERROR"}""" }

        val decoded = whenever { Contract.decode(PolymorphicSerializer(TileSchema::class), payload) }

        then {
            assertEquals(
                TextFieldTileSchema(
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
                                stop = 0.875f
                            )),
                            startX = 9,
                            endX = 10,
                            tileMode = TileModeSchema.DECAL,
                            alpha = 0.375f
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
                        alpha = 0.25f,
                        rotate = 0.375f,
                        scale = ScaleSchema(
                            x = 0.5f,
                            y = 0.625f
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
                            ratio = 0.25f,
                            matchHeightConstraintsFirst = true
                        ),
                        zIndex = 0.375f,
                        blur = BlurSchema(
                            radius = BlurRadiusSchema.HorizontalGradient(
                                stops = persistentListOf(BlurStopSchema(
                                    fraction = 0.5f,
                                    radius = 9
                                ))
                            ),
                            edgeTreatment = BlurEdgeTreatmentSchema.Rectangle
                        )
                    ),
                    searchableTerms = null,
                    visibility = TileSchema.Visibility.GONE,
                    value = "value",
                    enabled = true,
                    leadingIcon = null,
                    clickableLeadingIcon = true,
                    trailingIcon = null,
                    clickableTrailingIcon = true,
                    prefixText = null,
                    suffixText = null,
                    placeholder = null,
                    label = null,
                    supportingText = null,
                    minLines = 10,
                    maxLines = 2,
                    kind = TextFieldTileSchema.Kind.OUTLINED,
                    state = TextFieldTileSchema.State.ERROR,
                    keyboardOptions = null,
                    visualTransformation = null,
                    shape = null,
                    colors = null,
                    readOnly = null,
                    color = null,
                    typography = null,
                    fontSize = null,
                    fontStyle = null,
                    fontWeight = null,
                    fontFamily = null,
                    letterSpacing = null,
                    textDecoration = null,
                    textAlign = null,
                    lineHeight = null
                ),
                decoded
            )
        }
    }

    @Test
    fun kindTravelsUnderItsWireNames() = testCase {
        val wire = whenever { Contract.enumWire(KindWire.serializer(), ::KindWire, KindWire::value, TextFieldTileSchema.Kind.entries) }

        then {
            assertEquals(
                mapOf(
                    TextFieldTileSchema.Kind.FILLED to "FILLED",
                    TextFieldTileSchema.Kind.OUTLINED to "OUTLINED"
                ),
                wire.names
            )
            assertEquals(TextFieldTileSchema.Kind.entries, wire.decoded)
        }
    }

    @Test
    fun stateTravelsUnderItsWireNames() = testCase {
        val wire = whenever { Contract.enumWire(StateWire.serializer(), ::StateWire, StateWire::value, TextFieldTileSchema.State.entries) }

        then {
            assertEquals(
                mapOf(
                    TextFieldTileSchema.State.NORMAL to "NORMAL",
                    TextFieldTileSchema.State.ERROR to "ERROR"
                ),
                wire.names
            )
            assertEquals(TextFieldTileSchema.State.entries, wire.decoded)
        }
    }

    @Test
    fun visualTransformationCustomTravelsWithEveryField() = testCase {
        val schema = given {
            TextFieldTileSchema.VisualTransformation.Custom(
                mask = "mask"
            )
        }

        val wire = whenever { Contract.roundTrip(TextFieldTileSchema.VisualTransformation.serializer(), schema) }

        then {
            assertEquals(setOf("type", "mask"), wire.keys)
            assertEquals(schema, wire.decoded)
        }
    }

    @Test
    fun keyboardOptionsTravelsWithEveryField() = testCase {
        val schema = given {
            TextFieldTileSchema.KeyboardOptions(
                autoCorrectEnabled = true,
                showKeyboardOnFocus = true,
                capitalization = TextFieldTileSchema.KeyboardOptions.KeyboardCapitalization.Characters,
                keyboardType = TextFieldTileSchema.KeyboardOptions.KeyboardType.Ascii,
                imeAction = TextFieldTileSchema.KeyboardOptions.ImeAction.Default
            )
        }

        val wire = whenever { Contract.roundTrip(TextFieldTileSchema.KeyboardOptions.serializer(), schema) }

        then {
            assertEquals(setOf("autoCorrectEnabled", "showKeyboardOnFocus", "capitalization", "keyboardType", "imeAction"), wire.keys)
            assertEquals(schema, wire.decoded)
        }
    }

    @Test
    fun keyboardOptionsFillsTheFieldsAPayloadLeavesOut() = testCase {
        val payload = given { """{"capitalization":{"type":"Characters"},"keyboardType":{"type":"Ascii"},"imeAction":{"type":"Default"}}""" }

        val decoded = whenever { Contract.decode(TextFieldTileSchema.KeyboardOptions.serializer(), payload) }

        then {
            assertEquals(
                TextFieldTileSchema.KeyboardOptions(
                    autoCorrectEnabled = null,
                    showKeyboardOnFocus = null,
                    capitalization = TextFieldTileSchema.KeyboardOptions.KeyboardCapitalization.Characters,
                    keyboardType = TextFieldTileSchema.KeyboardOptions.KeyboardType.Ascii,
                    imeAction = TextFieldTileSchema.KeyboardOptions.ImeAction.Default
                ),
                decoded
            )
        }
    }

    @Serializable
    private class StateWire(val value: TextFieldTileSchema.State)

    @Serializable
    private class KindWire(val value: TextFieldTileSchema.Kind)
}
