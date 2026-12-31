package dev.catbit.mosaic.server.builder.style

import dev.catbit.mosaic.core.data.schemas.color.ColorSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.BorderStrokeSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ButtonColorsSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ButtonElevationSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.CardColorsSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.CardElevationSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.CheckboxColorsSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ChipColorsSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ChipElevationSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.DatePickerColorsSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.DialogAppearanceSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ElevationSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.FilterChipColorsSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.FloatRangeSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.FloatingActionButtonElevationSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.IconButtonColorsSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.IconToggleButtonColorsSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.InputChipColorsSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ListItemColorsSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ListItemElevationSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ListItemShapesSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.MenuItemColorsSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.NavigationBarItemColorsSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.NavigationDrawerItemColorsSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.NavigationItemColorsSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.NavigationRailItemColorsSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.PaddingSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.RadioButtonColorsSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.RadiusSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.SegmentedButtonColorsSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.SelectableChipElevationSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ShapeSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.SheetAppearanceSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.SliderColorsSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.SnackbarAppearanceSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.SwitchColorsSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.TextFieldColorsSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.TextSelectionColorsSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.TimePickerColorsSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ToggleButtonColorsSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ToggleButtonShapesSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.TopAppBarColorsSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.WideNavigationRailColorsSchema
import dev.catbit.mosaic.test.testCase
import kotlin.test.Test
import kotlin.test.assertEquals

class AppearanceHelperTest {

    @Test
    fun paddingValuesFillsEachSideFromItsOverload() = testCase {
        val results = whenever {
            listOf(
                paddingValues(top = 1, end = 2, bottom = 3, start = 4),
                paddingValues(),
                paddingValues(horizontal = 5, vertical = 6),
                paddingValues(all = 7)
            )
        }

        then {
            assertEquals(
                listOf(
                    PaddingSchema(top = 1, end = 2, bottom = 3, start = 4),
                    PaddingSchema(top = 0, end = 0, bottom = 0, start = 0),
                    PaddingSchema(top = 6, end = 5, bottom = 6, start = 5),
                    PaddingSchema(top = 7, end = 7, bottom = 7, start = 7)
                ),
                results
            )
        }
    }

    @Test
    fun borderStrokeElevationAndFloatRangeCarryTheirValues() = testCase {
        val results = whenever {
            listOf(
                borderStroke(ColorSchema.Hex("#ABCDEF"), 3),
                elevation(8),
                elevation(ElevationSchema.Level.Value.LEVEL_4),
                floatRange(0.25f, 0.75f)
            )
        }

        then {
            assertEquals(
                listOf(
                    BorderStrokeSchema(color = ColorSchema.Hex("#ABCDEF"), thickness = 3),
                    ElevationSchema.Dp(8),
                    ElevationSchema.Level(ElevationSchema.Level.Value.LEVEL_4),
                    FloatRangeSchema(start = 0.25f, end = 0.75f)
                ),
                results
            )
        }
    }

    @Test
    fun buttonColorsKeepsEveryValueAndLeavesEachOneUnsetByDefault() = testCase {
        val results = whenever {
            listOf(
                buttonColors(containerColor = ColorSchema.Hex("#000001"), contentColor = ColorSchema.Hex("#000002"), disabledContainerColor = ColorSchema.Hex("#000003"), disabledContentColor = ColorSchema.Hex("#000004")),
                buttonColors()
            )
        }

        then {
            assertEquals(
                listOf(
                    ButtonColorsSchema(containerColor = ColorSchema.Hex("#000001"), contentColor = ColorSchema.Hex("#000002"), disabledContainerColor = ColorSchema.Hex("#000003"), disabledContentColor = ColorSchema.Hex("#000004")),
                    ButtonColorsSchema(containerColor = null, contentColor = null, disabledContainerColor = null, disabledContentColor = null)
                ),
                results
            )
        }
    }

    @Test
    fun iconButtonColorsKeepsEveryValueAndLeavesEachOneUnsetByDefault() = testCase {
        val results = whenever {
            listOf(
                iconButtonColors(containerColor = ColorSchema.Hex("#000005"), contentColor = ColorSchema.Hex("#000006"), disabledContainerColor = ColorSchema.Hex("#000007"), disabledContentColor = ColorSchema.Hex("#000008")),
                iconButtonColors()
            )
        }

        then {
            assertEquals(
                listOf(
                    IconButtonColorsSchema(containerColor = ColorSchema.Hex("#000005"), contentColor = ColorSchema.Hex("#000006"), disabledContainerColor = ColorSchema.Hex("#000007"), disabledContentColor = ColorSchema.Hex("#000008")),
                    IconButtonColorsSchema(containerColor = null, contentColor = null, disabledContainerColor = null, disabledContentColor = null)
                ),
                results
            )
        }
    }

    @Test
    fun chipColorsKeepsEveryValueAndLeavesEachOneUnsetByDefault() = testCase {
        val results = whenever {
            listOf(
                chipColors(containerColor = ColorSchema.Hex("#000009"), labelColor = ColorSchema.Hex("#00000A"), leadingIconContentColor = ColorSchema.Hex("#00000B"), trailingIconContentColor = ColorSchema.Hex("#00000C"), disabledContainerColor = ColorSchema.Hex("#00000D"), disabledLabelColor = ColorSchema.Hex("#00000E"), disabledLeadingIconContentColor = ColorSchema.Hex("#00000F"), disabledTrailingIconContentColor = ColorSchema.Hex("#000010")),
                chipColors()
            )
        }

        then {
            assertEquals(
                listOf(
                    ChipColorsSchema(containerColor = ColorSchema.Hex("#000009"), labelColor = ColorSchema.Hex("#00000A"), leadingIconContentColor = ColorSchema.Hex("#00000B"), trailingIconContentColor = ColorSchema.Hex("#00000C"), disabledContainerColor = ColorSchema.Hex("#00000D"), disabledLabelColor = ColorSchema.Hex("#00000E"), disabledLeadingIconContentColor = ColorSchema.Hex("#00000F"), disabledTrailingIconContentColor = ColorSchema.Hex("#000010")),
                    ChipColorsSchema(containerColor = null, labelColor = null, leadingIconContentColor = null, trailingIconContentColor = null, disabledContainerColor = null, disabledLabelColor = null, disabledLeadingIconContentColor = null, disabledTrailingIconContentColor = null)
                ),
                results
            )
        }
    }

    @Test
    fun filterChipColorsKeepsEveryValueAndLeavesEachOneUnsetByDefault() = testCase {
        val results = whenever {
            listOf(
                filterChipColors(containerColor = ColorSchema.Hex("#000011"), labelColor = ColorSchema.Hex("#000012"), iconColor = ColorSchema.Hex("#000013"), disabledContainerColor = ColorSchema.Hex("#000014"), disabledLabelColor = ColorSchema.Hex("#000015"), disabledLeadingIconColor = ColorSchema.Hex("#000016"), disabledTrailingIconColor = ColorSchema.Hex("#000017"), selectedContainerColor = ColorSchema.Hex("#000018"), disabledSelectedContainerColor = ColorSchema.Hex("#000019"), selectedLabelColor = ColorSchema.Hex("#00001A"), selectedLeadingIconColor = ColorSchema.Hex("#00001B"), selectedTrailingIconColor = ColorSchema.Hex("#00001C")),
                filterChipColors()
            )
        }

        then {
            assertEquals(
                listOf(
                    FilterChipColorsSchema(containerColor = ColorSchema.Hex("#000011"), labelColor = ColorSchema.Hex("#000012"), iconColor = ColorSchema.Hex("#000013"), disabledContainerColor = ColorSchema.Hex("#000014"), disabledLabelColor = ColorSchema.Hex("#000015"), disabledLeadingIconColor = ColorSchema.Hex("#000016"), disabledTrailingIconColor = ColorSchema.Hex("#000017"), selectedContainerColor = ColorSchema.Hex("#000018"), disabledSelectedContainerColor = ColorSchema.Hex("#000019"), selectedLabelColor = ColorSchema.Hex("#00001A"), selectedLeadingIconColor = ColorSchema.Hex("#00001B"), selectedTrailingIconColor = ColorSchema.Hex("#00001C")),
                    FilterChipColorsSchema(containerColor = null, labelColor = null, iconColor = null, disabledContainerColor = null, disabledLabelColor = null, disabledLeadingIconColor = null, disabledTrailingIconColor = null, selectedContainerColor = null, disabledSelectedContainerColor = null, selectedLabelColor = null, selectedLeadingIconColor = null, selectedTrailingIconColor = null)
                ),
                results
            )
        }
    }

