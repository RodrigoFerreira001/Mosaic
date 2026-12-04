package dev.catbit.mosaic.client.extensions

import androidx.compose.material3.NavigationRailItemColors
import androidx.compose.runtime.Composable
import dev.catbit.mosaic.core.data.schemas.tile.style.NavigationRailItemColorsSchema

/**
 * Applies this [NavigationRailItemColorsSchema] over [base], the NavigationRailItemColors the component would use by default for its
 * variant. A property left `null` keeps the matching color of [base]. `indicatorColor` is the `selectedIndicatorColor` of the Compose type.
 */
@Composable
fun NavigationRailItemColorsSchema?.resolve(base: NavigationRailItemColors): NavigationRailItemColors = this?.let { schema ->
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
