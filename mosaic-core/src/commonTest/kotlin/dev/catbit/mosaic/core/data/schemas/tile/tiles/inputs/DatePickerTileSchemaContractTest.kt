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
import dev.catbit.mosaic.core.data.schemas.tile.style.DatePickerColorsSchema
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
import dev.catbit.mosaic.core.test.Contract
import dev.catbit.mosaic.test.testCase
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.serialization.Serializable
import kotlinx.collections.immutable.persistentListOf
import kotlinx.serialization.PolymorphicSerializer

class DatePickerTileSchemaContractTest {

    @Test
    fun datePickerTileSchemaTravelsWithEveryField() = testCase {
        val schema = given {
            DatePickerTileSchema(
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
                expanded = true,
                selectedDate = "selectedDate",
                enabled = true,
                kind = DatePickerTileSchema.Kind.OUTLINED,
                confirmLabel = "confirmLabel",
                cancelLabel = "cancelLabel",
                supportingText = "supportingText",
                state = DatePickerTileSchema.State.ERROR,
                iconStyle = DatePickerTileSchema.Style.SHARP,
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
                dialogTonalElevation = ElevationSchema.Dp(
                    value = 4
                ),
                dialogDismissOnBackPress = true,
                dialogDismissOnClickOutside = true,
                pickerColors = DatePickerColorsSchema(
                    containerColor = ColorSchema.Hex(
                        value = "value"
                    ),
                    titleContentColor = ColorSchema.Hex(
                        value = "value"
                    ),
                    headlineContentColor = ColorSchema.Hex(
                        value = "value"
                    ),
                    weekdayContentColor = ColorSchema.Hex(
                        value = "value"
                    ),
                    subheadContentColor = ColorSchema.Hex(
                        value = "value"
                    ),
                    navigationContentColor = ColorSchema.Hex(
                        value = "value"
                    ),
                    yearContentColor = ColorSchema.Hex(
                        value = "value"
                    ),
                    disabledYearContentColor = ColorSchema.Hex(
                        value = "value"
                    ),
                    currentYearContentColor = ColorSchema.Hex(
                        value = "value"
                    ),
                    selectedYearContentColor = ColorSchema.Hex(
                        value = "value"
                    ),
                    disabledSelectedYearContentColor = ColorSchema.Hex(
                        value = "value"
                    ),
                    selectedYearContainerColor = ColorSchema.Hex(
                        value = "value"
                    ),
                    disabledSelectedYearContainerColor = ColorSchema.Hex(
                        value = "value"
                    ),
                    dayContentColor = ColorSchema.Hex(
                        value = "value"
                    ),
                    disabledDayContentColor = ColorSchema.Hex(
                        value = "value"
                    ),
                    selectedDayContentColor = ColorSchema.Hex(
                        value = "value"
                    ),
                    disabledSelectedDayContentColor = ColorSchema.Hex(
                        value = "value"
                    ),
                    selectedDayContainerColor = ColorSchema.Hex(
                        value = "value"
                    ),
                    disabledSelectedDayContainerColor = ColorSchema.Hex(
                        value = "value"
                    ),
                    todayContentColor = ColorSchema.Hex(
                        value = "value"
                    ),
                    todayDateBorderColor = ColorSchema.Hex(
                        value = "value"
                    ),
                    dayInSelectionRangeContentColor = ColorSchema.Hex(
                        value = "value"
                    ),
                    dayInSelectionRangeContainerColor = ColorSchema.Hex(
                        value = "value"
                    ),
                    dividerColor = ColorSchema.Hex(
                        value = "value"
                    ),
                    dateTextFieldColors = TextFieldColorsSchema(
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
                    )
                ),
                pickerTitle = "pickerTitle",
                pickerHeadline = "pickerHeadline",
                pickerShowModeToggle = true,
                yearRange = DatePickerTileSchema.YearRange(
                    start = 5,
                    end = 6
                ),
                displayMode = DatePickerTileSchema.DisplayMode.INPUT
            )
        }

        val wire = whenever { Contract.roundTrip(PolymorphicSerializer(TileSchema::class), schema) }

        then {
            assertEquals(setOf("type", "id", "events", "style", "searchableTerms", "visibility", "expanded", "selectedDate", "enabled", "kind", "confirmLabel", "cancelLabel", "supportingText", "state", "iconStyle", "label", "placeholder", "shape", "colors", "dialogShape", "dialogTonalElevation", "dialogDismissOnBackPress", "dialogDismissOnClickOutside", "pickerColors", "pickerTitle", "pickerHeadline", "pickerShowModeToggle", "yearRange", "displayMode"), wire.keys)
            assertEquals(schema, wire.decoded)
        }
    }