    @Test
    fun inputChipColorsKeepsEveryValueAndLeavesEachOneUnsetByDefault() = testCase {
        val results = whenever {
            listOf(
                inputChipColors(containerColor = ColorSchema.Hex("#00001D"), labelColor = ColorSchema.Hex("#00001E"), leadingIconColor = ColorSchema.Hex("#00001F"), trailingIconColor = ColorSchema.Hex("#000020"), disabledContainerColor = ColorSchema.Hex("#000021"), disabledLabelColor = ColorSchema.Hex("#000022"), disabledLeadingIconColor = ColorSchema.Hex("#000023"), disabledTrailingIconColor = ColorSchema.Hex("#000024"), selectedContainerColor = ColorSchema.Hex("#000025"), disabledSelectedContainerColor = ColorSchema.Hex("#000026"), selectedLabelColor = ColorSchema.Hex("#000027"), selectedLeadingIconColor = ColorSchema.Hex("#000028"), selectedTrailingIconColor = ColorSchema.Hex("#000029")),
                inputChipColors()
            )
        }

        then {
            assertEquals(
                listOf(
                    InputChipColorsSchema(containerColor = ColorSchema.Hex("#00001D"), labelColor = ColorSchema.Hex("#00001E"), leadingIconColor = ColorSchema.Hex("#00001F"), trailingIconColor = ColorSchema.Hex("#000020"), disabledContainerColor = ColorSchema.Hex("#000021"), disabledLabelColor = ColorSchema.Hex("#000022"), disabledLeadingIconColor = ColorSchema.Hex("#000023"), disabledTrailingIconColor = ColorSchema.Hex("#000024"), selectedContainerColor = ColorSchema.Hex("#000025"), disabledSelectedContainerColor = ColorSchema.Hex("#000026"), selectedLabelColor = ColorSchema.Hex("#000027"), selectedLeadingIconColor = ColorSchema.Hex("#000028"), selectedTrailingIconColor = ColorSchema.Hex("#000029")),
                    InputChipColorsSchema(containerColor = null, labelColor = null, leadingIconColor = null, trailingIconColor = null, disabledContainerColor = null, disabledLabelColor = null, disabledLeadingIconColor = null, disabledTrailingIconColor = null, selectedContainerColor = null, disabledSelectedContainerColor = null, selectedLabelColor = null, selectedLeadingIconColor = null, selectedTrailingIconColor = null)
                ),
                results
            )
        }
    }

    @Test
    fun cardColorsKeepsEveryValueAndLeavesEachOneUnsetByDefault() = testCase {
        val results = whenever {
            listOf(
                cardColors(containerColor = ColorSchema.Hex("#00002A"), contentColor = ColorSchema.Hex("#00002B"), disabledContainerColor = ColorSchema.Hex("#00002C"), disabledContentColor = ColorSchema.Hex("#00002D")),
                cardColors()
            )
        }

        then {
            assertEquals(
                listOf(
                    CardColorsSchema(containerColor = ColorSchema.Hex("#00002A"), contentColor = ColorSchema.Hex("#00002B"), disabledContainerColor = ColorSchema.Hex("#00002C"), disabledContentColor = ColorSchema.Hex("#00002D")),
                    CardColorsSchema(containerColor = null, contentColor = null, disabledContainerColor = null, disabledContentColor = null)
                ),
                results
            )
        }
    }

    @Test
    fun checkboxColorsKeepsEveryValueAndLeavesEachOneUnsetByDefault() = testCase {
        val results = whenever {
            listOf(
                checkboxColors(checkedCheckmarkColor = ColorSchema.Hex("#00002E"), uncheckedCheckmarkColor = ColorSchema.Hex("#00002F"), disabledCheckmarkColor = ColorSchema.Hex("#000030"), checkedBoxColor = ColorSchema.Hex("#000031"), uncheckedBoxColor = ColorSchema.Hex("#000032"), disabledCheckedBoxColor = ColorSchema.Hex("#000033"), disabledUncheckedBoxColor = ColorSchema.Hex("#000034"), disabledIndeterminateBoxColor = ColorSchema.Hex("#000035"), checkedBorderColor = ColorSchema.Hex("#000036"), uncheckedBorderColor = ColorSchema.Hex("#000037"), disabledBorderColor = ColorSchema.Hex("#000038"), disabledUncheckedBorderColor = ColorSchema.Hex("#000039"), disabledIndeterminateBorderColor = ColorSchema.Hex("#00003A")),
                checkboxColors()
            )
        }

        then {
            assertEquals(
                listOf(
                    CheckboxColorsSchema(checkedCheckmarkColor = ColorSchema.Hex("#00002E"), uncheckedCheckmarkColor = ColorSchema.Hex("#00002F"), disabledCheckmarkColor = ColorSchema.Hex("#000030"), checkedBoxColor = ColorSchema.Hex("#000031"), uncheckedBoxColor = ColorSchema.Hex("#000032"), disabledCheckedBoxColor = ColorSchema.Hex("#000033"), disabledUncheckedBoxColor = ColorSchema.Hex("#000034"), disabledIndeterminateBoxColor = ColorSchema.Hex("#000035"), checkedBorderColor = ColorSchema.Hex("#000036"), uncheckedBorderColor = ColorSchema.Hex("#000037"), disabledBorderColor = ColorSchema.Hex("#000038"), disabledUncheckedBorderColor = ColorSchema.Hex("#000039"), disabledIndeterminateBorderColor = ColorSchema.Hex("#00003A")),
                    CheckboxColorsSchema(checkedCheckmarkColor = null, uncheckedCheckmarkColor = null, disabledCheckmarkColor = null, checkedBoxColor = null, uncheckedBoxColor = null, disabledCheckedBoxColor = null, disabledUncheckedBoxColor = null, disabledIndeterminateBoxColor = null, checkedBorderColor = null, uncheckedBorderColor = null, disabledBorderColor = null, disabledUncheckedBorderColor = null, disabledIndeterminateBorderColor = null)
                ),
                results
            )
        }
    }

    @Test
    fun switchColorsKeepsEveryValueAndLeavesEachOneUnsetByDefault() = testCase {
        val results = whenever {
            listOf(
                switchColors(checkedThumbColor = ColorSchema.Hex("#00003B"), checkedTrackColor = ColorSchema.Hex("#00003C"), checkedBorderColor = ColorSchema.Hex("#00003D"), checkedIconColor = ColorSchema.Hex("#00003E"), uncheckedThumbColor = ColorSchema.Hex("#00003F"), uncheckedTrackColor = ColorSchema.Hex("#000040"), uncheckedBorderColor = ColorSchema.Hex("#000041"), uncheckedIconColor = ColorSchema.Hex("#000042"), disabledCheckedThumbColor = ColorSchema.Hex("#000043"), disabledCheckedTrackColor = ColorSchema.Hex("#000044"), disabledCheckedBorderColor = ColorSchema.Hex("#000045"), disabledCheckedIconColor = ColorSchema.Hex("#000046"), disabledUncheckedThumbColor = ColorSchema.Hex("#000047"), disabledUncheckedTrackColor = ColorSchema.Hex("#000048"), disabledUncheckedBorderColor = ColorSchema.Hex("#000049"), disabledUncheckedIconColor = ColorSchema.Hex("#00004A")),
                switchColors()
            )
        }

        then {
            assertEquals(
                listOf(
                    SwitchColorsSchema(checkedThumbColor = ColorSchema.Hex("#00003B"), checkedTrackColor = ColorSchema.Hex("#00003C"), checkedBorderColor = ColorSchema.Hex("#00003D"), checkedIconColor = ColorSchema.Hex("#00003E"), uncheckedThumbColor = ColorSchema.Hex("#00003F"), uncheckedTrackColor = ColorSchema.Hex("#000040"), uncheckedBorderColor = ColorSchema.Hex("#000041"), uncheckedIconColor = ColorSchema.Hex("#000042"), disabledCheckedThumbColor = ColorSchema.Hex("#000043"), disabledCheckedTrackColor = ColorSchema.Hex("#000044"), disabledCheckedBorderColor = ColorSchema.Hex("#000045"), disabledCheckedIconColor = ColorSchema.Hex("#000046"), disabledUncheckedThumbColor = ColorSchema.Hex("#000047"), disabledUncheckedTrackColor = ColorSchema.Hex("#000048"), disabledUncheckedBorderColor = ColorSchema.Hex("#000049"), disabledUncheckedIconColor = ColorSchema.Hex("#00004A")),
                    SwitchColorsSchema(checkedThumbColor = null, checkedTrackColor = null, checkedBorderColor = null, checkedIconColor = null, uncheckedThumbColor = null, uncheckedTrackColor = null, uncheckedBorderColor = null, uncheckedIconColor = null, disabledCheckedThumbColor = null, disabledCheckedTrackColor = null, disabledCheckedBorderColor = null, disabledCheckedIconColor = null, disabledUncheckedThumbColor = null, disabledUncheckedTrackColor = null, disabledUncheckedBorderColor = null, disabledUncheckedIconColor = null)
                ),
                results
            )
        }
    }

