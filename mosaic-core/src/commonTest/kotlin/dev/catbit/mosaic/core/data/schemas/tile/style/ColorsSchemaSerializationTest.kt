package dev.catbit.mosaic.core.data.schemas.tile.style

import dev.catbit.mosaic.core.data.schemas.color.ColorSchema
import dev.catbit.mosaic.core.serialization.MosaicSerializer
import dev.catbit.mosaic.core.test.Contract
import dev.catbit.mosaic.core.test.Contract.AllOptional
import dev.catbit.mosaic.test.testCase
import kotlin.test.Test
import kotlin.test.assertEquals

class ColorsSchemaSerializationTest {

    private val json = MosaicSerializer().json
    private val red = ColorSchema.Hex("#FF0000")
    private val onSurface = ColorSchema.Theme(ColorSchema.Theme.Color.ON_SURFACE, alpha = 0.38f)

    @Test
    fun theColorsOfTheButtonsAreAllOptional() = testCase {
        val schemas = given {
            listOf(
                AllOptional(ButtonColorsSchema.serializer(), ButtonColorsSchema(), ButtonColorsSchema(containerColor = red)),
                AllOptional(IconButtonColorsSchema.serializer(), IconButtonColorsSchema(), IconButtonColorsSchema(contentColor = onSurface))
            )
        }

        forEachCase(schemas) { schema ->
            val sent = whenever { schema.send() }

            then { assertEquals(Contract.everythingComesBack, sent) }
        }
    }

    @Test
    fun theColorsOfTheChipsAreAllOptional() = testCase {
        val schemas = given {
            listOf(
                AllOptional(ChipColorsSchema.serializer(), ChipColorsSchema(), ChipColorsSchema(labelColor = red)),
                AllOptional(FilterChipColorsSchema.serializer(), FilterChipColorsSchema(), FilterChipColorsSchema(iconColor = red)),
                AllOptional(
                    InputChipColorsSchema.serializer(),
                    InputChipColorsSchema(),
                    InputChipColorsSchema(leadingIconColor = red, trailingIconColor = onSurface)
                )
            )
        }

        forEachCase(schemas) { schema ->
            val sent = whenever { schema.send() }

            then { assertEquals(Contract.everythingComesBack, sent) }
        }
    }

    @Test
    fun theColorsOfTheCardAndTheSelectionControlsAreAllOptional() = testCase {
        val schemas = given {
            listOf(
                AllOptional(CardColorsSchema.serializer(), CardColorsSchema(), CardColorsSchema(disabledContainerColor = red)),
                AllOptional(CheckboxColorsSchema.serializer(), CheckboxColorsSchema(), CheckboxColorsSchema(checkedBoxColor = red)),
                AllOptional(SwitchColorsSchema.serializer(), SwitchColorsSchema(), SwitchColorsSchema(checkedTrackColor = onSurface)),
                AllOptional(RadioButtonColorsSchema.serializer(), RadioButtonColorsSchema(), RadioButtonColorsSchema(selectedColor = red))
            )
        }

        forEachCase(schemas) { schema ->
            val sent = whenever { schema.send() }

            then { assertEquals(Contract.everythingComesBack, sent) }
        }
    }

    @Test
    fun theColorsOfTheTextFieldAreAllOptional() = testCase {
        val schemas = given {
            listOf(
                AllOptional(
                    TextFieldColorsSchema.serializer(),
                    TextFieldColorsSchema(),
                    TextFieldColorsSchema(
                        focusedIndicatorColor = red,
                        selectionColors = TextSelectionColorsSchema(handleColor = onSurface)
                    )
                ),
                AllOptional(
                    TextSelectionColorsSchema.serializer(),
                    TextSelectionColorsSchema(),
                    TextSelectionColorsSchema(backgroundColor = red)
                )
            )
        }

        forEachCase(schemas) { schema ->
            val sent = whenever { schema.send() }

            then { assertEquals(Contract.everythingComesBack, sent) }
        }
    }

    @Test
    fun theColorsOfThePickersAreAllOptional() = testCase {
        val schemas = given {
            listOf(
                AllOptional(
                    DatePickerColorsSchema.serializer(),
                    DatePickerColorsSchema(),
                    DatePickerColorsSchema(
                        selectedDayContainerColor = red,
                        dateTextFieldColors = TextFieldColorsSchema(cursorColor = onSurface)
                    )
                ),
                AllOptional(TimePickerColorsSchema.serializer(), TimePickerColorsSchema(), TimePickerColorsSchema(clockDialColor = red))
            )
        }

        forEachCase(schemas) { schema ->
            val sent = whenever { schema.send() }

            then { assertEquals(Contract.everythingComesBack, sent) }
        }
    }

    @Test
    fun theColorsOfTheMenuAndTheNavigationAreAllOptional() = testCase {
        val schemas = given {
            listOf(
                AllOptional(MenuItemColorsSchema.serializer(), MenuItemColorsSchema(), MenuItemColorsSchema(textColor = red)),
                AllOptional(
                    NavigationBarItemColorsSchema.serializer(),
                    NavigationBarItemColorsSchema(),
                    NavigationBarItemColorsSchema(indicatorColor = red)
                ),
                AllOptional(
                    NavigationRailItemColorsSchema.serializer(),
                    NavigationRailItemColorsSchema(),
                    NavigationRailItemColorsSchema(selectedIconColor = onSurface)
                ),
                AllOptional(
                    WideNavigationRailColorsSchema.serializer(),
                    WideNavigationRailColorsSchema(),
                    WideNavigationRailColorsSchema(modalScrimColor = red)
                ),
                AllOptional(TopAppBarColorsSchema.serializer(), TopAppBarColorsSchema(), TopAppBarColorsSchema(scrolledContainerColor = red))
            )
        }

        forEachCase(schemas) { schema ->
            val sent = whenever { schema.send() }

            then { assertEquals(Contract.everythingComesBack, sent) }
        }
    }

    @Test
    fun partialOverrideKeepsTheOthersNull() = testCase {
        val colors = whenever { ButtonColorsSchema(containerColor = red) }

        then {
            assertEquals(null, colors.contentColor)
            assertEquals(null, colors.disabledContainerColor)
            assertEquals(null, colors.disabledContentColor)
        }
    }
}
