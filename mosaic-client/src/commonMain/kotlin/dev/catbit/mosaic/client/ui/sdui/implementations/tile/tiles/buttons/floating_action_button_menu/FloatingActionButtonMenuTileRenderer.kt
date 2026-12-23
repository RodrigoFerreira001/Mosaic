package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.buttons.floating_action_button_menu

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.visible
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FloatingActionButtonMenu
import androidx.compose.material3.FloatingActionButtonMenuItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.contentColorFor
import androidx.compose.material3.ToggleFloatingActionButton
import androidx.compose.material3.ToggleFloatingActionButtonDefaults
import androidx.compose.material3.ToggleFloatingActionButtonDefaults.animateIcon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import dev.catbit.mosaic.client.extensions.toAlignment
import dev.catbit.mosaic.client.extensions.toComposeColor
import dev.catbit.mosaic.client.ui.composables.icon.Icon
import dev.catbit.mosaic.client.ui.modifiers.itemTestTag
import dev.catbit.mosaic.client.ui.modifiers.styledWith
import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.renderer.TileRenderer
import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.renderer.TileRenderingScope
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import dev.catbit.mosaic.core.data.schemas.icon.IconSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.buttons.FloatingActionButtonMenuTileSchema

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
object FloatingActionButtonMenuTileRenderer : TileRenderer<FloatingActionButtonMenuTileSchema> {

    private val closeIcon = IconSchema(name = "close")

    @Composable
    override fun TileRenderingScope.Render(
        tileSchema: FloatingActionButtonMenuTileSchema,
    ) {
        with(tileSchema) {
            val isExpanded = expanded == true

            var previousExpanded by remember { mutableStateOf(isExpanded) }
            LaunchedEffect(isExpanded) {
                if (isExpanded != previousExpanded) {
                    previousExpanded = isExpanded
                    triggerEvent(if (isExpanded) EventTriggers.onCheck() else EventTriggers.onUncheck())
                }
            }

            val setExpanded: (Boolean) -> Unit = { target ->
                if (isExpanded != target) dispatchEvent(FloatingActionButtonMenuTileEvents.OnExpandedChanged(target))
            }
            val colorScheme = MaterialTheme.colorScheme
            val containerSize = when (size) {
                FloatingActionButtonMenuTileSchema.Size.MEDIUM -> ToggleFloatingActionButtonDefaults.containerSizeMedium()
                FloatingActionButtonMenuTileSchema.Size.LARGE -> ToggleFloatingActionButtonDefaults.containerSizeLarge()
                else -> ToggleFloatingActionButtonDefaults.containerSize()
            }
            val cornerRadius = when (size) {
                FloatingActionButtonMenuTileSchema.Size.MEDIUM -> ToggleFloatingActionButtonDefaults.containerCornerRadiusMedium()
                FloatingActionButtonMenuTileSchema.Size.LARGE -> ToggleFloatingActionButtonDefaults.containerCornerRadiusLarge()
                else -> ToggleFloatingActionButtonDefaults.containerCornerRadius()
            }
            val iconSize = when (size) {
                FloatingActionButtonMenuTileSchema.Size.MEDIUM -> ToggleFloatingActionButtonDefaults.iconSizeMedium()
                FloatingActionButtonMenuTileSchema.Size.LARGE -> ToggleFloatingActionButtonDefaults.iconSizeLarge()
                else -> ToggleFloatingActionButtonDefaults.iconSize()
            }

            val defaultIconColor = ToggleFloatingActionButtonDefaults.iconColor()
            val menuAlignment = itemsAlignment?.toAlignment() ?: Alignment.End
            Box(
                modifier = Modifier
                    .visible(isVisible())
                    .testTag(tileSchema.id)
                    .styledWith(style),
                contentAlignment = when (menuAlignment) {
                    Alignment.Start -> Alignment.BottomStart
                    Alignment.CenterHorizontally -> Alignment.BottomCenter
                    else -> Alignment.BottomEnd
                }
            ) {
            FloatingActionButtonMenu(
                expanded = isExpanded,
                button = {
                    ToggleFloatingActionButton(
                        checked = isExpanded,
                        onCheckedChange = setExpanded,
                        containerColor = ToggleFloatingActionButtonDefaults.containerColor(
                            initialColor = buttonContainerColor?.toComposeColor() ?: colorScheme.primaryContainer,
                            finalColor = buttonCheckedContainerColor?.toComposeColor() ?: colorScheme.primary
                        ),
                        contentAlignment = when (menuAlignment) {
                            Alignment.Start -> Alignment.TopStart
                            Alignment.CenterHorizontally -> Alignment.TopCenter
                            else -> Alignment.TopEnd
                        },
                        containerSize = containerSize,
                        containerCornerRadius = cornerRadius
                    ) {
                        val glyph = if (checkedProgress > 0.5f) checkedIcon ?: closeIcon else icon
                        Icon(
                            schema = glyph.copy(size = iconSize(checkedProgress).value.toInt()),
                            modifier = Modifier.animateIcon(
                                checkedProgress = { checkedProgress },
                                color = ToggleFloatingActionButtonDefaults.iconColor(
                                    initialColor = icon.color?.toComposeColor() ?: defaultIconColor(0f),
                                    finalColor = checkedIcon?.color?.toComposeColor() ?: defaultIconColor(1f)
                                ),
                                size = iconSize
                            )
                        )
                    }
                },
                horizontalAlignment = menuAlignment
            ) {
                items.forEach { item ->
                    with(item) {
                        val container = containerColor?.toComposeColor() ?: colorScheme.primaryContainer
                        FloatingActionButtonMenuItem(
                            modifier = Modifier.testTag(itemTestTag(tileId, id)),
                            onClick = {
                                setExpanded(false)
                                triggerEvent(EventTriggers.onFabMenuItemClick(id))
                            },
                            text = { Text(label) },
                            icon = { Icon(schema = icon.copy(size = icon.size ?: 24)) },
                            containerColor = container,
                            contentColor = contentColor?.toComposeColor() ?: contentColorFor(container)
                        )
                    }
                }
            }
            }
        }
    }
}