    @Test
    fun radioButtonColorsKeepsEveryValueAndLeavesEachOneUnsetByDefault() = testCase {
        val results = whenever {
            listOf(
                radioButtonColors(selectedColor = ColorSchema.Hex("#00004B"), unselectedColor = ColorSchema.Hex("#00004C"), disabledSelectedColor = ColorSchema.Hex("#00004D"), disabledUnselectedColor = ColorSchema.Hex("#00004E")),
                radioButtonColors()
            )
        }

        then {
            assertEquals(
                listOf(
                    RadioButtonColorsSchema(selectedColor = ColorSchema.Hex("#00004B"), unselectedColor = ColorSchema.Hex("#00004C"), disabledSelectedColor = ColorSchema.Hex("#00004D"), disabledUnselectedColor = ColorSchema.Hex("#00004E")),
                    RadioButtonColorsSchema(selectedColor = null, unselectedColor = null, disabledSelectedColor = null, disabledUnselectedColor = null)
                ),
                results
            )
        }
    }

    @Test
    fun textFieldColorsKeepsEveryValueAndLeavesEachOneUnsetByDefault() = testCase {
        val results = whenever {
            listOf(
                textFieldColors(focusedTextColor = ColorSchema.Hex("#00004F"), unfocusedTextColor = ColorSchema.Hex("#000050"), disabledTextColor = ColorSchema.Hex("#000051"), errorTextColor = ColorSchema.Hex("#000052"), focusedContainerColor = ColorSchema.Hex("#000053"), unfocusedContainerColor = ColorSchema.Hex("#000054"), disabledContainerColor = ColorSchema.Hex("#000055"), errorContainerColor = ColorSchema.Hex("#000056"), cursorColor = ColorSchema.Hex("#000057"), errorCursorColor = ColorSchema.Hex("#000058"), selectionColors = TextSelectionColorsSchema(handleColor = ColorSchema.Hex("#000059"), backgroundColor = null), focusedIndicatorColor = ColorSchema.Hex("#00005A"), unfocusedIndicatorColor = ColorSchema.Hex("#00005B"), disabledIndicatorColor = ColorSchema.Hex("#00005C"), errorIndicatorColor = ColorSchema.Hex("#00005D"), focusedLeadingIconColor = ColorSchema.Hex("#00005E"), unfocusedLeadingIconColor = ColorSchema.Hex("#00005F"), disabledLeadingIconColor = ColorSchema.Hex("#000060"), errorLeadingIconColor = ColorSchema.Hex("#000061"), focusedTrailingIconColor = ColorSchema.Hex("#000062"), unfocusedTrailingIconColor = ColorSchema.Hex("#000063"), disabledTrailingIconColor = ColorSchema.Hex("#000064"), errorTrailingIconColor = ColorSchema.Hex("#000065"), focusedLabelColor = ColorSchema.Hex("#000066"), unfocusedLabelColor = ColorSchema.Hex("#000067"), disabledLabelColor = ColorSchema.Hex("#000068"), errorLabelColor = ColorSchema.Hex("#000069"), focusedPlaceholderColor = ColorSchema.Hex("#00006A"), unfocusedPlaceholderColor = ColorSchema.Hex("#00006B"), disabledPlaceholderColor = ColorSchema.Hex("#00006C"), errorPlaceholderColor = ColorSchema.Hex("#00006D"), focusedSupportingTextColor = ColorSchema.Hex("#00006E"), unfocusedSupportingTextColor = ColorSchema.Hex("#00006F"), disabledSupportingTextColor = ColorSchema.Hex("#000070"), errorSupportingTextColor = ColorSchema.Hex("#000071"), focusedPrefixColor = ColorSchema.Hex("#000072"), unfocusedPrefixColor = ColorSchema.Hex("#000073"), disabledPrefixColor = ColorSchema.Hex("#000074"), errorPrefixColor = ColorSchema.Hex("#000075"), focusedSuffixColor = ColorSchema.Hex("#000076"), unfocusedSuffixColor = ColorSchema.Hex("#000077"), disabledSuffixColor = ColorSchema.Hex("#000078"), errorSuffixColor = ColorSchema.Hex("#000079")),
                textFieldColors()
            )
        }

        then {
            assertEquals(
                listOf(
                    TextFieldColorsSchema(focusedTextColor = ColorSchema.Hex("#00004F"), unfocusedTextColor = ColorSchema.Hex("#000050"), disabledTextColor = ColorSchema.Hex("#000051"), errorTextColor = ColorSchema.Hex("#000052"), focusedContainerColor = ColorSchema.Hex("#000053"), unfocusedContainerColor = ColorSchema.Hex("#000054"), disabledContainerColor = ColorSchema.Hex("#000055"), errorContainerColor = ColorSchema.Hex("#000056"), cursorColor = ColorSchema.Hex("#000057"), errorCursorColor = ColorSchema.Hex("#000058"), selectionColors = TextSelectionColorsSchema(handleColor = ColorSchema.Hex("#000059"), backgroundColor = null), focusedIndicatorColor = ColorSchema.Hex("#00005A"), unfocusedIndicatorColor = ColorSchema.Hex("#00005B"), disabledIndicatorColor = ColorSchema.Hex("#00005C"), errorIndicatorColor = ColorSchema.Hex("#00005D"), focusedLeadingIconColor = ColorSchema.Hex("#00005E"), unfocusedLeadingIconColor = ColorSchema.Hex("#00005F"), disabledLeadingIconColor = ColorSchema.Hex("#000060"), errorLeadingIconColor = ColorSchema.Hex("#000061"), focusedTrailingIconColor = ColorSchema.Hex("#000062"), unfocusedTrailingIconColor = ColorSchema.Hex("#000063"), disabledTrailingIconColor = ColorSchema.Hex("#000064"), errorTrailingIconColor = ColorSchema.Hex("#000065"), focusedLabelColor = ColorSchema.Hex("#000066"), unfocusedLabelColor = ColorSchema.Hex("#000067"), disabledLabelColor = ColorSchema.Hex("#000068"), errorLabelColor = ColorSchema.Hex("#000069"), focusedPlaceholderColor = ColorSchema.Hex("#00006A"), unfocusedPlaceholderColor = ColorSchema.Hex("#00006B"), disabledPlaceholderColor = ColorSchema.Hex("#00006C"), errorPlaceholderColor = ColorSchema.Hex("#00006D"), focusedSupportingTextColor = ColorSchema.Hex("#00006E"), unfocusedSupportingTextColor = ColorSchema.Hex("#00006F"), disabledSupportingTextColor = ColorSchema.Hex("#000070"), errorSupportingTextColor = ColorSchema.Hex("#000071"), focusedPrefixColor = ColorSchema.Hex("#000072"), unfocusedPrefixColor = ColorSchema.Hex("#000073"), disabledPrefixColor = ColorSchema.Hex("#000074"), errorPrefixColor = ColorSchema.Hex("#000075"), focusedSuffixColor = ColorSchema.Hex("#000076"), unfocusedSuffixColor = ColorSchema.Hex("#000077"), disabledSuffixColor = ColorSchema.Hex("#000078"), errorSuffixColor = ColorSchema.Hex("#000079")),
                    TextFieldColorsSchema(focusedTextColor = null, unfocusedTextColor = null, disabledTextColor = null, errorTextColor = null, focusedContainerColor = null, unfocusedContainerColor = null, disabledContainerColor = null, errorContainerColor = null, cursorColor = null, errorCursorColor = null, selectionColors = null, focusedIndicatorColor = null, unfocusedIndicatorColor = null, disabledIndicatorColor = null, errorIndicatorColor = null, focusedLeadingIconColor = null, unfocusedLeadingIconColor = null, disabledLeadingIconColor = null, errorLeadingIconColor = null, focusedTrailingIconColor = null, unfocusedTrailingIconColor = null, disabledTrailingIconColor = null, errorTrailingIconColor = null, focusedLabelColor = null, unfocusedLabelColor = null, disabledLabelColor = null, errorLabelColor = null, focusedPlaceholderColor = null, unfocusedPlaceholderColor = null, disabledPlaceholderColor = null, errorPlaceholderColor = null, focusedSupportingTextColor = null, unfocusedSupportingTextColor = null, disabledSupportingTextColor = null, errorSupportingTextColor = null, focusedPrefixColor = null, unfocusedPrefixColor = null, disabledPrefixColor = null, errorPrefixColor = null, focusedSuffixColor = null, unfocusedSuffixColor = null, disabledSuffixColor = null, errorSuffixColor = null)
                ),
                results
            )
        }
    }

