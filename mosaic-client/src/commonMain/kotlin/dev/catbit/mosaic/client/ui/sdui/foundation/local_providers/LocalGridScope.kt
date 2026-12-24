package dev.catbit.mosaic.client.ui.sdui.foundation.local_providers

import androidx.compose.foundation.layout.FlowRowScope
import androidx.compose.foundation.layout.GridScope
import androidx.compose.runtime.compositionLocalOf

/**
 * The Compose `GridScope` of the tile's direct parent, or `null` when the direct parent grants none —
 * read by `Modifier.size()` for a child's `Span`.
 * Set through [ProvideParentScope], which clears every other scope, so it never reaches a grandchild.
 */
val LocalGridScope = compositionLocalOf<GridScope?> { null }
