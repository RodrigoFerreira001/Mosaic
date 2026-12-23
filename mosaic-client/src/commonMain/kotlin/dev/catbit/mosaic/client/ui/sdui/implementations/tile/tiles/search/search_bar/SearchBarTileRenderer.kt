package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.search.search_bar

import androidx.compose.ui.platform.testTag
import dev.catbit.mosaic.core.data.schemas.tile.TileSchema
import dev.catbit.mosaic.client.ui.sdui.foundation.local_providers.LocalRowScope
import dev.catbit.mosaic.client.ui.sdui.foundation.local_providers.LocalLazyItemScope
import dev.catbit.mosaic.client.ui.sdui.foundation.local_providers.LocalFlowRowScope
import dev.catbit.mosaic.client.ui.sdui.foundation.local_providers.LocalColumnScope
import dev.catbit.mosaic.client.ui.sdui.foundation.local_providers.LocalBoxScope
import dev.catbit.mosaic.client.extensions.toDp
import dev.catbit.mosaic.client.extensions.toComposeShape
import dev.catbit.mosaic.client.extensions.toComposeColor
import dev.catbit.mosaic.client.extensions.toBorderStroke
import androidx.compose.ui.window.PopupProperties
import kotlinx.collections.immutable.ImmutableList
import androidx.compose.ui.window.Popup
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.layout.onSizeChanged
import androidx.navigationevent.NavigationEventInfo
import androidx.navigationevent.compose.NavigationBackHandler
import androidx.navigationevent.compose.rememberNavigationEventState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.rememberCoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.BorderStroke
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.visible
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SearchBarDefaults
import androidx.compose.material3.SearchBarDefaults.inputFieldColors
import androidx.compose.material3.Surface
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.contentColorFor
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.takeOrElse
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import dev.catbit.material_symbols.MaterialSymbolStyle
import dev.catbit.mosaic.client.extensions.textOrNull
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

object SearchBarTileRenderer : TileRenderer<SearchBarTileSchema> {

    private const val DismissDelayMillis = 250L

