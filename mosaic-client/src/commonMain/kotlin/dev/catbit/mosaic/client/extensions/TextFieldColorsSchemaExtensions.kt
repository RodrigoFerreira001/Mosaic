package dev.catbit.mosaic.client.extensions

import androidx.compose.material3.TextFieldColors
import androidx.compose.runtime.Composable
import dev.catbit.mosaic.core.data.schemas.tile.style.TextFieldColorsSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.TextSelectionColorsSchema

/**
 * Applies this [TextFieldColorsSchema] over [base], the TextFieldColors the component would use by default for its
 * variant. A property left `null` keeps the matching color of [base]. The `*IndicatorColor` properties paint the border for the outlined kind.
 */
@Composable
fun TextFieldColorsSchema?.resolve(base: TextFieldColors): TextFieldColors = this?.let { schema ->
    base.copy(
        focusedTextColor = schema.focusedTextColor.toComposeColorOrUnspecified(),
        unfocusedTextColor = schema.unfocusedTextColor.toComposeColorOrUnspecified(),
        disabledTextColor = schema.disabledTextColor.toComposeColorOrUnspecified(),
        errorTextColor = schema.errorTextColor.toComposeColorOrUnspecified(),
        focusedContainerColor = schema.focusedContainerColor.toComposeColorOrUnspecified(),
        unfocusedContainerColor = schema.unfocusedContainerColor.toComposeColorOrUnspecified(),
        disabledContainerColor = schema.disabledContainerColor.toComposeColorOrUnspecified(),
        errorContainerColor = schema.errorContainerColor.toComposeColorOrUnspecified(),
        cursorColor = schema.cursorColor.toComposeColorOrUnspecified(),
        errorCursorColor = schema.errorCursorColor.toComposeColorOrUnspecified(),
        textSelectionColors = schema.selectionColors.resolve(base.textSelectionColors),
        focusedIndicatorColor = schema.focusedIndicatorColor.toComposeColorOrUnspecified(),
        unfocusedIndicatorColor = schema.unfocusedIndicatorColor.toComposeColorOrUnspecified(),
        disabledIndicatorColor = schema.disabledIndicatorColor.toComposeColorOrUnspecified(),
        errorIndicatorColor = schema.errorIndicatorColor.toComposeColorOrUnspecified(),
        focusedLeadingIconColor = schema.focusedLeadingIconColor.toComposeColorOrUnspecified(),
        unfocusedLeadingIconColor = schema.unfocusedLeadingIconColor.toComposeColorOrUnspecified(),
        disabledLeadingIconColor = schema.disabledLeadingIconColor.toComposeColorOrUnspecified(),
        errorLeadingIconColor = schema.errorLeadingIconColor.toComposeColorOrUnspecified(),
        focusedTrailingIconColor = schema.focusedTrailingIconColor.toComposeColorOrUnspecified(),
        unfocusedTrailingIconColor = schema.unfocusedTrailingIconColor.toComposeColorOrUnspecified(),
        disabledTrailingIconColor = schema.disabledTrailingIconColor.toComposeColorOrUnspecified(),
        errorTrailingIconColor = schema.errorTrailingIconColor.toComposeColorOrUnspecified(),
        focusedLabelColor = schema.focusedLabelColor.toComposeColorOrUnspecified(),
        unfocusedLabelColor = schema.unfocusedLabelColor.toComposeColorOrUnspecified(),
        disabledLabelColor = schema.disabledLabelColor.toComposeColorOrUnspecified(),
        errorLabelColor = schema.errorLabelColor.toComposeColorOrUnspecified(),
        focusedPlaceholderColor = schema.focusedPlaceholderColor.toComposeColorOrUnspecified(),
        unfocusedPlaceholderColor = schema.unfocusedPlaceholderColor.toComposeColorOrUnspecified(),
        disabledPlaceholderColor = schema.disabledPlaceholderColor.toComposeColorOrUnspecified(),
        errorPlaceholderColor = schema.errorPlaceholderColor.toComposeColorOrUnspecified(),
        focusedSupportingTextColor = schema.focusedSupportingTextColor.toComposeColorOrUnspecified(),
        unfocusedSupportingTextColor = schema.unfocusedSupportingTextColor.toComposeColorOrUnspecified(),
        disabledSupportingTextColor = schema.disabledSupportingTextColor.toComposeColorOrUnspecified(),
        errorSupportingTextColor = schema.errorSupportingTextColor.toComposeColorOrUnspecified(),
        focusedPrefixColor = schema.focusedPrefixColor.toComposeColorOrUnspecified(),
        unfocusedPrefixColor = schema.unfocusedPrefixColor.toComposeColorOrUnspecified(),
        disabledPrefixColor = schema.disabledPrefixColor.toComposeColorOrUnspecified(),
        errorPrefixColor = schema.errorPrefixColor.toComposeColorOrUnspecified(),
        focusedSuffixColor = schema.focusedSuffixColor.toComposeColorOrUnspecified(),
        unfocusedSuffixColor = schema.unfocusedSuffixColor.toComposeColorOrUnspecified(),
        disabledSuffixColor = schema.disabledSuffixColor.toComposeColorOrUnspecified(),
        errorSuffixColor = schema.errorSuffixColor.toComposeColorOrUnspecified()
    )
} ?: base
