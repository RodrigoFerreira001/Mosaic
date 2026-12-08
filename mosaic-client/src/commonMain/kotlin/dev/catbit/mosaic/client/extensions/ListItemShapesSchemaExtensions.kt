package dev.catbit.mosaic.client.extensions

import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.ListItemShapes
import androidx.compose.runtime.Composable
import dev.catbit.mosaic.core.data.schemas.tile.style.ListItemShapesSchema

/**
 * Applies this [ListItemShapesSchema] over [base], the ListItemShapes the component would use by default. A property
 * left `null` keeps the matching shape of [base].
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun ListItemShapesSchema?.resolve(base: ListItemShapes): ListItemShapes = this?.let { schema ->
    base.copy(
        shape = schema.shape?.toComposeShape(),
        selectedShape = schema.selectedShape?.toComposeShape(),
        pressedShape = schema.pressedShape?.toComposeShape(),
        focusedShape = schema.focusedShape?.toComposeShape(),
        hoveredShape = schema.hoveredShape?.toComposeShape(),
        draggedShape = schema.draggedShape?.toComposeShape()
    )
} ?: base