    @Test
    fun datePickerColorsKeepsEveryValueAndLeavesEachOneUnsetByDefault() = testCase {
        val results = whenever {
            listOf(
                datePickerColors(containerColor = ColorSchema.Hex("#00007A"), titleContentColor = ColorSchema.Hex("#00007B"), headlineContentColor = ColorSchema.Hex("#00007C"), weekdayContentColor = ColorSchema.Hex("#00007D"), subheadContentColor = ColorSchema.Hex("#00007E"), navigationContentColor = ColorSchema.Hex("#00007F"), yearContentColor = ColorSchema.Hex("#000080"), disabledYearContentColor = ColorSchema.Hex("#000081"), currentYearContentColor = ColorSchema.Hex("#000082"), selectedYearContentColor = ColorSchema.Hex("#000083"), disabledSelectedYearContentColor = ColorSchema.Hex("#000084"), selectedYearContainerColor = ColorSchema.Hex("#000085"), disabledSelectedYearContainerColor = ColorSchema.Hex("#000086"), dayContentColor = ColorSchema.Hex("#000087"), disabledDayContentColor = ColorSchema.Hex("#000088"), selectedDayContentColor = ColorSchema.Hex("#000089"), disabledSelectedDayContentColor = ColorSchema.Hex("#00008A"), selectedDayContainerColor = ColorSchema.Hex("#00008B"), disabledSelectedDayContainerColor = ColorSchema.Hex("#00008C"), todayContentColor = ColorSchema.Hex("#00008D"), todayDateBorderColor = ColorSchema.Hex("#00008E"), dayInSelectionRangeContentColor = ColorSchema.Hex("#00008F"), dayInSelectionRangeContainerColor = ColorSchema.Hex("#000090"), dividerColor = ColorSchema.Hex("#000091"), dateTextFieldColors = textFieldColors(cursorColor = ColorSchema.Hex("#000092"))),
                datePickerColors()
            )
        }

        then {
            assertEquals(
                listOf(
                    DatePickerColorsSchema(containerColor = ColorSchema.Hex("#00007A"), titleContentColor = ColorSchema.Hex("#00007B"), headlineContentColor = ColorSchema.Hex("#00007C"), weekdayContentColor = ColorSchema.Hex("#00007D"), subheadContentColor = ColorSchema.Hex("#00007E"), navigationContentColor = ColorSchema.Hex("#00007F"), yearContentColor = ColorSchema.Hex("#000080"), disabledYearContentColor = ColorSchema.Hex("#000081"), currentYearContentColor = ColorSchema.Hex("#000082"), selectedYearContentColor = ColorSchema.Hex("#000083"), disabledSelectedYearContentColor = ColorSchema.Hex("#000084"), selectedYearContainerColor = ColorSchema.Hex("#000085"), disabledSelectedYearContainerColor = ColorSchema.Hex("#000086"), dayContentColor = ColorSchema.Hex("#000087"), disabledDayContentColor = ColorSchema.Hex("#000088"), selectedDayContentColor = ColorSchema.Hex("#000089"), disabledSelectedDayContentColor = ColorSchema.Hex("#00008A"), selectedDayContainerColor = ColorSchema.Hex("#00008B"), disabledSelectedDayContainerColor = ColorSchema.Hex("#00008C"), todayContentColor = ColorSchema.Hex("#00008D"), todayDateBorderColor = ColorSchema.Hex("#00008E"), dayInSelectionRangeContentColor = ColorSchema.Hex("#00008F"), dayInSelectionRangeContainerColor = ColorSchema.Hex("#000090"), dividerColor = ColorSchema.Hex("#000091"), dateTextFieldColors = textFieldColors(cursorColor = ColorSchema.Hex("#000092"))),
                    DatePickerColorsSchema(containerColor = null, titleContentColor = null, headlineContentColor = null, weekdayContentColor = null, subheadContentColor = null, navigationContentColor = null, yearContentColor = null, disabledYearContentColor = null, currentYearContentColor = null, selectedYearContentColor = null, disabledSelectedYearContentColor = null, selectedYearContainerColor = null, disabledSelectedYearContainerColor = null, dayContentColor = null, disabledDayContentColor = null, selectedDayContentColor = null, disabledSelectedDayContentColor = null, selectedDayContainerColor = null, disabledSelectedDayContainerColor = null, todayContentColor = null, todayDateBorderColor = null, dayInSelectionRangeContentColor = null, dayInSelectionRangeContainerColor = null, dividerColor = null, dateTextFieldColors = null)
                ),
                results
            )
        }
    }

    @Test
    fun timePickerColorsKeepsEveryValueAndLeavesEachOneUnsetByDefault() = testCase {
        val results = whenever {
            listOf(
                timePickerColors(clockDialColor = ColorSchema.Hex("#000093"), clockDialSelectedContentColor = ColorSchema.Hex("#000094"), clockDialUnselectedContentColor = ColorSchema.Hex("#000095"), selectorColor = ColorSchema.Hex("#000096"), containerColor = ColorSchema.Hex("#000097"), periodSelectorBorderColor = ColorSchema.Hex("#000098"), periodSelectorSelectedContainerColor = ColorSchema.Hex("#000099"), periodSelectorUnselectedContainerColor = ColorSchema.Hex("#00009A"), periodSelectorSelectedContentColor = ColorSchema.Hex("#00009B"), periodSelectorUnselectedContentColor = ColorSchema.Hex("#00009C"), timeSelectorSelectedContainerColor = ColorSchema.Hex("#00009D"), timeSelectorUnselectedContainerColor = ColorSchema.Hex("#00009E"), timeSelectorSelectedContentColor = ColorSchema.Hex("#00009F"), timeSelectorUnselectedContentColor = ColorSchema.Hex("#0000A0")),
                timePickerColors()
            )
        }

        then {
            assertEquals(
                listOf(
                    TimePickerColorsSchema(clockDialColor = ColorSchema.Hex("#000093"), clockDialSelectedContentColor = ColorSchema.Hex("#000094"), clockDialUnselectedContentColor = ColorSchema.Hex("#000095"), selectorColor = ColorSchema.Hex("#000096"), containerColor = ColorSchema.Hex("#000097"), periodSelectorBorderColor = ColorSchema.Hex("#000098"), periodSelectorSelectedContainerColor = ColorSchema.Hex("#000099"), periodSelectorUnselectedContainerColor = ColorSchema.Hex("#00009A"), periodSelectorSelectedContentColor = ColorSchema.Hex("#00009B"), periodSelectorUnselectedContentColor = ColorSchema.Hex("#00009C"), timeSelectorSelectedContainerColor = ColorSchema.Hex("#00009D"), timeSelectorUnselectedContainerColor = ColorSchema.Hex("#00009E"), timeSelectorSelectedContentColor = ColorSchema.Hex("#00009F"), timeSelectorUnselectedContentColor = ColorSchema.Hex("#0000A0")),
                    TimePickerColorsSchema(clockDialColor = null, clockDialSelectedContentColor = null, clockDialUnselectedContentColor = null, selectorColor = null, containerColor = null, periodSelectorBorderColor = null, periodSelectorSelectedContainerColor = null, periodSelectorUnselectedContainerColor = null, periodSelectorSelectedContentColor = null, periodSelectorUnselectedContentColor = null, timeSelectorSelectedContainerColor = null, timeSelectorUnselectedContainerColor = null, timeSelectorSelectedContentColor = null, timeSelectorUnselectedContentColor = null)
                ),
                results
            )
        }
    }

