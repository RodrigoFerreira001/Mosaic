package dev.catbit.mosaic.client.ui.sdui.foundation.local_providers

import androidx.compose.foundation.layout.FlowRowScope
import androidx.compose.runtime.compositionLocalOf

/**
 * The Compose `FlowRowScope` of the tile's direct parent, or `null` when the direct parent grants none —
 * read by `Modifier.size()` for a child's horizontal `Weight` and vertical `FillRow`.
 * Set through [ProvideParentScope], which clears every other scope, so it never reaches a grandchild.
 */
val LocalFlowRowScope = compositionLocalOf<FlowRowScope?> { null }
