package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.internal.screen

import dev.catbit.mosaic.client.ui.sdui.foundation.local_providers.ProvideParentScope
import androidx.compose.ui.platform.testTag
import dev.catbit.mosaic.core.data.schemas.tile.style.SnackbarAppearanceSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.SheetAppearanceSchema
import dev.catbit.mosaic.client.extensions.toDp
import dev.catbit.mosaic.client.extensions.toComposeShape
import dev.catbit.mosaic.client.extensions.toComposeColor
import androidx.compose.ui.graphics.Color
import androidx.compose.material3.contentColorFor
import androidx.compose.material3.SnackbarVisuals
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarDefaults
import androidx.compose.material3.Snackbar
import androidx.compose.runtime.CompositionLocalProvider
import dev.catbit.mosaic.client.ui.sdui.foundation.local_providers.TopAppBarScrollBehaviorHolder
import dev.catbit.mosaic.client.ui.sdui.foundation.local_providers.LocalTopAppBarScrollBehaviorHolder
import dev.catbit.mosaic.client.ui.modifiers.thenIfNotNull
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.material3.BasicAlertDialog
import androidx.compose.material3.BottomSheet
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.ModalBottomSheetProperties
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Surface
import androidx.compose.material3.rememberDrawerState
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupPositionProvider
import androidx.compose.ui.window.PopupProperties
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.LifecycleStartEffect
import dev.catbit.mosaic.client.extensions.observeScreenTileBroadcastChannel
import dev.catbit.mosaic.client.extensions.observeSystemBroadcastChannel
import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.renderer.TileRenderer
import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.renderer.TileRenderingScope
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import kotlin.time.Duration.Companion.seconds
import kotlinx.collections.immutable.ImmutableList
import dev.catbit.mosaic.client.ui.sdui.foundation.events.OverlayKey
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

object ScreenTileRenderer : TileRenderer<ScreenTileSchema> {

