package dev.catbit.mosaic.client.extensions

import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.WideNavigationRailColors
import androidx.compose.runtime.Composable
import dev.catbit.mosaic.core.data.schemas.tile.style.WideNavigationRailColorsSchema

/**
 * Applies this [WideNavigationRailColorsSchema] over [base], the WideNavigationRailColors the component would use by default for its
 * variant. A property left `null` keeps the matching color of [base].
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun WideNavigationRailColorsSchema?.resolve(base: WideNavigationRailColors): WideNavigationRailColors = this?.let { schema ->
    base.copy(
        containerColor = schema.containerColor.toComposeColorOrUnspecified(),
        contentColor = schema.contentColor.toComposeColorOrUnspecified(),
        modalContainerColor = schema.modalContainerColor.toComposeColorOrUnspecified(),
        modalScrimColor = schema.modalScrimColor.toComposeColorOrUnspecified(),
        modalContentColor = schema.modalContentColor.toComposeColorOrUnspecified()
    )
} ?: base
