package dev.catbit.mosaic.client.extensions

import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.TopAppBarColors
import androidx.compose.runtime.Composable
import dev.catbit.mosaic.core.data.schemas.tile.style.TopAppBarColorsSchema

/**
 * Applies this [TopAppBarColorsSchema] over [base], the TopAppBarColors the component would use by default for its
 * variant. A property left `null` keeps the matching color of [base].
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TopAppBarColorsSchema?.resolve(base: TopAppBarColors): TopAppBarColors = this?.let { schema ->
    base.copy(
        containerColor = schema.containerColor.toComposeColorOrUnspecified(),
        scrolledContainerColor = schema.scrolledContainerColor.toComposeColorOrUnspecified(),
        navigationIconContentColor = schema.navigationIconContentColor.toComposeColorOrUnspecified(),
        titleContentColor = schema.titleContentColor.toComposeColorOrUnspecified(),
        actionIconContentColor = schema.actionIconContentColor.toComposeColorOrUnspecified(),
        subtitleContentColor = schema.subtitleContentColor.toComposeColorOrUnspecified()
    )
} ?: base