    @Composable
    override fun TileRenderingScope.Render(
        tileSchema: SearchBarTileSchema,
    ) {
        with(tileSchema) {
            val suggestionTiles = suggestions
            val isExpanded = expanded == true && !suggestionTiles.isNullOrEmpty()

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
                if ((expanded == true) != target) dispatchEvent(SearchBarTileEvents.OnExpandedChanged(target))
            }

            NavigationBackHandler(
                state = rememberNavigationEventState(currentInfo = NavigationEventInfo.None),
                isBackEnabled = isExpanded,
                onBackCompleted = { setExpanded(false) }
            )

            SearchBar(
                modifier = Modifier
                    .visible(isVisible())
                    .testTag(tileSchema.id)
                    .styledWith(style),
                shape = shape?.toComposeShape(),
                color = containerColor?.toComposeColor(),
                contentColor = contentColor?.toComposeColor(),
                tonalElevation = tonalElevation?.toDp() ?: 0.dp,
                shadowElevation = shadowElevation?.toDp() ?: 0.dp,
                border = border?.toBorderStroke(),
                onFocused = { if (!suggestionTiles.isNullOrEmpty()) setExpanded(true) },
                dropdown = if (isExpanded && suggestionTiles != null) {
                    { surface ->
                        SuggestionsDropdown(
                            tiles = suggestionTiles,
                            surface = surface,
                            onDismiss = { setExpanded(false) }
                        )
                    }
                } else null,
                query = query,
                onQueryChange = {
                    dispatchEvent(SearchBarTileEvents.OnQueryChanged(it))
                    triggerEvent(
                        trigger = EventTriggers.onQueryChanged(),
                        data = it
                    )
                },
                onSearch = {
                    setExpanded(false)
                    triggerEvent(
                        trigger = EventTriggers.onSearch(),
                        data = query
                    )
                },
                placeholder = placeholder.textOrNull(),
                leadingIcon = leadingIcon?.let {
                    @Composable {
                        RenderChild(it)
                    }
                },
                trailingIcon = {
                    Box(
                        contentAlignment = Alignment.Center
                    ) {
                        AnimatedVisibility(
                            visible = query.isNotEmpty(),
                            enter = fadeIn(),
                            exit = fadeOut(),
                        ) {
                            IconButton(
                                modifier = Modifier.handPointer(),
                                onClick = {
                                    dispatchEvent(SearchBarTileEvents.OnQueryCleared)
                                    triggerEvent(EventTriggers.onQueryCleared())
                                    triggerEvent(EventTriggers.onQueryChanged(), data = "")
                                }
                            ) {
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
                        AnimatedVisibility(
                            visible = query.isEmpty(),
                            enter = fadeIn(),
                            exit = fadeOut(),
                        ) {
                            trailingIcon?.let {
                                RenderChild(it)
                            }
                        }
                    }
                }
            )
        }
    }

    @Composable
    @OptIn(ExperimentalMaterial3Api::class)
    private fun SearchBar(
        modifier: Modifier = Modifier,
        query: String,
        onQueryChange: (String) -> Unit,
        onSearch: ((String) -> Unit)? = null,
        placeholder: (@Composable () -> Unit)? = null,
        leadingIcon: (@Composable () -> Unit)? = null,
        trailingIcon: (@Composable () -> Unit)? = null,
        enabled: Boolean = true,
        interactionSource: MutableInteractionSource? = null,
        shape: Shape? = null,
        color: Color? = null,
        contentColor: Color? = null,
        tonalElevation: Dp = 0.dp,
        shadowElevation: Dp = 0.dp,
        border: BorderStroke? = null,
        onFocused: () -> Unit = {},
        dropdown: (@Composable (SearchBarSurface) -> Unit)? = null
    ) {
        val resolvedShape = shape ?: MaterialTheme.shapes.extraLarge
        val resolvedColor = color ?: MaterialTheme.colorScheme.surfaceContainerHigh
        val resolvedContentColor = contentColor ?: contentColorFor(resolvedColor)

        Surface(
            shape = resolvedShape,
            color = resolvedColor,
            contentColor = resolvedContentColor,
            tonalElevation = tonalElevation,
            shadowElevation = shadowElevation,
            border = border,
            modifier = modifier.height(56.dp)
        ) {
            @Suppress("NAME_SHADOWING")
            val interactionSource = interactionSource ?: remember { MutableInteractionSource() }

            val focused = interactionSource.collectIsFocusedAsState().value
            LaunchedEffect(focused) { if (focused) onFocused() }
            var fieldWidth by remember { mutableStateOf(0) }
            val focusRequester = remember { FocusRequester() }

            val fieldContentColor = contentColor
                ?: color?.let { MaterialTheme.colorScheme.contentColorFor(it) }
                ?: Color.Unspecified
            val colors = inputFieldColors(
                focusedTextColor = fieldContentColor,
                unfocusedTextColor = fieldContentColor,
                focusedLeadingIconColor = fieldContentColor,
                unfocusedLeadingIconColor = fieldContentColor,
                focusedTrailingIconColor = fieldContentColor,
                unfocusedTrailingIconColor = fieldContentColor,
                focusedPlaceholderColor = fieldContentColor,
                unfocusedPlaceholderColor = fieldContentColor
            )

            val textColor =
                LocalTextStyle.current.color.takeOrElse {
                    colors.textColor(
                        enabled,
                        isError = false,
                        focused = focused
                    )
                }

            if (dropdown != null) {
                dropdown(SearchBarSurface(resolvedShape, resolvedColor, resolvedContentColor, tonalElevation, shadowElevation, border, fieldWidth))
            }

            BasicTextField(
                value = query,
                onValueChange = onQueryChange,
                modifier = Modifier
                    .fillMaxSize()
                    .onSizeChanged { fieldWidth = it.width }
                    .focusRequester(focusRequester),
                enabled = enabled,
                singleLine = true,
                textStyle = LocalTextStyle.current.merge(TextStyle(color = textColor)),
                cursorBrush = SolidColor(colors.cursorColor(isError = false)),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                keyboardActions = KeyboardActions(onSearch = { onSearch?.invoke(query) }),
                interactionSource = interactionSource,
                decorationBox =
                    @Composable { innerTextField ->
                        TextFieldDefaults.DecorationBox(
                            value = query,
                            innerTextField = innerTextField,
                            enabled = enabled,
                            singleLine = true,
                            visualTransformation = VisualTransformation.None,
                            interactionSource = interactionSource,
                            placeholder = placeholder,
                            leadingIcon =
                                leadingIcon?.let { leading ->
                                    { Box(Modifier.offset(x = 4.dp)) { leading() } }
                                },
                            trailingIcon =
                                trailingIcon?.let { trailing ->
                                    { Box(Modifier.offset(x = -(4.dp))) { trailing() } }
                                },
                            shape = SearchBarDefaults.inputFieldShape,
                            colors = colors,
                            contentPadding = TextFieldDefaults.contentPaddingWithoutLabel(),
                            container = {},
                        )
                    }
            )
        }
    }

    private class SearchBarSurface(
        val shape: Shape,
        val color: Color,
        val contentColor: Color,
        val tonalElevation: Dp,
        val shadowElevation: Dp,
        val border: BorderStroke?,
        val widthPx: Int
    )

    @Composable
    private fun TileRenderingScope.SuggestionsDropdown(
        tiles: ImmutableList<TileSchema>,
        surface: SearchBarSurface,
        onDismiss: () -> Unit
    ) {
        val fieldHeightPx = with(LocalDensity.current) { 56.dp.roundToPx() }
        val scope = rememberCoroutineScope()
        var pendingDismiss by remember { mutableStateOf<Job?>(null) }

        Popup(
            alignment = Alignment.TopStart,
            offset = IntOffset(0, fieldHeightPx),
            onDismissRequest = {
                pendingDismiss?.cancel()
                // The outside-press arrives before the click on a suggestion completes; closing at once would drop the tap
                pendingDismiss = scope.launch {
                    delay(DismissDelayMillis)
                    onDismiss()
                }
            },
            properties = PopupProperties(focusable = false, dismissOnBackPress = false, dismissOnClickOutside = true)
        ) {
            Surface(
                modifier = Modifier.width(with(LocalDensity.current) { surface.widthPx.toDp() }),
                shape = surface.shape,
                color = surface.color,
                contentColor = surface.contentColor,
                tonalElevation = surface.tonalElevation,
                shadowElevation = surface.shadowElevation,
                border = surface.border
            ) {
                Column {
                    CompositionLocalProvider(
                        LocalColumnScope provides this,
                        LocalBoxScope provides null,
                        LocalRowScope provides null,
                        LocalFlowRowScope provides null,
                        LocalLazyItemScope provides null
                    ) {
                        RenderChildren(tiles)
                    }
                }
            }
        }
    }
}
