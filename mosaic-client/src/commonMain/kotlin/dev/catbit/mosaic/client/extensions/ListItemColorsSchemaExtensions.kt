package dev.catbit.mosaic.client.extensions

import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.ListItemColors
import androidx.compose.runtime.Composable
import dev.catbit.mosaic.core.data.schemas.tile.style.ListItemColorsSchema

/**
 * Applies this [ListItemColorsSchema] over [base], the ListItemColors the component would use by default for its
 * form. A property left `null` keeps the matching color of [base].
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun ListItemColorsSchema?.resolve(base: ListItemColors): ListItemColors = this?.let { schema ->
    base.copy(
        containerColor = schema.containerColor.toComposeColorOrUnspecified(),
        contentColor = schema.contentColor.toComposeColorOrUnspecified(),
        leadingContentColor = schema.leadingContentColor.toComposeColorOrUnspecified(),
        trailingContentColor = schema.trailingContentColor.toComposeColorOrUnspecified(),
        overlineContentColor = schema.overlineContentColor.toComposeColorOrUnspecified(),
        supportingContentColor = schema.supportingContentColor.toComposeColorOrUnspecified(),
        disabledContainerColor = schema.disabledContainerColor.toComposeColorOrUnspecified(),
        disabledContentColor = schema.disabledContentColor.toComposeColorOrUnspecified(),
        disabledLeadingContentColor = schema.disabledLeadingContentColor.toComposeColorOrUnspecified(),
        disabledTrailingContentColor = schema.disabledTrailingContentColor.toComposeColorOrUnspecified(),
        disabledOverlineContentColor = schema.disabledOverlineContentColor.toComposeColorOrUnspecified(),
        disabledSupportingContentColor = schema.disabledSupportingContentColor.toComposeColorOrUnspecified(),
        selectedContainerColor = schema.selectedContainerColor.toComposeColorOrUnspecified(),
        selectedContentColor = schema.selectedContentColor.toComposeColorOrUnspecified(),
        selectedLeadingContentColor = schema.selectedLeadingContentColor.toComposeColorOrUnspecified(),
        selectedTrailingContentColor = schema.selectedTrailingContentColor.toComposeColorOrUnspecified(),
        selectedOverlineContentColor = schema.selectedOverlineContentColor.toComposeColorOrUnspecified(),
        selectedSupportingContentColor = schema.selectedSupportingContentColor.toComposeColorOrUnspecified(),
        draggedContainerColor = schema.draggedContainerColor.toComposeColorOrUnspecified(),
        draggedContentColor = schema.draggedContentColor.toComposeColorOrUnspecified(),
        draggedLeadingContentColor = schema.draggedLeadingContentColor.toComposeColorOrUnspecified(),
        draggedTrailingContentColor = schema.draggedTrailingContentColor.toComposeColorOrUnspecified(),
        draggedOverlineContentColor = schema.draggedOverlineContentColor.toComposeColorOrUnspecified(),
        draggedSupportingContentColor = schema.draggedSupportingContentColor.toComposeColorOrUnspecified()
    )
} ?: base