    @Test
    fun menuItemColorsKeepsEveryValueAndLeavesEachOneUnsetByDefault() = testCase {
        val results = whenever {
            listOf(
                menuItemColors(textColor = ColorSchema.Hex("#0000A1"), leadingIconColor = ColorSchema.Hex("#0000A2"), trailingIconColor = ColorSchema.Hex("#0000A3"), disabledTextColor = ColorSchema.Hex("#0000A4"), disabledLeadingIconColor = ColorSchema.Hex("#0000A5"), disabledTrailingIconColor = ColorSchema.Hex("#0000A6")),
                menuItemColors()
            )
        }

        then {
            assertEquals(
                listOf(
                    MenuItemColorsSchema(textColor = ColorSchema.Hex("#0000A1"), leadingIconColor = ColorSchema.Hex("#0000A2"), trailingIconColor = ColorSchema.Hex("#0000A3"), disabledTextColor = ColorSchema.Hex("#0000A4"), disabledLeadingIconColor = ColorSchema.Hex("#0000A5"), disabledTrailingIconColor = ColorSchema.Hex("#0000A6")),
                    MenuItemColorsSchema(textColor = null, leadingIconColor = null, trailingIconColor = null, disabledTextColor = null, disabledLeadingIconColor = null, disabledTrailingIconColor = null)
                ),
                results
            )
        }
    }

    @Test
    fun navigationBarItemColorsKeepsEveryValueAndLeavesEachOneUnsetByDefault() = testCase {
        val results = whenever {
            listOf(
                navigationBarItemColors(selectedIconColor = ColorSchema.Hex("#0000A7"), selectedTextColor = ColorSchema.Hex("#0000A8"), indicatorColor = ColorSchema.Hex("#0000A9"), unselectedIconColor = ColorSchema.Hex("#0000AA"), unselectedTextColor = ColorSchema.Hex("#0000AB"), disabledIconColor = ColorSchema.Hex("#0000AC"), disabledTextColor = ColorSchema.Hex("#0000AD")),
                navigationBarItemColors()
            )
        }

        then {
            assertEquals(
                listOf(
                    NavigationBarItemColorsSchema(selectedIconColor = ColorSchema.Hex("#0000A7"), selectedTextColor = ColorSchema.Hex("#0000A8"), indicatorColor = ColorSchema.Hex("#0000A9"), unselectedIconColor = ColorSchema.Hex("#0000AA"), unselectedTextColor = ColorSchema.Hex("#0000AB"), disabledIconColor = ColorSchema.Hex("#0000AC"), disabledTextColor = ColorSchema.Hex("#0000AD")),
                    NavigationBarItemColorsSchema(selectedIconColor = null, selectedTextColor = null, indicatorColor = null, unselectedIconColor = null, unselectedTextColor = null, disabledIconColor = null, disabledTextColor = null)
                ),
                results
            )
        }
    }

    @Test
    fun navigationRailItemColorsKeepsEveryValueAndLeavesEachOneUnsetByDefault() = testCase {
        val results = whenever {
            listOf(
                navigationRailItemColors(selectedIconColor = ColorSchema.Hex("#0000AE"), selectedTextColor = ColorSchema.Hex("#0000AF"), indicatorColor = ColorSchema.Hex("#0000B0"), unselectedIconColor = ColorSchema.Hex("#0000B1"), unselectedTextColor = ColorSchema.Hex("#0000B2"), disabledIconColor = ColorSchema.Hex("#0000B3"), disabledTextColor = ColorSchema.Hex("#0000B4")),
                navigationRailItemColors()
            )
        }

        then {
            assertEquals(
                listOf(
                    NavigationRailItemColorsSchema(selectedIconColor = ColorSchema.Hex("#0000AE"), selectedTextColor = ColorSchema.Hex("#0000AF"), indicatorColor = ColorSchema.Hex("#0000B0"), unselectedIconColor = ColorSchema.Hex("#0000B1"), unselectedTextColor = ColorSchema.Hex("#0000B2"), disabledIconColor = ColorSchema.Hex("#0000B3"), disabledTextColor = ColorSchema.Hex("#0000B4")),
                    NavigationRailItemColorsSchema(selectedIconColor = null, selectedTextColor = null, indicatorColor = null, unselectedIconColor = null, unselectedTextColor = null, disabledIconColor = null, disabledTextColor = null)
                ),
                results
            )
        }
    }

    @Test
    fun wideNavigationRailColorsKeepsEveryValueAndLeavesEachOneUnsetByDefault() = testCase {
        val results = whenever {
            listOf(
                wideNavigationRailColors(containerColor = ColorSchema.Hex("#0000B5"), contentColor = ColorSchema.Hex("#0000B6"), modalContainerColor = ColorSchema.Hex("#0000B7"), modalScrimColor = ColorSchema.Hex("#0000B8"), modalContentColor = ColorSchema.Hex("#0000B9")),
                wideNavigationRailColors()
            )
        }

        then {
            assertEquals(
                listOf(
                    WideNavigationRailColorsSchema(containerColor = ColorSchema.Hex("#0000B5"), contentColor = ColorSchema.Hex("#0000B6"), modalContainerColor = ColorSchema.Hex("#0000B7"), modalScrimColor = ColorSchema.Hex("#0000B8"), modalContentColor = ColorSchema.Hex("#0000B9")),
                    WideNavigationRailColorsSchema(containerColor = null, contentColor = null, modalContainerColor = null, modalScrimColor = null, modalContentColor = null)
                ),
                results
            )
        }
    }

    @Test
    fun topAppBarColorsKeepsEveryValueAndLeavesEachOneUnsetByDefault() = testCase {
        val results = whenever {
            listOf(
                topAppBarColors(containerColor = ColorSchema.Hex("#0000BA"), scrolledContainerColor = ColorSchema.Hex("#0000BB"), navigationIconContentColor = ColorSchema.Hex("#0000BC"), titleContentColor = ColorSchema.Hex("#0000BD"), actionIconContentColor = ColorSchema.Hex("#0000BE"), subtitleContentColor = ColorSchema.Hex("#0000BF")),
                topAppBarColors()
            )
        }

        then {
            assertEquals(
                listOf(
                    TopAppBarColorsSchema(containerColor = ColorSchema.Hex("#0000BA"), scrolledContainerColor = ColorSchema.Hex("#0000BB"), navigationIconContentColor = ColorSchema.Hex("#0000BC"), titleContentColor = ColorSchema.Hex("#0000BD"), actionIconContentColor = ColorSchema.Hex("#0000BE"), subtitleContentColor = ColorSchema.Hex("#0000BF")),
                    TopAppBarColorsSchema(containerColor = null, scrolledContainerColor = null, navigationIconContentColor = null, titleContentColor = null, actionIconContentColor = null, subtitleContentColor = null)
                ),
                results
            )
        }
    }

    @Test
    fun textSelectionColorsKeepsEveryValueAndLeavesEachOneUnsetByDefault() = testCase {
        val results = whenever {
            listOf(
                textSelectionColors(handleColor = ColorSchema.Hex("#0000C0"), backgroundColor = ColorSchema.Hex("#0000C1")),
                textSelectionColors()
            )
        }

        then {
            assertEquals(
                listOf(
                    TextSelectionColorsSchema(handleColor = ColorSchema.Hex("#0000C0"), backgroundColor = ColorSchema.Hex("#0000C1")),
                    TextSelectionColorsSchema(handleColor = null, backgroundColor = null)
                ),
                results
            )
        }
    }

    @Test
    fun buttonElevationKeepsEveryValueAndLeavesEachOneUnsetByDefault() = testCase {
        val results = whenever {
            listOf(
                buttonElevation(defaultElevation = ElevationSchema.Dp(194), pressedElevation = ElevationSchema.Dp(195), focusedElevation = ElevationSchema.Dp(196), hoveredElevation = ElevationSchema.Dp(197), disabledElevation = ElevationSchema.Dp(198)),
                buttonElevation()
            )
        }

        then {
            assertEquals(
                listOf(
                    ButtonElevationSchema(defaultElevation = ElevationSchema.Dp(194), pressedElevation = ElevationSchema.Dp(195), focusedElevation = ElevationSchema.Dp(196), hoveredElevation = ElevationSchema.Dp(197), disabledElevation = ElevationSchema.Dp(198)),
                    ButtonElevationSchema(defaultElevation = null, pressedElevation = null, focusedElevation = null, hoveredElevation = null, disabledElevation = null)
                ),
                results
            )
        }
    }

