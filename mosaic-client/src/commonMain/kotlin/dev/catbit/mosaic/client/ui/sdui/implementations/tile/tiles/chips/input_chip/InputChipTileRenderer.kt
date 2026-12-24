package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.chips.input_chip

import dev.catbit.mosaic.client.ui.sdui.foundation.local_providers.ProvideParentScope
import androidx.compose.foundation.layout.visible
import androidx.compose.material3.InputChip
import androidx.compose.material3.InputChipDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import dev.catbit.mosaic.client.extensions.iconOrNull
import dev.catbit.mosaic.client.extensions.resolve
import dev.catbit.mosaic.client.extensions.resolveInput
import dev.catbit.mosaic.client.extensions.toArrangement
import dev.catbit.mosaic.client.extensions.toBorderStroke
import dev.catbit.mosaic.client.extensions.toComposeShape
import dev.catbit.mosaic.client.extensions.toPaddingValues
import dev.catbit.mosaic.client.ui.modifiers.styledWith
import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.renderer.TileRenderer
import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.renderer.TileRenderingScope
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import dev.catbit.mosaic.core.data.schemas.tile.tiles.chips.InputChipTileSchema

object InputChipTileRenderer : TileRenderer<InputChipTileSchema> {

    @Composable
    override fun TileRenderingScope.Render(
        tileSchema: InputChipTileSchema,
    ) {
        with(tileSchema) {
            val avatarSlot: @Composable (() -> Unit)? = avatar?.let { avatarTile -> { ProvideParentScope { RenderChild(avatarTile) } } }
            val leading: @Composable (() -> Unit)? = leadingIcon?.iconOrNull()
            val trailing: @Composable (() -> Unit)? = trailingIcon?.iconOrNull()

            InputChip(
                modifier = Modifier
                    .visible(isVisible())
                    .testTag(tileSchema.id)
                    .styledWith(style),
                selected = selected,
                onClick = {
                    val newSelected = !selected
                    dispatchEvent(InputChipTileEvents.OnCheckChanged(newSelected))
                    triggerEvent(if (newSelected) EventTriggers.onCheck() else EventTriggers.onUncheck())
                    triggerEvent(EventTriggers.onCheckChanged())
                },
                label = { Text(text) },
                enabled = enabled,
                leadingIcon = leading,
                avatar = avatarSlot,
                trailingIcon = trailing,
                shape = shape?.toComposeShape() ?: InputChipDefaults.shape,
                colors = colors.resolve(InputChipDefaults.inputChipColors()),
                elevation = elevation?.resolveInput() ?: InputChipDefaults.inputChipElevation(),
                border = border?.toBorderStroke() ?: InputChipDefaults.inputChipBorder(enabled, selected),
                horizontalArrangement = horizontalArrangement?.toArrangement() ?: InputChipDefaults.horizontalArrangement(),
                contentPadding = contentPadding?.toPaddingValues()
                    ?: InputChipDefaults.contentPadding(
                        hasAvatar = avatar != null,
                        hasLeadingIcon = leadingIcon != null,
                        hasTrailingIcon = trailingIcon != null
                    ),
            )
        }
    }
}
