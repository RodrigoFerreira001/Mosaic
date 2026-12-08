package dev.catbit.mosaic.client.extensions

import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.NavigationItemColors
import androidx.compose.runtime.Composable
import dev.catbit.mosaic.core.data.schemas.tile.style.NavigationItemColorsSchema

/**
 * Applies this [NavigationItemColorsSchema] over [base], the NavigationItemColors the item would use by default. A
 * property left `null` keeps the matching color of [base].
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun NavigationItemColorsSchema?.resolve(base: NavigationItemColors): NavigationItemColors = this?.let { schema ->
    base.copy(
        selectedIconColor = schema.selectedIconColor.toComposeColorOrUnspecified(),
        selectedTextColor = schema.selectedTextColor.toComposeColorOrUnspecified(),
        selectedIndicatorColor = schema.selectedIndicatorColor.toComposeColorOrUnspecified(),
        unselectedIconColor = schema.unselectedIconColor.toComposeColorOrUnspecified(),
        unselectedTextColor = schema.unselectedTextColor.toComposeColorOrUnspecified(),
        disabledIconColor = schema.disabledIconColor.toComposeColorOrUnspecified(),
        disabledTextColor = schema.disabledTextColor.toComposeColorOrUnspecified()
    )
} ?: base
