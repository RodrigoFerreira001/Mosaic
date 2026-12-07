package dev.catbit.mosaic.client.ui.sdui.foundation.local_providers

import androidx.compose.foundation.layout.BoxScope
import androidx.compose.runtime.compositionLocalOf

/**
 * Carries the direct parent's Compose `BoxScope` down the tree, or `null` when the parent is not a
 * `Box` — read by `Modifier.styledWith` to resolve a child's two-dimensional `align` and its
 * `matchParentSize`. Provided by every renderer that composes its children directly in a `Box`
 * (`Box`, `PullToRefresh`, `Shimmer`, `AdaptiveVisibility`, `Popup`, `Menu`, `SystemBroadcastListener`)
 * and reset to `null` by the containers whose children are not placed by a `Box`, so the scope never
 * reaches a grandchild. A custom container tile built on a `Box` should provide it the same way.
 */
val LocalBoxScope = compositionLocalOf<BoxScope?> { null }
