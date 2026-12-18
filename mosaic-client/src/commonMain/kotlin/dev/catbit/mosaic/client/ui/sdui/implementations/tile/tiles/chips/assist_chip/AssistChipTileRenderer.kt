package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.chips.assist_chip

import androidx.compose.foundation.layout.visible
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.ElevatedAssistChip
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import dev.catbit.mosaic.client.extensions.iconOrNull
import dev.catbit.mosaic.client.extensions.resolve
import dev.catbit.mosaic.client.extensions.resolveAssist
import dev.catbit.mosaic.client.extensions.resolveElevatedAssist
import dev.catbit.mosaic.client.extensions.toArrangement
import dev.catbit.mosaic.client.extensions.toBorderStroke
import dev.catbit.mosaic.client.extensions.toComposeShape
import dev.catbit.mosaic.client.extensions.toPaddingValues
import dev.catbit.mosaic.client.ui.modifiers.styledWith
import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.renderer.TileRenderer
import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.renderer.TileRenderingScope
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import dev.catbit.mosaic.core.data.schemas.tile.tiles.chips.AssistChipTileSchema

object AssistChipTileRenderer : TileRenderer<AssistChipTileSchema> {

    @Composable
    override fun TileRenderingScope.Render(
        tileSchema: AssistChipTileSchema,
    ) {
        with(tileSchema) {
            val modifier = Modifier
                .visible(isVisible())
                .testTag(tileSchema.id)
                .styledWith(style)

            val label: @Composable () -> Unit = { Text(text) }
            val leading: @Composable (() -> Unit)? = leadingIcon?.iconOrNull()
            val trailing: @Composable (() -> Unit)? = trailingIcon?.iconOrNull()
            val onClick = { triggerEvent(EventTriggers.onClick()) }
            val customShape = shape?.toComposeShape()
            val customBorder = border?.toBorderStroke()
            val customArrangement = horizontalArrangement?.toArrangement()
            val customPadding = contentPadding?.toPaddingValues()

            when (variant) {
                AssistChipTileSchema.Variant.DEFAULT ->
                    AssistChip(
                        modifier = modifier,
                        onClick = onClick,
                        label = label,
                        enabled = enabled,
                        leadingIcon = leading,
                        trailingIcon = trailing,
                        shape = customShape ?: AssistChipDefaults.shape,
                        colors = colors.resolve(AssistChipDefaults.assistChipColors()),
                        elevation = elevation?.resolveAssist() ?: AssistChipDefaults.assistChipElevation(),
                        border = customBorder ?: AssistChipDefaults.assistChipBorder(enabled),
                        horizontalArrangement = customArrangement ?: AssistChipDefaults.horizontalArrangement(),
                        contentPadding = customPadding ?: AssistChipDefaults.ContentPadding,
                    )

                AssistChipTileSchema.Variant.ELEVATED ->
                    ElevatedAssistChip(
                        modifier = modifier,
                        onClick = onClick,
                        label = label,
                        enabled = enabled,
                        leadingIcon = leading,
                        trailingIcon = trailing,
                        shape = customShape ?: AssistChipDefaults.shape,
                        colors = colors.resolve(AssistChipDefaults.elevatedAssistChipColors()),
                        elevation = elevation?.resolveElevatedAssist() ?: AssistChipDefaults.elevatedAssistChipElevation(),
                        border = customBorder,
                        horizontalArrangement = customArrangement ?: AssistChipDefaults.horizontalArrangement(),
                        contentPadding = customPadding ?: AssistChipDefaults.ContentPadding,
                    )
            }
        }
    }
}
