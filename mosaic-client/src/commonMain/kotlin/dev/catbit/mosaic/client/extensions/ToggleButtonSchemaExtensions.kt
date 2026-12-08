package dev.catbit.mosaic.client.extensions

import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.IconToggleButtonColors
import androidx.compose.material3.ToggleButtonColors
import androidx.compose.material3.ToggleButtonShapes
import androidx.compose.runtime.Composable
import dev.catbit.mosaic.core.data.schemas.tile.style.IconToggleButtonColorsSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ToggleButtonColorsSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ToggleButtonShapesSchema

/**
 * Applies this [IconToggleButtonColorsSchema] over [base], the IconToggleButtonColors the chosen variant would use
 * by default. A property left `null` keeps the matching color of [base].
 */
@Composable
fun IconToggleButtonColorsSchema?.resolve(base: IconToggleButtonColors): IconToggleButtonColors = this?.let { schema ->
    base.copy(
        containerColor = schema.containerColor.toComposeColorOrUnspecified(),
        contentColor = schema.contentColor.toComposeColorOrUnspecified(),
        disabledContainerColor = schema.disabledContainerColor.toComposeColorOrUnspecified(),
        disabledContentColor = schema.disabledContentColor.toComposeColorOrUnspecified(),
        checkedContainerColor = schema.checkedContainerColor.toComposeColorOrUnspecified(),
        checkedContentColor = schema.checkedContentColor.toComposeColorOrUnspecified()
    )
} ?: base

/**
 * Applies this [ToggleButtonColorsSchema] over [base], the ToggleButtonColors the chosen variant would use by
 * default. A property left `null` keeps the matching color of [base].
 */
@Composable
fun ToggleButtonColorsSchema?.resolve(base: ToggleButtonColors): ToggleButtonColors = this?.let { schema ->
    base.copy(
        containerColor = schema.containerColor.toComposeColorOrUnspecified(),
        contentColor = schema.contentColor.toComposeColorOrUnspecified(),
        disabledContainerColor = schema.disabledContainerColor.toComposeColorOrUnspecified(),
        disabledContentColor = schema.disabledContentColor.toComposeColorOrUnspecified(),
        checkedContainerColor = schema.checkedContainerColor.toComposeColorOrUnspecified(),
        checkedContentColor = schema.checkedContentColor.toComposeColorOrUnspecified()
    )
} ?: base

/**
 * Applies this [ToggleButtonShapesSchema] over [base]. A property left `null` keeps the matching shape of [base].
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun ToggleButtonShapesSchema?.resolve(base: ToggleButtonShapes): ToggleButtonShapes = this?.let { schema ->
    base.copy(
        shape = schema.shape?.toComposeShape() ?: base.shape,
        pressedShape = schema.pressedShape?.toComposeShape() ?: base.pressedShape,
        checkedShape = schema.checkedShape?.toComposeShape() ?: base.checkedShape
    )
} ?: base