    @Composable
    override fun TileRenderingScope.Render(tileSchema: ScreenTileSchema) {

        LaunchedEffect(tileSchema.state) {
            triggerEvent(
                trigger = EventTriggers.onDisplay()
            )
        }

        LifecycleStartEffect(tileSchema.state) {
            triggerEvent(
                trigger = EventTriggers.onScreenStart()
            )

            onStopOrDispose {
                triggerEvent(
                    trigger = EventTriggers.onScreenStop()
                )
            }
        }

        LifecycleResumeEffect(tileSchema.state) {
            triggerEvent(
                trigger = EventTriggers.onResume()
            )

            onPauseOrDispose {
                triggerEvent(
                    trigger = EventTriggers.onPause()
                )
            }
        }

        with(tileSchema) {

            val coroutineScope = rememberCoroutineScope()
            val hasNavigationDrawer = navigationDrawerTiles != null
            val navigationDrawerState = key(hasNavigationDrawer) { rememberDrawerState(DrawerValue.Closed) }
            val latestNavigationDrawerState by rememberUpdatedState(navigationDrawerState)
            val snackbarHostState = remember { SnackbarHostState() }
            val scrollBehaviorHolder = remember { TopAppBarScrollBehaviorHolder() }

            observeScreenTileBroadcastChannel<ScreenTileScreenTilesBroadcastData>(
                filterByTileId = false
            ) { data ->
                when (data) {
                    is ScreenTileScreenTilesBroadcastData.DisplaySnackbar -> coroutineScope.launch {
                        val result = snackbarHostState.showSnackbar(
                            StyledSnackbarVisuals(
                                message = data.message,
                                actionLabel = data.actionLabel,
                                duration = data.duration,
                                appearance = data.appearance
                            )
                        )
                        when (result) {
                            SnackbarResult.Dismissed -> data.onDismiss?.invoke()
                            SnackbarResult.ActionPerformed -> data.onAction?.invoke()
                        }
                    }

                    is ScreenTileScreenTilesBroadcastData.DismissSnackbar -> coroutineScope.launch {
                        snackbarHostState.currentSnackbarData?.dismiss()
                    }

                    is ScreenTileScreenTilesBroadcastData.DisplayNavigationDrawer -> coroutineScope.launch {
                        latestNavigationDrawerState.open()
                    }

                    is ScreenTileScreenTilesBroadcastData.DismissNavigationDrawer -> coroutineScope.launch {
                        latestNavigationDrawerState.close()
                    }
                }
            }

            observeSystemBroadcastChannel(tileSchema) { data ->
                triggerEvent(
                    trigger = EventTriggers.onSystemBroadcast(data.broadcastId),
                    data = data.data
                )
            }

            ModalNavigationDrawer(
                modifier = Modifier
                    .fillMaxSize()
                    .testTag(tileSchema.id),
                drawerState = navigationDrawerState,
                gesturesEnabled = navigationDrawerTiles != null,
                drawerContent = {
                    navigationDrawerTiles?.let {
                        ModalDrawerSheet {
                            ProvideParentScope { RenderChildren(it) }
                        }
                    }
                }
            ) {
                Surface(
                    modifier = Modifier.fillMaxSize()
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .thenIfNotNull(scrollBehaviorHolder.behavior) { Modifier.nestedScroll(it.nestedScrollConnection) },
                    ) {
                        CompositionLocalProvider(LocalTopAppBarScrollBehaviorHolder provides scrollBehaviorHolder) {
                            ProvideParentScope { RenderChildren(tiles) }
                        }
                        StackableOverlays(stackableOverlays)
                        SnackbarOverlay(snackbarHostState)
                    }
                }
            }
        }
    }

    @Composable
    private fun TileRenderingScope.StackableOverlays(
        overlays: ImmutableList<ScreenTileSchema.OverlayEntry>,
    ) {
        overlays.forEach { entry ->
            val overlay = entry.overlay
            val instanceKey = OverlayKey(overlay.kind, entry.id)
            val instance = entry.instance
            key(instanceKey, instance) {
                when (overlay) {
                    is ScreenTileSchema.StackableOverlay.BottomSheet -> BottomSheetOverlay(
                        instanceKey = instanceKey,
                        instance = instance,
                        overlay = overlay
                    )

                    is ScreenTileSchema.StackableOverlay.ModalBottomSheet -> ModalBottomSheetOverlay(
                        instanceKey = instanceKey,
                        instance = instance,
                        overlay = overlay
                    )

                    is ScreenTileSchema.StackableOverlay.Dialog -> DialogOverlay(
                        instanceKey = instanceKey,
                        instance = instance,
                        overlay = overlay
                    )
                }
            }
        }
    }

    @Composable
    @OptIn(ExperimentalMaterial3Api::class)
    private fun TileRenderingScope.BottomSheetOverlay(
        instanceKey: OverlayKey,
        instance: String,
        overlay: ScreenTileSchema.StackableOverlay.BottomSheet
    ) {
        val sheetState = rememberModalBottomSheetState(
            skipPartiallyExpanded = !overlay.allowsPartialExpansion
        )

        val finish = {
            dispatchEvent(ScreenTileEvents.OnDismissOverlayFinished(instanceKey, instance))
        }

        LaunchedEffect(instanceKey, instance) {
            dispatchEvent(ScreenTileEvents.OnOverlayDisplayed(instanceKey, instance))
        }

        LaunchedEffect(Unit) {
            sheetState.show()
        }

        LaunchedEffect(overlay.isDismissing) {
            if (overlay.isDismissing) {
                runCatching { sheetState.hide() }
                finish()
            }
        }

        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.TopCenter
        ) {
            BottomSheet(
                onDismissRequest = finish,
                state = sheetState,
                maxWidth = overlay.appearance?.maxWidth?.dp ?: 400.dp,
                dragHandle = null,
                gesturesEnabled = overlay.isCancellable,
                backHandlerEnabled = overlay.isCancellable,
                shape = overlay.appearance?.shape?.toComposeShape() ?: BottomSheetDefaults.ExpandedShape,
                containerColor = sheetContainer(overlay.appearance),
                contentColor = overlay.appearance?.contentColor?.toComposeColor() ?: contentColorFor(sheetContainer(overlay.appearance)),
                tonalElevation = overlay.appearance?.tonalElevation?.toDp() ?: BottomSheetDefaults.Elevation
            ) {
                SheetContent(
                    isCancellable = overlay.isCancellable,
                    fill = overlay.fill,
                    dragHandle = overlay.appearance?.dragHandle
                ) {
                    ProvideParentScope { RenderChildren(overlay.tiles) }
                }
            }
        }
    }

    @Composable
    @OptIn(ExperimentalMaterial3Api::class)
    private fun TileRenderingScope.ModalBottomSheetOverlay(
        instanceKey: OverlayKey,
        instance: String,
        overlay: ScreenTileSchema.StackableOverlay.ModalBottomSheet
    ) {
        val sheetState = rememberModalBottomSheetState(
            skipPartiallyExpanded = !overlay.allowsPartialExpansion
        )

        val finish = {
            dispatchEvent(ScreenTileEvents.OnDismissOverlayFinished(instanceKey, instance))
        }

        LaunchedEffect(instanceKey, instance) {
            dispatchEvent(ScreenTileEvents.OnOverlayDisplayed(instanceKey, instance))
        }

        LaunchedEffect(Unit) {
            sheetState.show()
        }

        LaunchedEffect(overlay.isDismissing) {
            if (overlay.isDismissing) {
                runCatching { sheetState.hide() }
                finish()
            }
        }

        ModalBottomSheet(
            onDismissRequest = finish,
            sheetState = sheetState,
            sheetMaxWidth = overlay.appearance?.maxWidth?.dp ?: 400.dp,
            dragHandle = null,
            sheetGesturesEnabled = overlay.isCancellable,
            shape = overlay.appearance?.shape?.toComposeShape() ?: BottomSheetDefaults.ExpandedShape,
            containerColor = sheetContainer(overlay.appearance),
            contentColor = overlay.appearance?.contentColor?.toComposeColor() ?: contentColorFor(sheetContainer(overlay.appearance)),
            tonalElevation = overlay.appearance?.tonalElevation?.toDp() ?: 0.dp,
            scrimColor = overlay.appearance?.scrimColor?.toComposeColor() ?: BottomSheetDefaults.ScrimColor,
            properties = ModalBottomSheetProperties(
                shouldDismissOnBackPress = overlay.isCancellable,
                shouldDismissOnClickOutside = overlay.isCancellable
            )
        ) {
            SheetContent(
                isCancellable = overlay.isCancellable,
                fill = overlay.fill,
                dragHandle = overlay.appearance?.dragHandle
            ) {
                ProvideParentScope { RenderChildren(overlay.tiles) }
            }
        }
    }

    @OptIn(ExperimentalMaterial3Api::class)
    @Composable
    private fun sheetContainer(appearance: SheetAppearanceSchema?): Color =
        appearance?.containerColor?.toComposeColor() ?: BottomSheetDefaults.ContainerColor

    @OptIn(ExperimentalMaterial3Api::class)
    @Composable
    private fun SheetContent(
        isCancellable: Boolean,
        fill: Boolean,
        dragHandle: Boolean?,
        content: @Composable ColumnScope.() -> Unit
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .then(if (fill) Modifier.fillMaxHeight() else Modifier)
        ) {
            when {
                dragHandle == false -> Unit
                dragHandle == true || isCancellable -> Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    BottomSheetDefaults.DragHandle()
                }

                else -> Box(modifier = Modifier.size(44.dp))
            }
            content()
        }
    }

    @Composable
    @OptIn(ExperimentalMaterial3Api::class)
    private fun TileRenderingScope.DialogOverlay(
        instanceKey: OverlayKey,
        instance: String,
        overlay: ScreenTileSchema.StackableOverlay.Dialog
    ) {
        val finish = {
            dispatchEvent(ScreenTileEvents.OnDismissOverlayFinished(instanceKey, instance))
        }

        LaunchedEffect(instanceKey, instance) {
            dispatchEvent(ScreenTileEvents.OnOverlayDisplayed(instanceKey, instance))
        }

        LaunchedEffect(overlay.isDismissing) {
            if (overlay.isDismissing) finish()
        }

        val dialogContainer = overlay.appearance?.containerColor?.toComposeColor() ?: MaterialTheme.colorScheme.surface

        BasicAlertDialog(
            onDismissRequest = { if (overlay.isCancellable) finish() },
            properties = DialogProperties(
                dismissOnBackPress = overlay.isCancellable,
                dismissOnClickOutside = overlay.isCancellable,
                usePlatformDefaultWidth = overlay.usePlatformDefaultWidth
            )
        ) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .wrapContentHeight(),
                shape = overlay.appearance?.shape?.toComposeShape() ?: MaterialTheme.shapes.large,
                color = dialogContainer,
                contentColor = overlay.appearance?.contentColor?.toComposeColor() ?: contentColorFor(dialogContainer),
                tonalElevation = overlay.appearance?.tonalElevation?.toDp() ?: 0.dp
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp)
                ) {
                    ProvideParentScope { RenderChildren(overlay.tiles) }
                }
            }
        }
    }

    @Composable
    private fun SnackbarOverlay(
        hostState: SnackbarHostState,
        bottomPadding: Dp = 24.dp
    ) {
        val snackbarData = hostState.currentSnackbarData
        var isLayerVisible by remember { mutableStateOf(false) }

        LaunchedEffect(snackbarData) {
            if (snackbarData != null) {
                isLayerVisible = true
            } else {
                delay(snackbarLayerGraceMillis)
                isLayerVisible = false
            }
        }

        if (!isLayerVisible) return

        val bottomPaddingPx = with(LocalDensity.current) { bottomPadding.roundToPx() }

        Popup(
            popupPositionProvider = remember(bottomPaddingPx) {
                BottomCenterPositionProvider(bottomPaddingPx)
            },
            properties = PopupProperties(focusable = false)
        ) {
            SnackbarHost(hostState) { snackbarData ->
                val appearance = (snackbarData.visuals as? StyledSnackbarVisuals)?.appearance
                Snackbar(
                    snackbarData = snackbarData,
                    shape = appearance?.shape?.toComposeShape() ?: SnackbarDefaults.shape,
                    containerColor = appearance?.containerColor?.toComposeColor() ?: SnackbarDefaults.color,
                    contentColor = appearance?.contentColor?.toComposeColor() ?: SnackbarDefaults.contentColor,
                    actionColor = appearance?.actionContentColor?.toComposeColor() ?: SnackbarDefaults.actionColor,
                    actionContentColor = appearance?.actionContentColor?.toComposeColor() ?: SnackbarDefaults.actionContentColor,
                    dismissActionContentColor = appearance?.dismissActionContentColor?.toComposeColor() ?: SnackbarDefaults.dismissActionContentColor
                )
            }
        }
    }

    private val snackbarLayerGraceMillis = 0.2.seconds

    private class BottomCenterPositionProvider(
        private val bottomPaddingPx: Int
    ) : PopupPositionProvider {
        override fun calculatePosition(
            anchorBounds: IntRect,
            windowSize: IntSize,
            layoutDirection: LayoutDirection,
            popupContentSize: IntSize
        ) = IntOffset(
            x = (windowSize.width - popupContentSize.width) / 2,
            y = windowSize.height - popupContentSize.height - bottomPaddingPx
        )
    }

    private class StyledSnackbarVisuals(
        override val message: String,
        override val actionLabel: String?,
        override val duration: SnackbarDuration,
        val appearance: SnackbarAppearanceSchema?
    ) : SnackbarVisuals {
        override val withDismissAction: Boolean = false
    }
}
