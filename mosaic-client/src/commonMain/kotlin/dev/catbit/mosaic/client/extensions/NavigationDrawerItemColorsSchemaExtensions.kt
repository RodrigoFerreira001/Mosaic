package dev.catbit.mosaic.client.extensions

import androidx.compose.material3.NavigationDrawerItemColors
import androidx.compose.material3.NavigationDrawerItemDefaults
import androidx.compose.runtime.Composable
import dev.catbit.mosaic.core.data.schemas.tile.style.NavigationDrawerItemColorsSchema

/**
 * Applies this [NavigationDrawerItemColorsSchema] over [base], the NavigationDrawerItemColors the item would use by
 * default. A property left `null` keeps the matching color of [base]. `NavigationDrawerItemColors` has no `copy`, so
 * the result is rebuilt with `NavigationDrawerItemDefaults.colors` from the resolved values.
 */
@Composable
fun NavigationDrawerItemColorsSchema?.resolve(base: NavigationDrawerItemColors): NavigationDrawerItemColors =
    this?.let { schema ->
        NavigationDrawerItemDefaults.colors(
            selectedContainerColor = schema.selectedContainerColor?.toComposeColor() ?: base.containerColor(true).value,
            unselectedContainerColor = schema.unselectedContainerColor?.toComposeColor() ?: base.containerColor(false).value,
            selectedIconColor = schema.selectedIconColor?.toComposeColor() ?: base.iconColor(true).value,
            unselectedIconColor = schema.unselectedIconColor?.toComposeColor() ?: base.iconColor(false).value,
            selectedTextColor = schema.selectedTextColor?.toComposeColor() ?: base.textColor(true).value,
            unselectedTextColor = schema.unselectedTextColor?.toComposeColor() ?: base.textColor(false).value,
            selectedBadgeColor = schema.selectedBadgeColor?.toComposeColor() ?: base.badgeColor(true).value,
            unselectedBadgeColor = schema.unselectedBadgeColor?.toComposeColor() ?: base.badgeColor(false).value
        )
    } ?: base
