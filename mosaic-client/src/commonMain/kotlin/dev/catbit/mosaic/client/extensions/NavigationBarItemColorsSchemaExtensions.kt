package dev.catbit.mosaic.client.extensions

import androidx.compose.material3.NavigationBarItemColors
import androidx.compose.runtime.Composable
import dev.catbit.mosaic.core.data.schemas.tile.style.NavigationBarItemColorsSchema

/**
 * Applies this [NavigationBarItemColorsSchema] over [base], the NavigationBarItemColors the component would use by default for its
 * variant. A property left `null` keeps the matching color of [base]. `indicatorColor` is the `selectedIndicatorColor` of the Compose type.
 */
@Composable
fun NavigationBarItemColorsSchema?.resolve(base: NavigationBarItemColors): NavigationBarItemColors = this?.let { schema ->
    base.copy(
        selectedIconColor = schema.selectedIconColor.toComposeColorOrUnspecified(),
        selectedTextColor = schema.selectedTextColor.toComposeColorOrUnspecified(),
        selectedIndicatorColor = schema.indicatorColor.toComposeColorOrUnspecified(),
        unselectedIconColor = schema.unselectedIconColor.toComposeColorOrUnspecified(),
        unselectedTextColor = schema.unselectedTextColor.toComposeColorOrUnspecified(),
        disabledIconColor = schema.disabledIconColor.toComposeColorOrUnspecified(),
        disabledTextColor = schema.disabledTextColor.toComposeColorOrUnspecified()
    )
} ?: base
