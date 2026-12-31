package dev.catbit.mosaic.core.data.schemas.tile.tiles.inputs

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
import dev.catbit.mosaic.core.data.schemas.tile.style.TextFieldColorsSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.TextSelectionColorsSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.TileModeSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.TimePickerColorsSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.TranslateSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.WindowInsetsSchema
import dev.catbit.mosaic.core.test.Contract
import dev.catbit.mosaic.test.testCase
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.serialization.Serializable
import kotlinx.collections.immutable.persistentListOf
import kotlinx.serialization.PolymorphicSerializer

class TimePickerTileSchemaContractTest {

    @Test
    fun timePickerTileSchemaTravelsWithEveryField() = testCase {
        val schema = given {
            TimePickerTileSchema(
                id = "id",
                events = persistentListOf(Contract.event),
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
                            stop = 0.125f
                        )),
                        startX = 2,
                        endX = 3,
                        tileMode = TileModeSchema.DECAL,
                        alpha = 0.5f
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
                    alpha = 0.375f,
                    rotate = 0.5f,
                    scale = ScaleSchema(
                        x = 0.625f,
                        y = 0.75f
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
                        ratio = 0.375f,
                        matchHeightConstraintsFirst = true
                    ),
                    zIndex = 0.5f,
                    blur = BlurSchema(
                        radius = BlurRadiusSchema.HorizontalGradient(
                            stops = persistentListOf(BlurStopSchema(
                                fraction = 0.625f,
                                radius = 2
                            ))
                        ),
                        edgeTreatment = BlurEdgeTreatmentSchema.Rectangle
                    )
                ),
                searchableTerms = persistentListOf("searchableTerms"),
                visibility = TileSchema.Visibility.GONE,
                expanded = true,
                selectedTime = "selectedTime",
                enabled = true,
                kind = TimePickerTileSchema.Kind.OUTLINED,
                confirmLabel = "confirmLabel",
                cancelLabel = "cancelLabel",
                supportingText = "supportingText",
                state = TimePickerTileSchema.State.ERROR,
                iconStyle = TimePickerTileSchema.Style.SHARP,
                label = "label",
                placeholder = "placeholder",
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
                dialogShape = ShapeSchema.Circle,
                dialogContainerColor = ColorSchema.Hex(
                    value = "value"
                ),
                dialogTitle = "dialogTitle",
                dialogDismissOnBackPress = true,
                dialogDismissOnClickOutside = true,
                pickerColors = TimePickerColorsSchema(
                    clockDialColor = ColorSchema.Hex(
                        value = "value"
                    ),
                    clockDialSelectedContentColor = ColorSchema.Hex(
                        value = "value"
                    ),
                    clockDialUnselectedContentColor = ColorSchema.Hex(
                        value = "value"
                    ),
                    selectorColor = ColorSchema.Hex(
                        value = "value"
                    ),
                    containerColor = ColorSchema.Hex(
                        value = "value"
                    ),
                    periodSelectorBorderColor = ColorSchema.Hex(
                        value = "value"
                    ),
                    periodSelectorSelectedContainerColor = ColorSchema.Hex(
                        value = "value"
                    ),
                    periodSelectorUnselectedContainerColor = ColorSchema.Hex(
                        value = "value"
                    ),
                    periodSelectorSelectedContentColor = ColorSchema.Hex(
                        value = "value"
                    ),
                    periodSelectorUnselectedContentColor = ColorSchema.Hex(
                        value = "value"
                    ),
                    timeSelectorSelectedContainerColor = ColorSchema.Hex(
                        value = "value"
                    ),
                    timeSelectorUnselectedContainerColor = ColorSchema.Hex(
                        value = "value"
                    ),
                    timeSelectorSelectedContentColor = ColorSchema.Hex(
                        value = "value"
                    ),
                    timeSelectorUnselectedContentColor = ColorSchema.Hex(
                        value = "value"
                    )
                ),
                pickerLayoutType = TimePickerTileSchema.LayoutType.HORIZONTAL,
                is24Hour = true
            )
        }

        val wire = whenever { Contract.roundTrip(PolymorphicSerializer(TileSchema::class), schema) }

        then {
            assertEquals(setOf("type", "id", "events", "style", "searchableTerms", "visibility", "expanded", "selectedTime", "enabled", "kind", "confirmLabel", "cancelLabel", "supportingText", "state", "iconStyle", "label", "placeholder", "shape", "colors", "dialogShape", "dialogContainerColor", "dialogTitle", "dialogDismissOnBackPress", "dialogDismissOnClickOutside", "pickerColors", "pickerLayoutType", "is24Hour"), wire.keys)
            assertEquals(schema, wire.decoded)
        }
    }

    @Test
    fun timePickerTileSchemaFillsTheFieldsAPayloadLeavesOut() = testCase {
        val payload = given { """{"type":"TimePicker","id":"id","style":{"size":{"width":{"type":"fill","max":3},"height":{"type":"fill","max":4}},"margin":{"top":5,"end":6,"bottom":7,"start":8},"padding":{"top":9,"end":10,"bottom":2,"start":3},"background":{"type":"horizontal_gradient","colorStops":[{"color":{"type":"hex","value":"value"},"stop":0.375}],"startX":5,"endX":6,"tileMode":"DECAL","alpha":0.75},"border":{"color":{"type":"hex","value":"value"},"thickness":8,"radius":{"topStart":9,"topEnd":10,"bottomStart":2,"bottomEnd":3}},"clip":{"shape":{"type":"circle"}},"windowInsets":{"type":"caption_bar"},"align":{"type":"center_horizontally"},"matchParentSize":true,"alpha":0.625,"rotate":0.75,"scale":{"x":0.875,"y":0.125},"translate":{"x":8,"y":9},"shadow":{"elevation":{"type":"dp","value":10},"shape":{"type":"circle"},"clip":true,"ambientColor":{"type":"hex","value":"value"},"spotColor":{"type":"hex","value":"value"}},"aspectRatio":{"ratio":0.625,"matchHeightConstraintsFirst":true},"zIndex":0.75,"blur":{"radius":{"type":"horizontal_gradient","stops":[{"fraction":0.875,"radius":5}]},"edgeTreatment":{"type":"rectangle"}}},"visibility":"GONE","expanded":true,"enabled":true,"kind":"OUTLINED","confirmLabel":"confirmLabel","cancelLabel":"cancelLabel","state":"ERROR","iconStyle":"SHARP"}""" }

        val decoded = whenever { Contract.decode(PolymorphicSerializer(TileSchema::class), payload) }

        then {
            assertEquals(
                TimePickerTileSchema(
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
                    expanded = true,
                    selectedTime = null,
                    enabled = true,
                    kind = TimePickerTileSchema.Kind.OUTLINED,
                    confirmLabel = "confirmLabel",
                    cancelLabel = "cancelLabel",
                    supportingText = null,
                    state = TimePickerTileSchema.State.ERROR,
                    iconStyle = TimePickerTileSchema.Style.SHARP,
                    label = null,
                    placeholder = null,
                    shape = null,
                    colors = null,
                    dialogShape = null,
                    dialogContainerColor = null,
                    dialogTitle = null,
                    dialogDismissOnBackPress = null,
                    dialogDismissOnClickOutside = null,
                    pickerColors = null,
                    pickerLayoutType = null,
                    is24Hour = null
                ),
                decoded
            )
        }
    }

    @Test
    fun kindTravelsUnderItsWireNames() = testCase {
        val wire = whenever { Contract.enumWire(KindWire.serializer(), ::KindWire, KindWire::value, TimePickerTileSchema.Kind.entries) }

        then {
            assertEquals(
                mapOf(
                    TimePickerTileSchema.Kind.FILLED to "FILLED",
                    TimePickerTileSchema.Kind.OUTLINED to "OUTLINED"
                ),
                wire.names
            )
            assertEquals(TimePickerTileSchema.Kind.entries, wire.decoded)
        }
    }

    @Test
    fun stateTravelsUnderItsWireNames() = testCase {
        val wire = whenever { Contract.enumWire(StateWire.serializer(), ::StateWire, StateWire::value, TimePickerTileSchema.State.entries) }

        then {
            assertEquals(
                mapOf(
                    TimePickerTileSchema.State.NORMAL to "NORMAL",
                    TimePickerTileSchema.State.ERROR to "ERROR"
                ),
                wire.names
            )
            assertEquals(TimePickerTileSchema.State.entries, wire.decoded)
        }
    }

    @Test
    fun styleTravelsUnderItsWireNames() = testCase {
        val wire = whenever { Contract.enumWire(StyleWire.serializer(), ::StyleWire, StyleWire::value, TimePickerTileSchema.Style.entries) }

        then {
            assertEquals(
                mapOf(
                    TimePickerTileSchema.Style.OUTLINED to "OUTLINED",
                    TimePickerTileSchema.Style.ROUNDED to "ROUNDED",
                    TimePickerTileSchema.Style.SHARP to "SHARP"
                ),
                wire.names
            )
            assertEquals(TimePickerTileSchema.Style.entries, wire.decoded)
        }
    }

    @Test
    fun layoutTypeTravelsUnderItsWireNames() = testCase {
        val wire = whenever { Contract.enumWire(LayoutTypeWire.serializer(), ::LayoutTypeWire, LayoutTypeWire::value, TimePickerTileSchema.LayoutType.entries) }

        then {
            assertEquals(
                mapOf(
                    TimePickerTileSchema.LayoutType.VERTICAL to "VERTICAL",
                    TimePickerTileSchema.LayoutType.HORIZONTAL to "HORIZONTAL"
                ),
                wire.names
            )
            assertEquals(TimePickerTileSchema.LayoutType.entries, wire.decoded)
        }
    }

    @Serializable
    private class StyleWire(val value: TimePickerTileSchema.Style)

    @Serializable
    private class StateWire(val value: TimePickerTileSchema.State)

    @Serializable
    private class KindWire(val value: TimePickerTileSchema.Kind)

    @Serializable
    private class LayoutTypeWire(val value: TimePickerTileSchema.LayoutType)
}
