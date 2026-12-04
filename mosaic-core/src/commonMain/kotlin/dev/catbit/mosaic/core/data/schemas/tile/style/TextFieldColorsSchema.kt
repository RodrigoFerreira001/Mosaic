package dev.catbit.mosaic.core.data.schemas.tile.style

import androidx.compose.runtime.Immutable
import dev.catbit.mosaic.core.data.schemas.color.ColorSchema
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Color overrides for Compose's `TextFieldColors`, passed to `TextFieldDefaults.colors` and
 * `OutlinedTextFieldDefaults.colors`, chosen by the field kind. For the outlined kind the
 * `*IndicatorColor` properties paint the border (`OutlinedTextFieldDefaults.colors` names them
 * `*BorderColor`).
 *
 * Each property is the parameter of the same name of those factories. A property left `null` keeps
 * the default Compose picks for that component and variant, so setting one color changes only that
 * color. Every color is a [ColorSchema], which accepts hex, RGBA, Material 3 theme roles and theme
 * roles
 * with alpha. `selectionColors` is the [TextSelectionColorsSchema] of the cursor handles and text
 * selection highlight.
 */
@Immutable
@Serializable
data class TextFieldColorsSchema(
    @SerialName("focusedTextColor") val focusedTextColor: ColorSchema? = null,
    @SerialName("unfocusedTextColor") val unfocusedTextColor: ColorSchema? = null,
    @SerialName("disabledTextColor") val disabledTextColor: ColorSchema? = null,
    @SerialName("errorTextColor") val errorTextColor: ColorSchema? = null,
    @SerialName("focusedContainerColor") val focusedContainerColor: ColorSchema? = null,
    @SerialName("unfocusedContainerColor") val unfocusedContainerColor: ColorSchema? = null,
    @SerialName("disabledContainerColor") val disabledContainerColor: ColorSchema? = null,
    @SerialName("errorContainerColor") val errorContainerColor: ColorSchema? = null,
    @SerialName("cursorColor") val cursorColor: ColorSchema? = null,
    @SerialName("errorCursorColor") val errorCursorColor: ColorSchema? = null,
    @SerialName("selectionColors") val selectionColors: TextSelectionColorsSchema? = null,
    @SerialName("focusedIndicatorColor") val focusedIndicatorColor: ColorSchema? = null,
    @SerialName("unfocusedIndicatorColor") val unfocusedIndicatorColor: ColorSchema? = null,
    @SerialName("disabledIndicatorColor") val disabledIndicatorColor: ColorSchema? = null,
    @SerialName("errorIndicatorColor") val errorIndicatorColor: ColorSchema? = null,
    @SerialName("focusedLeadingIconColor") val focusedLeadingIconColor: ColorSchema? = null,
    @SerialName("unfocusedLeadingIconColor") val unfocusedLeadingIconColor: ColorSchema? = null,
    @SerialName("disabledLeadingIconColor") val disabledLeadingIconColor: ColorSchema? = null,
    @SerialName("errorLeadingIconColor") val errorLeadingIconColor: ColorSchema? = null,
    @SerialName("focusedTrailingIconColor") val focusedTrailingIconColor: ColorSchema? = null,
    @SerialName("unfocusedTrailingIconColor") val unfocusedTrailingIconColor: ColorSchema? = null,
    @SerialName("disabledTrailingIconColor") val disabledTrailingIconColor: ColorSchema? = null,
    @SerialName("errorTrailingIconColor") val errorTrailingIconColor: ColorSchema? = null,
    @SerialName("focusedLabelColor") val focusedLabelColor: ColorSchema? = null,
    @SerialName("unfocusedLabelColor") val unfocusedLabelColor: ColorSchema? = null,
    @SerialName("disabledLabelColor") val disabledLabelColor: ColorSchema? = null,
    @SerialName("errorLabelColor") val errorLabelColor: ColorSchema? = null,
    @SerialName("focusedPlaceholderColor") val focusedPlaceholderColor: ColorSchema? = null,
    @SerialName("unfocusedPlaceholderColor") val unfocusedPlaceholderColor: ColorSchema? = null,
    @SerialName("disabledPlaceholderColor") val disabledPlaceholderColor: ColorSchema? = null,
    @SerialName("errorPlaceholderColor") val errorPlaceholderColor: ColorSchema? = null,
    @SerialName("focusedSupportingTextColor") val focusedSupportingTextColor: ColorSchema? = null,
    @SerialName("unfocusedSupportingTextColor") val unfocusedSupportingTextColor: ColorSchema? = null,
    @SerialName("disabledSupportingTextColor") val disabledSupportingTextColor: ColorSchema? = null,
    @SerialName("errorSupportingTextColor") val errorSupportingTextColor: ColorSchema? = null,
    @SerialName("focusedPrefixColor") val focusedPrefixColor: ColorSchema? = null,
    @SerialName("unfocusedPrefixColor") val unfocusedPrefixColor: ColorSchema? = null,
    @SerialName("disabledPrefixColor") val disabledPrefixColor: ColorSchema? = null,
    @SerialName("errorPrefixColor") val errorPrefixColor: ColorSchema? = null,
    @SerialName("focusedSuffixColor") val focusedSuffixColor: ColorSchema? = null,
    @SerialName("unfocusedSuffixColor") val unfocusedSuffixColor: ColorSchema? = null,
    @SerialName("disabledSuffixColor") val disabledSuffixColor: ColorSchema? = null,
    @SerialName("errorSuffixColor") val errorSuffixColor: ColorSchema? = null
)