    @Test
    fun chipElevationKeepsEveryValueAndLeavesEachOneUnsetByDefault() = testCase {
        val results = whenever {
            listOf(
                chipElevation(elevation = ElevationSchema.Dp(199), pressedElevation = ElevationSchema.Dp(200), focusedElevation = ElevationSchema.Dp(201), hoveredElevation = ElevationSchema.Dp(202), draggedElevation = ElevationSchema.Dp(203), disabledElevation = ElevationSchema.Dp(204)),
                chipElevation()
            )
        }

        then {
            assertEquals(
                listOf(
                    ChipElevationSchema(elevation = ElevationSchema.Dp(199), pressedElevation = ElevationSchema.Dp(200), focusedElevation = ElevationSchema.Dp(201), hoveredElevation = ElevationSchema.Dp(202), draggedElevation = ElevationSchema.Dp(203), disabledElevation = ElevationSchema.Dp(204)),
                    ChipElevationSchema(elevation = null, pressedElevation = null, focusedElevation = null, hoveredElevation = null, draggedElevation = null, disabledElevation = null)
                ),
                results
            )
        }
    }

    @Test
    fun selectableChipElevationKeepsEveryValueAndLeavesEachOneUnsetByDefault() = testCase {
        val results = whenever {
            listOf(
                selectableChipElevation(elevation = ElevationSchema.Dp(205), pressedElevation = ElevationSchema.Dp(206), focusedElevation = ElevationSchema.Dp(207), hoveredElevation = ElevationSchema.Dp(208), draggedElevation = ElevationSchema.Dp(209), disabledElevation = ElevationSchema.Dp(210)),
                selectableChipElevation()
            )
        }

        then {
            assertEquals(
                listOf(
                    SelectableChipElevationSchema(elevation = ElevationSchema.Dp(205), pressedElevation = ElevationSchema.Dp(206), focusedElevation = ElevationSchema.Dp(207), hoveredElevation = ElevationSchema.Dp(208), draggedElevation = ElevationSchema.Dp(209), disabledElevation = ElevationSchema.Dp(210)),
                    SelectableChipElevationSchema(elevation = null, pressedElevation = null, focusedElevation = null, hoveredElevation = null, draggedElevation = null, disabledElevation = null)
                ),
                results
            )
        }
    }

    @Test
    fun cardElevationKeepsEveryValueAndLeavesEachOneUnsetByDefault() = testCase {
        val results = whenever {
            listOf(
                cardElevation(defaultElevation = ElevationSchema.Dp(211), pressedElevation = ElevationSchema.Dp(212), focusedElevation = ElevationSchema.Dp(213), hoveredElevation = ElevationSchema.Dp(214), draggedElevation = ElevationSchema.Dp(215), disabledElevation = ElevationSchema.Dp(216)),
                cardElevation()
            )
        }

        then {
            assertEquals(
                listOf(
                    CardElevationSchema(defaultElevation = ElevationSchema.Dp(211), pressedElevation = ElevationSchema.Dp(212), focusedElevation = ElevationSchema.Dp(213), hoveredElevation = ElevationSchema.Dp(214), draggedElevation = ElevationSchema.Dp(215), disabledElevation = ElevationSchema.Dp(216)),
                    CardElevationSchema(defaultElevation = null, pressedElevation = null, focusedElevation = null, hoveredElevation = null, draggedElevation = null, disabledElevation = null)
                ),
                results
            )
        }
    }

    @Test
    fun floatingActionButtonElevationKeepsEveryValueAndLeavesEachOneUnsetByDefault() = testCase {
        val results = whenever {
            listOf(
                floatingActionButtonElevation(defaultElevation = ElevationSchema.Dp(217), pressedElevation = ElevationSchema.Dp(218), focusedElevation = ElevationSchema.Dp(219), hoveredElevation = ElevationSchema.Dp(220)),
                floatingActionButtonElevation()
            )
        }

        then {
            assertEquals(
                listOf(
                    FloatingActionButtonElevationSchema(defaultElevation = ElevationSchema.Dp(217), pressedElevation = ElevationSchema.Dp(218), focusedElevation = ElevationSchema.Dp(219), hoveredElevation = ElevationSchema.Dp(220)),
                    FloatingActionButtonElevationSchema(defaultElevation = null, pressedElevation = null, focusedElevation = null, hoveredElevation = null)
                ),
                results
            )
        }
    }

    @Test
    fun listItemColorsKeepsEveryValueAndLeavesEachOneUnsetByDefault() = testCase {
        val results = whenever {
            listOf(
                listItemColors(containerColor = ColorSchema.Hex("#0000DD"), contentColor = ColorSchema.Hex("#0000DE"), leadingContentColor = ColorSchema.Hex("#0000DF"), trailingContentColor = ColorSchema.Hex("#0000E0"), overlineContentColor = ColorSchema.Hex("#0000E1"), supportingContentColor = ColorSchema.Hex("#0000E2"), disabledContainerColor = ColorSchema.Hex("#0000E3"), disabledContentColor = ColorSchema.Hex("#0000E4"), disabledLeadingContentColor = ColorSchema.Hex("#0000E5"), disabledTrailingContentColor = ColorSchema.Hex("#0000E6"), disabledOverlineContentColor = ColorSchema.Hex("#0000E7"), disabledSupportingContentColor = ColorSchema.Hex("#0000E8"), selectedContainerColor = ColorSchema.Hex("#0000E9"), selectedContentColor = ColorSchema.Hex("#0000EA"), selectedLeadingContentColor = ColorSchema.Hex("#0000EB"), selectedTrailingContentColor = ColorSchema.Hex("#0000EC"), selectedOverlineContentColor = ColorSchema.Hex("#0000ED"), selectedSupportingContentColor = ColorSchema.Hex("#0000EE"), draggedContainerColor = ColorSchema.Hex("#0000EF"), draggedContentColor = ColorSchema.Hex("#0000F0"), draggedLeadingContentColor = ColorSchema.Hex("#0000F1"), draggedTrailingContentColor = ColorSchema.Hex("#0000F2"), draggedOverlineContentColor = ColorSchema.Hex("#0000F3"), draggedSupportingContentColor = ColorSchema.Hex("#0000F4")),
                listItemColors()
            )
        }

        then {
            assertEquals(
                listOf(
                    ListItemColorsSchema(containerColor = ColorSchema.Hex("#0000DD"), contentColor = ColorSchema.Hex("#0000DE"), leadingContentColor = ColorSchema.Hex("#0000DF"), trailingContentColor = ColorSchema.Hex("#0000E0"), overlineContentColor = ColorSchema.Hex("#0000E1"), supportingContentColor = ColorSchema.Hex("#0000E2"), disabledContainerColor = ColorSchema.Hex("#0000E3"), disabledContentColor = ColorSchema.Hex("#0000E4"), disabledLeadingContentColor = ColorSchema.Hex("#0000E5"), disabledTrailingContentColor = ColorSchema.Hex("#0000E6"), disabledOverlineContentColor = ColorSchema.Hex("#0000E7"), disabledSupportingContentColor = ColorSchema.Hex("#0000E8"), selectedContainerColor = ColorSchema.Hex("#0000E9"), selectedContentColor = ColorSchema.Hex("#0000EA"), selectedLeadingContentColor = ColorSchema.Hex("#0000EB"), selectedTrailingContentColor = ColorSchema.Hex("#0000EC"), selectedOverlineContentColor = ColorSchema.Hex("#0000ED"), selectedSupportingContentColor = ColorSchema.Hex("#0000EE"), draggedContainerColor = ColorSchema.Hex("#0000EF"), draggedContentColor = ColorSchema.Hex("#0000F0"), draggedLeadingContentColor = ColorSchema.Hex("#0000F1"), draggedTrailingContentColor = ColorSchema.Hex("#0000F2"), draggedOverlineContentColor = ColorSchema.Hex("#0000F3"), draggedSupportingContentColor = ColorSchema.Hex("#0000F4")),
                    ListItemColorsSchema(containerColor = null, contentColor = null, leadingContentColor = null, trailingContentColor = null, overlineContentColor = null, supportingContentColor = null, disabledContainerColor = null, disabledContentColor = null, disabledLeadingContentColor = null, disabledTrailingContentColor = null, disabledOverlineContentColor = null, disabledSupportingContentColor = null, selectedContainerColor = null, selectedContentColor = null, selectedLeadingContentColor = null, selectedTrailingContentColor = null, selectedOverlineContentColor = null, selectedSupportingContentColor = null, draggedContainerColor = null, draggedContentColor = null, draggedLeadingContentColor = null, draggedTrailingContentColor = null, draggedOverlineContentColor = null, draggedSupportingContentColor = null)
                ),
                results
            )
        }
    }