    @Test
    fun datePickerTileSchemaFillsTheFieldsAPayloadLeavesOut() = testCase {
        val payload = given { """{"type":"DatePicker","id":"id","style":{"size":{"width":{"type":"fill","max":7},"height":{"type":"fill","max":8}},"margin":{"top":9,"end":10,"bottom":2,"start":3},"padding":{"top":4,"end":5,"bottom":6,"start":7},"background":{"type":"horizontal_gradient","colorStops":[{"color":{"type":"hex","value":"value"},"stop":0.375}],"startX":9,"endX":10,"tileMode":"DECAL","alpha":0.75},"border":{"color":{"type":"hex","value":"value"},"thickness":3,"radius":{"topStart":4,"topEnd":5,"bottomStart":6,"bottomEnd":7}},"clip":{"shape":{"type":"circle"}},"windowInsets":{"type":"caption_bar"},"align":{"type":"center_horizontally"},"matchParentSize":true,"alpha":0.625,"rotate":0.75,"scale":{"x":0.875,"y":0.125},"translate":{"x":3,"y":4},"shadow":{"elevation":{"type":"dp","value":5},"shape":{"type":"circle"},"clip":true,"ambientColor":{"type":"hex","value":"value"},"spotColor":{"type":"hex","value":"value"}},"aspectRatio":{"ratio":0.625,"matchHeightConstraintsFirst":true},"zIndex":0.75,"blur":{"radius":{"type":"horizontal_gradient","stops":[{"fraction":0.875,"radius":9}]},"edgeTreatment":{"type":"rectangle"}}},"visibility":"GONE","expanded":true,"enabled":true,"kind":"OUTLINED","confirmLabel":"confirmLabel","cancelLabel":"cancelLabel","state":"ERROR","iconStyle":"SHARP"}""" }

        val decoded = whenever { Contract.decode(PolymorphicSerializer(TileSchema::class), payload) }

        then {
            assertEquals(
                DatePickerTileSchema(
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
                                stop = 0.375f
                            )),
                            startX = 9,
                            endX = 10,
                            tileMode = TileModeSchema.DECAL,
                            alpha = 0.75f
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
                        alpha = 0.625f,
                        rotate = 0.75f,
                        scale = ScaleSchema(
                            x = 0.875f,
                            y = 0.125f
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
                            ratio = 0.625f,
                            matchHeightConstraintsFirst = true
                        ),
                        zIndex = 0.75f,
                        blur = BlurSchema(
                            radius = BlurRadiusSchema.HorizontalGradient(
                                stops = persistentListOf(BlurStopSchema(
                                    fraction = 0.875f,
                                    radius = 9
                                ))
                            ),
                            edgeTreatment = BlurEdgeTreatmentSchema.Rectangle
                        )
                    ),
                    searchableTerms = null,
                    visibility = TileSchema.Visibility.GONE,
                    expanded = true,
                    selectedDate = null,
                    enabled = true,
                    kind = DatePickerTileSchema.Kind.OUTLINED,
                    confirmLabel = "confirmLabel",
                    cancelLabel = "cancelLabel",
                    supportingText = null,
                    state = DatePickerTileSchema.State.ERROR,
                    iconStyle = DatePickerTileSchema.Style.SHARP,
                    label = null,
                    placeholder = null,
                    shape = null,
                    colors = null,
                    dialogShape = null,
                    dialogTonalElevation = null,
                    dialogDismissOnBackPress = null,
                    dialogDismissOnClickOutside = null,
                    pickerColors = null,
                    pickerTitle = null,
                    pickerHeadline = null,
                    pickerShowModeToggle = null,
                    yearRange = null,
                    displayMode = null
                ),
                decoded
            )
        }
    }

    @Test
    fun kindTravelsUnderItsWireNames() = testCase {
        val wire = whenever { Contract.enumWire(KindWire.serializer(), ::KindWire, KindWire::value, DatePickerTileSchema.Kind.entries) }

        then {
            assertEquals(
                mapOf(
                    DatePickerTileSchema.Kind.FILLED to "FILLED",
                    DatePickerTileSchema.Kind.OUTLINED to "OUTLINED"
                ),
                wire.names
            )
            assertEquals(DatePickerTileSchema.Kind.entries, wire.decoded)
        }
    }

    @Test
    fun stateTravelsUnderItsWireNames() = testCase {
        val wire = whenever { Contract.enumWire(StateWire.serializer(), ::StateWire, StateWire::value, DatePickerTileSchema.State.entries) }

        then {
            assertEquals(
                mapOf(
                    DatePickerTileSchema.State.NORMAL to "NORMAL",
                    DatePickerTileSchema.State.ERROR to "ERROR"
                ),
                wire.names
            )
            assertEquals(DatePickerTileSchema.State.entries, wire.decoded)
        }
    }

    @Test
    fun styleTravelsUnderItsWireNames() = testCase {
        val wire = whenever { Contract.enumWire(StyleWire.serializer(), ::StyleWire, StyleWire::value, DatePickerTileSchema.Style.entries) }

        then {
            assertEquals(
                mapOf(
                    DatePickerTileSchema.Style.OUTLINED to "OUTLINED",
                    DatePickerTileSchema.Style.ROUNDED to "ROUNDED",
                    DatePickerTileSchema.Style.SHARP to "SHARP"
                ),
                wire.names
            )
            assertEquals(DatePickerTileSchema.Style.entries, wire.decoded)
        }
    }

    @Test
    fun yearRangeTravelsWithEveryField() = testCase {
        val schema = given {
            DatePickerTileSchema.YearRange(
                start = 10,
                end = 2
            )
        }

        val wire = whenever { Contract.roundTrip(DatePickerTileSchema.YearRange.serializer(), schema) }

        then {
            assertEquals(setOf("start", "end"), wire.keys)
            assertEquals(schema, wire.decoded)
        }
    }

    @Test
    fun displayModeTravelsUnderItsWireNames() = testCase {
        val wire = whenever { Contract.enumWire(DisplayModeWire.serializer(), ::DisplayModeWire, DisplayModeWire::value, DatePickerTileSchema.DisplayMode.entries) }

        then {
            assertEquals(
                mapOf(
                    DatePickerTileSchema.DisplayMode.PICKER to "PICKER",
                    DatePickerTileSchema.DisplayMode.INPUT to "INPUT"
                ),
                wire.names
            )
            assertEquals(DatePickerTileSchema.DisplayMode.entries, wire.decoded)
        }
    }

    @Serializable
    private class DisplayModeWire(val value: DatePickerTileSchema.DisplayMode)

    @Serializable
    private class StyleWire(val value: DatePickerTileSchema.Style)

    @Serializable
    private class StateWire(val value: DatePickerTileSchema.State)

    @Serializable
    private class KindWire(val value: DatePickerTileSchema.Kind)
}
