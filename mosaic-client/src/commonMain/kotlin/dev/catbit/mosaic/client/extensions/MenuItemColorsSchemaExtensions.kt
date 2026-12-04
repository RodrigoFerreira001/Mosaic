package dev.catbit.mosaic.client.extensions

import androidx.compose.material3.MenuItemColors
import androidx.compose.runtime.Composable
import dev.catbit.mosaic.core.data.schemas.tile.style.MenuItemColorsSchema

/**
 * Applies this [MenuItemColorsSchema] over [base], the MenuItemColors the component would use by default for its
 * variant. A property left `null` keeps the matching color of [base].
 */
@Composable
fun MenuItemColorsSchema?.resolve(base: MenuItemColors): MenuItemColors = this?.let { schema ->
    base.copy(
        textColor = schema.textColor.toComposeColorOrUnspecified(),
        leadingIconColor = schema.leadingIconColor.toComposeColorOrUnspecified(),
        trailingIconColor = schema.trailingIconColor.toComposeColorOrUnspecified(),
        disabledTextColor = schema.disabledTextColor.toComposeColorOrUnspecified(),
        disabledLeadingIconColor = schema.disabledLeadingIconColor.toComposeColorOrUnspecified(),
        disabledTrailingIconColor = schema.disabledTrailingIconColor.toComposeColorOrUnspecified()
    )
} ?: base
