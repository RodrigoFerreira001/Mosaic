package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.search.expanded_full_screen_search_bar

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
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.platform.testTag
import kotlinx.coroutines.launch
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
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
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.compose.material3.ExpandedFullScreenSearchBar
import androidx.compose.material3.SearchBar
import androidx.compose.material3.SearchBarValue
import androidx.compose.material3.rememberSearchBarState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.window.DialogProperties
import dev.catbit.mosaic.core.data.schemas.tile.tiles.search.ExpandedFullScreenSearchBarTileSchema
import kotlinx.coroutines.flow.drop

@OptIn(ExperimentalMaterial3Api::class)
object ExpandedFullScreenSearchBarTileRenderer : TileRenderer<ExpandedFullScreenSearchBarTileSchema> {

    @Composable
    override fun TileRenderingScope.Render(
        tileSchema: ExpandedFullScreenSearchBarTileSchema,
    ) {
        with(tileSchema) {
            val isExpanded = expanded == true
            val currentlyExpanded by rememberUpdatedState(isExpanded)

            val state = rememberSearchBarState()
            val textFieldState = rememberTextFieldState(query)

            val sentQueries = remember { mutableListOf<String>() }
            var knownQuery by remember { mutableStateOf(query) }

            LaunchedEffect(query) {
                val sent = sentQueries.indexOf(query)
                if (sent >= 0) repeat(sent + 1) { sentQueries.removeAt(0) } else {
                    sentQueries.clear()
                    knownQuery = query
                    if (textFieldState.text.toString() != query) textFieldState.setTextAndPlaceCursorAtEnd(query)
                }
            }

            LaunchedEffect(textFieldState) {
                snapshotFlow { textFieldState.text.toString() }
                    .drop(1)
                    .collect { text ->
                        if (text != knownQuery) {
                            knownQuery = text
                            sentQueries += text
                            dispatchEvent(ExpandedFullScreenSearchBarTileEvents.OnQueryChanged(text))
                            triggerEvent(trigger = EventTriggers.onQueryChanged(), data = text)
                        }
                    }
            }

            LaunchedEffect(isExpanded) {
                if (isExpanded) state.animateToExpanded() else state.animateToCollapsed()
            }

            var previousExpanded by remember { mutableStateOf(isExpanded) }
            LaunchedEffect(isExpanded) {
                if (isExpanded != previousExpanded) {
                    previousExpanded = isExpanded
                    triggerEvent(
                        if (isExpanded) EventTriggers.onSearchBarExpand() else EventTriggers.onSearchBarCollapse()
                    )
                }
            }

            LaunchedEffect(state) {
                snapshotFlow { state.currentValue }
                    .drop(1)
                    .collect { value ->
                        val target = value == SearchBarValue.Expanded
                        if (target != currentlyExpanded) {
                            dispatchEvent(ExpandedFullScreenSearchBarTileEvents.OnExpandedChanged(target))
                        }
                    }
            }

            val colors = resolveColors(containerColor, dividerColor)
            val collapseScope = rememberCoroutineScope()
            val closesOnEscape = dismissOnBackPress ?: true
            val inputField: @Composable () -> Unit = {
                SearchBarDefaults.InputField(
                    modifier = Modifier
                        .fillMaxWidth()
                        .onPreviewKeyEvent { event ->
                            val escape = closesOnEscape && event.type == KeyEventType.KeyDown && event.key == Key.Escape
                            if (escape && state.currentValue == SearchBarValue.Expanded) {
                                collapseScope.launch { state.animateToCollapsed() }
                            }
                            escape && state.currentValue == SearchBarValue.Expanded
                        },
                    textFieldState = textFieldState,
                    searchBarState = state,
                    onSearch = { triggerEvent(trigger = EventTriggers.onSearch(), data = it) },
                    enabled = enabled ?: true,
                    placeholder = placeholder?.let { { Text(it) } },
                    leadingIcon = leadingIcon?.let { { ProvideParentScope { RenderChild(it) } } },
                    trailingIcon = {
                        TrailingSlot(query, clearIconStyle, trailingIcon, enabled ?: true) {
                            dispatchEvent(ExpandedFullScreenSearchBarTileEvents.OnQueryCleared)
                            triggerEvent(EventTriggers.onQueryCleared())
                            triggerEvent(EventTriggers.onQueryChanged(), data = "")
                        }
                    },
                    colors = colors.inputFieldColors
                )
            }
            val resolvedCollapsedShape = collapsedShape?.toComposeShape() ?: SearchBarDefaults.inputFieldShape
            val resolvedTonal = tonalElevation?.toDp() ?: SearchBarDefaults.TonalElevation
            val resolvedShadow = shadowElevation?.toDp() ?: SearchBarDefaults.ShadowElevation

            SearchBar(
                state = state,
                inputField = inputField,
                modifier = Modifier
                    .visible(isVisible())
                    .testTag(tileSchema.id)
                    .styledWith(style),
                shape = resolvedCollapsedShape,
                colors = colors,
                tonalElevation = resolvedTonal,
                shadowElevation = resolvedShadow
            )
            ExpandedFullScreenSearchBar(
                state = state,
                inputField = inputField,
                collapsedShape = resolvedCollapsedShape,
                colors = colors,
                tonalElevation = resolvedTonal,
                shadowElevation = resolvedShadow,
                properties = DialogProperties(
                    dismissOnBackPress = dismissOnBackPress ?: true,
                    dismissOnClickOutside = dismissOnClickOutside ?: true
                )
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
