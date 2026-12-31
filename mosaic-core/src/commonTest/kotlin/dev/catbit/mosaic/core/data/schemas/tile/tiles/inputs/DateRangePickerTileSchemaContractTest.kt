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

class DateRangePickerTileSchemaContractTest {

    @Test
    fun dateRangePickerTileSchemaTravelsWithEveryField() = testCase {
        val schema = given {
            DateRangePickerTileSchema(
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
                            stop = 0.875f
                        )),
                        startX = 5,
                        endX = 6,
                        tileMode = TileModeSchema.DECAL,
                        alpha = 0.375f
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
                    alpha = 0.25f,
                    rotate = 0.375f,
                    scale = ScaleSchema(
                        x = 0.5f,
                        y = 0.625f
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
                        ratio = 0.25f,
                        matchHeightConstraintsFirst = true
                    ),
                    zIndex = 0.375f,
                    blur = BlurSchema(
                        radius = BlurRadiusSchema.HorizontalGradient(
                            stops = persistentListOf(BlurStopSchema(
                                fraction = 0.5f,
                                radius = 5
                            ))
                        ),
                        edgeTreatment = BlurEdgeTreatmentSchema.Rectangle
                    )
                ),
                searchableTerms = persistentListOf("searchableTerms"),
                visibility = TileSchema.Visibility.GONE,
                startDate = "startDate",
                endDate = "endDate",
                displayMode = DateRangePickerTileSchema.DisplayMode.INPUT,
                yearRange = DateRangePickerTileSchema.YearRange(
                    start = 6,
                    end = 7
                ),
                colors = DatePickerColorsSchema(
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
                title = "title",
                headline = "headline",
                showModeToggle = true
            )
        }

        val wire = whenever { Contract.roundTrip(PolymorphicSerializer(TileSchema::class), schema) }

        then {
            assertEquals(setOf("type", "id", "events", "style", "searchableTerms", "visibility", "startDate", "endDate", "displayMode", "yearRange", "colors", "title", "headline", "showModeToggle"), wire.keys)
            assertEquals(schema, wire.decoded)
        }
    }

    @Test
    fun dateRangePickerTileSchemaFillsTheFieldsAPayloadLeavesOut() = testCase {
        val payload = given { """{"type":"DateRangePicker","id":"id","style":{"size":{"width":{"type":"fill","max":8},"height":{"type":"fill","max":9}},"margin":{"top":10,"end":2,"bottom":3,"start":4},"padding":{"top":5,"end":6,"bottom":7,"start":8},"background":{"type":"horizontal_gradient","colorStops":[{"color":{"type":"hex","value":"value"},"stop":0.5}],"startX":10,"endX":2,"tileMode":"DECAL","alpha":0.875},"border":{"color":{"type":"hex","value":"value"},"thickness":4,"radius":{"topStart":5,"topEnd":6,"bottomStart":7,"bottomEnd":8}},"clip":{"shape":{"type":"circle"}},"windowInsets":{"type":"caption_bar"},"align":{"type":"center_horizontally"},"matchParentSize":true,"alpha":0.75,"rotate":0.875,"scale":{"x":0.125,"y":0.25},"translate":{"x":4,"y":5},"shadow":{"elevation":{"type":"dp","value":6},"shape":{"type":"circle"},"clip":true,"ambientColor":{"type":"hex","value":"value"},"spotColor":{"type":"hex","value":"value"}},"aspectRatio":{"ratio":0.75,"matchHeightConstraintsFirst":true},"zIndex":0.875,"blur":{"radius":{"type":"horizontal_gradient","stops":[{"fraction":0.125,"radius":10}]},"edgeTreatment":{"type":"rectangle"}}},"visibility":"GONE"}""" }

        val decoded = whenever { Contract.decode(PolymorphicSerializer(TileSchema::class), payload) }

        then {
            assertEquals(
                DateRangePickerTileSchema(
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
                                stop = 0.5f
                            )),
                            startX = 10,
                            endX = 2,
                            tileMode = TileModeSchema.DECAL,
                            alpha = 0.875f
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
                        alpha = 0.75f,
                        rotate = 0.875f,
                        scale = ScaleSchema(
                            x = 0.125f,
                            y = 0.25f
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
                            ratio = 0.75f,
                            matchHeightConstraintsFirst = true
                        ),
                        zIndex = 0.875f,
                        blur = BlurSchema(
                            radius = BlurRadiusSchema.HorizontalGradient(
                                stops = persistentListOf(BlurStopSchema(
                                    fraction = 0.125f,
                                    radius = 10
                                ))
                            ),
                            edgeTreatment = BlurEdgeTreatmentSchema.Rectangle
                        )
                    ),
                    searchableTerms = null,
                    visibility = TileSchema.Visibility.GONE,
                    startDate = null,
                    endDate = null,
                    displayMode = null,
                    yearRange = null,
                    colors = null,
                    title = null,
                    headline = null,
                    showModeToggle = null
                ),
                decoded
            )
        }
    }

    @Test
    fun yearRangeTravelsWithEveryField() = testCase {
        val schema = given {
            DateRangePickerTileSchema.YearRange(
                start = 2,
                end = 3
            )
        }

        val wire = whenever { Contract.roundTrip(DateRangePickerTileSchema.YearRange.serializer(), schema) }

        then {
            assertEquals(setOf("start", "end"), wire.keys)
            assertEquals(schema, wire.decoded)
        }
    }

    @Test
    fun displayModeTravelsUnderItsWireNames() = testCase {
        val wire = whenever { Contract.enumWire(DisplayModeWire.serializer(), ::DisplayModeWire, DisplayModeWire::value, DateRangePickerTileSchema.DisplayMode.entries) }

        then {
            assertEquals(
                mapOf(
                    DateRangePickerTileSchema.DisplayMode.PICKER to "picker",
                    DateRangePickerTileSchema.DisplayMode.INPUT to "input"
                ),
                wire.names
            )
            assertEquals(DateRangePickerTileSchema.DisplayMode.entries, wire.decoded)
        }
    }

    @Serializable
    private class DisplayModeWire(val value: DateRangePickerTileSchema.DisplayMode)
}