    @Test
    fun listItemShapesKeepsEveryValueAndLeavesEachOneUnsetByDefault() = testCase {
        val results = whenever {
            listOf(
                listItemShapes(shape = ShapeSchema.RoundedCornerRectangle(RadiusSchema(245, 245, 245, 245)), selectedShape = ShapeSchema.RoundedCornerRectangle(RadiusSchema(246, 246, 246, 246)), pressedShape = ShapeSchema.RoundedCornerRectangle(RadiusSchema(247, 247, 247, 247)), focusedShape = ShapeSchema.RoundedCornerRectangle(RadiusSchema(248, 248, 248, 248)), hoveredShape = ShapeSchema.RoundedCornerRectangle(RadiusSchema(249, 249, 249, 249)), draggedShape = ShapeSchema.RoundedCornerRectangle(RadiusSchema(250, 250, 250, 250))),
                listItemShapes()
            )
        }

        then {
            assertEquals(
                listOf(
                    ListItemShapesSchema(shape = ShapeSchema.RoundedCornerRectangle(RadiusSchema(245, 245, 245, 245)), selectedShape = ShapeSchema.RoundedCornerRectangle(RadiusSchema(246, 246, 246, 246)), pressedShape = ShapeSchema.RoundedCornerRectangle(RadiusSchema(247, 247, 247, 247)), focusedShape = ShapeSchema.RoundedCornerRectangle(RadiusSchema(248, 248, 248, 248)), hoveredShape = ShapeSchema.RoundedCornerRectangle(RadiusSchema(249, 249, 249, 249)), draggedShape = ShapeSchema.RoundedCornerRectangle(RadiusSchema(250, 250, 250, 250))),
                    ListItemShapesSchema(shape = null, selectedShape = null, pressedShape = null, focusedShape = null, hoveredShape = null, draggedShape = null)
                ),
                results
            )
        }
    }

    @Test
    fun listItemElevationKeepsEveryValueAndLeavesEachOneUnsetByDefault() = testCase {
        val results = whenever {
            listOf(
                listItemElevation(elevation = ElevationSchema.Dp(251), draggedElevation = ElevationSchema.Dp(252)),
                listItemElevation()
            )
        }

        then {
            assertEquals(
                listOf(
                    ListItemElevationSchema(elevation = ElevationSchema.Dp(251), draggedElevation = ElevationSchema.Dp(252)),
                    ListItemElevationSchema(elevation = null, draggedElevation = null)
                ),
                results
            )
        }
    }

    @Test
    fun sliderColorsKeepsEveryValueAndLeavesEachOneUnsetByDefault() = testCase {
        val results = whenever {
            listOf(
                sliderColors(thumbColor = ColorSchema.Hex("#0000FD"), activeTrackColor = ColorSchema.Hex("#0000FE"), activeTickColor = ColorSchema.Hex("#0000FF"), inactiveTrackColor = ColorSchema.Hex("#000100"), inactiveTickColor = ColorSchema.Hex("#000101"), disabledThumbColor = ColorSchema.Hex("#000102"), disabledActiveTrackColor = ColorSchema.Hex("#000103"), disabledActiveTickColor = ColorSchema.Hex("#000104"), disabledInactiveTrackColor = ColorSchema.Hex("#000105"), disabledInactiveTickColor = ColorSchema.Hex("#000106")),
                sliderColors()
            )
        }

        then {
            assertEquals(
                listOf(
                    SliderColorsSchema(thumbColor = ColorSchema.Hex("#0000FD"), activeTrackColor = ColorSchema.Hex("#0000FE"), activeTickColor = ColorSchema.Hex("#0000FF"), inactiveTrackColor = ColorSchema.Hex("#000100"), inactiveTickColor = ColorSchema.Hex("#000101"), disabledThumbColor = ColorSchema.Hex("#000102"), disabledActiveTrackColor = ColorSchema.Hex("#000103"), disabledActiveTickColor = ColorSchema.Hex("#000104"), disabledInactiveTrackColor = ColorSchema.Hex("#000105"), disabledInactiveTickColor = ColorSchema.Hex("#000106")),
                    SliderColorsSchema(thumbColor = null, activeTrackColor = null, activeTickColor = null, inactiveTrackColor = null, inactiveTickColor = null, disabledThumbColor = null, disabledActiveTrackColor = null, disabledActiveTickColor = null, disabledInactiveTrackColor = null, disabledInactiveTickColor = null)
                ),
                results
            )
        }
    }

    @Test
    fun iconToggleButtonColorsKeepsEveryValueAndLeavesEachOneUnsetByDefault() = testCase {
        val results = whenever {
            listOf(
                iconToggleButtonColors(containerColor = ColorSchema.Hex("#000107"), contentColor = ColorSchema.Hex("#000108"), disabledContainerColor = ColorSchema.Hex("#000109"), disabledContentColor = ColorSchema.Hex("#00010A"), checkedContainerColor = ColorSchema.Hex("#00010B"), checkedContentColor = ColorSchema.Hex("#00010C")),
                iconToggleButtonColors()
            )
        }

        then {
            assertEquals(
                listOf(
                    IconToggleButtonColorsSchema(containerColor = ColorSchema.Hex("#000107"), contentColor = ColorSchema.Hex("#000108"), disabledContainerColor = ColorSchema.Hex("#000109"), disabledContentColor = ColorSchema.Hex("#00010A"), checkedContainerColor = ColorSchema.Hex("#00010B"), checkedContentColor = ColorSchema.Hex("#00010C")),
                    IconToggleButtonColorsSchema(containerColor = null, contentColor = null, disabledContainerColor = null, disabledContentColor = null, checkedContainerColor = null, checkedContentColor = null)
                ),
                results
            )
        }
    }

    @Test
    fun toggleButtonColorsKeepsEveryValueAndLeavesEachOneUnsetByDefault() = testCase {
        val results = whenever {
            listOf(
                toggleButtonColors(containerColor = ColorSchema.Hex("#00010D"), contentColor = ColorSchema.Hex("#00010E"), disabledContainerColor = ColorSchema.Hex("#00010F"), disabledContentColor = ColorSchema.Hex("#000110"), checkedContainerColor = ColorSchema.Hex("#000111"), checkedContentColor = ColorSchema.Hex("#000112")),
                toggleButtonColors()
            )
        }

        then {
            assertEquals(
                listOf(
                    ToggleButtonColorsSchema(containerColor = ColorSchema.Hex("#00010D"), contentColor = ColorSchema.Hex("#00010E"), disabledContainerColor = ColorSchema.Hex("#00010F"), disabledContentColor = ColorSchema.Hex("#000110"), checkedContainerColor = ColorSchema.Hex("#000111"), checkedContentColor = ColorSchema.Hex("#000112")),
                    ToggleButtonColorsSchema(containerColor = null, contentColor = null, disabledContainerColor = null, disabledContentColor = null, checkedContainerColor = null, checkedContentColor = null)
                ),
                results
            )
        }
    }

    @Test
    fun toggleButtonShapesKeepsEveryValueAndLeavesEachOneUnsetByDefault() = testCase {
        val results = whenever {
            listOf(
                toggleButtonShapes(shape = ShapeSchema.RoundedCornerRectangle(RadiusSchema(275, 275, 275, 275)), pressedShape = ShapeSchema.RoundedCornerRectangle(RadiusSchema(276, 276, 276, 276)), checkedShape = ShapeSchema.RoundedCornerRectangle(RadiusSchema(277, 277, 277, 277))),
                toggleButtonShapes()
            )
        }

        then {
            assertEquals(
                listOf(
                    ToggleButtonShapesSchema(shape = ShapeSchema.RoundedCornerRectangle(RadiusSchema(275, 275, 275, 275)), pressedShape = ShapeSchema.RoundedCornerRectangle(RadiusSchema(276, 276, 276, 276)), checkedShape = ShapeSchema.RoundedCornerRectangle(RadiusSchema(277, 277, 277, 277))),
                    ToggleButtonShapesSchema(shape = null, pressedShape = null, checkedShape = null)
                ),
                results
            )
        }
    }

