package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.search.docked_search_bar

import dev.catbit.mosaic.client.ui.sdui.foundation.local_providers.ProvideParentScope
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.visible
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.IconButton
import androidx.compose.material3.SearchBarColors
import androidx.compose.material3.SearchBarDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import dev.catbit.material_symbols.MaterialSymbolStyle
import dev.catbit.mosaic.client.extensions.toComposeColor
import dev.catbit.mosaic.client.extensions.toComposeShape
import dev.catbit.mosaic.client.extensions.toDp
import dev.catbit.mosaic.client.generated.resources.Res
import dev.catbit.mosaic.client.generated.resources.mosaic_search_bar_clear_icon_description
import dev.catbit.mosaic.client.ui.composables.icon.Icon
import dev.catbit.mosaic.client.ui.modifiers.handPointer
import dev.catbit.mosaic.client.ui.modifiers.styledWith
import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.renderer.TileRenderer
import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.renderer.TileRenderingScope
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import dev.catbit.mosaic.core.data.schemas.tile.tiles.search.SearchBarTileSchema
import org.jetbrains.compose.resources.stringResource
import androidx.compose.material3.DockedSearchBar
import dev.catbit.mosaic.core.data.schemas.tile.tiles.search.DockedSearchBarTileSchema

@OptIn(ExperimentalMaterial3Api::class)
object DockedSearchBarTileRenderer : TileRenderer<DockedSearchBarTileSchema> {

    @Composable
    override fun TileRenderingScope.Render(
        tileSchema: DockedSearchBarTileSchema,
    ) {
        with(tileSchema) {
            val isExpanded = expanded == true

            var previousExpanded by remember { mutableStateOf(isExpanded) }
            LaunchedEffect(isExpanded) {
                if (isExpanded != previousExpanded) {
                    previousExpanded = isExpanded
                    triggerEvent(
                        if (isExpanded) EventTriggers.onSearchBarExpand() else EventTriggers.onSearchBarCollapse()
                    )
                }
            }

            val setExpanded: (Boolean) -> Unit = { target ->
                if (isExpanded != target) dispatchEvent(DockedSearchBarTileEvents.OnExpandedChanged(target))
            }
            val colors = resolveColors(containerColor, dividerColor)

            DockedSearchBar(
                inputField = {
                    SearchBarDefaults.InputField(
                        modifier = Modifier.fillMaxWidth(),
                        query = query,
                        onQueryChange = {
                            dispatchEvent(DockedSearchBarTileEvents.OnQueryChanged(it))
                            triggerEvent(trigger = EventTriggers.onQueryChanged(), data = it)
                        },
                        onSearch = {
                            setExpanded(false)
                            triggerEvent(trigger = EventTriggers.onSearch(), data = query)
                        },
                        expanded = isExpanded,
                        onExpandedChange = setExpanded,
                        enabled = enabled ?: true,
                        placeholder = placeholder?.let { { Text(it) } },
                        leadingIcon = leadingIcon?.let { { ProvideParentScope { RenderChild(it) } } },
                        trailingIcon = {
                            TrailingSlot(query, clearIconStyle, trailingIcon, enabled ?: true) {
                                dispatchEvent(DockedSearchBarTileEvents.OnQueryCleared)
                                triggerEvent(EventTriggers.onQueryCleared())
                                triggerEvent(EventTriggers.onQueryChanged(), data = "")
                            }
                        },
                        colors = colors.inputFieldColors
                    )
                },
                expanded = isExpanded,
                onExpandedChange = setExpanded,
                modifier = Modifier
                    .visible(isVisible())
                    .testTag(tileSchema.id)
                    .styledWith(style),
                shape = shape?.toComposeShape() ?: SearchBarDefaults.dockedShape,
                colors = colors,
                tonalElevation = tonalElevation?.toDp() ?: SearchBarDefaults.TonalElevation,
                shadowElevation = shadowElevation?.toDp() ?: SearchBarDefaults.ShadowElevation
            ) {
                suggestions?.let { ProvideParentScope { RenderChildren(it) } }
            }
        }
    }

    @Composable
    private fun TileRenderingScope.resolveColors(
        containerColor: dev.catbit.mosaic.core.data.schemas.color.ColorSchema?,
        dividerColor: dev.catbit.mosaic.core.data.schemas.color.ColorSchema?
    ): SearchBarColors {
        val base = SearchBarDefaults.colors()
        val container = containerColor?.toComposeColor()
        return SearchBarColors(
            containerColor = container ?: base.containerColor,
            dividerColor = dividerColor?.toComposeColor() ?: base.dividerColor,
            inputFieldColors = if (container == null) base.inputFieldColors else SearchBarDefaults.inputFieldColors(
                focusedContainerColor = container,
                unfocusedContainerColor = container,
                disabledContainerColor = container
            )
        )
    }

    @Composable
    private fun TileRenderingScope.TrailingSlot(
        query: String,
        clearIconStyle: SearchBarTileSchema.Style,
        trailingIcon: dev.catbit.mosaic.core.data.schemas.tile.TileSchema?,
        enabled: Boolean,
        onClear: () -> Unit
    ) {
        Box(contentAlignment = Alignment.Center) {
            AnimatedVisibility(visible = query.isNotEmpty(), enter = fadeIn(), exit = fadeOut()) {
                IconButton(modifier = Modifier.handPointer(), onClick = onClear, enabled = enabled) {
                    Icon(
                        name = "clear",
                        style = when (clearIconStyle) {
                            SearchBarTileSchema.Style.OUTLINED -> MaterialSymbolStyle.OUTLINED
                            SearchBarTileSchema.Style.ROUNDED -> MaterialSymbolStyle.ROUNDED
                            SearchBarTileSchema.Style.SHARP -> MaterialSymbolStyle.SHARP
                        },
                        contentDescription = stringResource(Res.string.mosaic_search_bar_clear_icon_description)
                    )
                }
            }
            AnimatedVisibility(visible = query.isEmpty(), enter = fadeIn(), exit = fadeOut()) {
                trailingIcon?.let { ProvideParentScope { RenderChild(it) } }
            }
        }
    }
}
