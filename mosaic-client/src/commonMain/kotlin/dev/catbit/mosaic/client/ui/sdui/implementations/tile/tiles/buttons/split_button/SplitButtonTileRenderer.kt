package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.buttons.split_button

import androidx.compose.foundation.layout.visible
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.SplitButtonDefaults
import androidx.compose.material3.SplitButtonLayout
import androidx.compose.material3.Text
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.width
import androidx.compose.material3.ButtonDefaults
import androidx.compose.foundation.layout.heightIn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.foundation.layout.size
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.Dp
import dev.catbit.mosaic.client.ui.composables.icon.Icon
import dev.catbit.mosaic.client.ui.modifiers.itemTestTag
import dev.catbit.mosaic.client.ui.modifiers.styledWith
import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.renderer.TileRenderer
import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.renderer.TileRenderingScope
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import dev.catbit.mosaic.core.data.schemas.tile.tiles.buttons.SplitButtonTileSchema

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
object SplitButtonTileRenderer : TileRenderer<SplitButtonTileSchema> {

    @Composable
    override fun TileRenderingScope.Render(
        tileSchema: SplitButtonTileSchema,
    ) {
        with(tileSchema) {
            var menuExpanded by remember { mutableStateOf(false) }
            val isEnabled = enabled ?: true
            val height: Dp = when (size) {
                SplitButtonTileSchema.Size.EXTRA_SMALL -> SplitButtonDefaults.ExtraSmallContainerHeight
                SplitButtonTileSchema.Size.SMALL -> SplitButtonDefaults.SmallContainerHeight
                SplitButtonTileSchema.Size.MEDIUM -> SplitButtonDefaults.MediumContainerHeight
                SplitButtonTileSchema.Size.LARGE -> SplitButtonDefaults.LargeContainerHeight
                SplitButtonTileSchema.Size.EXTRA_LARGE -> SplitButtonDefaults.ExtraLargeContainerHeight
            }
            val leadingShapes = SplitButtonDefaults.leadingButtonShapesFor(height)
            val trailingShapes = SplitButtonDefaults.trailingButtonShapesFor(height)
            val leadingPadding = SplitButtonDefaults.leadingButtonContentPaddingFor(height)
            val trailingPadding = SplitButtonDefaults.trailingButtonContentPaddingFor(height)
            val leadingIconSize = SplitButtonDefaults.leadingButtonIconSizeFor(height)
            val trailingIconSize = SplitButtonDefaults.trailingButtonIconSizeFor(height)
            val onClick = { triggerEvent(EventTriggers.onClick()) }
            val leadingContent: @Composable androidx.compose.foundation.layout.RowScope.() -> Unit = {
                icon?.let {
                    Icon(schema = it.copy(size = it.size ?: leadingIconSize.value.toInt()), modifier = Modifier.size(leadingIconSize))
                    Spacer(Modifier.width(ButtonDefaults.iconSpacingFor(height)))
                }
                Text(text, style = ButtonDefaults.textStyleFor(height))
            }
            val trailingContent: @Composable androidx.compose.foundation.layout.RowScope.() -> Unit = {
                Icon(
                    name = if (menuExpanded) "keyboard_arrow_up" else "keyboard_arrow_down",
                    size = trailingIconSize,
                    modifier = Modifier.size(trailingIconSize)
                )
            }
            val onToggle = { checked: Boolean -> menuExpanded = checked }

            SplitButtonLayout(
                leadingButton = {
                    when (buttonType) {
                        SplitButtonTileSchema.Type.FILLED -> SplitButtonDefaults.LeadingButton(
                            onClick = onClick, modifier = Modifier.heightIn(min = height), enabled = isEnabled, shapes = leadingShapes,
                            contentPadding = leadingPadding, content = leadingContent
                        )
                        SplitButtonTileSchema.Type.TONAL -> SplitButtonDefaults.TonalLeadingButton(
                            onClick = onClick, modifier = Modifier.heightIn(min = height), enabled = isEnabled, shapes = leadingShapes,
                            contentPadding = leadingPadding, content = leadingContent
                        )
                        SplitButtonTileSchema.Type.ELEVATED -> SplitButtonDefaults.ElevatedLeadingButton(
                            onClick = onClick, modifier = Modifier.heightIn(min = height), enabled = isEnabled, shapes = leadingShapes,
                            contentPadding = leadingPadding, content = leadingContent
                        )
                        SplitButtonTileSchema.Type.OUTLINED -> SplitButtonDefaults.OutlinedLeadingButton(
                            onClick = onClick, modifier = Modifier.heightIn(min = height), enabled = isEnabled, shapes = leadingShapes,
                            contentPadding = leadingPadding, content = leadingContent
                        )
                    }
                },
                trailingButton = {
                    when (buttonType) {
                        SplitButtonTileSchema.Type.FILLED -> SplitButtonDefaults.TrailingButton(
                            checked = menuExpanded, onCheckedChange = onToggle, modifier = Modifier.heightIn(min = height), enabled = isEnabled,
                            shapes = trailingShapes, contentPadding = trailingPadding, content = trailingContent
                        )
                        SplitButtonTileSchema.Type.TONAL -> SplitButtonDefaults.TonalTrailingButton(
                            checked = menuExpanded, onCheckedChange = onToggle, modifier = Modifier.heightIn(min = height), enabled = isEnabled,
                            shapes = trailingShapes, contentPadding = trailingPadding, content = trailingContent
                        )
                        SplitButtonTileSchema.Type.ELEVATED -> SplitButtonDefaults.ElevatedTrailingButton(
                            checked = menuExpanded, onCheckedChange = onToggle, modifier = Modifier.heightIn(min = height), enabled = isEnabled,
                            shapes = trailingShapes, contentPadding = trailingPadding, content = trailingContent
                        )
                        SplitButtonTileSchema.Type.OUTLINED -> SplitButtonDefaults.OutlinedTrailingButton(
                            checked = menuExpanded, onCheckedChange = onToggle, modifier = Modifier.heightIn(min = height), enabled = isEnabled,
                            shapes = trailingShapes, contentPadding = trailingPadding, content = trailingContent
                        )
                    }
                    DropdownMenu(expanded = menuExpanded, onDismissRequest = { menuExpanded = false }) {
                        items.forEach { item ->
                            DropdownMenuItem(
                                modifier = Modifier.testTag(itemTestTag(tileId, item.id)),
                                text = { Text(item.label) },
                                leadingIcon = item.icon?.let { schema -> { Icon(schema.copy(size = schema.size ?: 24)) } },
                                enabled = item.enabled ?: true,
                                onClick = {
                                    menuExpanded = false
                                    triggerEvent(EventTriggers.onSplitButtonItemClick(item.id))
                                }
                            )
                        }
                    }
                },
                modifier = Modifier
                    .visible(isVisible())
                    .testTag(tileSchema.id)
                    .styledWith(style)
            )
        }
    }
}