    @Test
    fun segmentedButtonColorsKeepsEveryValueAndLeavesEachOneUnsetByDefault() = testCase {
        val results = whenever {
            listOf(
                segmentedButtonColors(activeContainerColor = ColorSchema.Hex("#000116"), activeContentColor = ColorSchema.Hex("#000117"), activeBorderColor = ColorSchema.Hex("#000118"), inactiveContainerColor = ColorSchema.Hex("#000119"), inactiveContentColor = ColorSchema.Hex("#00011A"), inactiveBorderColor = ColorSchema.Hex("#00011B"), disabledActiveContainerColor = ColorSchema.Hex("#00011C"), disabledActiveContentColor = ColorSchema.Hex("#00011D"), disabledActiveBorderColor = ColorSchema.Hex("#00011E"), disabledInactiveContainerColor = ColorSchema.Hex("#00011F"), disabledInactiveContentColor = ColorSchema.Hex("#000120"), disabledInactiveBorderColor = ColorSchema.Hex("#000121")),
                segmentedButtonColors()
            )
        }

        then {
            assertEquals(
                listOf(
                    SegmentedButtonColorsSchema(activeContainerColor = ColorSchema.Hex("#000116"), activeContentColor = ColorSchema.Hex("#000117"), activeBorderColor = ColorSchema.Hex("#000118"), inactiveContainerColor = ColorSchema.Hex("#000119"), inactiveContentColor = ColorSchema.Hex("#00011A"), inactiveBorderColor = ColorSchema.Hex("#00011B"), disabledActiveContainerColor = ColorSchema.Hex("#00011C"), disabledActiveContentColor = ColorSchema.Hex("#00011D"), disabledActiveBorderColor = ColorSchema.Hex("#00011E"), disabledInactiveContainerColor = ColorSchema.Hex("#00011F"), disabledInactiveContentColor = ColorSchema.Hex("#000120"), disabledInactiveBorderColor = ColorSchema.Hex("#000121")),
                    SegmentedButtonColorsSchema(activeContainerColor = null, activeContentColor = null, activeBorderColor = null, inactiveContainerColor = null, inactiveContentColor = null, inactiveBorderColor = null, disabledActiveContainerColor = null, disabledActiveContentColor = null, disabledActiveBorderColor = null, disabledInactiveContainerColor = null, disabledInactiveContentColor = null, disabledInactiveBorderColor = null)
                ),
                results
            )
        }
    }

    @Test
    fun navigationDrawerItemColorsKeepsEveryValueAndLeavesEachOneUnsetByDefault() = testCase {
        val results = whenever {
            listOf(
                navigationDrawerItemColors(selectedContainerColor = ColorSchema.Hex("#000122"), unselectedContainerColor = ColorSchema.Hex("#000123"), selectedIconColor = ColorSchema.Hex("#000124"), unselectedIconColor = ColorSchema.Hex("#000125"), selectedTextColor = ColorSchema.Hex("#000126"), unselectedTextColor = ColorSchema.Hex("#000127"), selectedBadgeColor = ColorSchema.Hex("#000128"), unselectedBadgeColor = ColorSchema.Hex("#000129")),
                navigationDrawerItemColors()
            )
        }

        then {
            assertEquals(
                listOf(
                    NavigationDrawerItemColorsSchema(selectedContainerColor = ColorSchema.Hex("#000122"), unselectedContainerColor = ColorSchema.Hex("#000123"), selectedIconColor = ColorSchema.Hex("#000124"), unselectedIconColor = ColorSchema.Hex("#000125"), selectedTextColor = ColorSchema.Hex("#000126"), unselectedTextColor = ColorSchema.Hex("#000127"), selectedBadgeColor = ColorSchema.Hex("#000128"), unselectedBadgeColor = ColorSchema.Hex("#000129")),
                    NavigationDrawerItemColorsSchema(selectedContainerColor = null, unselectedContainerColor = null, selectedIconColor = null, unselectedIconColor = null, selectedTextColor = null, unselectedTextColor = null, selectedBadgeColor = null, unselectedBadgeColor = null)
                ),
                results
            )
        }
    }

    @Test
    fun navigationItemColorsKeepsEveryValueAndLeavesEachOneUnsetByDefault() = testCase {
        val results = whenever {
            listOf(
                navigationItemColors(selectedIconColor = ColorSchema.Hex("#00012A"), selectedTextColor = ColorSchema.Hex("#00012B"), selectedIndicatorColor = ColorSchema.Hex("#00012C"), unselectedIconColor = ColorSchema.Hex("#00012D"), unselectedTextColor = ColorSchema.Hex("#00012E"), disabledIconColor = ColorSchema.Hex("#00012F"), disabledTextColor = ColorSchema.Hex("#000130")),
                navigationItemColors()
            )
        }

        then {
            assertEquals(
                listOf(
                    NavigationItemColorsSchema(selectedIconColor = ColorSchema.Hex("#00012A"), selectedTextColor = ColorSchema.Hex("#00012B"), selectedIndicatorColor = ColorSchema.Hex("#00012C"), unselectedIconColor = ColorSchema.Hex("#00012D"), unselectedTextColor = ColorSchema.Hex("#00012E"), disabledIconColor = ColorSchema.Hex("#00012F"), disabledTextColor = ColorSchema.Hex("#000130")),
                    NavigationItemColorsSchema(selectedIconColor = null, selectedTextColor = null, selectedIndicatorColor = null, unselectedIconColor = null, unselectedTextColor = null, disabledIconColor = null, disabledTextColor = null)
                ),
                results
            )
        }
    }

    @Test
    fun dialogAppearanceKeepsEveryValueAndLeavesEachOneUnsetByDefault() = testCase {
        val results = whenever {
            listOf(
                dialogAppearance(shape = ShapeSchema.RoundedCornerRectangle(RadiusSchema(305, 305, 305, 305)), containerColor = ColorSchema.Hex("#000132"), contentColor = ColorSchema.Hex("#000133"), tonalElevation = ElevationSchema.Dp(308)),
                dialogAppearance()
            )
        }

        then {
            assertEquals(
                listOf(
                    DialogAppearanceSchema(shape = ShapeSchema.RoundedCornerRectangle(RadiusSchema(305, 305, 305, 305)), containerColor = ColorSchema.Hex("#000132"), contentColor = ColorSchema.Hex("#000133"), tonalElevation = ElevationSchema.Dp(308)),
                    DialogAppearanceSchema(shape = null, containerColor = null, contentColor = null, tonalElevation = null)
                ),
                results
            )
        }
    }

    @Test
    fun sheetAppearanceKeepsEveryValueAndLeavesEachOneUnsetByDefault() = testCase {
        val results = whenever {
            listOf(
                sheetAppearance(shape = ShapeSchema.RoundedCornerRectangle(RadiusSchema(309, 309, 309, 309)), containerColor = ColorSchema.Hex("#000136"), contentColor = ColorSchema.Hex("#000137"), tonalElevation = ElevationSchema.Dp(312), scrimColor = ColorSchema.Hex("#000139"), maxWidth = 314, dragHandle = true),
                sheetAppearance()
            )
        }

        then {
            assertEquals(
                listOf(
                    SheetAppearanceSchema(shape = ShapeSchema.RoundedCornerRectangle(RadiusSchema(309, 309, 309, 309)), containerColor = ColorSchema.Hex("#000136"), contentColor = ColorSchema.Hex("#000137"), tonalElevation = ElevationSchema.Dp(312), scrimColor = ColorSchema.Hex("#000139"), maxWidth = 314, dragHandle = true),
                    SheetAppearanceSchema(shape = null, containerColor = null, contentColor = null, tonalElevation = null, scrimColor = null, maxWidth = null, dragHandle = null)
                ),
                results
            )
        }
    }

    @Test
    fun snackbarAppearanceKeepsEveryValueAndLeavesEachOneUnsetByDefault() = testCase {
        val results = whenever {
            listOf(
                snackbarAppearance(containerColor = ColorSchema.Hex("#00013C"), contentColor = ColorSchema.Hex("#00013D"), actionContentColor = ColorSchema.Hex("#00013E"), dismissActionContentColor = ColorSchema.Hex("#00013F"), shape = ShapeSchema.RoundedCornerRectangle(RadiusSchema(320, 320, 320, 320))),
                snackbarAppearance()
            )
        }

        then {
            assertEquals(
                listOf(
                    SnackbarAppearanceSchema(containerColor = ColorSchema.Hex("#00013C"), contentColor = ColorSchema.Hex("#00013D"), actionContentColor = ColorSchema.Hex("#00013E"), dismissActionContentColor = ColorSchema.Hex("#00013F"), shape = ShapeSchema.RoundedCornerRectangle(RadiusSchema(320, 320, 320, 320))),
                    SnackbarAppearanceSchema(containerColor = null, contentColor = null, actionContentColor = null, dismissActionContentColor = null, shape = null)
                ),
                results
            )
        }
    }
}
