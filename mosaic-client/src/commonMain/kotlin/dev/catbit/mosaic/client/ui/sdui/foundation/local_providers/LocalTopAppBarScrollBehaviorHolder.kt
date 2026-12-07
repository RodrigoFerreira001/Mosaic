package dev.catbit.mosaic.client.ui.sdui.foundation.local_providers

import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.TopAppBarScrollBehavior
import androidx.compose.runtime.Stable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

/**
 * Holds the scroll behavior of the `TopAppBar` of one screen, so the screen can apply its
 * `nestedScrollConnection` to its content area. The bar sets [behavior] while it is composed and
 * clears it when it leaves, and with several bars the last one set wins.
 */
@Stable
@OptIn(ExperimentalMaterial3Api::class)
class TopAppBarScrollBehaviorHolder {
    var behavior: TopAppBarScrollBehavior? by mutableStateOf(null)
}

/**
 * Carries the current screen's [TopAppBarScrollBehaviorHolder], or `null` outside a screen. Provided
 * by `ScreenTileRenderer` around the screen's content and read by `TopAppBarTileRenderer`.
 */
val LocalTopAppBarScrollBehaviorHolder = compositionLocalOf<TopAppBarScrollBehaviorHolder?> { null }
