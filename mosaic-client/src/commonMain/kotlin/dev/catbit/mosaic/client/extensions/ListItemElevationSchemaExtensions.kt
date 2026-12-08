package dev.catbit.mosaic.client.extensions

import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.ListItemElevation
import androidx.compose.runtime.Composable
import dev.catbit.mosaic.core.data.schemas.tile.style.ListItemElevationSchema

/**
 * Applies this [ListItemElevationSchema] over [base], the ListItemElevation the component would use by default. A
 * property left `null` keeps the matching elevation of [base].
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun ListItemElevationSchema?.resolve(base: ListItemElevation): ListItemElevation = this?.let { schema ->
    ListItemElevation(
        elevation = schema.elevation?.toDp() ?: base.elevation,
        draggedElevation = schema.draggedElevation?.toDp() ?: base.draggedElevation
    )
} ?: base
