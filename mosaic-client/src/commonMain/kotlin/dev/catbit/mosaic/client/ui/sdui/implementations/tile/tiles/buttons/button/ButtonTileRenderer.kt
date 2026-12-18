package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.buttons.button

import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.visible
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ElevatedButton
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import dev.catbit.mosaic.client.extensions.resolve
import dev.catbit.mosaic.client.extensions.resolveElevated
import dev.catbit.mosaic.client.extensions.resolveFilled
import dev.catbit.mosaic.client.extensions.resolveFilledTonal
import dev.catbit.mosaic.client.extensions.resolveFlat
import dev.catbit.mosaic.client.extensions.toBorderStroke
import dev.catbit.mosaic.client.extensions.toComposeShape
import dev.catbit.mosaic.client.extensions.toPaddingValues
import dev.catbit.mosaic.client.ui.composables.icon.Icon
import dev.catbit.mosaic.client.ui.modifiers.styledWith
import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.renderer.TileRenderer
import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.renderer.TileRenderingScope
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import dev.catbit.mosaic.core.data.schemas.tile.tiles.buttons.ButtonTileSchema

object ButtonTileRenderer : TileRenderer<ButtonTileSchema> {

    @Composable
    override fun TileRenderingScope.Render(
        tileSchema: ButtonTileSchema,
    ) {
        with(tileSchema) {
            val modifier = Modifier
                .visible(isVisible())
                .testTag(tileSchema.id)
                .styledWith(tileSchema.style)

            val content: @Composable RowScope.() -> Unit = {
                if (loading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(24.dp),
                        strokeWidth = 2.dp,
                        strokeCap = StrokeCap.Round,
                        color = LocalContentColor.current
                    )
                } else {
                    when (iconPosition) {
                        ButtonTileSchema.IconPosition.START -> {
                            icon?.let {
                                Icon(it)
                                Spacer(Modifier.width(8.dp))
                            }
                            Text(text)
                        }

                        ButtonTileSchema.IconPosition.END -> {
                            Text(text)
                            icon?.let {
                                Spacer(Modifier.width(8.dp))
                                Icon(it)
                            }
                        }
                    }
                }
            }

            val onClick = { triggerEvent(EventTriggers.onClick()) }
            val isEnabled = enabled && !loading
            val customShape = shape?.toComposeShape()
            val customBorder = border?.toBorderStroke()
            val customPadding = contentPadding?.toPaddingValues()

            when (buttonType) {
                ButtonTileSchema.Type.FILLED ->
                    Button(
                        modifier = modifier,
                        onClick = onClick,
                        enabled = isEnabled,
                        shape = customShape ?: ButtonDefaults.shape,
                        colors = colors.resolve(ButtonDefaults.buttonColors()),
                        elevation = elevation?.resolveFilled() ?: ButtonDefaults.buttonElevation(),
                        border = customBorder,
                        contentPadding = customPadding ?: ButtonDefaults.ContentPadding,
                        content = content
                    )

                ButtonTileSchema.Type.ELEVATED ->
                    ElevatedButton(
                        modifier = modifier,
                        onClick = onClick,
                        enabled = isEnabled,
                        shape = customShape ?: ButtonDefaults.elevatedShape,
                        colors = colors.resolve(ButtonDefaults.elevatedButtonColors()),
                        elevation = elevation?.resolveElevated() ?: ButtonDefaults.elevatedButtonElevation(),
                        border = customBorder,
                        contentPadding = customPadding ?: ButtonDefaults.ContentPadding,
                        content = content
                    )

                ButtonTileSchema.Type.FILLED_TONAL ->
                    FilledTonalButton(
                        modifier = modifier,
                        onClick = onClick,
                        enabled = isEnabled,
                        shape = customShape ?: ButtonDefaults.filledTonalShape,
                        colors = colors.resolve(ButtonDefaults.filledTonalButtonColors()),
                        elevation = elevation?.resolveFilledTonal() ?: ButtonDefaults.filledTonalButtonElevation(),
                        border = customBorder,
                        contentPadding = customPadding ?: ButtonDefaults.ContentPadding,
                        content = content
                    )

                ButtonTileSchema.Type.OUTLINED ->
                    OutlinedButton(
                        modifier = modifier,
                        onClick = onClick,
                        enabled = isEnabled,
                        shape = customShape ?: ButtonDefaults.outlinedShape,
                        colors = colors.resolve(ButtonDefaults.outlinedButtonColors()),
                        elevation = elevation?.resolveFlat(),
                        border = customBorder ?: ButtonDefaults.outlinedButtonBorder(isEnabled),
                        contentPadding = customPadding ?: ButtonDefaults.ContentPadding,
                        content = content
                    )

                ButtonTileSchema.Type.TEXT ->
                    TextButton(
                        modifier = modifier,
                        onClick = onClick,
                        enabled = isEnabled,
                        shape = customShape ?: ButtonDefaults.textShape,
                        colors = colors.resolve(ButtonDefaults.textButtonColors()),
                        elevation = elevation?.resolveFlat(),
                        border = customBorder,
                        contentPadding = customPadding ?: ButtonDefaults.TextButtonContentPadding,
                        content = content
                    )
            }
        }
    }
}
